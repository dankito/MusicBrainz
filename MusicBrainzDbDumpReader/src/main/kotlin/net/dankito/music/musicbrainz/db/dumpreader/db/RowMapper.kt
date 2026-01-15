package net.dankito.music.musicbrainz.db.dumpreader.db

import net.dankito.music.musicbrainz.db.dumpreader.core.entity.ReleasePrimaryType
import net.dankito.music.musicbrainz.db.dumpreader.model.Area
import net.dankito.music.musicbrainz.db.dumpreader.model.AreaType
import net.dankito.music.musicbrainz.db.dumpreader.model.Artist
import net.dankito.music.musicbrainz.db.dumpreader.model.ArtistAlias
import net.dankito.music.musicbrainz.db.dumpreader.model.ArtistAliasType
import net.dankito.music.musicbrainz.db.dumpreader.model.ArtistRef
import net.dankito.music.musicbrainz.db.dumpreader.model.ArtistType
import net.dankito.music.musicbrainz.db.dumpreader.model.Gender
import net.dankito.music.musicbrainz.db.dumpreader.model.LifeSpan
import net.dankito.music.musicbrainz.db.dumpreader.model.Medium
import net.dankito.music.musicbrainz.db.dumpreader.model.PartialDate
import net.dankito.music.musicbrainz.db.dumpreader.model.Recording
import net.dankito.music.musicbrainz.db.dumpreader.model.RecordingAlias
import net.dankito.music.musicbrainz.db.dumpreader.model.RecordingAliasType
import net.dankito.music.musicbrainz.db.dumpreader.model.Release
import net.dankito.music.musicbrainz.db.dumpreader.model.ReleasePackaging
import net.dankito.music.musicbrainz.db.dumpreader.model.ReleaseType
import net.dankito.music.musicbrainz.db.dumpreader.model.ReleaseVariant
import net.dankito.music.musicbrainz.db.dumpreader.model.Track
import org.duckdb.DuckDBStruct
import java.sql.ResultSet
import java.util.UUID

open class RowMapper {

    open fun mapArea(row: ResultSet): Pair<Long, Area> = row.getLong("id") to Area(
        name = row.getString("name"),
        type = nullableInt(row, "type")?.let { AreaType.valueOf(net.dankito.music.musicbrainz.db.dumpreader.core.entity.AreaType.fromDbId(it).name) },

        isoCode = nullableString(row, "iso_code"),
        comment = nullableString(row, "comment"),
        lifeSpan = mapLifeSpan(row),
    )


    open fun mapArtist(row: ResultSet, areas: Map<Long, Area> = emptyMap()) = Artist(
        id = row.getString("gid"),
        name = row.getString("name"),
        sortName = row.getString( "sort_name"),
        type = nullableInt(row, "type")?.let { mapArtistType(it) },
        disambiguation = nullableString(row, "comment"),
        gender = nullableInt(row, "gender")?.let { Gender.valueOf(net.dankito.music.musicbrainz.db.dumpreader.core.entity.Gender.fromDbId(it).name) },
        lifeSpan = mapLifeSpan(row),
        country = getAreaById(row, "area", areas),
        beginArea = getAreaById(row, "begin_area", areas),
        endArea = getAreaById(row, "end_area", areas),
        aliases = mapArtistAliases(row),
    )

    protected open fun mapArtistType(typeId: Int?): ArtistType? = typeId?.let {
        ArtistType.valueOf(net.dankito.music.musicbrainz.db.dumpreader.core.entity.ArtistType.fromDbId(it).name)
    }

    protected open fun mapArtistAliases(rs: ResultSet): List<ArtistAlias> {
        // 1. Get the JDBC Array object from the "aliases" column
        val sqlArray = rs.getArray("aliases") ?: return emptyList()

        // 2. Cast the internal data to a List of Maps
        // DuckDB returns LIST(STRUCT) as an Object array where each element is a Map
        val rawList = sqlArray.array as? Array<*> ?: return emptyList()

        return rawList.filterIsInstance<DuckDBStruct>().map { it.map }.map { map ->
            val typeId = map["type"] as? Int

            ArtistAlias(
                name = map["name"] as String,
                sortName = map["sort_name"] as String,
                // Map the integer type ID to the human-readable string using your enum
                type = typeId?.let { ArtistAliasType.valueOf(net.dankito.music.musicbrainz.db.dumpreader.core.entity.ArtistAliasType.fromDbId(it).name) },

                locale = map["locale"] as? String,
                isPrimaryForLocale = map["primary_for_locale"] as? Boolean,
                lifeSpan = mapLifeSpan(map)
            )
        }
    }

    protected open fun mapLifeSpan(row: Map<String, Any?>): LifeSpan? {
        val ended = row["ended"] as? Boolean

        val beginYear = row["begin_date_year"] as? Int
        val begin = if (beginYear == null) null
                    else PartialDate(beginYear, row["begin_date_month"] as? Int, row["begin_date_day"] as? Int)

        val endYear = row["end_date_year"] as? Int
        val end = if (endYear == null) null
                else PartialDate(endYear, row["end_date_month"] as? Int, row["end_date_day"] as? Int)

        return if (ended == true || begin != null || end != null) LifeSpan(ended, begin, end) else null
    }


    open fun mapRelease(row: ResultSet) = Release(
        releaseGroupId = row.getString("release_group_gid"),
        primaryReleaseId = row.getString("primary_release_gid"),
        title = row.getString("title"),
        artistName = row.getString("artist_name"),
        artists = mapArtistNames(row),
        type = nullableInt(row, "type")?.let { ReleaseType.valueOf(ReleasePrimaryType.fromDbId(it).name) },
        subTypes = emptyList(), // TODO: add?

        releaseDate = mapDate(row, "release_date_"),
        disambiguation = nullableString(row, "disambiguation"),
        language = null, // TODO: add?
        script = null, // TODO: add?
        barcode = null, // TODO: add?

        media = mapMedia(row),
        variants = mapReleaseVariants(row),
    )

    protected open fun mapMedia(row: ResultSet): List<Medium> {
        val sqlArray = row.getArray("media") ?: return emptyList()
        val rawList = sqlArray.array as? Array<*> ?: return emptyList()

        return rawList.filterIsInstance<DuckDBStruct>().map { it.map }.map { map ->
            Medium(
                position = (map["position"] as? Int),
                formatId = map["formatId"] as? Int, // TODO: map to a value from medium_format table
                name = map["name"] as? String,
                tracks = mapTracks(map["tracks"])
            )
        }.sortedBy { it.position }
    }

    protected open fun mapTracks(tracksObj: Any?): List<Track> {
        val rawList = (tracksObj as? Array<*>) ?: return emptyList()

        return rawList.filterIsInstance<DuckDBStruct>().map { it.map }.map { map ->
            Track(
                artistName = map["artist_name"] as String,
                title = map["title"] as String,

                lengthMs = map["length"] as? Int,
                position = map["position"] as? Int,
                number = map["number"] as? String,
                recordingId = (map["recording_id"] as? UUID)?.toString(),
                isDataTrack = map["is_data_track"] as? Boolean ?: false,
            )
        }.sortedBy { it.position }
    }

    protected open fun mapReleaseVariants(row: ResultSet): List<ReleaseVariant> {
        val sqlArray = row.getArray("release_variants") ?: return emptyList()
        val rawList = sqlArray.array as? Array<*> ?: return emptyList()

        return rawList.filterIsInstance<DuckDBStruct>().map { it.map }.map { map ->
            ReleaseVariant(
                id = (map["id"] as UUID).toString(),
                releaseDate = mapDate(row, "release_date_"),
                countryCode = map["country_code"] as? String,
                packaging = (map["packaging"] as? Long)?.let { ReleasePackaging.valueOf(net.dankito.music.musicbrainz.db.dumpreader.core.entity.ReleasePackaging.fromDbId(it).name) }
            )
        }
    }


    open fun mapRecording(row: ResultSet) = Recording(
        id = row.getString("gid"),
        title = row.getString("name"),
        artistName = row.getString("artist_name"),
        artists = mapArtistNames(row),
        disambiguation = nullableString(row, "comment"),

        length = nullableInt(row, "length"),
        releaseDate = mapDate(row, "release_date_"),
        isVideo = nullableBoolean(row, "video"),

        isrcs = mapListOfStrings(row, "isrcs"),
        aliases = mapRecordingAliases(row),
    )

    protected open fun mapArtistNames(row: ResultSet): List<ArtistRef> {
        val sqlArray = row.getArray("artist_refs") ?: return emptyList()
        val rawList = sqlArray.array as? Array<*> ?: return emptyList()

        return rawList.filterIsInstance<DuckDBStruct>().map { it.map }.map { map ->
            ArtistRef(
                id = (map["artist_gid"] as UUID).toString(),
                name = map["name"] as String,
                type = (map["type"] as? Int)?.let { mapArtistType(it) },
                disambiguation = map["disambiguation"] as? String
            )
        }
    }

    // TODO: this is almost the same code as mapArtistAliases()
    protected open fun mapRecordingAliases(rs: ResultSet): List<RecordingAlias> {
        val sqlArray = rs.getArray("aliases") ?: return emptyList()
        val rawList = sqlArray.array as? Array<*> ?: return emptyList()

        return rawList.filterIsInstance<DuckDBStruct>().map { it.map }.map { map ->
            val typeId = map["type"] as? Int

            RecordingAlias(
                name = map["name"] as String,
                sortName = map["sort_name"] as String,
                // Map the integer type ID to the human-readable string using your enum
                type = typeId?.let { RecordingAliasType.valueOf(net.dankito.music.musicbrainz.db.dumpreader.core.entity.RecordingAliasType.fromDbId(it).name) },

                locale = map["locale"] as? String,
                isPrimaryForLocale = map["primary_for_locale"] as? Boolean,
                lifeSpan = mapLifeSpan(map)
            )
        }
    }


    protected open fun getAreaById(row: ResultSet, columnName: String, areas: Map<Long, Area>): Area? =
        nullableLong(row, columnName)?.let { areas[it] }

    protected open fun mapLifeSpan(row: ResultSet): LifeSpan? {
        val ended = nullableBoolean(row, "ended")

        val begin = mapDate(row, "begin_date_")
        val end = mapDate(row, "end_date_")

        return if (ended == true || begin != null || end != null) LifeSpan(ended, begin, end) else null
    }

    protected open fun mapDate(row: ResultSet, columnNamePrefix: String = ""): PartialDate? = nullableInt(row, "${columnNamePrefix}year")?.let { year ->
        PartialDate(year, nullableInt(row, "${columnNamePrefix}month"), nullableInt(row, "${columnNamePrefix}day"))
    }


    protected open fun mapListOfStrings(row: ResultSet, columnName: String): List<String> {
        val sqlArray = row.getArray(columnName) ?: return emptyList()
        return (sqlArray.array as? Array<*>).orEmpty().filterIsInstance<String>()
    }


    protected open fun nullableString(row: ResultSet, columnName: String): String? =
        row.getString(columnName)?.takeUnless { it.isBlank() }

    protected open fun nullableLong(row: ResultSet, columnName: String): Long? =
        row.getLong(columnName).takeUnless { it == 0L } // if column value is null, than 0 gets returned

    protected open fun nullableInt(row: ResultSet, columnName: String): Int? =
        row.getInt(columnName).takeUnless { it == 0 } // if column value is null, than 0 gets returned

    // TODO: ResultSet maps null to false, so it's not possible to return a nullable boolean
    protected open fun nullableBoolean(row: ResultSet, columnName: String): Boolean? =
        row.getBoolean(columnName)

}