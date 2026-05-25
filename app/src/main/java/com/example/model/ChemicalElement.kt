package com.example.model

enum class ElementCategory(val displayName: String, val colorHex: Long) {
    ALKALI_METAL("Alkali Metal", 0xFFEF5350),      // Coral/Red
    ALKALINE_EARTH("Alkaline Earth", 0xFFFF7043),   // Orange-Red
    TRANSITION_METAL("Transition Metal", 0xFFFFCA28),// Warm Amber
    LANTHANIDE("Lanthanide", 0xFFBA68C8),          // Soft Violet
    ACTINIDE("Actinide", 0xFFAB47BC),              // Deep Amethyst
    POST_TRANSITION_METAL("Post-Transition", 0xFF26A69A), // Teal
    METALLOID("Metalloid", 0xFF66BB6A),            // Soft Green
    REACTIVE_NONMETAL("Reactive Nonmetal", 0xFF42A5F5), // Electric Blue
    NOBLE_GAS("Noble Gas", 0xFF5C6BC0),            // Indigo
    SYNTHETIC("Synthetic", 0xFF78909C)             // Blue Grey
}

data class ChemicalElement(
    val atomicNumber: Int,
    val symbol: String,
    val name: String,
    val atomicMass: Double,
    val category: ElementCategory,
    val phase: String, // Solid, Liquid, Gas, Synthetic
    val electronConfig: String,
    val shells: List<Int>, // e.g. [2, 8, 1] for Sodium
    val meltingPoint: String = "N/A", // in Kelvin/Celsius
    val boilingPoint: String = "N/A", // in Kelvin/Celsius
    val density: String = "N/A",
    val electronegativity: Double? = null,
    val oxidationStates: String = "N/A",
    val isotopes: String = "N/A",
    val ionizationEnergy: String = "N/A",
    val electronAffinity: String = "N/A",
    val description: String = "",
    // Positioning in standard Periodic Grid (1-indexed)
    val gridRow: Int,
    val gridCol: Int
)
