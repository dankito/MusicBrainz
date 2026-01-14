package net.dankito.music.musicbrainz.db.dumpreader.db

import net.codinux.util.stopwatch.Stopwatch
import net.dankito.music.musicbrainz.db.dumpreader.serialization.MergedDataConsumer
import net.dankito.music.musicbrainz.db.dumpreader.model.Area
import net.dankito.music.musicbrainz.db.dumpreader.model.Artist
import net.dankito.music.musicbrainz.db.dumpreader.model.Recording
import net.dankito.music.musicbrainz.db.dumpreader.model.Release
import java.sql.Connection
import java.sql.Statement

open class DuckDbDataMerger(
    protected val rowMapper: RowMapper = RowMapper(),
) {


    open fun mergeDataForCopiedTable(copiedTable: String, connection: Connection, consumer: MergedDataConsumer) {
        when (copiedTable) {
            "iso_3166_3" -> mergeArtistData(connection, consumer)
            "track" -> {
                // creates aggregated_artist_refs, which is also needed for mergeRecordingData()
                // TODO: may create aggregated_artist_refs directly after artist_credit_name has been copied
                //  (same for all_release_events after copying release_unknown_country and ranked_releases after copying release_group)
                mergeReleaseData(connection, consumer)

                // don't merge it async so that process waits till recordings are merged before closing Statement
                mergeRecordingData(connection, consumer)
            }

        }
    }


    protected open fun mergeArtistData(connection: Connection, consumer: MergedDataConsumer) {
        // there are 119,793 areas in db - this should be small enough to fit into memory
        val areas = mergeIsoCodesIntoArea(connection)

        mergeArtistData(connection, consumer, areas)
    }

    protected open fun mergeIsoCodesIntoArea(connection: Connection): Map<Long, Area> {
        /**
         * AI's recommendation is to first stream the data from the .tar.bzip2 to the iso tables and then merge it into
         * area table in one statement:
         * "If you try to merge "directly" while streaming iso_3166_1, you would have to perform a random-access UPDATE
         * on the area table for every single row in the ISO stream. While DuckDB is fast, millions of individual
         * updates are significantly slower than one bulk join."
         */

        // merge country code (ISO-1), subdivision code (ISO-2) and historic country codes (ISO-3),
        // but let the 'highest' ISO code win
        val mergeQuery = """
            UPDATE area 
            SET iso_code = iso.code 
            FROM iso_3166_1 iso 
            WHERE area.id = iso.area;

            UPDATE area 
            SET iso_code = iso.code 
            FROM iso_3166_2 iso 
            WHERE area.id = iso.area AND area.iso_code IS NULL;

            UPDATE area 
            SET iso_code = iso.code 
            FROM iso_3166_3 iso 
            WHERE area.id = iso.area AND area.iso_code IS NULL;
        """.trimIndent()

        connection.newStatement { it.execute(mergeQuery) }

        return connection.newStatement { statement ->
            // the ISO-2 and -3 tables can now be removed, but iso_3166_1 is still needed for merging releases
            statement.execute("DROP TABLE iso_3166_2; DROP TABLE iso_3166_3;")

            deserializeAreas(statement)
        }
    }

    protected open fun deserializeAreas(statement: Statement): Map<Long, Area> {
        val resultSet = statement.executeQuery("SELECT * FROM area")

        return ResultSetIterator(resultSet) { row ->
            rowMapper.mapArea(row)
        }.asSequence().toMap()
    }


    protected open fun mergeArtistData(connection: Connection, consumer: MergedDataConsumer, areas: Map<Long, Area>) {
        val mergeQuery = """
            UPDATE artist
            SET aliases = (
                SELECT LIST({
                    'name': aa.name, 
                    'sort_name': aa.sort_name, 
                    'type': aa.type, 
                    'locale': aa.locale, 
                    'primary_for_locale': aa.primary_for_locale,
                    'begin_date_year': aa.begin_date_year,
                    'begin_date_month': aa.begin_date_month,
                    'begin_date_day': aa.begin_date_day,
                    'end_date_year': aa.end_date_year,
                    'end_date_month': aa.end_date_month,
                    'end_date_day': aa.end_date_day,
                    'ended': aa.ended,
                })
                FROM artist_alias aa
                WHERE aa.artist = artist.id
            );
        """.trimIndent()

        connection.newStatement("Merge artists") { statement ->
            statement.execute(mergeQuery)
            statement.execute("DROP TABLE artist_alias;")
        }

        connection.newStatement("Deserialize artists") { statement ->
            deserializeArtists(statement, areas).forEach { artist ->
                consumer.mergedArtist(artist)
            }
        }

        consumer.mergingArtistsDone()
    }

    protected open fun deserializeArtists(statement: Statement, areas: Map<Long, Area>): Iterator<Artist> {
        val resultSet = statement.executeQuery("SELECT * FROM artist")

        return ResultSetIterator(resultSet) { row ->
            rowMapper.mapArtist(row, areas)
        }
    }


    protected open fun mergeReleaseData(connection: Connection, consumer: MergedDataConsumer) {
        val mergedQuery = """
            -- 1. Pre-aggregate Artist Refs (also used for recordings, so don't delete it afterwards)
            CREATE TEMP TABLE aggregated_artist_refs AS
            SELECT 
                acn.artist_credit,
                -- Use ANY_VALUE for the display name, as it's the same for all rows of this credit
                ANY_VALUE(ac.name) as name,
                LIST({
                    'name': acn.name, 
                    'artist_gid': a.gid, 
                    'type': a.type, 
                    'disambiguation': a.comment
                } ORDER BY acn.position) as refs
            FROM artist_credit_name acn
            JOIN artist a ON acn.artist = a.id
            JOIN artist_credit ac ON acn.artist_credit = ac.id
            GROUP BY acn.artist_credit;
            
            -- 2. Combine known and unknown release events once
            CREATE TEMP TABLE all_release_events AS
            SELECT release, country, date_year, date_month, date_day FROM release_country
            UNION ALL
            SELECT release, NULL as country, date_year, date_month, date_day FROM release_unknown_country;
            
            -- 3. Rank them and save the result
            DROP TABLE IF EXISTS ranked_releases;
            
            CREATE TABLE ranked_releases AS
            SELECT 
                r.id as release_id, 
                r.gid as release_gid, 
                r.release_group, 
                re.date_year as release_date_year, 
                re.date_month as release_date_month, 
                re.date_day as release_date_day,
                iso.code as country_code,
                r.packaging,
                ROW_NUMBER() OVER (
                    PARTITION BY r.release_group 
                    ORDER BY re.date_year ASC, re.date_month ASC, re.date_day ASC,
                         -- prefer releases with same artist_credit as release_group; e.g. 'Under Pressure' has one release for 'Queen' only, prefer the ones with 'Queen & David Bowie'
                         case WHEN r.artist_credit = rg.artist_credit THEN 0 ELSE 1 END ASC,
                         -- prefer worldwide releases to releases in artist's country
                         CASE
                            WHEN iso.code = 'XW' THEN 0
                            WHEN re.country = artist.area THEN 1
                            ELSE 2
                         END ASC,
                         -- 5 = Other; all other packaging types are ranked in their order in table like 1 = Jewel Case, 3 = Digipak, ...
                         CASE WHEN r.packaging = 5 THEN 1000 ELSE r.packaging END ASC,
                         r.id ASC 
                ) as primary_rank
            FROM release r
            LEFT JOIN all_release_events re ON r.id = re.release
            LEFT JOIN iso_3166_1 iso ON re.country = iso.area
            LEFT JOIN artist_credit_name acn ON r.artist_credit = acn.artist_credit AND acn.position = 0 -- Ensures only the primary artist is joined
            LEFT JOIN artist artist ON acn.artist = artist.id
            LEFT JOIN release_group rg ON rg.id = r.release_group
            WHERE r.status = 1 -- Official releases only
            ORDER BY r.release_group, primary_rank ASC;

            -- 4. Pre-aggregate tracks ONLY for primary releases
            CREATE TEMP TABLE aggregated_tracks AS
            SELECT 
                t.medium,
                LIST({
                    'number': t.number,
                    'position': t.position,
                    'title': t.name,
                    'length': t.length,
                    'is_data_track': t.is_data_track,
                    'artist_name': ar.name
                }) as tracks -- do not order tracks by t.position, it would cost too much memory, sort them in Kotlin code
            FROM track t
            JOIN medium m ON t.medium = m.id
            JOIN ranked_releases rr ON m.release = rr.release_id
            LEFT JOIN aggregated_artist_refs ar ON t.artist_credit = ar.artist_credit
            WHERE rr.primary_rank = 1  -- Only primary releases to filter unmerged tracks early
            GROUP BY t.medium;

            -- 5. Pre-aggregate media ONLY for primary releases
            CREATE TEMP TABLE aggregated_media AS
            SELECT 
                m.release,
                LIST({
                    'position': m.position,
                    'formatId': m.format,
                    'name': m.name,
                    'tracks': t.tracks
                }) as media -- do not order media by m.position, it would cost too much memory, sort them in Kotlin code
            FROM medium m
            JOIN aggregated_tracks t ON m.id = t.medium
            -- Only include media for releases we actually care about (primary ranks)
            WHERE m.release IN (SELECT release_id FROM ranked_releases WHERE primary_rank = 1)
            GROUP BY m.release;
            
            -- 6. Create the final permanent table for groups
            DROP TABLE IF EXISTS merged_release_groups;
            
            CREATE TABLE IF NOT EXISTS merged_release_groups AS
            WITH variants AS (
                -- Pre-aggregate all releases per group into a sorted list
                SELECT 
                    release_group,
                    list({
                        'id': release_gid,
                        'release_date_year': release_date_year,
                        'release_date_month': release_date_month,
                        'release_date_day': release_date_day,
                        'country_code': country_code,
                        'packaging': packaging
                    } ORDER BY primary_rank ASC) AS release_variants
                FROM ranked_releases
                GROUP BY release_group
            )
            SELECT 
                rg.id as release_group_id,
                rg.gid as release_group_gid,
                rr_primary.release_id as primary_release_id,
                rr_primary.release_gid as primary_release_gid,
                rg.name as title,
                ar.name as artist_name,
                ar.refs as artist_refs,
                rg.type as type,
                -- TODO: also merge secondary types?
                rr_primary.release_date_year,
                rr_primary.release_date_month,
                rr_primary.release_date_day,
                rg.comment as disambiguation,
                v.release_variants,
                m.media,
            FROM release_group rg
            JOIN ranked_releases rr_primary ON rg.id = rr_primary.release_group
            LEFT JOIN aggregated_artist_refs ar ON rg.artist_credit = ar.artist_credit
            LEFT JOIN variants v ON rg.id = v.release_group
            LEFT JOIN aggregated_media m ON rr_primary.release_id = m.release
            WHERE rr_primary.primary_rank = 1;

            -- Free up memory immediately
            DROP TABLE all_release_events;
            DROP TABLE ranked_releases;
            DROP TABLE aggregated_tracks;
            DROP TABLE aggregated_media;
        """

        connection.newStatement("Merge release data") { statement ->
            statement.execute(mergedQuery)
        }


        connection.newStatement("Deserialize releases") { readStatement ->
            deserializeReleases(readStatement).forEach { release ->
                consumer.mergedRelease(release)
            }
        }

        consumer.mergingReleasesDone()
    }

    protected open fun deserializeReleases(statement: Statement): Iterator<Release> {
        val resultSet = statement.executeQuery("SELECT * FROM merged_release_groups")

        return ResultSetIterator(resultSet) { row ->
            rowMapper.mapRelease(row)
        }
    }


    protected open fun mergeRecordingData(connection: Connection, consumer: MergedDataConsumer) {
        val mergedQuery = """
            DROP TABLE IF EXISTS merged_recordings;

            -- 1. Pre-aggregate Aliases
            CREATE TEMP TABLE aggregated_aliases AS
            SELECT 
                recording,
                LIST({
                    'name': name, 'sort_name': sort_name, 'type': type, 'locale': locale, 
                    'primary_for_locale': primary_for_locale, 'ended': ended
                }) as aliases
            FROM recording_alias
            GROUP BY recording;

            -- 2. Pre-aggregate ISRCs
            CREATE TEMP TABLE aggregated_isrcs AS
            SELECT recording, LIST(DISTINCT isrc) as isrcs
            FROM isrc
            GROUP BY recording;

            -- 3. Pre-aggregate Release and Release Group IDs
            CREATE TEMP TABLE aggregated_releases AS
            SELECT 
                t.recording,
                rg.release_date_year, rg.release_date_month, rg.release_date_day,
                -- LIST(DISTINCT r.gid) as release_ids, -- all a recording's releases
                LIST(DISTINCT rg.primary_release_id) as release_ids, -- all a recording's primary releases
                LIST(DISTINCT rg.release_group_gid) as release_group_ids,
            FROM track t
            JOIN medium m ON t.medium = m.id
            -- By joining on merged_release_groups, we only get info for primary releases
            JOIN merged_release_groups rg ON m.release = rg.primary_release_id
            GROUP BY t.recording, rg.release_date_year, rg.release_date_month, rg.release_date_day;

            -- 4. Create the FINAL merged table (Fastest path)
            CREATE TABLE IF NOT EXISTS merged_recordings AS
            SELECT 
                r.*,
                ar.name as artist_name,
                ar.refs as artist_refs,
                aa.aliases as aliases,
                ai.isrcs as isrcs,
                rel.release_ids,
                rel.release_group_ids,
                rel.release_date_year, rel.release_date_month, rel.release_date_day,
            FROM recording r
            LEFT JOIN aggregated_artist_refs ar ON r.artist_credit = ar.artist_credit
            LEFT JOIN aggregated_aliases aa ON r.id = aa.recording
            LEFT JOIN aggregated_isrcs ai ON r.id = ai.recording
            -- USE JOIN (Inner Join) instead of LEFT JOIN to filter recordings
            -- that are not linked to a primary release in merged_release_groups
            JOIN aggregated_releases rel ON r.id = rel.recording;

            -- IMPORTANT: Free up memory immediately
            DROP TABLE aggregated_aliases;
            DROP TABLE aggregated_isrcs;
            DROP TABLE aggregated_releases;
            
            DROP TABLE recording;
            DROP TABLE recording_alias;
            DROP TABLE isrc;
        """.trimIndent()

        connection.newStatement("Merge recording data") { statement ->
            statement.execute(mergedQuery)
        }

        connection.newStatement("Deserialize recording data") { statement -> deserializeRecordings(statement).forEach { recording ->
            consumer.mergedRecording(recording)
        } }

        consumer.mergingRecordingsDone()
    }

    protected open fun deserializeRecordings(statement: Statement): Iterator<Recording> {
        val resultSet = statement.executeQuery("SELECT * FROM merged_recordings")

        return ResultSetIterator(resultSet) { row ->
            rowMapper.mapRecording(row)
        }
    }


    fun <T> Connection.newStatement(actionName: String, action: (Statement) -> T) = Stopwatch.logDuration(actionName) {
        newStatement(action)
    }

    fun <T> Connection.newStatement(action: (Statement) -> T) =
        this.createStatement().use(action)

}