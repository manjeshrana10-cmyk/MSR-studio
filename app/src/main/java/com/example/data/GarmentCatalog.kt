package com.example.data

import com.example.R
import com.example.model.ColorVariant
import com.example.model.Garment
import com.example.model.GarmentCategory
import java.text.NumberFormat
import java.util.Locale

object GarmentCatalog {

    private val obsidianVariants = listOf(
        ColorVariant("obsidian", "Obsidian Black", 0xFF141B29, 0xFF000000, 0.0f),
        ColorVariant("ice", "Frost Blue", 0xFF69C9FF, 0xFF49B6FF, 0.16f),
        ColorVariant("titanium", "Titanium Grey", 0xFF7D8FA6, 0xFF9FB8D6, 0.14f)
    )

    private val charcoalVariants = listOf(
        ColorVariant("charcoal", "Midnight Charcoal", 0xFF2B3442, 0xFF000000, 0.0f),
        ColorVariant("cobalt", "Slate Cobalt", 0xFF3E6BA8, 0xFF3682FF, 0.18f),
        ColorVariant("frost", "Silver Mist", 0xFFA2B5CC, 0xFFB8D8F5, 0.16f)
    )

    private val glacierVariants = listOf(
        ColorVariant("glacier", "Glacier Slate", 0xFF4D6B82, 0xFF000000, 0.0f),
        ColorVariant("neon_mist", "Neon Ice", 0xFF78D5FF, 0xFF5ECFFF, 0.18f),
        ColorVariant("void", "Void Navy", 0xFF1A2538, 0xFF0A162E, 0.24f)
    )

    private val indigoVariants = listOf(
        ColorVariant("indigo", "Raw Indigo", 0xFF243963, 0xFF000000, 0.0f),
        ColorVariant("cerulean", "Electric Azure", 0xFF3BA3E8, 0xFF38B4FF, 0.18f),
        ColorVariant("onyx", "Deep Onyx", 0xFF18202C, 0xFF090D16, 0.25f)
    )

    val items: List<Garment> = listOf(
        Garment(
            id = "aether_bomber_01",
            name = "Aether Tech Bomber",
            subtitle = "Architectural Woven Shell",
            category = GarmentCategory.OUTERWEAR,
            priceInr = 7490,
            originalPriceInr = 9990,
            rating = 4.9f,
            reviewCount = 318,
            imageRes = R.drawable.img_hero_jacket_1798635591856,
            fabricDetail = "Triple-layer matte Japanese nylon twill with storm-sealed seams and brushed aluminum hardware.",
            gsmWeight = "360 GSM",
            fitType = "Structured Boxy",
            careNotes = "Gentle cold wash or specialist dry clean.",
            badge = "SIGNATURE",
            isHero = true,
            colors = obsidianVariants,
            description = "Engineered with a sculpted funnel collar and double-zip front placket, the Aether Tech Bomber delivers crisp silhouette stability with subtle windproof insulation."
        ),
        Garment(
            id = "prism_blazer_02",
            name = "Prism Wool Blazer",
            subtitle = "Structured Double-Vent Tailoring",
            category = GarmentCategory.TAILORING,
            priceInr = 8990,
            originalPriceInr = 12490,
            rating = 4.8f,
            reviewCount = 214,
            imageRes = R.drawable.img_garment_blazer_1798635592114,
            fabricDetail = "Super 120s merino wool blend with Bemberg cupro breathable half-canvas lining and titanium buttons.",
            gsmWeight = "310 GSM",
            fitType = "Relaxed Tailored",
            careNotes = "Dry clean only. Steam vertically.",
            badge = "4K EDIT",
            colors = charcoalVariants,
            description = "Sharp architectural lapels meet soft natural shoulders. Cut for effortless movement from studio meetings to midnight occasions."
        ),
        Garment(
            id = "cryo_hoodie_03",
            name = "Cryo Fleece Hoodie",
            subtitle = "Heavyweight Loopback Terry",
            category = GarmentCategory.ESSENTIALS,
            priceInr = 3890,
            originalPriceInr = 4990,
            rating = 4.9f,
            reviewCount = 542,
            imageRes = R.drawable.img_garment_hoodie_1798635593168,
            fabricDetail = "100% combed organic cotton loopback fleece with tonal piped raglan seams and sculpted double-lined hood.",
            gsmWeight = "480 GSM",
            fitType = "Dropped Shoulder",
            careNotes = "Machine wash cold inside out. Dry flat.",
            badge = "BESTSELLER",
            colors = glacierVariants,
            description = "Densely knitted for a plush, structured drape that never loses form. Finished with matte gunmetal drawcord tips and reinforced rib cuffs."
        ),
        Garment(
            id = "indigo_overshirt_04",
            name = "Veda Silk Overshirt",
            subtitle = "Mandarin Collar Atelier Weave",
            category = GarmentCategory.ATELIER,
            priceInr = 5290,
            originalPriceInr = 6990,
            rating = 4.9f,
            reviewCount = 179,
            imageRes = R.drawable.img_garment_tunic_1798635593356,
            fabricDetail = "Hand-finished raw Tussar silk-linen blend with natural slub texture and smoked pearl tonal buttons.",
            gsmWeight = "245 GSM",
            fitType = "Crisp Regular",
            careNotes = "Dry clean recommended to preserve sheen.",
            badge = "LIMITED",
            colors = indigoVariants,
            description = "A contemporary nod to heritage craftsmanship. Dual bellowed chest pockets and a clean band collar create refined versatility across seasons."
        ),
        Garment(
            id = "frost_shell_05",
            name = "Nimbus Storm Jacket",
            subtitle = "Frost-Edge Edition",
            category = GarmentCategory.OUTERWEAR,
            priceInr = 6790,
            originalPriceInr = 8990,
            rating = 4.7f,
            reviewCount = 128,
            imageRes = R.drawable.img_hero_jacket_1798635591856,
            fabricDetail = "Water-repellent micro-ripstop matte shell with frosted silver zip pulls and breathable mesh yoke.",
            gsmWeight = "295 GSM",
            fitType = "Modern Athletic",
            careNotes = "Wipe clean or cold gentle cycle.",
            badge = "NEW DROP",
            colors = listOf(
                ColorVariant("frost_blue", "Ice Blue", 0xFF69C9FF, 0xFF39B2FF, 0.22f),
                ColorVariant("obsidian", "Graphite", 0xFF202A3A, 0xFF000000, 0.0f)
            ),
            description = "Designed for city commutes and crisp evenings, pairing ultra-clean minimal seams with high-collar comfort."
        ),
        Garment(
            id = "cobalt_blazer_06",
            name = "Solis Atelier Jacket",
            subtitle = "Midnight Merino Edition",
            category = GarmentCategory.TAILORING,
            priceInr = 9490,
            originalPriceInr = 12990,
            rating = 4.9f,
            reviewCount = 96,
            imageRes = R.drawable.img_garment_blazer_1798635592114,
            fabricDetail = "Italian worsted wool with subtle midnight sheen and four stacked horn-titanium cuff buttons.",
            gsmWeight = "325 GSM",
            fitType = "Sculpted Slim",
            careNotes = "Specialist dry clean.",
            colors = listOf(
                ColorVariant("azure", "Midnight Blue", 0xFF3677B8, 0xFF2A7EFF, 0.20f),
                ColorVariant("charcoal", "Charcoal", 0xFF2B3442, 0xFF000000, 0.0f)
            ),
            description = "A razor-sharp evening jacket crafted with twin back vents and hand-basted lapel roll for elevated poise."
        ),
        Garment(
            id = "ice_pullover_07",
            name = "Strata Heavy Pullover",
            subtitle = "Arctic Brushed Cotton",
            category = GarmentCategory.ESSENTIALS,
            priceInr = 4190,
            originalPriceInr = 5490,
            rating = 4.8f,
            reviewCount = 264,
            imageRes = R.drawable.img_garment_hoodie_1798635593168,
            fabricDetail = "Peached organic fleece interior with weather-tight ribbed gussets and articulated raglan sleeves.",
            gsmWeight = "500 GSM",
            fitType = "Oversized Boxy",
            careNotes = "Cold machine wash. Reshape while damp.",
            colors = listOf(
                ColorVariant("neon_ice", "Arctic Blue", 0xFF70D3FF, 0xFF4FC3FF, 0.24f),
                ColorVariant("void", "Obsidian Navy", 0xFF1A2538, 0xFF0B1424, 0.24f)
            ),
            description = "Our heaviest essential silhouette yet, engineered with subtle metallic shoulder piping that catches studio light."
        ),
        Garment(
            id = "cerulean_kurta_08",
            name = "Azure Heritage Tunic",
            subtitle = "Silk-Cotton Band Collar",
            category = GarmentCategory.ATELIER,
            priceInr = 4890,
            originalPriceInr = 6490,
            rating = 4.8f,
            reviewCount = 143,
            imageRes = R.drawable.img_garment_tunic_1798635593356,
            fabricDetail = "Breathable Mulberry silk and Egyptian cotton weave with reinforced collar stand and hidden welt stitching.",
            gsmWeight = "220 GSM",
            fitType = "Tailored Straight",
            careNotes = "Gentle hand wash or dry clean.",
            badge = "FESTIVE",
            colors = listOf(
                ColorVariant("cerulean", "Neon Azure", 0xFF48B9FF, 0xFF39AFFF, 0.22f),
                ColorVariant("indigo", "Raw Indigo", 0xFF243963, 0xFF000000, 0.0f)
            ),
            description = "Minimalist Indian tailoring distilled for modern wardrobes—fluid drape, luminous weave, zero visual clutter."
        )
    )

    val heroGarment: Garment get() = items.first()

    fun findById(id: String): Garment? = items.find { it.id == id }

    private val inrFormatter: NumberFormat = NumberFormat.getIntegerInstance(Locale("en", "IN"))

    fun formatInr(amount: Int): String = "₹${inrFormatter.format(amount)}"
}
