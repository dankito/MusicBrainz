package net.dankito.music.musicbrainz.db.dumpreader.model

enum class ReleasePackaging {
    /**
     * The traditional CD case, made of hard, brittle plastic.
     */
    JewelCase,

    /**
     * A thinner jewel case, commonly used for CD singles.
     */
    SlimJewelCase,
    
    Digipak,
    
    Cardboard_PaperSleeve,
    
    KeepCase,
    
    None,
    
    CassetteCase,
    
    Book,
    
    Fatbox,
    
    SnapCase,
    
    GatefoldCover,
    
    DiscboxSlider,

    SuperJewelBox,

    /**
     * A perfect bound book with a sleeve at the end to hold a CD.
     */
    Digibook,
    
    PlasticSleeve,

    /**
     * A box usually containing multiple discs as part of a boxed set.
     */
    Box,

    /**
     * Plastic CD tray inside a cardboard slipcover.
     */
    Slidepack,

    /**
     * Japanese case that holds an 8cm CD. It is rectangular but can be snapped to make it more compact (hence the name).
     */
    SnapPack,

    /**
     * An often decorated metal tin containing one or more CDs.
     */
    MetalTin,

    /**
     * A large cardboard box often used until the mid-1990s to sell CDs in North America, so that they would fit existing vinyl racks in stores.
     */
    Longbox,

    /**
     * A minimalistic plastic case where the back and front are kept together by a small hinge. Most commonly used for cheap promotion / DIY releases.
     */
    ClamshellCase,

    Digifile,

    /**
     * A four- or five-sided box, usually made of cardboard or plastic, that surrounds a second inner package such as a jewel case.
     */
    Slipcase,

    Other;

}