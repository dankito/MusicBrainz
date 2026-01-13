package net.dankito.music.musicbrainz.db.dumpreader.db

import java.sql.Statement

open class DatabaseTableCreator {

    companion object {
        // Note: DuckDB doesn't need SERIAL or COLLATE musicbrainz, but it's fine with standard types.
        const val AreaCreateStatement = """
            CREATE TABLE IF NOT EXISTS area (
                id INTEGER, gid uuid NOT NULL, name VARCHAR NOT NULL, type INTEGER,
                edits_pending INTEGER, last_updated TIMESTAMP,
                begin_date_year SMALLINT, begin_date_month SMALLINT, begin_date_day SMALLINT,
                end_date_year SMALLINT, end_date_month SMALLINT, end_date_day SMALLINT,
                ended BOOLEAN, comment VARCHAR(255),
                
                -- columns created by use, not in MusicBrainz dump / tables
                iso_code CHAR(10) DEFAULT NULL,
            )
        """

        // TODO: add area_alias ?


        const val ArtistCreateStatement = """
            CREATE TABLE IF NOT EXISTS artist (
                id INTEGER, gid UUID NOT NULL, name VARCHAR NOT NULL, sort_name VARCHAR NOT NULL,
                begin_date_year SMALLINT, begin_date_month SMALLINT, begin_date_day SMALLINT,
                end_date_year SMALLINT, end_date_month SMALLINT, end_date_day SMALLINT,
                type INTEGER, area INTEGER, gender INTEGER,
                comment VARCHAR(255), edits_pending INTEGER, last_updated TIMESTAMP,
                ended BOOLEAN, begin_area INTEGER, end_area INTEGER,
                
                -- columns created by use, not in MusicBrainz dump / tables
                aliases STRUCT(name VARCHAR, sort_name VARCHAR, type INTEGER, locale TEXT, primary_for_locale BOOLEAN,
                begin_date_year SMALLINT, begin_date_month SMALLINT, begin_date_day SMALLINT,
                end_date_year SMALLINT, end_date_month SMALLINT, end_date_day SMALLINT, ended BOOLEAN)[] DEFAULT NULL,
            )
        """

        const val ArtistCreditStatement = """
            CREATE TABLE IF NOT EXISTS artist_credit (
                id INTEGER, name VARCHAR NOT NULL, artist_count SMALLINT, ref_count INTEGER,
                created TIMESTAMP, edits_pending INTEGER, gid UUID NOT NULL
            )
        """

        const val ArtistCreditNameStatement = """
            CREATE TABLE IF NOT EXISTS artist_credit_name (
                artist_credit INTEGER NOT NULL, position SMALLINT NOT NULL, artist INTEGER NOT NULL,
                name VARCHAR NOT NULL, join_phrase TEXT NOT NULL DEFAULT ''
            )
        """

        const val ArtistAliasCreateStatement = """
            CREATE TABLE IF NOT EXISTS artist_alias (
                id INTEGER, artist INTEGER NOT NULL, name VARCHAR NOT NULL, locale TEXT,
                edits_pending INTEGER, last_updated TIMESTAMP,
                type INTEGER, sort_name VARCHAR,
                begin_date_year SMALLINT, begin_date_month SMALLINT, begin_date_day SMALLINT,
                end_date_year SMALLINT, end_date_month SMALLINT, end_date_day SMALLINT,
                primary_for_locale BOOLEAN, ended BOOLEAN
            )
        """


        const val ReleaseGroupCreateStatement = """
            CREATE TABLE IF NOT EXISTS release_group (
                id INTEGER, gid UUID, name VARCHAR, artist_credit INTEGER, 
                type INTEGER, comment VARCHAR, edits_pending INTEGER, last_updated TIMESTAMP
            )
        """

        const val ReleaseGroupAliasCreateStatement = """
            CREATE TABLE IF NOT EXISTS release_group_alias (
                id INTEGER, release_group INTEGER NOT NULL,
                name VARCHAR NOT NULL, locale TEXT,
                edits_pending INTEGER, last_updated TIMESTAMP,
                type INTEGER, sort_name VARCHAR NOT NULL,
                begin_date_year SMALLINT, begin_date_month SMALLINT, begin_date_day SMALLINT,
                end_date_year SMALLINT, end_date_month SMALLINT, end_date_day SMALLINT,
                primary_for_locale BOOLEAN, ended BOOLEAN
            )
        """

        const val ReleaseCreateStatement = """
            CREATE TABLE IF NOT EXISTS release (
                id INTEGER, gid UUID, name VARCHAR, artist_credit INTEGER, 
                release_group INTEGER, status INTEGER, packaging INTEGER, 
                language INTEGER, script INTEGER, barcode VARCHAR, 
                comment VARCHAR, edits_pending INTEGER, quality INTEGER, last_updated TIMESTAMP
            )
        """


        const val RecordingCreateStatement = """
            CREATE TABLE IF NOT EXISTS recording (
                id INTEGER, gid UUID NOT NULL, name VARCHAR NOT NULL, artist_credit INTEGER NOT NULL,
                length INTEGER, comment VARCHAR(255), edits_pending INTEGER, last_updated TIMESTAMP, video BOOLEAN
            )
        """

        const val RecordingAliasCreateStatement = """
            CREATE TABLE IF NOT EXISTS recording_alias (
                id INTEGER, recording INTEGER NOT NULL, name VARCHAR NOT NULL, locale TEXT,
                edits_pending INTEGER, last_updated TIMESTAMP,
                type INTEGER, sort_name VARCHAR NOT NULL,
                begin_date_year SMALLINT, begin_date_month SMALLINT, begin_date_day SMALLINT,
                end_date_year SMALLINT, end_date_month SMALLINT, end_date_day SMALLINT,
                primary_for_locale BOOLEAN, ended BOOLEAN 
            )
        """

        const val MediumCreateStatement = """
            CREATE TABLE IF NOT EXISTS medium (
                id INTEGER, release INTEGER NOT NULL, position INTEGER NOT NULL, format INTEGER, name VARCHAR NOT NULL, 
                edits_pending INTEGER, last_updated TIMESTAMP,
                track_count INTEGER NOT NULL, gid UUID NOT NULL
            )
        """

        const val TrackCreateStatement = """
            CREATE TABLE IF NOT EXISTS track (
                id INTEGER, gid UUID NOT NULL,
                recording INTEGER NOT NULL, medium INTEGER NOT NULL, position INTEGER NOT NULL, number TEXT NOT NULL,
                name VARCHAR NOT NULL, artist_credit INTEGER NOT NULL, length INTEGER,
                edits_pending INTEGER, last_updated TIMESTAMP, is_data_track BOOLEAN
            )
        """


        const val UrlCreateStatement = """
            CREATE TABLE IF NOT EXISTS url (
                id INTEGER, gid UUID NOT NULL, url TEXT NOT NULL,
                edits_pending INTEGER, last_updated TIMESTAMP
            )
        """

        const val WorkCreateStatement = """
            CREATE TABLE IF NOT EXISTS work (
                id INTEGER, gid UUID NOT NULL,
                name VARCHAR NOT NULL, type INTEGER, comment VARCHAR(255),
                edits_pending INTEGER, last_updated TIMESTAMP
            )
        """
    }

    open fun createTables(statement: Statement) {
        statement.execute(AreaCreateStatement)
        statement.execute("CREATE TABLE IF NOT EXISTS iso_3166_1 (area INTEGER, code CHAR(2))") // To get "US", "DE" instead of IDs
        statement.execute("CREATE TABLE IF NOT EXISTS iso_3166_2 (area INTEGER, code CHAR(10))")
        statement.execute("CREATE TABLE IF NOT EXISTS iso_3166_3 (area INTEGER, code CHAR(4))")
        statement.execute("""CREATE TABLE IF NOT EXISTS language (id INTEGER,
            iso_code_2t CHAR(3), -- ISO 639-2 (T)
            iso_code_2b CHAR(3), -- ISO 639-2 (B)
            iso_code_1 CHAR(2), -- ISO 639
            name VARCHAR(100) NOT NULL,
            frequency SMALLINT NOT NULL DEFAULT 0,
            iso_code_3 CHAR(3)  -- ISO 639-3
        )""")

        statement.execute(ArtistCreateStatement)
        statement.execute(ArtistCreditStatement)
        statement.execute(ArtistCreditNameStatement)
        statement.execute(ArtistAliasCreateStatement)
        statement.execute("CREATE TABLE IF NOT EXISTS isrc (id INTEGER, recording INTEGER NOT NULL, " +
                "isrc CHAR(12) NOT NULL, source SMALLINT, edits_pending INTEGER, created TIMESTAMP)")


        statement.execute(ReleaseCreateStatement)
        statement.execute("CREATE TABLE IF NOT EXISTS release_country (release INTEGER, country INTEGER, date_year SMALLINT, date_month SMALLINT, date_day SMALLINT)")
        statement.execute("CREATE TABLE IF NOT EXISTS release_unknown_country (release INTEGER, date_year SMALLINT, date_month SMALLINT, date_day SMALLINT)")

        statement.execute(ReleaseGroupCreateStatement)
        statement.execute(ReleaseGroupAliasCreateStatement)
        statement.execute("CREATE TABLE IF NOT EXISTS release_group_secondary_type_join (release_group INTEGER, secondary_type INTEGER, created TIMESTAMP)")


        statement.execute(RecordingCreateStatement)
        statement.execute(RecordingAliasCreateStatement)

        statement.execute(MediumCreateStatement)
        statement.execute(TrackCreateStatement)


        statement.execute(UrlCreateStatement)

        statement.execute(WorkCreateStatement)
    }

}