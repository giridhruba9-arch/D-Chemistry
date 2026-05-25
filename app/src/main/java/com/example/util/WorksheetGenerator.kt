package com.example.util

import kotlin.random.Random

object WorksheetGenerator {

    data class EquationQuestion(
        val originalUnbalanced: String,
        val lhs: String,
        val rhs: String,
        val reactantFormulae: List<String>,
        val productFormulae: List<String>,
        val category: String,
        val difficulty: String,
        val balancedAnswer: String,
        val reactantCoeffs: List<Int>,
        val productCoeffs: List<Int>
    )

    private val questionPool = listOf(
        // SYNTHESIS
        RawQuestion("H2 + O2 = H2O", "Synthesis", "Easy"),
        RawQuestion("N2 + H2 = NH3", "Synthesis", "Easy"),
        RawQuestion("Na + Cl2 = NaCl", "Synthesis", "Easy"),
        RawQuestion("Fe + O2 = Fe2O3", "Synthesis", "Medium"),
        RawQuestion("P4 + O2 = P2O5", "Synthesis", "Medium"),
        RawQuestion("S8 + O2 = SO3", "Synthesis", "Medium"),
        RawQuestion("Al + O2 = Al2O3", "Synthesis", "Hard"),
        RawQuestion("Mg + N2 = Mg3N2", "Synthesis", "Hard"),

        // DECOMPOSITION
        RawQuestion("H2O = H2 + O2", "Decomposition", "Easy"),
        RawQuestion("HgO = Hg + O2", "Decomposition", "Easy"),
        RawQuestion("CaCO3 = CaO + CO2", "Decomposition", "Medium"),
        RawQuestion("KClO3 = KCl + O2", "Decomposition", "Medium"),
        RawQuestion("H2O2 = H2O + O2", "Decomposition", "Hard"),
        RawQuestion("NaHCO3 = Na2CO3 + H2O + CO2", "Decomposition", "Hard"),

        // SINGLE REPLACEMENT
        RawQuestion("Zn + HCl = ZnCl2 + H2", "Single Replacement", "Easy"),
        RawQuestion("Fe + CuSO4 = FeSO4 + Cu", "Single Replacement", "Easy"),
        RawQuestion("Al + HCl = AlCl3 + H2", "Single Replacement", "Medium"),
        RawQuestion("Na + H2O = NaOH + H2", "Single Replacement", "Medium"),
        RawQuestion("Cl2 + KI = KCl + I2", "Single Replacement", "Hard"),
        RawQuestion("Fe + H2O = Fe3O4 + H2", "Single Replacement", "Hard"),

        // DOUBLE REPLACEMENT
        RawQuestion("NaCl + AgNO3 = AgCl + NaNO3", "Double Replacement", "Easy"),
        RawQuestion("HCl + NaOH = NaCl + H2O", "Double Replacement", "Easy"),
        RawQuestion("KI + Pb(NO3)2 = PbI2 + KNO3", "Double Replacement", "Medium"),
        RawQuestion("BaCl2 + Na2SO4 = BaSO4 + NaCl", "Double Replacement", "Medium"),
        RawQuestion("FeCl3 + NaOH = Fe(OH)3 + NaCl", "Double Replacement", "Hard"),
        RawQuestion("CuSO4 + Al(OH)3 = Al2(SO4)3 + Cu(OH)2", "Double Replacement", "Hard"),

        // COMBUSTION
        RawQuestion("C + O2 = CO2", "Combustion", "Easy"),
        RawQuestion("CH4 + O2 = CO2 + H2O", "Combustion", "Easy"),
        RawQuestion("C3H8 + O2 = CO2 + H2O", "Combustion", "Medium"),
        RawQuestion("C2H5OH + O2 = CO2 + H2O", "Combustion", "Medium"),
        RawQuestion("C4H10 + O2 = CO2 + H2O", "Combustion", "Hard"),
        RawQuestion("C8H18 + O2 = CO2 + H2O", "Combustion", "Hard")
    )

    private data class RawQuestion(
        val eq: String,
        val cat: String,
        val diff: String
    )

    fun generateWorksheet(category: String, difficulty: String, size: Int = 5): List<EquationQuestion> {
        val filtered = questionPool.filter {
            (category == "Mixed" || it.cat.equals(category, ignoreCase = true)) &&
            (difficulty == "Any" || it.diff.equals(difficulty, ignoreCase = true))
        }

        val pool = if (filtered.isEmpty()) questionPool else filtered
        val shuffled = pool.shuffled(Random(System.currentTimeMillis()))
        val selected = shuffled.take(size)

        return selected.map { raw ->
            val balancedResult = ChemistrySolvers.balanceEquation(raw.eq)
            val sides = raw.eq.split("=")
            val lhs = sides[0].trim()
            val rhs = sides.getOrNull(1)?.trim() ?: ""

            EquationQuestion(
                originalUnbalanced = raw.eq,
                lhs = lhs,
                rhs = rhs,
                reactantFormulae = lhs.split("+").map { it.trim() },
                productFormulae = rhs.split("+").map { it.trim() },
                category = raw.cat,
                difficulty = raw.diff,
                balancedAnswer = balancedResult.balancedEquation,
                reactantCoeffs = balancedResult.reactantCoefficients,
                productCoeffs = balancedResult.productCoefficients
            )
        }
    }
}
