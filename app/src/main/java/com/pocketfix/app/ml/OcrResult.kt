package com.pocketfix.app.ml

data class DetectedMarking(
    val text: String,
    val categoryHint: MarkingCategory
)

enum class MarkingCategory(val label: String) {
    CAPACITANCE("Cap Value"),
    VOLTAGE("Voltage"),
    RESISTANCE("Resistor"),
    DESIGNATOR("PCB Label"),
    POWER_RAIL("Rail"),
    RAW("Text")
}
