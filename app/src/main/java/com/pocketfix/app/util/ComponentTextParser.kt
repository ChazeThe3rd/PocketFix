package com.pocketfix.app.util

import com.pocketfix.app.ml.DetectedMarking
import com.pocketfix.app.ml.MarkingCategory

object ComponentTextParser {

    private val capacitanceRegex = Regex("""\b\d+(\.\d+)?\s?(uF|µF|nF|pF|mF)\b""", RegexOption.IGNORE_CASE)
    private val voltageRegex = Regex("""\b\d+(\.\d+)?\s?(V|VDC|VAC|kV)\b""", RegexOption.IGNORE_CASE)
    private val resistanceRegex = Regex("""\b\d+(\.\d+)?\s?(k|M|R|Ω|ohm)?\s?(ohm|Ω)\b""", RegexOption.IGNORE_CASE)
    private val designatorRegex = Regex("""\b(R|C|L|D|Q|U|F|J|SW|VR|TP)\d{1,4}\b""")
    private val railRegex = Regex("""\b(GND|VCC|VDD|VSS|3V3|5V|12V|24V)\b""", RegexOption.IGNORE_CASE)

    fun extractMarkings(rawLines: List<String>): List<DetectedMarking> {
        val results = linkedMapOf<String, DetectedMarking>()

        for (line in rawLines) {
            val cleaned = line.trim().replace("\n", " ")
            if (cleaned.length < 2) continue

            val category = when {
                capacitanceRegex.containsMatchIn(cleaned) -> MarkingCategory.CAPACITANCE
                railRegex.containsMatchIn(cleaned) -> MarkingCategory.POWER_RAIL
                voltageRegex.containsMatchIn(cleaned) -> MarkingCategory.VOLTAGE
                resistanceRegex.containsMatchIn(cleaned) -> MarkingCategory.RESISTANCE
                designatorRegex.containsMatchIn(cleaned) -> MarkingCategory.DESIGNATOR
                else -> MarkingCategory.RAW
            }

            // Prioritize structured electronics markings over random background text
            if (cleaned.length <= 24) {
                results.putIfAbsent(cleaned.uppercase(), DetectedMarking(cleaned, category))
            }
        }

        return results.values
            .sortedBy { if (it.categoryHint == MarkingCategory.RAW) 1 else 0 }
            .take(8)
    }
}
