package net.dankito.music.musicbrainz.db.dumpreader

import de.siegmar.fastcsv.reader.CsvRecord
import net.codinux.log.logger
import net.dankito.music.musicbrainz.db.dumpreader.core.entity.ArtistCreditEntity
import net.dankito.music.musicbrainz.db.dumpreader.core.entity.ArtistEntity
import net.dankito.music.musicbrainz.db.dumpreader.core.entity.ArtistType
import net.dankito.music.musicbrainz.db.dumpreader.core.entity.Gender
import net.dankito.music.musicbrainz.db.dumpreader.core.entity.PartialDate
import net.dankito.music.musicbrainz.db.dumpreader.core.entity.RecordingAliasEntity
import net.dankito.music.musicbrainz.db.dumpreader.core.entity.RecordingAliasType
import net.dankito.music.musicbrainz.db.dumpreader.core.entity.RecordingEntity
import java.time.Instant
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder

open class PostgresRecordMapper {

    companion object {
        private val postgresDateTimeFormatter = DateTimeFormatterBuilder()
            .append(DateTimeFormatter.ISO_LOCAL_DATE)
            .appendLiteral(' ')
            .append(DateTimeFormatter.ISO_LOCAL_TIME)
            .appendOffset("+HHmm", "Z") // Handles +00, +0530, etc.
            .toFormatter()
    }


    protected val log by logger()


    open fun readArtistRecord(record: CsvRecord): ArtistEntity? = try {
        ArtistEntity(
            dbId = long(record, 0),
            id = record.fields[1],
            name = record.fields[2],
            sortName = record.fields[3],
            beginDate = mapDate(record, 4),
            endDate = mapDate(record, 7),
            type = nullableInt(record, 10)?.let { ArtistType.fromDbId(it) },
            area = nullableLong(record, 11),
            gender = nullableInt(record, 12)?.let { Gender.fromDbId(it) },
            comment = nullableString(record, 13),
            // we skip column 14 edits_pending
            lastUpdated = nullableInstant(record, 15),
            ended = boolean(record, 16),
            beginArea = nullableLong(record, 17),
            endArea = nullableLong(record, 18),
        )
    } catch (e: Throwable) {
        log.error(e) { "Could not read artist record" }
        null
    }

    fun readArtistCreditRecord(record: CsvRecord) = ArtistCreditEntity(
        long(record, 0), record.fields[1]
    )

    fun readArtistCreditNameRecord(record: CsvRecord): Pair<Long, Long> =
        long(record, 0) to long(record, 2)


    fun readRecordingRecord(record: CsvRecord) = RecordingEntity(
        long(record, 0), string(record, 1),
        string(record, 2), long(record, 3),
        nullableInt(record, 4), nullableString(record, 5),
        nullableInstant(record, 7),
        boolean(record, 8),
    )

    fun readRecordingAliasRecord(record: CsvRecord) = RecordingAliasEntity(
        long(record, 0), long(record, 1),
        string(record, 2), string(record, 7),
        nullableString(record, 3), boolean(record, 14),
        nullableInstant(record, 5),
        nullableInt(record, 6)?.let { RecordingAliasType.fromDbId(it) },
        mapDate(record, 8), mapDate(record, 11), boolean(record, 15),
    )


    protected open fun mapDate(record: CsvRecord, startFieldIndex: Int): PartialDate? = nullableInt(record, startFieldIndex)?.let { year ->
        PartialDate(year, nullableInt(record, startFieldIndex + 1), nullableInt(record, startFieldIndex + 2))
    }


    protected open fun long(record: CsvRecord, fieldIndex: Int): Long =
        record.getField(fieldIndex).toLong()

    protected open fun nullableLong(record: CsvRecord, fieldIndex: Int): Long? =
        nullableString(record, fieldIndex)?.toLongOrNull()

    protected open fun nullableInt(record: CsvRecord, fieldIndex: Int): Int? =
        nullableString(record, fieldIndex)?.toIntOrNull()

    protected open fun boolean(record: CsvRecord, fieldIndex: Int): Boolean =
        string(record, fieldIndex).let {
            if (it == "f") false
            else if (it == "t") true
            else throw IllegalArgumentException("Invalid boolean value '$it' in field with index $fieldIndex")
        }

    protected open fun nullableInstant(record: CsvRecord, fieldIndex: Int): Instant? =
        nullableString(record, fieldIndex)?.let { dateTimeString ->
            OffsetDateTime.parse(dateTimeString, postgresDateTimeFormatter).toInstant()
        }

    protected open fun nullableString(record: CsvRecord, fieldIndex: Int): String? =
        record.getField(fieldIndex)?.takeUnless { it.isBlank() || it == "\\N" }

    protected open fun string(record: CsvRecord, fieldIndex: Int): String =
        record.getField(fieldIndex)

}