package com.example.data.model

import com.example.data.calc.VedicExtrasCalculator

data class YatraCircuit(
    val id: String,
    val name: String,
    val subtitle: String,
    val templeIds: List<String>,
    val checkedPackingItems: Set<String> = emptySet(),
    val isPreset: Boolean = false
)

object YatraCircuitCatalog {

    val DEFAULT_PACKING_ITEMS: List<String> = listOf(
        "Government ID & Yatra permits",
        "Traditional clean attire & shawl",
        "Small brass lota & puja items",
        "Personal medicines & water bottle",
        "Offline map & hotel confirmations",
        "Comfortable slip-on footwear"
    )

    val PRESETS: List<YatraCircuit> = listOf(
        YatraCircuit(
            id = "preset_jyotirlinga_12",
            name = "12 Jyotirlinga Circuit",
            subtitle = "Complete sacred Shiva pilgrimage across India",
            templeIds = listOf(
                "somnath", "nageshwar", "mahakaleshwar", "omkareshwar",
                "bhimashankar", "trimbakeshwar", "grishneshwar", "mallikarjuna",
                "ramanathaswamy", "baidyanath", "kashi_vishwanath", "kedarnath"
            ),
            isPreset = true
        ),
        YatraCircuit(
            id = "preset_char_dham",
            name = "Char Dham (Badi)",
            subtitle = "Badrinath, Dwarka, Puri & Rameswaram",
            templeIds = listOf("badrinath", "jagannath", "ramanathaswamy", "dwarkadhish"),
            isPreset = true
        ),
        YatraCircuit(
            id = "preset_chota_char_dham",
            name = "Uttarakhand Chota Char Dham",
            subtitle = "Yamunotri → Gangotri → Kedarnath → Badrinath",
            templeIds = listOf("yamunotri", "gangotri", "kedarnath", "badrinath"),
            isPreset = true
        ),
        YatraCircuit(
            id = "preset_shakti_peethas",
            name = "Major Shakti Peethas",
            subtitle = "Kamakhya, Kalighat, Vaishno Devi, Jwala Ji & more",
            templeIds = listOf(
                "vaishno_devi", "jwala_ji", "kashi_vishalakshi",
                "kalighat", "kamakhya", "ambaji", "mahalakshmi_kolhapur", "kanaka_durga"
            ),
            isPreset = true
        )
    )

    fun resolveStops(templeIds: List<String>): List<SacredTemple> {
        val byId = TempleCatalog.ALL.associateBy { it.id }
        return templeIds.mapNotNull { byId[it] }
    }

    fun totalDistanceKm(stops: List<SacredTemple>): Int {
        if (stops.size < 2) return 0
        var sum = 0
        for (i in 0 until stops.lastIndex) {
            sum += VedicExtrasCalculator.haversineKm(
                stops[i].latitude, stops[i].longitude,
                stops[i + 1].latitude, stops[i + 1].longitude
            )
        }
        return sum
    }
}
