package com.example.model

data class QuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class EquationChallenge(
    val id: Int,
    val equationText: String, // e.g. "H₂ + O₂ ➔ H₂O"
    val reactants: List<String>,
    val products: List<String>,
    val correctCoefficients: List<Int>, // ordered list of correct coefficient values
    val difficulty: String // "Easy", "Medium", "Hard"
)

data class ReactionGameItem(
    val id: Int,
    val equationLeft: String, // e.g. "HCl + NaOH"
    val options: List<String>, // options for right side
    val correctRight: String, // "NaCl + H₂O"
    val reactionType: String, // "Double Replacement", "Synthesis", etc.
    val description: String
)

object GamifiedDataProvider {
    val equationChallenges = listOf(
        EquationChallenge(1, "H₂ + O₂ ➔ H₂O", listOf("H₂", "O₂"), listOf("H₂O"), listOf(2, 1, 2), "Easy"),
        EquationChallenge(2, "N₂ + H₂ ➔ NH₃", listOf("N₂", "H₂"), listOf("NH₃"), listOf(1, 3, 2), "Easy"),
        EquationChallenge(3, "Zn + HCl ➔ ZnCl₂ + H₂", listOf("Zn", "HCl"), listOf("ZnCl₂", "H₂"), listOf(1, 2, 1, 1), "Easy"),
        EquationChallenge(4, "Fe + O₂ ➔ Fe₂O₃", listOf("Fe", "O₂"), listOf("Fe₂O₃"), listOf(4, 3, 2), "Medium"),
        EquationChallenge(5, "CH₄ + O₂ ➔ CO₂ + H₂O", listOf("CH₄", "O₂"), listOf("CO₂", "H₂O"), listOf(1, 2, 1, 2), "Medium"),
        EquationChallenge(6, "Na + H₂O ➔ NaOH + H₂", listOf("Na", "H₂O"), listOf("NaOH", "H₂"), listOf(2, 2, 2, 1), "Medium"),
        EquationChallenge(7, "Al + O₂ ➔ Al₂O₃", listOf("Al", "O₂"), listOf("Al₂O₃"), listOf(4, 3, 2), "Hard"),
        EquationChallenge(8, "C₃H₈ + O₂ ➔ CO₂ + H₂O", listOf("C₃H₈", "O₂"), listOf("CO₂", "H₂O"), listOf(1, 5, 3, 4), "Hard"),
        EquationChallenge(9, "KClO₃ ➔ KCl + O₂", listOf("KClO₃"), listOf("KCl", "O₂"), listOf(2, 2, 3), "Hard")
    )

    val reactionGames = listOf(
        ReactionGameItem(1, "HCl + NaOH ➔", listOf("NaCl + H₂O", "NaClO + H₂", "NaH + Cl₂", "HClO + Na"), "NaCl + H₂O", "Double Replacement", "Acid-base neutralization yields table salt and pure water."),
        ReactionGameItem(2, "H₂ + O₂ ➔", listOf("2 H₂O", "H₂O₂", "HO₂", "H₂O + O₂"), "2 H₂O", "Synthesis", "Hydrogen joins oxygen to form pure water in an exothermic cascade."),
        ReactionGameItem(3, "CaCO₃ ➔", listOf("CaO + CO₂", "Ca + C + O₃", "CaC + O₃", "CaO₂ + CO"), "CaO + CO₂", "Decomposition", "Heating calcium carbonate breaks the bounds, yielding lime and carbon dioxide."),
        ReactionGameItem(4, "Zn + CuSO₄ ➔", listOf("ZnSO₄ + Cu", "ZnCu + SO₄", "ZnO + CuSO₃", "CuSO₄ + Zn"), "ZnSO₄ + Cu", "Single Replacement", "Zinc displaces copper because of its higher electrical activity potential."),
        ReactionGameItem(5, "CH₄ + 2 O₂ ➔", listOf("CO₂ + 2 H₂O", "CO + H₂O", "CH₄O₂", "C + 2 H₂O"), "CO₂ + 2 H₂O", "Combustion", "Natural gas burns brightly with oxygen, releasing heat and gas exhaust."),
        ReactionGameItem(6, "AgNO₃ + NaCl ➔", listOf("AgCl + NaNO₃", "AgNa + ClNO₃", "Ag + NaCl + NO₃", "AgCl₂ + NaNO₂"), "AgCl + NaNO₃", "Double Replacement", "Combining clear salts yields an immediate white precipitate of silver chloride.")
    )
}
