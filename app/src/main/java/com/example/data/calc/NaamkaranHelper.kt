package com.example.data.calc

data class NaamkaranSuggestion(
    val nakshatraName: String,
    val nakshatraNameHi: String,
    val pada: Int,
    val syllable: String,
    val syllableHi: String,
    val boyNames: List<String>,
    val girlNames: List<String>
)

/**
 * Authentic 27 Nakshatra × 4 Pada (108 syllables) Vedic Baby Naming (Naamkaran) helper.
 */
object NaamkaranHelper {

    private val SYLLABLES_EN: List<List<String>> = listOf(
        listOf("Chu", "Che", "Cho", "La"),        // Ashwini
        listOf("Li", "Lu", "Le", "Lo"),          // Bharani
        listOf("A", "I", "U", "E"),              // Krittika
        listOf("O", "Va", "Vi", "Vu"),           // Rohini
        listOf("Ve", "Vo", "Ka", "Ki"),          // Mrigashira
        listOf("Ku", "Gha", "Nga", "Chha"),      // Ardra
        listOf("Ke", "Ko", "Ha", "Hi"),          // Punarvasu
        listOf("Hu", "He", "Ho", "Da"),          // Pushya
        listOf("Di", "Du", "De", "Do"),          // Ashlesha
        listOf("Ma", "Mi", "Mu", "Me"),          // Magha
        listOf("Mo", "Ta", "Ti", "Tu"),          // Purva Phalguni
        listOf("Te", "To", "Pa", "Pi"),          // Uttara Phalguni
        listOf("Pu", "Sha", "Na", "Tha"),        // Hasta
        listOf("Pe", "Po", "Ra", "Ri"),          // Chitra
        listOf("Ru", "Re", "Ro", "Ta"),          // Swati
        listOf("Ti", "Tu", "Te", "To"),          // Vishakha
        listOf("Na", "Ni", "Nu", "Ne"),          // Anuradha
        listOf("No", "Ya", "Yi", "Yu"),          // Jyeshtha
        listOf("Ye", "Yo", "Bha", "Bhi"),        // Mula
        listOf("Bhu", "Dha", "Pha", "Dha"),      // Purva Ashadha
        listOf("Bhe", "Bho", "Ja", "Ji"),        // Uttara Ashadha
        listOf("Ju", "Je", "Jo", "Gha"),         // Shravana
        listOf("Ga", "Gi", "Gu", "Ge"),          // Dhanishta
        listOf("Go", "Sa", "Si", "Su"),          // Shatabhisha
        listOf("Se", "So", "Da", "Di"),          // Purva Bhadrapada
        listOf("Du", "Tha", "Jha", "Da"),        // Uttara Bhadrapada
        listOf("De", "Do", "Cha", "Chi")         // Revati
    )

    private val SYLLABLES_HI: List<List<String>> = listOf(
        listOf("चु", "चे", "चो", "ला"),
        listOf("ली", "लू", "ले", "लो"),
        listOf("अ", "इ", "उ", "ए"),
        listOf("ओ", "वा", "वी", "वु"),
        listOf("वे", "वो", "का", "की"),
        listOf("कु", "घ", "ङ", "छ"),
        listOf("के", "को", "हा", "ही"),
        listOf("हु", "हे", "हो", "डा"),
        listOf("डी", "डू", "डे", "डो"),
        listOf("मा", "मी", "मू", "मे"),
        listOf("मो", "टा", "टी", "टू"),
        listOf("टे", "टो", "पा", "पी"),
        listOf("पू", "ष", "ण", "ठ"),
        listOf("पे", "पो", "रा", "री"),
        listOf("रू", "रे", "रो", "ता"),
        listOf("ती", "तू", "ते", "तो"),
        listOf("ना", "नी", "नू", "ने"),
        listOf("नो", "या", "यी", "यू"),
        listOf("ये", "यो", "भा", "भी"),
        listOf("भू", "धा", "फा", "ढा"),
        listOf("भे", "भो", "जा", "जी"),
        listOf("जू", "जे", "जो", "ख"),
        listOf("गा", "गी", "गू", "गे"),
        listOf("गो", "सा", "सी", "सू"),
        listOf("से", "सो", "दा", "दी"),
        listOf("दू", "थ", "झ", "ञ"),
        listOf("दे", "दो", "चा", "ची")
    )

    private val SAMPLE_BOYS = mapOf(
        "A" to listOf("Aarav", "Arjun", "Aditya"),
        "I" to listOf("Ishaan", "Indrajeet", "Ivaan"),
        "U" to listOf("Utkarsh", "Uday", "Ujjwal"),
        "E" to listOf("Eklavya", "Ekansh", "Eshwar"),
        "O" to listOf("Omkar", "Ojas", "Om"),
        "V" to listOf("Vivaan", "Vedant", "Vikram"),
        "K" to listOf("Kabir", "Krishna", "Karthik"),
        "H" to listOf("Harsh", "Himanshu", "Hriday"),
        "D" to listOf("Dev", "Darsh", "Dhruv"),
        "M" to listOf("Madhav", "Manav", "Mihir"),
        "T" to listOf("Tanmay", "Tejas", "Tushar"),
        "P" to listOf("Pranav", "Parth", "Piyush"),
        "R" to listOf("Raghav", "Rohan", "Rudra"),
        "N" to listOf("Nikhil", "Nakul", "Nirav"),
        "Y" to listOf("Yash", "Yuvraj", "Yogesh"),
        "B" to listOf("Bhavesh", "Bhanu", "Bhargav"),
        "J" to listOf("Jay", "Jatin", "Jeevan"),
        "G" to listOf("Gaurav", "Govind", "Girish"),
        "S" to listOf("Surya", "Siddharth", "Samar"),
        "C" to listOf("Chirag", "Chaitanya", "Chinmay")
    )

    private val SAMPLE_GIRLS = mapOf(
        "A" to listOf("Ananya", "Aditi", "Aadhya"),
        "I" to listOf("Ira", "Ishita", "Indira"),
        "U" to listOf("Urvi", "Uma", "Unnati"),
        "E" to listOf("Ekta", "Esha", "Elina"),
        "O" to listOf("Ojaswini", "Omisha", "Ovi"),
        "V" to listOf("Vaidehi", "Vanya", "Vrinda"),
        "K" to listOf("Kavya", "Kiara", "Kriti"),
        "H" to listOf("Harini", "Hema", "Hamsika"),
        "D" to listOf("Diya", "Devika", "Damini"),
        "M" to listOf("Meera", "Manya", "Maithili"),
        "T" to listOf("Tanvi", "Trisha", "Tara"),
        "P" to listOf("Priya", "Pavitra", "Prisha"),
        "R" to listOf("Riya", "Radha", "Roshni"),
        "N" to listOf("Nandini", "Navya", "Nidhi"),
        "Y" to listOf("Yashoda", "Yamini", "Yukta"),
        "B" to listOf("Bhavna", "Bhumi", "Bhargavi"),
        "J" to listOf("Janaki", "Jiya", "Janhvi"),
        "G" to listOf("Gauri", "Gayatri", "Gargi"),
        "S" to listOf("Sita", "Siya", "Shreya"),
        "C" to listOf("Chitra", "Charvi", "Chaitali")
    )

    fun suggestFor(nakshatraIndex: Int, pada: Int): NaamkaranSuggestion {
        val safeNak = nakshatraIndex.coerceIn(0, 26)
        val safePada = pada.coerceIn(1, 4)
        val sylEn = SYLLABLES_EN[safeNak][safePada - 1]
        val sylHi = SYLLABLES_HI[safeNak][safePada - 1]
        val key = sylEn.first().uppercaseChar().toString()
        val boys = SAMPLE_BOYS[key] ?: listOf("${sylEn}v", "${sylEn}n", "${sylEn}raj")
        val girls = SAMPLE_GIRLS[key] ?: listOf("${sylEn}ya", "${sylEn}vi", "${sylEn}ka")
        return NaamkaranSuggestion(
            nakshatraName = VedicExtrasCalculator.NAKSHATRA_NAMES[safeNak],
            nakshatraNameHi = VedicExtrasCalculator.NAKSHATRA_NAMES_HI[safeNak],
            pada = safePada,
            syllable = sylEn,
            syllableHi = sylHi,
            boyNames = boys,
            girlNames = girls
        )
    }
}
