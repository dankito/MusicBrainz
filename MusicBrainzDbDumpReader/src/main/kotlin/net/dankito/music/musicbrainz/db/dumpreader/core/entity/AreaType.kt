package net.dankito.music.musicbrainz.db.dumpreader.core.entity

/**
 * As the Area type table hardly ever changes we hard code it here, so we don't need to
 * read its dump first but can apply it immediately.
 */
enum class AreaType(val dbId: Int) {

    /**
     * Country is used for areas included (or previously included) in ISO 3166-1, e.g. United States.
     */
    Country(1),

    /**
     * Subdivision is used for the main administrative divisions of a country, e.g. California, Ontario, Okinawa.
     * These are considered when displaying the parent areas for a given area.
     */
    Subdivision(2),

    /**
     * County is used for smaller administrative divisions of a country which are not the main administrative divisions
     * but are also not municipalities, e.g. counties in the USA. These are not considered when displaying the parent
     * areas for a given area.
     */
    County(7),

    /**
     * Municipality is used for small administrative divisions which, for urban municipalities, often contain a single
     * city and a few surrounding villages. Rural municipalities typically group several villages together.
     */
    Municipality(4),

    /**
     * City is used for settlements of any size, including towns and villages.
     */
    City(3),

    /**
     * District is used for a division of a large city, e.g.
     * [Queens](https://musicbrainz.org/area/431a085b-9f4c-4fbb-82de-2ca7ce735da8).
     */
    District(5),

    /**
     * Island is used for islands and atolls which don't form subdivisions of their own, e.g.
     * [Skye](https://musicbrainz.org/area/d572815d-3a09-4091-9b32-7784020f1438). These are not
     * considered when displaying the parent areas for a given area.
     */
    Island(6),

    /**
     * Military base is used only for any military bases that are large enough to be considered an area, not just a place.
     */
    MilitaryBase(8),

    /**
     * Indigenous territory / reserve is used for semi-autonomous territories governed by indigenous peoples, such as
     * Indian reserves/reservations in North America and indigenous territories in Central and South America.
     */
    IndigenousTerritory(9);


    companion object {
        val byDbId = entries.associateBy { it.dbId }

        fun fromDbId(dbId: Int): AreaType =
            byDbId[dbId]!!
    }

}