package net.dankito.music.musicbrainz.db.dumpreader.core.entity

/**
 * Don't know if it's such a good idea to hard code the release packaging types instead of reading them
 * from db table as they seem to change.
 */
enum class ReleasePackaging(override val dbId: Long, val packaging: String, val description: String? = null) : Entity {
    JewelCase(1, "Jewel Case", "The traditional CD case, made of hard, brittle plastic."),
    SlimJewelCase(2, "Slim Jewel Case", "A thinner jewel case, commonly used for CD singles."),
    Digipak(3, "Digipak"),
    Cardboard_PaperSleeve(4, "Cardboard/Paper Sleeve"),
    KeepCase(6, "Keep Case"),
    None(7, "None"),
    CassetteCase(8, "Cassette Case"),
    Book(9, "Book"),
    Fatbox(10, "Fatbox"),
    SnapCase(11, "Snap Case"),
    GatefoldCover(12, "Gatefold Cover"),
    DiscboxSlider(13, "Discbox Slier"),

    SuperJewelBox(16, "Super Jewel Box"),
    Digibook(17, "Digibook", "A perfect bound book with a sleeve at the end to hold a CD"),
    PlasticSleeve(18, "Plastic Sleeve"),
    Box(19, "Box", "A box usually containing multiple discs as part of a boxed set."),
    Slidepack(20, "Slidepack", "Plastic CD tray inside a cardboard slipcover"),
    SnapPack(21, "SnapPack", "Japanese case that holds an 8cm CD. It is rectangular but can be snapped to make it more compact (hence the name)."),

    MetalTin(54, "Metal Tin", "An often decorated metal tin containing one or more CDs."),
    Longbox(55, "Longbox", "A large cardboard box often used until the mid-1990s to sell CDs in North America, so that they would fit existing vinyl racks in stores."),
    ClamshellCase(56, "Clamshell Case", "A minimalistic plastic case where the back and front are kept together by a small hinge. Most commonly used for cheap promotion / DIY releases."),

    Digifile(89, "Digifile"),

    Slipcase(122, "Slipcase", "A four- or five-sided box, usually made of cardboard or plastic, that surrounds a second inner package such as a jewel case."),

    Other(5, "Other");


    companion object {
        val byDbId = entries.associateBy { it.dbId }

        fun fromDbId(dbId: Long): ReleasePackaging =
            byDbId[dbId]!!
    }

}