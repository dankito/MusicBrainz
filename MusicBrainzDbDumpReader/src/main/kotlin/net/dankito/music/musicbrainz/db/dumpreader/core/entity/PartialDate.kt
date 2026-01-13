package net.dankito.music.musicbrainz.db.dumpreader.core.entity

data class PartialDate(
    val year: Int,
    val month: Int? = null,
    val day: Int? = null,
) {
    override fun toString() = "$year${month?.let { "-$month" } ?: ""}${day?.let { "-$day" } ?: ""}"
}