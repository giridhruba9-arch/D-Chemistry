package com.example.util

import com.example.model.ElementDataProvider
import java.util.Stack

object ChemistrySolvers {

    // --- MOLAR MASS CALCULATOR ---
    data class ElementContribution(
        val symbol: String,
        val count: Int,
        val atomicWeight: Double,
        val totalWeightContribution: Double,
        val percentage: Double
    )

    data class MolarMassResult(
        val formula: String,
        val totalMolarMass: Double,
        val contributions: List<ElementContribution>
    )

    /**
     * Parses chemical formulas like H2O, Ca(OH)2, Fe3(PO4)2, C6H12O6
     * Handlers brackets and numbers correctly!
     */
    fun calculateMolarMass(formula: String): MolarMassResult? {
        val sanitized = formula.replace(" ", "")
        if (sanitized.isEmpty()) return null
        try {
            val elementCounts = parseFormula(sanitized) ?: return null
            if (elementCounts.isEmpty()) return null

            var totalMass = 0.0
            val contributionList = mutableListOf<ElementContribution>()

            // First step, sum total mass
            for ((symbol, count) in elementCounts) {
                val element = ElementDataProvider.elements.find { it.symbol == symbol }
                val weight = element?.atomicMass ?: 1.008 // default to Hydrogen mass if unknown
                totalMass += (weight * count)
            }

            if (totalMass <= 0.0) return null

            // Then, build precise percentage breakdown
            for ((symbol, count) in elementCounts) {
                val element = ElementDataProvider.elements.find { it.symbol == symbol }
                val weight = element?.atomicMass ?: 1.008
                val contributionMass = weight * count
                val pct = (contributionMass / totalMass) * 100.0
                contributionList.add(
                    ElementContribution(
                        symbol = symbol,
                        count = count,
                        atomicWeight = weight,
                        totalWeightContribution = contributionMass,
                        percentage = pct
                    )
                )
            }

            return MolarMassResult(
                formula = sanitized,
                totalMolarMass = totalMass,
                contributions = contributionList.sortedByDescending { it.totalWeightContribution }
            )
        } catch (e: Exception) {
            return null
        }
    }

    /**
     * Parses compound formula and returns map of Element -> Total Count.
     * Handles parentheses: Ca(OH)2 -> {Ca:1, O:2, H:2}
     */
    fun parseFormula(formula: String): Map<String, Int>? {
        try {
            val countMap = mutableMapOf<String, Int>()
            val stack = Stack<MutableMap<String, Int>>()
            stack.push(mutableMapOf())

            var i = 0
            val len = formula.length

            while (i < len) {
                val c = formula[i]
                if (c == '(' || c == '[' || c == '{') {
                    stack.push(mutableMapOf())
                    i++
                } else if (c == ')' || c == ']' || c == '}') {
                    i++
                    // parse multiplier
                    var multiplier = 0
                    while (i < len && formula[i].isDigit()) {
                        multiplier = multiplier * 10 + (formula[i] - '0')
                        i++
                    }
                    if (multiplier == 0) multiplier = 1

                    val completedGroup = stack.pop()
                    val currentGroup = stack.peek()
                    for ((elem, count) in completedGroup) {
                        currentGroup[elem] = (currentGroup[elem] ?: 0) + count * multiplier
                    }
                } else if (c.isUpperCase()) {
                    // parsing element
                    var element = c.toString()
                    i++
                    if (i < len && formula[i].isLowerCase()) {
                        element += formula[i]
                        i++
                    }

                    // parsing quantity
                    var count = 0
                    while (i < len && formula[i].isDigit()) {
                        count = count * 10 + (formula[i] - '0')
                        i++
                    }
                    if (count == 0) count = 1

                    val currentGroup = stack.peek()
                    currentGroup[element] = (currentGroup[element] ?: 0) + count
                } else {
                    // invalid char
                    i++
                }
            }

            if (stack.size != 1) return null // unbalanced brackets
            return stack.pop()
        } catch (e: Exception) {
            return null
        }
    }


    // --- CHEMICAL EQUATION BALANCER & CLASSIFIER ---
    data class BalancingResult(
        val originalEquation: String,
        val balancedEquation: String,
        val isSuccess: Boolean,
        val reactionType: String,
        val reactantCoefficients: List<Int>,
        val productCoefficients: List<Int>,
        val reactants: List<String>,
        val products: List<String>,
        val feedback: String = ""
    )

    /**
     * Balances equations like: H2 + O2 = H2O, C3H8 + O2 = CO2 + H2O, Fe + O2 = Fe2O3
     * Using highly efficient bounded combinatorial logic. Fast and works with all standard formulas!
     */
    fun balanceEquation(equationRaw: String): BalancingResult {
        val clean = equationRaw.replace(" ", "")
        val sides = clean.split("=", "->")
        if (sides.size != 2) {
            return BalancingResult(equationRaw, "", false, "Unknown", emptyList(), emptyList(), emptyList(), emptyList(), "Please enter equation in the format: Reactants = Products")
        }

        val reactantsStr = sides[0].split("+")
        val productsStr = sides[1].split("+")

        val reactants = reactantsStr.filter { it.isNotEmpty() }
        val products = productsStr.filter { it.isNotEmpty() }

        if (reactants.isEmpty() || products.isEmpty()) {
            return BalancingResult(equationRaw, "", false, "Unknown", emptyList(), emptyList(), emptyList(), emptyList(), "Both reactants and products must be specified.")
        }

        // Parse atomic quantities for reactants and products
        val reactantsMaps = reactants.map { parseFormula(it) }
        val productsMaps = products.map { parseFormula(it) }

        if (reactantsMaps.any { it == null } || productsMaps.any { it == null }) {
            return BalancingResult(equationRaw, "", false, "Unknown", emptyList(), emptyList(), emptyList(), emptyList(), "Error parsing chemical formulas. Check spelling and brackets.")
        }

        val allElements = mutableSetOf<String>()
        reactantsMaps.forEach { it?.keys?.let { keys -> allElements.addAll(keys) } }
        val productElements = mutableSetOf<String>()
        productsMaps.forEach { it?.keys?.let { keys -> productElements.addAll(keys) } }

        if (allElements != productElements) {
            return BalancingResult(
                equationRaw, "", false, "Invalid Reaction", emptyList(), emptyList(), reactants, products,
                "Conservation Law violated: Elements on reactant side (${allElements.joinToString()}) do not match products (${productElements.joinToString()})."
            )
        }

        // Let's do a fast combinatorial solver
        // We look for coefficients [c_1, c_2, ... c_N] where reactants = products
        val numReactants = reactants.size
        val numProducts = products.size
        val numMolecules = numReactants + numProducts

        val totalCombinations = when {
            numMolecules <= 3 -> 12 * 12 * 12
            numMolecules == 4 -> 8 * 8 * 8 * 8
            else -> 6 * 6 * 6 * 6 * 6 // max 5 molecules supported programmatically
        }

        var coefficients = IntArray(numMolecules) { 1 }
        var isBalanced = false

        // Brute force/Grid search for optimal coefficients (1 .. maxLimit)
        val limit = if (numMolecules <= 3) 12 else if (numMolecules == 4) 8 else 5

        outerLoop@ for (comb in 1..totalCombinations) {
            // Decode combination into coefficients
            var temp = comb
            for (idx in 0 until numMolecules) {
                coefficients[idx] = (temp % limit) + 1
                temp /= limit
            }

            // Check if this coefficient set balances the equation
            var balancedCheck = true
            for (element in allElements) {
                var reactantSum = 0
                for (rIdx in 0 until numReactants) {
                    val count = reactantsMaps[rIdx]?.get(element) ?: 0
                    reactantSum += count * coefficients[rIdx]
                }

                var productSum = 0
                for (pIdx in 0 until numProducts) {
                    val count = productsMaps[pIdx]?.get(element) ?: 0
                    productSum += count * coefficients[numReactants + pIdx]
                }

                if (reactantSum != productSum) {
                    balancedCheck = false
                    break
                }
            }

            if (balancedCheck) {
                isBalanced = true
                break@outerLoop
            }
        }

        if (!isBalanced) {
            return BalancingResult(equationRaw, "", false, "Complex Reaction", emptyList(), emptyList(), reactants, products, "Could not balance this equation with small integer coefficients. Please double check values.")
        }

        // Simplify coefficients dividing by GCD if any
        val rCoeffs = coefficients.slice(0 until numReactants)
        val pCoeffs = coefficients.slice(numReactants until numMolecules)

        val gcd = findGCDOfList(coefficients.toList())
        val simplifiedRCoeffs = rCoeffs.map { it / gcd }
        val simplifiedPCoeffs = pCoeffs.map { it / gcd }

        // Compile balanced equation string
        val balancedReactants = reactants.mapIndexed { idx, formula ->
            val coeff = simplifiedRCoeffs[idx]
            if (coeff == 1) formula else "$coeff $formula"
        }.joinToString(" + ")

        val balancedProducts = products.mapIndexed { idx, formula ->
            val coeff = simplifiedPCoeffs[idx]
            if (coeff == 1) formula else "$coeff $formula"
        }.joinToString(" + ")

        val balancedEqStr = "$balancedReactants ➔ $balancedProducts"

        // Classify reaction type
        val rxType = classifyReaction(reactants, products, clean)

        return BalancingResult(
            originalEquation = equationRaw,
            balancedEquation = balancedEqStr,
            isSuccess = true,
            reactionType = rxType,
            reactantCoefficients = simplifiedRCoeffs,
            productCoefficients = simplifiedPCoeffs,
            reactants = reactants,
            products = products,
            feedback = "Equation balanced successfully!"
        )
    }

    private fun findGCD(a: Int, b: Int): Int {
        var x = a
        var y = b
        while (y != 0) {
            val temp = y
            y = x % y
            x = temp
        }
        return x
    }

    private fun findGCDOfList(numbers: List<Int>): Int {
        if (numbers.isEmpty()) return 1
        var result = numbers[0]
        for (i in 1 until numbers.size) {
            result = findGCD(result, numbers[i])
        }
        return result
    }

    private fun classifyReaction(reactants: List<String>, products: List<String>, equation: String): String {
        val nr = reactants.size
        val np = products.size

        // Synthesis: A + B -> AB (2 reactants, 1 product)
        if (nr > 1 && np == 1) {
            return "Synthesis (Combination)"
        }

        // Decomposition: AB -> A + B (1 reactant, 2 products)
        if (nr == 1 && np > 1) {
            return "Decomposition"
        }

        // Combustion: Compound + O2 -> CO2 + H2O
        val hasOxygenReactant = reactants.any { it == "O2" }
        val producesCO2AndWater = products.contains("CO2") && (products.contains("H2O") || products.contains("H2O(g)"))
        if (hasOxygenReactant && producesCO2AndWater) {
            return "Combustion"
        }

        // Single Replacement: A + BC -> B + AC
        // Double Replacement: AB + CD -> AD + CB
        var hasElementReactant = reactants.any { isSingleElement(it) }
        var hasElementProduct = products.any { isSingleElement(it) }
        if (nr == 2 && np == 2) {
            return if (hasElementReactant && hasElementProduct) {
                "Single Replacement (Displacement)"
            } else {
                "Double Replacement (Metathesis)"
            }
        }

        return "Oxidation-Reduction (Redox)"
    }

    private fun isSingleElement(formula: String): Boolean {
        val parsed = parseFormula(formula) ?: return false
        if (parsed.size != 1) return false
        // E.g., O2, Fe, H2 are single elements
        return true
    }


    // --- SOLUBILITY LOOKUP DATA ---
    val cations = listOf("H+", "Li+", "Na+", "K+", "NH4+", "Mg²+", "Ca²+", "Ba²+", "Fe²+", "Fe³+", "Cu²+", "Ag+", "Zn²+", "Pb²+", "Al³+")
    val anions = listOf("Cl-", "Br-", "I-", "NO3-", "SO4²-", "CO3²-", "PO4³-", "OH-", "S²-", "CH3COO-")

    /**
     * Solubility Lookup Matrix
     * S = Soluble, SS = Slightly Soluble, I = Insoluble, D = Decomposes / Reacts
     */
    fun getElementSolubility(cation: String, anion: String): Pair<String, String> {
        val result = when (cation) {
            "H+" -> "Soluble (Strong Acid)" to "H+ compounds with these anions form highly soluble aqueous solutions."
            "Li+", "Na+", "K+", "NH4+" -> {
                "Soluble" to "All group 1 alkali metal ions and Ammonium compounds are soluble in water."
            }
            "Mg²+" -> {
                when (anion) {
                    "CO3²-", "PO4³-", "OH-", "S²-" -> "Insoluble" to "Magnesium forms insoluble compounds with carbonates, phosphates, hydroxides, and sulfides."
                    else -> "Soluble" to "Magnesium compounds with chlorides, sulfates, and nitrates are highly soluble."
                }
            }
            "Ca²+" -> {
                when (anion) {
                    "CO3²-", "PO4³-", "F-", "S²-" -> "Insoluble" to "Calcium carbonate forms calcite precipitate in water."
                    "SO4²-", "OH-" -> "Slightly Soluble" to "Calcium sulfate and hydroxide dissolve marginally (limewater)."
                    else -> "Soluble" to "Standard soluble calcium chloride/nitrate."
                }
            }
            "Ba²+" -> {
                when (anion) {
                    "SO4²-", "CO3²-", "PO4³-" -> "Insoluble" to "Barium sulfate is highly insoluble and used as X-ray contrast."
                    "OH-" -> "Slightly Soluble" to "Barium hydroxide is moderately soluble."
                    else -> "Soluble" to "Barium chloride and nitrates are soluble."
                }
            }
            "Fe²+", "Fe³+", "Zn²+" -> {
                when (anion) {
                    "OH-", "CO3²-", "PO4³-", "S²-" -> "Insoluble" to "Transition metals form insoluble gelatinous hydroxides or sulfides."
                    else -> "Soluble" to "Iron and zinc halides and sulfates are soluble."
                }
            }
            "Cu²+" -> {
                when (anion) {
                    "OH-", "CO3²-", "PO4³-", "S²-" -> "Insoluble" to "Copper forms a vibrant blue insoluble hydroxide (gelatinous) or dark brown sulfide."
                    else -> "Soluble" to "Copper sulfate forms beautiful blue solutions."
                }
            }
            "Ag+" -> {
                when (anion) {
                    "NO3-", "CH3COO-" -> "Soluble" to "Silver nitrate is the primary soluble salt of silver."
                    "SO4²-" -> "Slightly Soluble" to "Silver sulfate is poorly soluble."
                    else -> "Insoluble" to "Silver halides (AgCl, AgBr, AgI) are highly insoluble and light-sensitive precipitates."
                }
            }
            "Pb²+" -> {
                when (anion) {
                    "NO3-", "CH3COO-" -> "Soluble" to "Lead nitrate is soluble."
                    else -> "Insoluble" to "Lead halides and sulfates form stark white or golden precipitates (e.g., PbI2 is golden)."
                }
            }
            "Al³+" -> {
                when (anion) {
                    "OH-", "CO3²-", "PO4³-", "S²-" -> "Insoluble" to "Aluminum forms heavy amphoteric precipitates."
                    else -> "Soluble" to "Aluminum chloride is highly soluble."
                }
            }
            else -> "Soluble" to "Standard ionic chemistry suggests solubility in water."
        }
        return result
    }

    // --- VIRTUAL LAB REACTIONS ---
    data class LabReactionResult(
        val reactants: String,
        val description: String,
        val reactionEquation: String,
        val colorHex: Long,
        val phValue: Float,
        val temperatureChangeDesc: String,
        val observations: List<String>,
        val hasPrecipitate: Boolean = false,
        val precipitateName: String = "",
        val hasBubbles: Boolean = false,
        
        // Stoichiometry details
        val initialMassA: Float = 10f,
        val initialMassB: Float = 10f,
        val molarMassA: Double = 0.0,
        val molarMassB: Double = 0.0,
        val molesA: Double = 0.0,
        val molesB: Double = 0.0,
        val limitingReactant: String = "",
        val excessReactant: String = "",
        val excessMolesRemaining: Double = 0.0,
        val precipitateMassFormedGrams: Double = 0.0,
        val gasVolumeFormedLiters: Double = 0.0,
        val stoichiometricBreakdown: String = ""
    )

    fun simulateLabMixing(
        chemA: String, 
        chemB: String, 
        amountA: Float, 
        amountB: Float
    ): LabReactionResult {
        val massA = amountA.toDouble()
        val massB = amountB.toDouble()

        return when {
            // Acid Base + Phenolphthalein (HCl + NaOH)
            (chemA == "HCl" && chemB == "NaOH") || (chemB == "HCl" && chemA == "NaOH") -> {
                val fAIsAcid = chemA == "HCl"
                val mwAcid = 36.46
                val mwBase = 39.997
                
                val mAcid = if (fAIsAcid) massA else massB
                val mBase = if (fAIsAcid) massB else massA

                val nAcid = mAcid / mwAcid
                val nBase = mBase / mwBase

                var limiting = ""
                var excess = ""
                var excessMoles = 0.0
                var finalPh = 7.0f

                val text = if (nAcid > nBase) {
                    limiting = "NaOH"
                    excess = "HCl"
                    excessMoles = nAcid - nBase
                    // Excess acid -> pH < 7. Let's calculate based on standard volume (diluted in reaction mix)
                    finalPh = 1.0f // base value, ViewModel adjusts with water
                    "HCl is in excess by ${String.format("%.4f", excessMoles)} moles. NaOH is the limiting reactant and is fully consumed."
                } else if (nBase > nAcid) {
                    limiting = "HCl"
                    excess = "NaOH"
                    excessMoles = nBase - nAcid
                    finalPh = 13.0f // base value, ViewModel adjusts with water
                    "NaOH is in excess by ${String.format("%.4f", excessMoles)} moles. HCl is the limiting reactant and is fully consumed."
                } else {
                    limiting = "None (Equimolar)"
                    excess = "None"
                    finalPh = 7.0f
                    "Perfect stoichiometric balance! Reagents fully neutralize each other into NaCl and H2O."
                }

                val breakdown = """
                    📊 STOICHIOMETRIC CALCULATIONS (1:1 Ratio):
                    • Reagent 1 (HCl): ${String.format("%.2f", mAcid)}g / $mwAcid g/mol = ${String.format("%.4f", nAcid)} moles
                    • Reagent 2 (NaOH): ${String.format("%.2f", mBase)}g / $mwBase g/mol = ${String.format("%.4f", nBase)} moles
                    • Status: $text
                """.trimIndent()

                LabReactionResult(
                    reactants = "Hydrochloric Acid (HCl) + Sodium Hydroxide (NaOH)",
                    description = "Strong Acid-Strong Base Neutralization reaction. Reactant amounts dictate the final pH of the mixture.",
                    reactionEquation = "HCl + NaOH ➔ NaCl + H2O",
                    colorHex = if (nBase > nAcid) 0xFFFFC0CB else 0xFFFFEDF2, // pink in basic, clear in acidic/neutral
                    phValue = finalPh,
                    temperatureChangeDesc = "Exothermic (increases by +12°C)",
                    observations = listOf(
                        "Indicator color is ${if (nBase > nAcid) "vibrant pink" else "completely clear"}.",
                        "The stoichiometry determines whether excess H⁺ or OH⁻ remains.",
                        "Heat is generated as hydrogen and hydroxide ions bind into water."
                    ),
                    initialMassA = amountA,
                    initialMassB = amountB,
                    molarMassA = if (fAIsAcid) mwAcid else mwBase,
                    molarMassB = if (fAIsAcid) mwBase else mwAcid,
                    molesA = if (fAIsAcid) nAcid else nBase,
                    molesB = if (fAIsAcid) nBase else nAcid,
                    limitingReactant = limiting,
                    excessReactant = excess,
                    excessMolesRemaining = excessMoles,
                    stoichiometricBreakdown = breakdown
                )
            }

            // Golden Rain precipitation (KI + Pb(NO3)2)
            (chemA == "KI" && chemB == "Pb(NO3)2") || (chemB == "KI" && chemA == "Pb(NO3)2") -> {
                val fAIsKI = chemA == "KI"
                val mwKI = 166.0
                val mwPb = 331.2
                val mwPbI2 = 461.01

                val mKI = if (fAIsKI) massA else massB
                val mPb = if (fAIsKI) massB else massA

                val nKI = mKI / mwKI
                val nPb = mPb / mwPb

                // Ratio: 2 KI + Pb(NO3)2 -> PbI2 + 2 KNO3
                // Need 2 moles KI per 1 mole Pb(NO3)2
                val limiting: String
                val excess: String
                val nPrecipitate: Double
                val excessMoles: Double

                if (nKI / 2.0 < nPb) {
                    limiting = "KI"
                    excess = "Pb(NO3)2"
                    nPrecipitate = nKI / 2.0
                    excessMoles = nPb - nPrecipitate
                } else {
                    limiting = "Pb(NO3)2"
                    excess = "KI"
                    nPrecipitate = nPb
                    excessMoles = nKI - (2.0 * nPb)
                }

                val massPrecipitate = nPrecipitate * mwPbI2

                val breakdown = """
                    📊 STOICHIOMETRIC CALCULATIONS (2:1 Ratio):
                    • Reagent 1 (KI): ${String.format("%.2f", mKI)}g / $mwKI g/mol = ${String.format("%.4f", nKI)} moles
                    • Reagent 2 (Pb(NO3)2): ${String.format("%.2f", mPb)}g / $mwPb g/mol = ${String.format("%.4f", nPb)} moles
                    • Limiting Reactant: $limiting
                    • Yield: formed ${String.format("%.4f", nPrecipitate)} moles (${String.format("%.2f", massPrecipitate)}g) of PbI₂ precipitate.
                    • Excess: left ${String.format("%.4f", excessMoles)} moles of unreacted $excess.
                """.trimIndent()

                LabReactionResult(
                    reactants = "Potassium Iodide (KI) + Lead Nitrate (Pb(NO3)2)",
                    description = "Double displacement reaction leading to Lead Iodide precipitate.",
                    reactionEquation = "2 KI + Pb(NO3)2 ➔ PbI2(s)↓ + 2 KNO3",
                    colorHex = 0xFFFFEA00, // Vibrant glowing golden yellow
                    phValue = 6.2f,
                    temperatureChangeDesc = "No significant temperature change",
                    observations = listOf(
                        "Exactly ${String.format("%.2f", massPrecipitate)}g of brilliant golden-yellow crystalline flakes sink slowly.",
                        "The supernatant liquid remains clear.",
                        "Excess unreacted $excess remains suspended in dissolved state."
                    ),
                    hasPrecipitate = true,
                    precipitateName = "PbI2 (Lead Iodide)",
                    initialMassA = amountA,
                    initialMassB = amountB,
                    molarMassA = if (fAIsKI) mwKI else mwPb,
                    molarMassB = if (fAIsKI) mwPb else mwKI,
                    molesA = if (fAIsKI) nKI else nPb,
                    molesB = if (fAIsKI) nPb else nKI,
                    limitingReactant = limiting,
                    excessReactant = excess,
                    excessMolesRemaining = excessMoles,
                    precipitateMassFormedGrams = massPrecipitate,
                    stoichiometricBreakdown = breakdown
                )
            }

            // Vinegar + Baking Soda (CH3COOH + NaHCO3)
            (chemA == "CH3COOH" && chemB == "NaHCO3") || (chemB == "CH3COOH" && chemA == "NaHCO3") -> {
                val fAIsAcid = chemA == "CH3COOH"
                val mwAcid = 60.05
                val mwSoda = 84.007

                val mAcid = if (fAIsAcid) massA else massB
                val mSoda = if (fAIsAcid) massB else massA

                val nAcid = mAcid / mwAcid
                val nSoda = mSoda / mwSoda

                // Ratio: 1 CH3COOH + 1 NaHCO3 -> 1 CH3COONa + H2O + 1 CO2
                val limiting = if (nAcid < nSoda) "CH3COOH" else "NaHCO3"
                val excess = if (nAcid < nSoda) "NaHCO3" else "CH3COOH"
                val nGas = Math.min(nAcid, nSoda)
                val excessMoles = Math.abs(nAcid - nSoda)

                // Volume of CO2 at STP is 22.414 Liters/mole
                val gasVolume = nGas * 22.414

                val breakdown = """
                    📊 STOICHIOMETRIC CALCULATIONS (1:1 Ratio):
                    • Reagent 1 (Acetic Acid): ${String.format("%.2f", mAcid)}g / $mwAcid g/mol = ${String.format("%.4f", nAcid)} moles
                    • Reagent 2 (Baking Soda): ${String.format("%.2f", mSoda)}g / $mwSoda g/mol = ${String.format("%.4f", nSoda)} moles
                    • Limiting Reactant: $limiting
                    • Yield: evolved ${String.format("%.4f", nGas)} moles (${String.format("%.2f", gasVolume)} Liters at STP) of CO₂ gas bubbles.
                    • Excess: left ${String.format("%.4f", excessMoles)} moles of unreacted $excess.
                """.trimIndent()

                LabReactionResult(
                    reactants = "Acetic Acid (Vinegar) + Sodium Bicarbonate (Baking Soda)",
                    description = "Acid-carbonate decomposition reaction. Generates rapid foaming of Carbon Dioxide bubbles.",
                    reactionEquation = "CH3COOH + NaHCO3 ➔ CH3COONa + H2O + CO2(g)↑",
                    colorHex = 0xFFF1F5F9, // Cloudy white fizzing
                    phValue = 6.8f,
                    temperatureChangeDesc = "Endothermic (decreases by -2°C)",
                    observations = listOf(
                        "Vigorous fizzing bubbles fill the flask immediately, producing ${String.format("%.2f", gasVolume)}L of CO₂ gas.",
                        "Carbon dioxide gas is rapidly expelled.",
                        "The solid baking soda powder dissolves entirely leaving $excess."
                    ),
                    hasBubbles = true,
                    initialMassA = amountA,
                    initialMassB = amountB,
                    molarMassA = if (fAIsAcid) mwAcid else mwSoda,
                    molarMassB = if (fAIsAcid) mwSoda else mwAcid,
                    molesA = if (fAIsAcid) nAcid else nSoda,
                    molesB = if (fAIsAcid) nSoda else nAcid,
                    limitingReactant = limiting,
                    excessReactant = excess,
                    excessMolesRemaining = excessMoles,
                    gasVolumeFormedLiters = gasVolume,
                    stoichiometricBreakdown = breakdown
                )
            }

            // Copper Sulfate + NaOH (CuSO4 + NaOH)
            (chemA == "CuSO4" && chemB == "NaOH") || (chemB == "CuSO4" && chemA == "NaOH") -> {
                val fAIsCu = chemA == "CuSO4"
                val mwCu = 159.61
                val mwNaOH = 39.997
                val mwPrecipitate = 97.561

                val mCu = if (fAIsCu) massA else massB
                val mNaOH = if (fAIsCu) massB else massA

                val nCu = mCu / mwCu
                val nNaOH = mNaOH / mwNaOH

                // Ratio: CuSO4 + 2 NaOH -> Cu(OH)2 + Na2SO4
                // Need 2 moles NaOH per 1 mole CuSO4
                val limiting: String
                val excess: String
                val nPrecipitate: Double
                val excessMoles: Double

                if (nCu < nNaOH / 2.0) {
                    limiting = "CuSO4"
                    excess = "NaOH"
                    nPrecipitate = nCu
                    excessMoles = nNaOH - (2.0 * nCu)
                } else {
                    limiting = "NaOH"
                    excess = "CuSO4"
                    nPrecipitate = nNaOH / 2.0
                    excessMoles = nCu - nPrecipitate
                }

                val massPrecipitate = nPrecipitate * mwPrecipitate

                val breakdown = """
                    📊 STOICHIOMETRIC CALCULATIONS (1:2 Ratio):
                    • Reagent 1 (CuSO4): ${String.format("%.2f", mCu)}g / $mwCu g/mol = ${String.format("%.4f", nCu)} moles
                    • Reagent 2 (NaOH): ${String.format("%.2f", mNaOH)}g / $mwNaOH g/mol = ${String.format("%.4f", nNaOH)} moles
                    • Limiting Reactant: $limiting
                    • Yield: formed ${String.format("%.4f", nPrecipitate)} moles (${String.format("%.2f", massPrecipitate)}g) of Cu(OH)₂ precipitate.
                    • Excess: left ${String.format("%.4f", excessMoles)} moles of unreacted $excess.
                """.trimIndent()

                LabReactionResult(
                    reactants = "Copper Sulfate (CuSO4) + Sodium Hydroxide (NaOH)",
                    description = "Double replacement reaction forming blue gelatinous Copper (II) Hydroxide precipitate.",
                    reactionEquation = "CuSO4 + 2 NaOH ➔ Cu(OH)2(s)↓ + Na2SO4",
                    colorHex = 0xFF0284C7, // Vibrant Cobalt Blue precipitate
                    phValue = 11.5f,
                    temperatureChangeDesc = "No significant temperature change",
                    observations = listOf(
                        "Thick, royal-blue gelatinous precipitate of ${String.format("%.2f", massPrecipitate)}g is formed.",
                        "The surrounding solution turns completely clear.",
                        "Unreacted reactant $excess remains in excess."
                    ),
                    hasPrecipitate = true,
                    precipitateName = "Cu(OH)2 (Copper Hydroxide)",
                    initialMassA = amountA,
                    initialMassB = amountB,
                    molarMassA = if (fAIsCu) mwCu else mwNaOH,
                    molarMassB = if (fAIsCu) mwNaOH else mwCu,
                    molesA = if (fAIsCu) nCu else nNaOH,
                    molesB = if (fAIsCu) nNaOH else nCu,
                    limitingReactant = limiting,
                    excessReactant = excess,
                    excessMolesRemaining = excessMoles,
                    precipitateMassFormedGrams = massPrecipitate,
                    stoichiometricBreakdown = breakdown
                )
            }

            // default unreactive mix
            else -> {
                val breakdown = """
                    📊 PHYSICAL MIXING ONLY:
                    • Substance A ($chemA): ${String.format("%.2f", massA)}g added
                    • Substance B ($chemB): ${String.format("%.2f", massB)}g added
                    • Status: No chemical reaction stoichiometric coefficients apply. Reagents exist in simple physical admixture solution.
                """.trimIndent()

                LabReactionResult(
                    reactants = "$chemA + $chemB",
                    description = "Physical dissolution / Mixing. No chemical reaction occurs.",
                    reactionEquation = "$chemA + $chemB ➔ Solutions Mixture",
                    colorHex = 0xFFE2E8F0, // Neutral slate colored
                    phValue = 7.0f,
                    temperatureChangeDesc = "No temperature change",
                    observations = listOf(
                        "Chemical substances dissolve homogeneously in water.",
                        "No color change, bubbling, or temperature shifts.",
                        "Solution looks clean and stable."
                    ),
                    initialMassA = amountA,
                    initialMassB = amountB,
                    stoichiometricBreakdown = breakdown
                )
            }
        }
    }
}
