package com.example.ui.i18n

/**
 * Converts Western ASCII digits (0-9) into Devanagari digits (०-९) when enabled by user preference.
 */
object NumeralFormatter {
    private val DEVANAGARI_DIGITS = charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९')

    fun format(input: String, useDevanagari: Boolean): String {
        if (!useDevanagari) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(DEVANAGARI_DIGITS[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }
}
