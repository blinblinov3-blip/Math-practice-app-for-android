package com.example.domain.mastery

import com.example.domain.math.PreSubmitCopy
import com.example.domain.model.MathProblem
import com.example.domain.model.ProblemComplexity
import com.example.domain.model.ProblemInputType
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Parametric basic/medium/hard generators for Grade 6 CCSSM catalog sub-skills
 * outside the original RP pilot. Lesson practice sets reuse these through
 * [RpMasteryGenerators.generate].
 */
object Grade6MasteryGenerators {

    fun generate(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val builder = builders[subSkill.id]
            ?: error("No Grade 6 generator for sub-skill ${subSkill.id}")
        return builder(standard, subSkill, difficulty, kind, rng, id)
    }

    fun covers(subSkillId: String): Boolean = builders.containsKey(subSkillId)

    private val builders: Map<String, (
        MasteryStandard, MasterySubSkill, MasteryDifficulty, MasteryItemKind, Random, String
    ) -> MathProblem> by lazy { allBuilders() }

    private fun allBuilders() = mapOf(
        "6.NS.A.1.interpret-quotient" to ::interpretQuotient,
        "6.NS.A.1.compute-quotient" to ::computeQuotient,
        "6.NS.A.1.fraction-division-stories" to ::fractionDivisionStories,
        "6.NS.B.2.multi-digit-division" to ::multiDigitDivision,
        "6.NS.B.2.interpret-remainder" to ::interpretRemainder,
        "6.NS.B.3.decimal-add-sub" to ::decimalAddSub,
        "6.NS.B.3.decimal-multiply" to ::decimalMultiply,
        "6.NS.B.3.decimal-divide" to ::decimalDivide,
        "6.NS.B.4.gcf" to ::gcfProblem,
        "6.NS.B.4.lcm" to ::lcmProblem,
        "6.NS.B.4.distributive-common-factor" to ::distributiveCommonFactor,
        "6.NS.C.5.opposite-quantities" to ::oppositeQuantities,
        "6.NS.C.5.meaning-of-zero" to ::meaningOfZero,
        "6.NS.C.6.opposites-number-line" to ::oppositesNumberLine,
        "6.NS.C.6.signs-quadrants" to ::signsQuadrants,
        "6.NS.C.6.plot-rationals" to ::plotRationals,
        "6.NS.C.7.inequality-position" to ::inequalityPosition,
        "6.NS.C.7.order-real-world" to ::orderRealWorld,
        "6.NS.C.7.absolute-value" to ::absoluteValue,
        "6.NS.C.7.abs-vs-order" to ::absVsOrder,
        "6.NS.C.8.graph-all-quadrants" to ::graphAllQuadrants,
        "6.NS.C.8.same-axis-distance" to ::sameAxisDistance,
        "6.EE.A.1.write-exponents" to ::writeExponents,
        "6.EE.A.1.evaluate-exponents" to ::evaluateExponents,
        "6.EE.A.2.write-expressions" to ::writeExpressions,
        "6.EE.A.2.expression-parts" to ::expressionParts,
        "6.EE.A.2.evaluate-expressions" to ::evaluateExpressions,
        "6.EE.A.3.distributive-property" to ::distributiveProperty,
        "6.EE.A.3.combine-like-terms" to ::combineLikeTerms,
        "6.EE.A.4.identify-equivalent" to ::identifyEquivalent,
        "6.EE.A.4.test-substitution" to ::testSubstitution,
        "6.EE.B.5.substitution-truth" to ::substitutionTruth,
        "6.EE.B.5.solution-from-set" to ::solutionFromSet,
        "6.EE.B.6.variable-unknown" to ::variableUnknown,
        "6.EE.B.6.write-expression-story" to ::writeExpressionStory,
        "6.EE.B.7.solve-x-plus-p" to ::solveXPlusP,
        "6.EE.B.7.solve-px-equals-q" to ::solvePxEqualsQ,
        "6.EE.B.8.write-inequality" to ::writeInequality,
        "6.EE.B.8.graph-inequality" to ::graphInequality,
        "6.EE.C.9.independent-dependent" to ::independentDependent,
        "6.EE.C.9.write-equation-two-vars" to ::writeEquationTwoVars,
        "6.EE.C.9.table-graph-relate" to ::tableGraphRelate,
        "6.G.A.1.triangle-area" to ::triangleArea,
        "6.G.A.1.compose-decompose" to ::composeDecompose,
        "6.G.A.1.special-quads" to ::specialQuads,
        "6.G.A.2.pack-unit-fraction-cubes" to ::packUnitFractionCubes,
        "6.G.A.2.volume-formula-fractional" to ::volumeFormulaFractional,
        "6.G.A.3.plot-polygon" to ::plotPolygon,
        "6.G.A.3.side-length-from-coords" to ::sideLengthFromCoords,
        "6.G.A.4.identify-nets" to ::identifyNets,
        "6.G.A.4.surface-area-from-net" to ::surfaceAreaFromNet,
        "6.SP.A.1.statistical-vs-not" to ::statisticalVsNot,
        "6.SP.A.1.anticipate-variability" to ::anticipateVariability,
        "6.SP.A.2.center-spread-shape" to ::centerSpreadShape,
        "6.SP.A.2.describe-distribution" to ::describeDistribution,
        "6.SP.A.3.measure-of-center" to ::measureOfCenter,
        "6.SP.A.3.measure-of-variation" to ::measureOfVariation,
        "6.SP.B.4.dot-plots" to ::dotPlots,
        "6.SP.B.4.histograms" to ::histograms,
        "6.SP.B.4.box-plots" to ::boxPlots,
        "6.SP.B.5.report-observations" to ::reportObservations,
        "6.SP.B.5.attribute-units" to ::attributeUnits,
        "6.SP.B.5.center-and-variability" to ::centerAndVariability,
        "6.SP.B.5.choose-measure" to ::chooseMeasure
    )

    private fun interpretQuotient(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val (a, b, c) = when (d) {
            MasteryDifficulty.BASIC -> listOf(Triple(1, 2, 8), Triple(1, 2, 6), Triple(1, 3, 6), Triple(1, 4, 8)).random(rng)
            MasteryDifficulty.MEDIUM -> listOf(Triple(2, 3, 6), Triple(2, 5, 10), Triple(3, 4, 8)).random(rng)
            MasteryDifficulty.HARD -> listOf(Triple(3, 4, 8), Triple(5, 6, 12), Triple(4, 5, 10)).random(rng)
        }
        val howMany = a * c / b
        val prompt = "What does ($a/$b) ÷ (1/$c) mean, and what is the quotient?"
        val correct = "How many 1/$c pieces fit into $a/$b; the quotient is $howMany"
        return choices(
            id, s, sk, d, k, prompt, "$a/$b ÷ 1/$c = $howMany", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("How many $a/$b pieces fit into 1/$c; the quotient is 1/$howMany", "flipped-order", "The first fraction is the amount you start with, not the size of each piece."),
                TaggedChoice("Add the fractions to get ${(a + 1)}/${b + c}", "added-fractions", "Division is not adding numerators and denominators."),
                TaggedChoice("The quotient is always smaller than $a/$b, so it is $a/${b * c}", "smaller-always", "Dividing by a unit fraction less than 1 makes a larger quotient.")
            ),
            "($a/$b) ÷ (1/$c) asks how many 1/$c pieces fit into $a/$b.",
            listOf("Write $a/$b as ${a * c / gcd(a * c, b)}/$c.", "Count the 1/$c pieces: $howMany.", "The quotient is $howMany."),
            rng
        )
    }

    private fun computeQuotient(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val a = listOf(2, 3, 4, 5).random(rng)
        val b = listOf(3, 5, 7).random(rng)
        val c = listOf(2, 3, 4).random(rng)
        val den = when (d) {
            MasteryDifficulty.BASIC -> 4
            MasteryDifficulty.MEDIUM -> 5
            MasteryDifficulty.HARD -> 8
        }
        val num = a * den
        val denOut = b * c
        val g = gcd(num, denOut)
        val ans = if (g == denOut) "${num / g}" else "${num / g}/${denOut / g}"
        val prompt = "Compute ($a/$b) ÷ ($c/$den) and simplify."
        return numeric(
            id, s, sk, d, k, prompt, "($a/$b)×($den/$c) = $ans", ans,
            listOf("$ans", "${num}/${denOut}"),
            "Multiply by the reciprocal of the divisor, then simplify.",
            listOf("The reciprocal of $c/$den is $den/$c.", "($a/$b)×($den/$c) = $num/$denOut.", "Simplify by $g to get $ans.")
        )
    }

    private fun fractionDivisionStories(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val servingNum = 1
        val servingDen = rng.nextInt(2, 8)
        val laps = when (d) {
            MasteryDifficulty.BASIC -> rng.nextInt(2, 7)
            MasteryDifficulty.MEDIUM -> rng.nextInt(3, 9)
            MasteryDifficulty.HARD -> rng.nextInt(5, 12)
        }
        val totalNum = laps * servingNum
        val totalDen = servingDen
        val num = totalNum * servingDen
        val den = totalDen * servingNum
        val g = gcd(num, den)
        val ans = if (den / g == 1) "${num / g}" else "${num / g}/${den / g}"
        val prompt = "A path is $totalNum/$totalDen mile long. How many $servingNum/$servingDen-mile laps fit on the path?"
        return numeric(
            id, s, sk, d, k, prompt, "($totalNum/$totalDen)÷($servingNum/$servingDen)=$ans", ans,
            listOf(ans),
            "The story is 'how many laps fit,' so divide the total length by the lap length.",
            listOf("Write ($totalNum/$totalDen) ÷ ($servingNum/$servingDen).", "Multiply by the reciprocal to get $num/$den.", "Simplify to $ans.")
        )
    }

    private fun multiDigitDivision(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val divisor = when (d) {
            MasteryDifficulty.BASIC -> listOf(4, 5, 6, 8).random(rng)
            MasteryDifficulty.MEDIUM -> listOf(12, 15, 16).random(rng)
            MasteryDifficulty.HARD -> listOf(24, 25, 36).random(rng)
        }
        val quotient = when (d) {
            MasteryDifficulty.BASIC -> rng.nextInt(20, 80)
            MasteryDifficulty.MEDIUM -> rng.nextInt(40, 180)
            MasteryDifficulty.HARD -> rng.nextInt(80, 250)
        }
        val dividend = divisor * quotient
        val prompt = "Compute $dividend ÷ $divisor."
        return numeric(
            id, s, sk, d, k, prompt, "$dividend ÷ $divisor = $quotient", "$quotient",
            listOf("$quotient"),
            "Use the standard algorithm: divide, multiply, subtract, and bring down.",
            listOf("Ask how many times $divisor fits into each place of $dividend.", "The exact quotient is $quotient.", "Check: $divisor × $quotient = $dividend.")
        )
    }

    private fun interpretRemainder(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val cap = when (d) {
            MasteryDifficulty.BASIC -> 8
            MasteryDifficulty.MEDIUM -> 12
            MasteryDifficulty.HARD -> 15
        }
        val groups = rng.nextInt(4, 9)
        val leftover = rng.nextInt(1, cap)
        val total = cap * groups + leftover
        val vans = groups + 1
        val prompt = "$total students are going on a trip. Each van holds $cap students. How many vans are needed so everyone has a seat?"
        return choices(
            id, s, sk, d, k, prompt, "$total ÷ $cap = $groups r $leftover", "$vans",
            listOf(
                TaggedChoice("$vans"),
                TaggedChoice("$groups", "drop-remainder", "The remainder is $leftover students who still need a van."),
                TaggedChoice("${groups + leftover}", "add-raw", "You do not add the remainder as if it were extra full vans of that size."),
                TaggedChoice("$leftover", "remainder-only", "The remainder is leftover people, not the number of vans.")
            ),
            "A leftover group still needs a whole van.",
            listOf("$total ÷ $cap = $groups remainder $leftover.", "$groups vans hold ${cap * groups} students.", "The leftover $leftover students need one more van, so $vans vans are needed."),
            rng
        )
    }

    private fun decimalAddSub(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val a = when (d) {
            MasteryDifficulty.BASIC -> 4.2
            MasteryDifficulty.MEDIUM -> 12.4
            MasteryDifficulty.HARD -> 20.05
        } + rng.nextInt(0, 8) * 0.1
        val b = when (d) {
            MasteryDifficulty.BASIC -> 1.75
            MasteryDifficulty.MEDIUM -> 3.86
            MasteryDifficulty.HARD -> 8.7
        } + rng.nextInt(0, 5) * 0.01
        val subtract = rng.nextBoolean() || d != MasteryDifficulty.BASIC
        val result = if (subtract) (a - b) else (a + b)
        val ans = trimDec(result)
        val prompt = if (subtract) "Compute ${trimDec(a)} − ${trimDec(b)}." else "Compute ${trimDec(a)} + ${trimDec(b)}."
        val op = if (subtract) "−" else "+"
        return numeric(
            id, s, sk, d, k, prompt, "${trimDec(a)} $op ${trimDec(b)} = $ans", ans,
            listOf(ans),
            "Line up the decimal points, then add or subtract.",
            listOf("Write the decimals with points lined up.", "Compute ${trimDec(a)} $op ${trimDec(b)}.", "The result is $ans.")
        )
    }

    private fun decimalMultiply(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val a = when (d) {
            MasteryDifficulty.BASIC -> 1.2
            MasteryDifficulty.MEDIUM -> 1.4
            MasteryDifficulty.HARD -> 2.25
        } + rng.nextInt(0, 6) * 0.1
        val b = when (d) {
            MasteryDifficulty.BASIC -> 0.3
            MasteryDifficulty.MEDIUM -> 2.5
            MasteryDifficulty.HARD -> 0.16
        }
        val product = a * b
        val ans = trimDec(product)
        val prompt = "Compute ${trimDec(a)} × ${trimDec(b)}."
        return numeric(
            id, s, sk, d, k, prompt, "${trimDec(a)}×${trimDec(b)}=$ans", ans,
            listOf(ans),
            "Multiply as whole numbers, then place the decimal point using the total decimal digits.",
            listOf("Ignore the points and multiply.", "Count the decimal digits in both factors.", "Place the point so the product is $ans.")
        )
    }

    private fun decimalDivide(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val divisor = when (d) {
            MasteryDifficulty.BASIC -> 0.4
            MasteryDifficulty.MEDIUM -> 0.5
            MasteryDifficulty.HARD -> 0.25
        }
        val quotient = when (d) {
            MasteryDifficulty.BASIC -> rng.nextInt(6, 16)
            MasteryDifficulty.MEDIUM -> rng.nextInt(8, 24)
            MasteryDifficulty.HARD -> rng.nextInt(12, 36)
        }
        val dividend = divisor * quotient
        val prompt = "Compute ${trimDec(dividend)} ÷ ${trimDec(divisor)}."
        return numeric(
            id, s, sk, d, k, prompt, "${trimDec(dividend)}÷${trimDec(divisor)}=$quotient", "$quotient",
            listOf("$quotient"),
            "Move both decimal points so the divisor is a whole number, then divide.",
            listOf("Shift both decimal points equally.", "Divide the new whole-number problem.", "The quotient is $quotient.")
        )
    }

    private fun gcfProblem(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val g = when (d) {
            MasteryDifficulty.BASIC -> listOf(4, 5, 6).random(rng)
            MasteryDifficulty.MEDIUM -> listOf(8, 9, 12).random(rng)
            MasteryDifficulty.HARD -> listOf(12, 15, 18).random(rng)
        }
        val m = listOf(2, 3, 4, 5).filter { gcd(it, 7) == 1 }.random(rng)
        var n = listOf(3, 5, 7).filter { it != m }.random(rng)
        if (gcd(m, n) != 1) n = 7
        val a = g * m
        val b = g * n
        if (a > 100 || b > 100) return gcfProblem(s, sk, MasteryDifficulty.BASIC, k, rng, id)
        val prompt = "Find the greatest common factor of $a and $b."
        return numeric(
            id, s, sk, d, k, prompt, "GCF($a,$b)=$g", "$g", listOf("$g"),
            "The GCF is the largest whole number that divides both numbers.",
            listOf("A common factor is $g, because $a = $g×$m and $b = $g×$n.", "$m and $n share no common factor other than 1.", "So the GCF is $g.")
        )
    }

    private fun lcmProblem(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val a = when (d) {
            MasteryDifficulty.BASIC -> listOf(4, 6).random(rng)
            MasteryDifficulty.MEDIUM -> listOf(6, 8, 9).random(rng)
            MasteryDifficulty.HARD -> listOf(8, 9, 10, 12).random(rng)
        }
        val b = when (d) {
            MasteryDifficulty.BASIC -> listOf(6, 8).filter { it != a }.random(rng)
            MasteryDifficulty.MEDIUM -> listOf(8, 9, 10).filter { it != a }.random(rng)
            MasteryDifficulty.HARD -> listOf(9, 10, 12).filter { it != a }.random(rng)
        }
        val l = a / gcd(a, b) * b
        val prompt = "Find the least common multiple of $a and $b."
        return numeric(
            id, s, sk, d, k, prompt, "LCM($a,$b)=$l", "$l", listOf("$l"),
            "The LCM is the smallest positive shared multiple.",
            listOf("List multiples of $a and of $b, or use prime factors.", "The first shared multiple is $l.", "So the LCM is $l.")
        )
    }

    private fun distributiveCommonFactor(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val g = when (d) {
            MasteryDifficulty.BASIC -> 4
            MasteryDifficulty.MEDIUM -> 6
            MasteryDifficulty.HARD -> 8
        }
        val m = listOf(3, 5, 7, 9).random(rng)
        val n = listOf(2, 5, 7).filter { gcd(it, m) == 1 }.random(rng)
        val a = g * m
        val b = g * n
        if (a > 100 || b > 100) return distributiveCommonFactor(s, sk, MasteryDifficulty.BASIC, k, rng, id)
        val correct = "$g($m + $n)"
        val prompt = "Use the distributive property and the GCF to rewrite $a + $b as a multiple of a sum."
        return choices(
            id, s, sk, d, k, prompt, "$a+$b=$correct", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("$g($m + $b)", "partial-factor", "Both terms need to be divided by the GCF."),
                TaggedChoice("${g + 1}($m + $n)", "wrong-gcf", "The GCF of $a and $b is $g."),
                TaggedChoice("$a($m + $n)", "used-term", "Factor out the common factor $g, not one of the original terms.")
            ),
            "Factor out the GCF so the numbers inside share no common factor other than 1.",
            listOf("The GCF of $a and $b is $g.", "$a = $g×$m and $b = $g×$n.", "So $a + $b = $correct."),
            rng
        )
    }

    private fun oppositeQuantities(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val n = when (d) {
            MasteryDifficulty.BASIC -> 2
            MasteryDifficulty.MEDIUM -> 5
            MasteryDifficulty.HARD -> 12
        } + rng.nextInt(0, 3)
        val prompt = "A parking garage labels street level as 0. A car is $n floors below the street. What number represents the car’s floor?"
        return choices(
            id, s, sk, d, k, prompt, "−$n", "−$n",
            listOf(
                TaggedChoice("−$n"),
                TaggedChoice("$n", "dropped-sign", "Below the street is the negative direction from 0."),
                TaggedChoice("0", "zero-default", "0 is the street, not the car’s floor."),
                TaggedChoice("−0$n", "format-noise", "Write the floor as −$n.")
            ).filter { it.answer != "−0$n" }.let { it + TaggedChoice("${-2 * n}", "doubled", "The number is the floors below 0, not twice that.") },
            "Below the reference point 0 is the negative direction.",
            listOf("Street level is 0.", "Down is negative.", "The floor is −$n."),
            rng
        )
    }

    private fun meaningOfZero(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val contexts = when (d) {
            MasteryDifficulty.BASIC -> listOf(
                Triple("A thermometer uses 0 for the freezing point of water.", "The temperature at which water freezes", "There is no weather"),
                Triple("An elevator panel uses 0 for the ground floor.", "The ground floor, where floors are counted from", "The building has no floors")
            )
            MasteryDifficulty.MEDIUM -> listOf(
                Triple("A bank account shows 0.", "No money owed and no money saved", "The account does not exist"),
                Triple("A scuba diver’s depth gauge uses 0 for the water’s surface.", "The surface of the water", "The diver is not in the water")
            )
            MasteryDifficulty.HARD -> listOf(
                Triple("A hiking map uses 0 for sea level.", "The height of the sea’s surface", "The mountain does not exist"),
                Triple("An atom with a charge of 0 has equal numbers of positive and negative charges.", "Positive and negative charges balance out", "The atom has no particles")
            )
        }
        val (setup, correct, trap) = contexts.random(rng)
        val prompt = "$setup What does 0 mean in this situation?"
        return choices(
            id, s, sk, d, k, prompt, "0 is the reference point", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice(trap, "zero-is-nothing", "0 is the reference point in this context, not 'nothing exists.'"),
                TaggedChoice("The largest possible value", "max", "0 is the reference, not a maximum."),
                TaggedChoice("A missing measurement", "missing", "0 is a meaningful measurement: the reference point.")
            ),
            "Always say what 0 stands for before interpreting signed numbers.",
            listOf("Identify the situation.", "Name the reference point that was called 0.", "The meaning of 0 is: ${correct.replaceFirstChar { it.lowercase() }}."),
            rng
        )
    }
    private fun oppositesNumberLine(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val n = when (d) {
            MasteryDifficulty.BASIC -> 3
            MasteryDifficulty.MEDIUM -> 7
            MasteryDifficulty.HARD -> 12
        } + rng.nextInt(0, 4)
        val prompt = "What is −(−$n), and where is it relative to 0 on a number line?"
        val correct = "$n, which is $n units to the right of 0"
        return choices(
            id, s, sk, d, k, prompt, "−(−$n)=$n", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("−$n, which is $n units to the left of 0", "kept-negative", "The opposite of a negative is positive: −(−$n) = $n."),
                TaggedChoice("0, because opposites cancel to nothing", "to-zero", "Opposites land equally far from 0, but −(−$n) is $n, not 0."),
                TaggedChoice("$n, which is $n units to the left of 0", "wrong-side", "$n is to the right of 0.")
            ),
            "The opposite of the opposite of a number is the number itself.",
            listOf("−$n is $n units to the left of 0.", "The opposite of that is $n units to the right.", "So −(−$n) = $n."),
            rng
        )
    }

    private fun signsQuadrants(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val x = -(2 + d.ordinal + rng.nextInt(0, 3))
        val y = 3 + d.ordinal + rng.nextInt(0, 3)
        val prompt = "In which quadrant is the point ($x, $y)? What is its reflection across the y-axis?"
        val correct = "Quadrant II; (${-x}, $y)"
        return choices(
            id, s, sk, d, k, prompt, "($x,$y)→QII", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("Quadrant III; (${-x}, ${-y})", "wrong-quad", "y is positive, so the original point is in Quadrant II, not III."),
                TaggedChoice("Quadrant II; ($x, ${-y})", "reflect-x", "Reflection across the y-axis changes the sign of x, not y."),
                TaggedChoice("Quadrant I; ($x, $y)", "ignored-sign", "A negative x-coordinate puts the point left of the y-axis.")
            ),
            "Negative x and positive y is Quadrant II. Reflecting across the y-axis flips the sign of x.",
            listOf("x is negative and y is positive: Quadrant II.", "Reflection across the y-axis changes x to ${-x}.", "The image is (${-x}, $y) in Quadrant I."),
            rng
        )
    }

    private fun plotRationals(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        fun units(v: String) = if (v == "1") "1 unit" else "$v units"
        // BASIC: x negative integer, y positive half; MEDIUM: x positive, y negative half; HARD: both negative, x a half too.
        val xNum: Int
        val xDen: Int
        val yNum: Int
        when (d) {
            MasteryDifficulty.BASIC -> { xNum = -rng.nextInt(1, 5); xDen = 1; yNum = listOf(1, 3, 5).random(rng) }
            MasteryDifficulty.MEDIUM -> { xNum = rng.nextInt(1, 5); xDen = 1; yNum = -listOf(1, 3, 5, 7).random(rng) }
            MasteryDifficulty.HARD -> { xNum = -listOf(1, 3, 5).random(rng); xDen = 2; yNum = -listOf(3, 5, 7).random(rng) }
        }
        val xText = if (xDen == 1) "$xNum" else "$xNum/$xDen"
        val yText = "$yNum/2"
        val xMag = trimDec(abs(xNum).toDouble() / xDen)
        val yMag = trimDec(abs(yNum) / 2.0)
        val xDir = if (xNum < 0) "left" else "right"
        val yDir = if (yNum < 0) "down" else "up"
        val flipX = if (xNum < 0) "right" else "left"
        val flipY = if (yNum < 0) "up" else "down"
        val prompt = "How do you plot the point ($xText, $yText) starting from the origin?"
        val correct = "Move ${units(xMag)} $xDir and ${units(yMag)} $yDir"
        return choices(
            id, s, sk, d, k, prompt, "($xText, $yText)", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("Move ${units(xMag)} $flipX and ${units(yMag)} $yDir", "x-sign", "The sign of x tells left (negative) or right (positive)."),
                TaggedChoice("Move ${units(xMag)} $xDir and ${units(yMag)} $flipY", "y-sign", "The sign of y tells down (negative) or up (positive)."),
                TaggedChoice("Move ${units(yMag)} $xDir and ${units(xMag)} $yDir", "swapped", "Plot x first, then y.")
            ),
            "From the origin, move x first (left if negative, right if positive) and then y (down if negative, up if positive).",
            listOf("x = $xText means ${units(xMag)} $xDir.", "y = $yText = ${if (yNum < 0) "−" else ""}$yMag means ${units(yMag)} $yDir.", "Plot the point there."),
            rng
        )
    }
    private fun inequalityPosition(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val larger = when (d) {
            MasteryDifficulty.BASIC -> -rng.nextInt(0, 4)
            MasteryDifficulty.MEDIUM -> -rng.nextInt(1, 6)
            MasteryDifficulty.HARD -> -rng.nextInt(5, 12)
        }
        val smaller = larger - (2 + d.ordinal + rng.nextInt(0, 4))
        val prompt = "Interpret $larger > $smaller as a statement about a number line oriented from left to right."
        val correct = "$larger is to the right of $smaller"
        return choices(
            id, s, sk, d, k, prompt, "$larger>$smaller", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("$larger is to the left of $smaller", "left-right-swap", "The greater number is farther to the right."),
                TaggedChoice("$larger is farther from 0 than $smaller", "abs-mixup", "Order is about who is farther right, not who is farther from 0."),
                TaggedChoice("The inequality is false because both numbers are negative", "negatives-false", "Negative numbers can still be compared; $larger is greater.")
            ),
            "a > b means a is to the right of b.",
            listOf("Both numbers may be left of 0.", "The greater number is still farther right.", "$larger is to the right of $smaller."),
            rng
        )
    }

    private fun orderRealWorld(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val warm = when (d) {
            MasteryDifficulty.BASIC -> rng.nextInt(1, 6)
            MasteryDifficulty.MEDIUM -> -rng.nextInt(1, 5)
            MasteryDifficulty.HARD -> -rng.nextInt(4, 9)
        }
        val cold = warm - (3 + d.ordinal + rng.nextInt(0, 4))
        val prompt = "It is $warm°C in the morning and $cold°C at night. Which inequality is true, and which time is warmer?"
        val correct = "$warm°C > $cold°C; morning is warmer"
        return choices(
            id, s, sk, d, k, prompt, "$warm>$cold", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("$cold°C > $warm°C; night is warmer", "digit-size", "The more-right temperature is warmer, even if it is negative."),
                TaggedChoice("$warm°C > $cold°C; night is warmer", "swap-context", "The inequality is right, but the greater temperature is morning."),
                TaggedChoice("The temperatures cannot be compared because they are not both positive", "cant-compare", "Signed temperatures are compared on the same number line.")
            ),
            "The greater temperature is the one farther right, which is warmer.",
            listOf("$warm is to the right of $cold on a thermometer.", "So $warm°C > $cold°C.", "Morning is warmer."),
            rng
        )
    }

    private fun absoluteValue(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val depth = when (d) {
            MasteryDifficulty.BASIC -> 8
            MasteryDifficulty.MEDIUM -> 12
            MasteryDifficulty.HARD -> 25
        } + rng.nextInt(0, 5)
        val prompt = "A scuba diver is at −$depth m relative to the surface (0). What is |−$depth|, and what does it mean?"
        val correct = "$depth; the diver is $depth meters from the surface"
        return choices(
            id, s, sk, d, k, prompt, "|−$depth|=$depth", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("−$depth; the diver is $depth meters above the surface", "kept-sign", "Absolute value is distance from 0, so it is positive."),
                TaggedChoice("0; the diver is at sea level", "to-zero", "The position is −$depth, whose distance from 0 is $depth."),
                TaggedChoice("$depth; the diver is $depth meters above the surface", "wrong-dir", "The sign says the diver is below the surface; the absolute value is the depth.")
            ),
            "Absolute value is distance from 0, or the magnitude of a signed quantity.",
            listOf("|−$depth| = $depth.", "The diver is $depth meters from the surface.", "The sign shows the direction is down."),
            rng
        )
    }

    private fun absVsOrder(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val smallDebt = when (d) {
            MasteryDifficulty.BASIC -> 20
            MasteryDifficulty.MEDIUM -> 30
            MasteryDifficulty.HARD -> 45
        }
            .plus(rng.nextInt(0, 4) * 5)
        val largeDebt = smallDebt + 5 + d.ordinal * 5 + rng.nextInt(0, 3) * 5
        val prompt = "Which is a greater debt: −$smallDebt dollars or −$largeDebt dollars? Use both order and absolute value."
        val correct = "−$largeDebt dollars is the greater debt, because |−$largeDebt| = $largeDebt"
        return choices(
            id, s, sk, d, k, prompt, "|−$largeDebt|=$largeDebt", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("−$smallDebt dollars is the greater debt, because −$smallDebt > −$largeDebt", "order-as-debt", "The greater (less negative) balance is a smaller debt."),
                TaggedChoice("The debts are equal because both are negative", "both-neg", "Compare the magnitudes: $largeDebt > $smallDebt."),
                TaggedChoice("You cannot tell without adding the numbers", "need-add", "Absolute value already gives the size of each debt.")
            ),
            "A more negative balance is a smaller number but a larger debt.",
            listOf("−$largeDebt < −$smallDebt, so −$largeDebt is the smaller balance.", "|−$largeDebt| = $largeDebt > $smallDebt = |−$smallDebt|.", "So −$largeDebt dollars is the greater debt."),
            rng
        )
    }

    private fun graphAllQuadrants(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val west = 2 + d.ordinal + rng.nextInt(0, 3)
        val north = 1 + d.ordinal + rng.nextInt(0, 3)
        val prompt = "A map has a school at (0, 0) and a library at (−$west, $north). If 1 unit = 1 block east or north, how do you get from the school to the library?"
        val correct = "Walk $west blocks west and $north blocks north"
        return choices(
            id, s, sk, d, k, prompt, "(−$west, $north)", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("Walk $west blocks east and $north blocks north", "x-sign", "Negative x is west when east is positive."),
                TaggedChoice("Walk $west blocks west and $north blocks south", "y-sign", "Positive y is north."),
                TaggedChoice("Walk $north blocks west and $west blocks north", "swapped", "The first coordinate is the east-west change.")
            ),
            "From the origin, negative x is west and positive y is north if those are the positive directions.",
            listOf("x = −$west means $west blocks west.", "y = $north means $north blocks north.", "Walk $west blocks west and $north blocks north."),
            rng
        )
    }

    private fun sameAxisDistance(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val x = -2 - d.ordinal - rng.nextInt(0, 5)
        val y1 = 5 + rng.nextInt(0, 8)
        val y2 = -1 - d.ordinal - rng.nextInt(0, 4)
        val dist = abs(y1 - y2)
        val prompt = "Find the distance between ($x, $y1) and ($x, $y2)."
        return numeric(
            id, s, sk, d, k, prompt, "|$y1−($y2)|=$dist", "$dist", listOf("$dist"),
            "The points share an x-coordinate, so the distance is |y1 − y2|.",
            listOf("The x-coordinates are the same, so the segment is vertical.", "Distance = |$y1 − ($y2)|.", "The distance is $dist units.")
        )
    }

    private fun writeExponents(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val base = listOf(2, 3, 5).random(rng)
        val exp = when (d) {
            MasteryDifficulty.BASIC -> 3
            MasteryDifficulty.MEDIUM -> 4
            MasteryDifficulty.HARD -> 5
        }
        val product = (1..exp).joinToString(" × ") { "$base" }
        val prompt = "Write $product as an expression with an exponent."
        val correct = "$base^$exp"
        return choices(
            id, s, sk, d, k, prompt, correct, correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("${base * exp}", "times-exponent", "An exponent counts factors, so this is not $base × $exp."),
                TaggedChoice("$base^${exp - 1}", "count-off", "The base is used as a factor $exp times."),
                TaggedChoice("$exp^$base", "swapped", "The base is $base and the exponent is $exp.")
            ),
            "The exponent counts how many times the base is used as a factor.",
            listOf("The base is $base.", "It is used as a factor $exp times.", "The expression is $base^$exp."),
            rng
        )
    }

    private fun evaluateExponents(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val base = when (d) {
            MasteryDifficulty.BASIC -> 3
            MasteryDifficulty.MEDIUM -> 5
            MasteryDifficulty.HARD -> 4
        }
        val exp = 2
        val coef = rng.nextInt(2, 7)
        val add = rng.nextInt(1, 9)
        val value = coef * powInt(base, exp) + add
        val prompt = "Evaluate $coef × $base^$exp + $add."
        return numeric(
            id, s, sk, d, k, prompt, "$coef×$base^$exp+$add=$value", "$value", listOf("$value"),
            "Evaluate the exponent first, then multiply, then add.",
            listOf("$base^$exp = ${powInt(base, exp)}.", "$coef × ${powInt(base, exp)} = ${coef * powInt(base, exp)}.", "Add $add to get $value.")
        )
    }

    private fun writeExpressions(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val a = when (d) {
            MasteryDifficulty.BASIC -> rng.nextInt(2, 6)
            MasteryDifficulty.MEDIUM -> rng.nextInt(6, 10)
            MasteryDifficulty.HARD -> rng.nextInt(10, 16)
        }
        val b = a + rng.nextInt(1, 6)
        val prompt = "Write an expression for \"$b more than the product of $a and n.\""
        val correct = "${a}n + $b"
        return choices(
            id, s, sk, d, k, prompt, correct, correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("${a}n − $b", "minus", "'More than' means addition, not subtraction."),
                TaggedChoice("$a + ${b}n", "wrong-product", "The product of $a and n is ${a}n, and then you add $b."),
                TaggedChoice("${b}n + $a", "swapped", "The product uses $a, and $b is the amount added.")
            ),
            "The product of $a and n is ${a}n. Then add $b.",
            listOf("Product of $a and n: ${a}n.", "Add $b more.", "The expression is ${a}n + $b."),
            rng
        )
    }

    private fun expressionParts(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val coef = 2 + d.ordinal + rng.nextInt(0, 3)
        val a = rng.nextInt(5, 10)
        val b = listOf(2, 3, 4, 11, 12).random(rng)
        val prompt = "In $coef($a + $b), which description is correct?"
        val correct = "It is a product of two factors; ($a + $b) is also a sum of two terms"
        return choices(
            id, s, sk, d, k, prompt, "$coef($a+$b)", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("It is a sum of two terms, $coef and $a", "misread", "The expression is a product; $coef multiplies the sum ($a + $b)."),
                TaggedChoice("($a + $b) cannot be viewed as a single entity", "entity", "A grouped sum can be one factor and also a sum of terms."),
                TaggedChoice("The coefficient of ($a + $b) is $a", "wrong-coef", "The coefficient of the grouped sum is $coef.")
            ),
            "Name the structure: a product of factors, with a grouped sum as one factor.",
            listOf("$coef($a + $b) is a product of two factors.", "One factor is the entity ($a + $b).", "That entity is also a sum of the terms $a and $b."),
            rng
        )
    }

    private fun evaluateExpressions(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        // BASIC: whole side; MEDIUM: unit-fraction side; HARD: non-unit fraction side (A = 6s^2) or V = s^3.
        val (num, den) = when (d) {
            MasteryDifficulty.BASIC -> rng.nextInt(2, 10) to 1
            MasteryDifficulty.MEDIUM -> 1 to rng.nextInt(2, 7)
            MasteryDifficulty.HARD -> listOf(2 to 3, 3 to 4, 2 to 5, 3 to 5, 4 to 5, 5 to 6).random(rng)
        }
        val useVolume = d == MasteryDifficulty.HARD && rng.nextBoolean()
        val sText = if (den == 1) "$num" else "$num/$den"
        val ansNum = if (useVolume) num * num * num else 6 * num * num
        val ansDen = if (useVolume) den * den * den else den * den
        val ans = fracText(ansNum, ansDen)
        val formulaName = if (useVolume) "V = s^3 to find the volume" else "A = 6s^2 to find the surface area"
        val prompt = "A cube has side length s = $sText units. Use $formulaName."
        val square = fracText(num * num, den * den)
        val steps = if (useVolume) {
            listOf("V = ($sText)^3 = ($sText) × ($sText) × ($sText).", "Multiply the numerators and the denominators.", "V = $ans cubic units.")
        } else {
            listOf("A = 6 × ($sText)^2.", "Evaluate the exponent first: ($sText)^2 = $square.", "6 × $square = $ans square units.")
        }
        return numeric(
            id, s, sk, d, k, prompt, if (useVolume) "V=($sText)^3=$ans" else "A=6($sText)^2=$ans", ans,
            listOfNotNull(ans, decimalAlias(ansNum, ansDen)),
            "Substitute, evaluate the exponent, then multiply.",
            steps
        )
    }

    private fun distributiveProperty(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val a = 3 + d.ordinal
        val b = 2 + rng.nextInt(0, 3)
        val prompt = "Apply the distributive property to write $a($b + y) as a sum."
        val correct = "${a * b} + ${a}y"
        return choices(
            id, s, sk, d, k, prompt, "$a($b+y)", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("${a * b} + y", "missed-y", "Distribute $a to every term, including y."),
                TaggedChoice("$a + ${a}y", "missed-const", "Distribute $a to $b as well: $a × $b = ${a * b}."),
                TaggedChoice("${a + b} + ${a}y", "added-outside", "Use multiplication, not addition, when distributing $a.")
            ),
            "a(b + c) = ab + ac.",
            listOf("$a × $b = ${a * b}.", "$a × y = ${a}y.", "So $a($b + y) = $correct."),
            rng
        )
    }

    private fun combineLikeTerms(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val count = when (d) {
            MasteryDifficulty.BASIC -> rng.nextInt(3, 5)
            MasteryDifficulty.MEDIUM -> rng.nextInt(4, 7)
            MasteryDifficulty.HARD -> rng.nextInt(5, 8)
        }
        val v = listOf("y", "m", "k", "w").random(rng)
        val prompt = "Write " + (List(count) { v }.joinToString(" + ")) + " as a single term."
        val correct = "$count$v"
        return choices(
            id, s, sk, d, k, prompt, correct, correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("$count + $v", "added-to-letter", "The terms are all $v, so you add the coefficients to get $count$v."),
                TaggedChoice("$v^$count", "exponent", "Repeated addition of $v is a coefficient, not an exponent."),
                TaggedChoice("$count$v^$count", "both", "There are $count copies of $v, not $v raised to $count.")
            ),
            "Like terms add by combining coefficients.",
            listOf("There are $count terms of $v.", "The coefficients add to $count.", "The equivalent expression is $count$v."),
            rng
        )
    }

    private fun identifyEquivalent(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val a = 2 + d.ordinal + rng.nextInt(0, 4)
        val prompt = "Are $a(x + 1) and ${a}x + $a equivalent? Explain."
        val correct = "Yes; the distributive property shows they name the same number for every x"
        return choices(
            id, s, sk, d, k, prompt, "$a(x+1)=${a}x+$a", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("No; they only match when x = 1", "one-value", "They match for every x, because $a(x + 1) expands to ${a}x + $a."),
                TaggedChoice("Yes, but only if x is positive", "domain", "Equivalence does not depend on x being positive."),
                TaggedChoice("No; one has parentheses and the other does not", "looks", "Different written forms can still be equivalent.")
            ),
            "Equivalent expressions name the same number for every substitution.",
            listOf("Distribute $a(x + 1).", "You get ${a}x + $a.", "The expressions are equivalent for every x."),
            rng
        )
    }

    private fun testSubstitution(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val a = rng.nextInt(2, 6)
        return when (d) {
            MasteryDifficulty.BASIC -> {
                val prompt = "Are ${a}x and x + $a equivalent? Test x = 0 and x = 2."
                val correct = "No; at x = 0 they give 0 and $a"
                choices(
                    id, s, sk, d, k, prompt, "${a}x vs x+$a", correct,
                    listOf(
                        TaggedChoice(correct),
                        TaggedChoice("Yes; both expressions use x and $a", "looks-like", "The operations are different, and substitution shows they are not equivalent."),
                        TaggedChoice("Yes; they agree for every value of x", "assumed-agree", "Try x = 0: ${a}x = 0 but x + $a = $a."),
                        TaggedChoice("You cannot tell from only two values", "cant-tell", "A single disagreement is already a counterexample.")
                    ),
                    "Substitute each test value into both expressions and compare.",
                    listOf("At x = 0: ${a}x = 0 and x + $a = $a.", "They disagree, so the expressions are not equivalent.", "At x = 2: ${2 * a} versus ${2 + a}."),
                    rng
                )
            }
            MasteryDifficulty.MEDIUM -> {
                val b = rng.nextInt(2, 6)
                val equivalent = rng.nextBoolean()
                val right = if (equivalent) "${a}x + ${a * b}" else "${a}x + $b"
                val prompt = "Are $a(x + $b) and $right equivalent? Test x = 1."
                val left1 = a * (1 + b)
                val right1 = if (equivalent) a + a * b else a + b
                val correct = if (equivalent) "Yes; both give $left1 at x = 1, and distributing shows they always match"
                else "No; at x = 1 they give $left1 and $right1"
                val other = if (equivalent) "No; at x = 1 they give $left1 and ${a + b}" else "Yes; both give $left1 at x = 1, and distributing shows they always match"
                choices(
                    id, s, sk, d, k, prompt, "$a(x+$b) vs $right", correct,
                    listOf(
                        TaggedChoice(correct),
                        TaggedChoice(other, if (equivalent) "partial-distribute" else "assumed-agree", "Multiply $a by both x and $b: $a(x + $b) = ${a}x + ${a * b}."),
                        TaggedChoice("They can never be compared because one has parentheses", "looks", "Different written forms can still be compared by substituting."),
                        TaggedChoice("Only if x is positive", "domain", "Equivalence is about every value of x, not only positive ones.")
                    ),
                    "Substitute the same value into both, and use the distributive property to check.",
                    listOf("At x = 1, $a(1 + $b) = $left1.", "At x = 1, the other expression is $right1.", if (equivalent) "Distributing gives ${a}x + ${a * b}, so they are equivalent." else "The values differ, so they are not equivalent."),
                    rng
                )
            }
            MasteryDifficulty.HARD -> {
                // x·x and a·x agree at x = 0 and x = a, but not at x = 1.
                val prompt = "x · x and ${a}x both give the same value at x = 0 and at x = $a. Are they equivalent?"
                val correct = "No; at x = 1 they give 1 and $a"
                choices(
                    id, s, sk, d, k, prompt, "x·x vs ${a}x", correct,
                    listOf(
                        TaggedChoice(correct),
                        TaggedChoice("Yes; they agreed at two values, so they always agree", "two-hits", "Agreeing at a few values is not enough. One counterexample (x = 1) shows they are not equivalent."),
                        TaggedChoice("Yes; x · x is the same as ${a}x", "square-as-double", "x · x means x squared, not $a times x."),
                        TaggedChoice("You cannot tell without testing every number", "cant-tell", "You only need one counterexample to show they are not equivalent.")
                    ),
                    "Matching at some values is not proof. Look for one value where they differ.",
                    listOf("At x = 0 both are 0; at x = $a both are ${a * a}.", "At x = 1: x · x = 1 but ${a}x = $a.", "One counterexample shows they are not equivalent."),
                    rng
                )
            }
        }
    }

    private fun substitutionTruth(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val p = 3 + d.ordinal + rng.nextInt(0, 4)
        val x = rng.nextInt(4, 9 + d.ordinal * 3)
        val q = x + p
        val decoy = x + rng.nextInt(2, 5)
        val prompt = "Which of the numbers 2, $x, or $decoy make x + $p = $q true?"
        val correct = "Only $x"
        return choices(
            id, s, sk, d, k, prompt, "x+$p=$q", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("Only 2", "too-small", "2 + $p = ${2 + p}, which is not $q."),
                TaggedChoice("Only $decoy", "other", "$decoy + $p = ${decoy + p}, which is not $q."),
                TaggedChoice("All three", "all", "Substitute each candidate; only $x works.")
            ),
            "Substitute each candidate and keep the values that make the equation true.",
            listOf("Try 2: 2 + $p = ${2 + p}.", "Try $x: $x + $p = $q.", "Try $decoy: it does not work. Only $x is a solution."),
            rng
        )
    }

    private fun solutionFromSet(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val c = when (d) {
            MasteryDifficulty.BASIC -> rng.nextInt(4, 7)
            MasteryDifficulty.MEDIUM -> rng.nextInt(6, 10)
            MasteryDifficulty.HARD -> rng.nextInt(9, 14)
        }
        val low = rng.nextInt(1, 3)
        val set = listOf(low, low + rng.nextInt(1, 3), c, c + rng.nextInt(1, 4))
        val solutions = set.filter { it < c }
        val prompt = "From the set {${set.joinToString(", ")}}, which values satisfy x < $c?"
        val correct = solutions.joinToString(" and ")
        return choices(
            id, s, sk, d, k, prompt, "x<$c", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice(solutions.joinToString(" and ") + " and $c", "include-bound", "x < $c does not include $c itself."),
                TaggedChoice("None of them", "none", "The values smaller than $c in the set work."),
                TaggedChoice("${set.last()}", "wrong-side", "${set.last()} is greater than $c, so it is not a solution.")
            ),
            "Test each allowed value. Boundary values are not included for <.",
            listOf("Compare each member of the set with $c.", "Keep those that are strictly less than $c.", "The solutions are $correct."),
            rng
        )
    }

    private fun variableUnknown(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        return when (d) {
            MasteryDifficulty.BASIC -> {
                val (letter, thing) = listOf("n" to "sandwiches you buy", "t" to "tickets sold", "b" to "books on a shelf", "p" to "players on a team").random(rng)
                val noun = thing.substringBefore(" ")
                val prompt = "In “let $letter be the number of $thing,” what can $letter represent?"
                val correct = "A whole-number count of $noun"
                choices(
                    id, s, sk, d, k, prompt, "$letter = count", correct,
                    listOf(
                        TaggedChoice(correct),
                        TaggedChoice("Only the number 1", "single-value", "A variable can stand for any number in the allowed set, not one fixed number."),
                        TaggedChoice("Any length in meters", "length", "$letter stands for a count of $noun."),
                        TaggedChoice("A different quantity in each sentence of the problem", "switching", "The same letter keeps the same meaning in one problem.")
                    ),
                    "A variable stands for an unknown, or any number in a stated set, with a steady meaning.",
                    listOf("Read what the sentence lets $letter stand for.", "$letter is a count of $noun.", "It can be any whole number that makes sense."),
                    rng
                )
            }
            MasteryDifficulty.MEDIUM -> {
                val (letter, thing, unit) = listOf(
                    Triple("r", "length of ribbon you cut", "feet"),
                    Triple("w", "weight of a bag of apples", "pounds"),
                    Triple("h", "time you spend reading", "hours")
                ).random(rng)
                val prompt = "In “let $letter be the $thing, in $unit,” which values make sense for $letter?"
                val correct = "Any number of $unit greater than 0, including fractions and decimals"
                choices(
                    id, s, sk, d, k, prompt, "$letter > 0", correct,
                    listOf(
                        TaggedChoice(correct),
                        TaggedChoice("Only whole numbers of $unit", "count-only", "A measurement like this can be a fraction or decimal, such as 2.5 $unit."),
                        TaggedChoice("Any number, including negative numbers", "negatives", "A $thing cannot be negative."),
                        TaggedChoice("Only one specific number", "single-value", "The sentence allows many possible values.")
                    ),
                    "Think about the quantity: is it a count, or a measurement that can be split into parts?",
                    listOf("$letter measures a $thing.", "Measurements can be fractions or decimals.", "It must be greater than 0 to make sense."),
                    rng
                )
            }
            MasteryDifficulty.HARD -> {
                val (item, price, fee) = listOf(Triple("pen", 3, 2), Triple("notebook", 4, 5), Triple("ticket", 8, 6)).random(rng)
                val qty = rng.nextInt(3, 7)
                val prompt = "The total cost in dollars is ${qty}p + $fee, where p is the price of one $item. What does ${qty}p represent?"
                val correct = "The cost of $qty ${item}s, in dollars"
                choices(
                    id, s, sk, d, k, prompt, "${qty}p + $fee", correct,
                    listOf(
                        TaggedChoice(correct),
                        TaggedChoice("The price of one $item", "coefficient-ignored", "p alone is the price of one $item; ${qty}p is $qty of them."),
                        TaggedChoice("The number of ${item}s bought", "variable-as-count", "p is a price, so ${qty}p is a cost, not a count."),
                        TaggedChoice("The total cost", "part-as-whole", "The total cost is the whole expression ${qty}p + $fee.")
                    ),
                    "Read what the variable stands for, then what the coefficient does to it.",
                    listOf("p is the price of one $item.", "${qty}p means $qty times that price.", "So ${qty}p is the cost of $qty ${item}s; the + $fee is a separate fee."),
                    rng
                )
            }
        }
    }

    private fun writeExpressionStory(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val price = 5 + d.ordinal * 3 + rng.nextInt(0, 4)
        val coupon = rng.nextInt(2, 5)
        val prompt = "A fruit box costs \$$price, and you have a \$$coupon coupon. Write an expression for the cost of b boxes after using one coupon."
        val correct = "${price}b − $coupon"
        return choices(
            id, s, sk, d, k, prompt, correct, correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("${price}b + $coupon", "added-coupon", "A coupon decreases the cost, so you subtract $coupon."),
                TaggedChoice("$price − ${coupon}b", "swapped", "Each box costs \$$price, so the boxes contribute ${price}b."),
                TaggedChoice("$price + $coupon + b", "no-product", "The $price applies to each box: use the product ${price}b.")
            ),
            "Define the variable, then write the expression that matches the story.",
            listOf("Let b be the number of boxes.", "The boxes cost ${price}b dollars.", "After one coupon, the cost is ${price}b − $coupon."),
            rng
        )
    }

    private fun solveXPlusP(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val p = when (d) {
            MasteryDifficulty.BASIC -> 1.5
            MasteryDifficulty.MEDIUM -> 2.5
            MasteryDifficulty.HARD -> 3.25
        } + rng.nextInt(0, 6) * 0.25
        val x = when (d) {
            MasteryDifficulty.BASIC -> 2.5
            MasteryDifficulty.MEDIUM -> 4.5
            MasteryDifficulty.HARD -> 5.75
        } + rng.nextInt(0, 6) * 0.25
        val q = p + x
        val prompt = "A tank already holds ${trimDec(p)} L and ends up at ${trimDec(q)} L after you add some water. Solve x + ${trimDec(p)} = ${trimDec(q)} for the amount you added."
        val ans = trimDec(x)
        return numeric(
            id, s, sk, d, k, prompt, "x+${trimDec(p)}=${trimDec(q)}", ans, listOf(ans),
            "Undo addition by subtracting ${trimDec(p)} from both sides.",
            listOf("x + ${trimDec(p)} = ${trimDec(q)}.", "x = ${trimDec(q)} − ${trimDec(p)} = $ans.", "Check: $ans + ${trimDec(p)} = ${trimDec(q)}.")
        )
    }

    private fun solvePxEqualsQ(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val p = 2 + d.ordinal * 2 + rng.nextInt(0, 5)
        val xNum = 3 + rng.nextInt(0, 8)
        val xDen = 2
        val q = p * xNum
        val qDen = xDen
        val g = gcd(q, qDen)
        val qStr = if (qDen / g == 1) "${q / g}" else "${q / g}/${qDen / g}"
        val ansG = gcd(xNum, xDen)
        val ans = if (xDen / ansG == 1) "${xNum / ansG}" else "${xNum / ansG}/${xDen / ansG}"
        val prompt = "$p identical bags weigh $qStr kg together. Solve ${p}x = $qStr for the weight of one bag."
        return numeric(
            id, s, sk, d, k, prompt, "${p}x=$qStr", ans, listOf(ans),
            "Undo multiplication by dividing both sides by $p.",
            listOf("${p}x = $qStr.", "x = ($qStr) ÷ $p = $ans.", "Check: $p × $ans = $qStr.")
        )
    }

    private fun writeInequality(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        data class Ctx(val story: String, val v: String, val greater: Boolean)
        val c = when (d) {
            MasteryDifficulty.BASIC -> listOf(42, 48, 54).random(rng)
            MasteryDifficulty.MEDIUM -> listOf(12, 15, 18).random(rng)
            MasteryDifficulty.HARD -> listOf(20, 23, 50).random(rng)
        }
        val ctx = when (d) {
            MasteryDifficulty.BASIC -> listOf(
                Ctx("A ride requires you to be taller than $c inches. Write an inequality for a person’s height h.", "h", true),
                Ctx("A fish must be longer than $c centimeters to keep. Write an inequality for its length L.", "L", true)
            )
            MasteryDifficulty.MEDIUM -> listOf(
                Ctx("A team needs more than $c points to win. Write an inequality for the points p that win.", "p", true),
                Ctx("A kids’ menu is for children younger than $c years. Write an inequality for an age a that qualifies.", "a", false)
            )
            MasteryDifficulty.HARD -> listOf(
                Ctx("A bag must weigh less than $c kg. Write an inequality for the weight w.", "w", false),
                Ctx("A road’s speed must stay below $c miles per hour. Write an inequality for a legal speed s.", "s", false)
            )
        }.random(rng)
        val v = ctx.v
        val ineq = if (ctx.greater) "$v > $c" else "$v < $c"
        val wrong = if (ctx.greater) "$v < $c" else "$v > $c"
        val include = if (ctx.greater) "$v ≥ $c" else "$v ≤ $c"
        return choices(
            id, s, sk, d, k, ctx.story, ineq, ineq,
            listOf(
                TaggedChoice(ineq),
                TaggedChoice(wrong, "flipped", "Match 'more than' with > and 'less than' with <."),
                TaggedChoice(include, "inclusive", "The story says strictly more or less than $c, so $c itself is not included."),
                TaggedChoice("$v = $c", "equation", "A constraint like this is an inequality, not a single value.")
            ),
            "Translate the constraint into x > c or x < c.",
            listOf("Identify whether the story is 'more than' or 'less than.'", "Write the matching inequality: $ineq.", "The boundary value $c itself is not included."),
            rng
        )
    }
    private fun graphInequality(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val c = 1 + d.ordinal + rng.nextInt(0, 3)
        val less = rng.nextBoolean()
        val ineq = if (less) "x < $c" else "x > $c"
        val correct = if (less) {
            "An open circle at $c with an arrow to the left"
        } else {
            "An open circle at $c with an arrow to the right"
        }
        val prompt = "How do you graph $ineq on a number line?"
        return choices(
            id, s, sk, d, k, prompt, ineq, correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("A closed circle at $c with an arrow to the ${if (less) "left" else "right"}", "closed", "x = $c is not a solution of $ineq, so the circle is open."),
                TaggedChoice("An open circle at $c with an arrow to the ${if (less) "right" else "left"}", "wrong-way", "The arrow points toward the numbers that make $ineq true."),
                TaggedChoice("Only a point at $c", "one-point", "$ineq has infinitely many solutions, shown by an arrow.")
            ),
            "Use an open circle at the boundary and an arrow on the true side.",
            listOf("$c itself is not a solution.", "The solutions lie to the ${if (less) "left" else "right"} of $c.", "Draw an open circle at $c and an arrow that way."),
            rng
        )
    }

    private fun independentDependent(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        // (independent, dependent, situation)
        val (indep, dep, prompt) = when (d) {
            MasteryDifficulty.BASIC -> listOf(
                Triple("Time", "distance", "A bike travels at a constant speed, and you record the distance after different times."),
                Triple("Weeks", "plant height", "A plant grows steadily, and you measure its height each week."),
                Triple("Weeks", "money saved", "You save the same amount each week and track how much you have saved.")
            ).random(rng).let { (i, dp, p) -> Triple(i, dp, "$p Which variable is independent, and which is dependent?") }
            MasteryDifficulty.MEDIUM -> listOf(
                Triple("The number of tickets", "the total cost", "Each movie ticket costs the same amount. You find the total cost for different numbers of tickets."),
                Triple("Hours worked", "pay earned", "A worker earns the same hourly wage. You find the pay for different numbers of hours worked."),
                Triple("The number of guests", "the pizzas needed", "You order 1 pizza for every 3 guests and plan for different numbers of guests.")
            ).random(rng).let { (i, dp, p) -> Triple(i, dp, "$p Which variable is independent, and which is dependent?") }
            MasteryDifficulty.HARD -> listOf(
                Triple("Miles driven", "the fare", "A taxi fare depends on the miles driven: f = 2.5m + 3."),
                Triple("The number of notebooks", "the cost", "The cost c of n notebooks is c = 4n."),
                Triple("Minutes of practice", "the score", "A coach says a player’s score goes up with the minutes of practice: s = 2m + 40.")
            ).random(rng).let { (i, dp, p) -> Triple(i, dp, "$p Which variable is independent, and which is dependent?") }
        }
        val depCap = dep.replaceFirstChar { it.uppercase() }
        val indepLow = indep.replaceFirstChar { it.lowercase() }
        val correct = "$indep is independent; $dep is dependent"
        return choices(
            id, s, sk, d, k, prompt, "$dep depends on $indepLow", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("$depCap is independent; $indepLow is dependent", "swapped", "$depCap changes in response to $indepLow, so $dep is the dependent variable."),
                TaggedChoice("Both are independent", "both-in", "In this relationship, $dep depends on $indepLow."),
                TaggedChoice("Neither is a variable, because the rate stays the same", "no-vars", "Both quantities still change together even when the rate is constant.")
            ),
            "The independent variable is the input you choose; the dependent variable responds to it.",
            listOf("Ask: which quantity do you choose or change?", "$indep is the input, so it is independent.", "$depCap depends on it, so it is dependent."),
            rng
        )
    }

    private fun writeEquationTwoVars(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val rate = when (d) {
            MasteryDifficulty.BASIC -> listOf(10, 12, 15).random(rng)
            MasteryDifficulty.MEDIUM -> listOf(18, 20, 24, 30).random(rng)
            MasteryDifficulty.HARD -> listOf(45, 55, 65, 75).random(rng)
        }
        val prompt = "A printer makes $rate pages per minute. Write an equation for the number of pages p after m minutes."
        val correct = "p = ${rate}m"
        return choices(
            id, s, sk, d, k, prompt, correct, correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("m = ${rate}p", "swapped", "Pages depend on minutes: p is expressed in terms of m."),
                TaggedChoice("p = $rate + m", "added", "The rate multiplies the number of minutes, not adds to them."),
                TaggedChoice("p = $rate − m", "subtracted", "Each minute adds $rate pages, so p = ${rate}m.")
            ),
            "Write the dependent variable in terms of the independent variable using the rate.",
            listOf("m is independent (minutes).", "p depends on m at $rate pages each minute.", "The equation is p = ${rate}m."),
            rng
        )
    }

    private fun tableGraphRelate(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val rate = when (d) {
            MasteryDifficulty.BASIC -> listOf(10, 20, 30).random(rng)
            MasteryDifficulty.MEDIUM -> listOf(25, 35, 45).random(rng)
            MasteryDifficulty.HARD -> listOf(55, 65, 75).random(rng)
        }
        val t = 2 + d.ordinal + rng.nextInt(0, 3)
        val dist = rate * t
        val prompt = "The equation is d = ${rate}t. What is the distance when t = $t, and which ordered pair belongs on the graph?"
        val correct = "d = $dist; the point ($t, $dist)"
        return choices(
            id, s, sk, d, k, prompt, "d=${rate}t", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("d = $dist; the point ($dist, $t)", "swapped-pair", "If t is independent, it is the first coordinate: ($t, $dist)."),
                TaggedChoice("d = ${rate + t}; the point ($t, ${rate + t})", "added", "Substitute into d = ${rate}t: multiply, do not add."),
                TaggedChoice("d = $t; the point ($t, $t)", "ignored-rate", "The distance is the rate times the time, $rate × $t.")
            ),
            "A table, a graph, and the equation should agree on the same ordered pairs.",
            listOf("Substitute t = $t into d = ${rate}t.", "d = $dist.", "The graph includes the point ($t, $dist)."),
            rng
        )
    }

    private fun triangleArea(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val base = when (d) {
            MasteryDifficulty.BASIC -> 6
            MasteryDifficulty.MEDIUM -> 10
            MasteryDifficulty.HARD -> 15
        } + rng.nextInt(0, 7)
        val height = (base - 2).coerceAtLeast(2) + rng.nextInt(0, 4)
        // Exact: half of an odd product is a .5 (7 × 5 ÷ 2 = 17.5), never a truncated whole number.
        val area = MasteryNumberFormat.exact(base * height, 2)
        val prompt = "A right triangle has legs $base cm and $height cm. What is its area in square centimeters?"
        return numeric(
            id, s, sk, d, k, prompt, "A = (1/2)bh", area, listOf(area, "$area cm^2", MasteryNumberFormat.fraction(base * height, 2)),
            "The legs can be the base and height because they are perpendicular. Area is (1/2)bh.",
            listOf("Use area = (1/2) × base × height.", "(1/2) × $base × $height = $area.", "The area is $area square centimeters.")
        )
    }

    private fun composeDecompose(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val L = 8 + d.ordinal * 2 + rng.nextInt(0, 6)
        val W = 6 + d.ordinal + rng.nextInt(0, 4)
        val l = 3 + d.ordinal
        val w = 2 + d.ordinal
        val area = L * W - l * w
        val prompt = "An L-shaped patio is a $L by $W rectangle with a $l by $w rectangle removed from one corner. What is the area?"
        return numeric(
            id, s, sk, d, k, prompt, "A = LW − lw", "$area", listOf("$area"),
            "Subtract the missing rectangle from the completed rectangle.",
            listOf("Large rectangle: $L × $W = ${L * W}.", "Missing rectangle: $l × $w = ${l * w}.", "Area = ${L * W} − ${l * w} = $area.")
        )
    }

    private fun specialQuads(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val base = 8 + d.ordinal * 2 + rng.nextInt(0, 8)
        val height = 3 + d.ordinal + rng.nextInt(0, 5)
        val area = base * height
        val prompt = "A parallelogram has base $base m and perpendicular height $height m. What is its area?"
        return numeric(
            id, s, sk, d, k, prompt, "A = b × h", "$area", listOf("$area", "$area m^2"),
            "A parallelogram has the same area as a rectangle with that base and height.",
            listOf("Area = base × height.", "$base × $height = $area.", "The area is $area square meters.")
        )
    }

    private fun packUnitFractionCubes(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        // Edge counts (in small cubes) and the small cube's unit fraction side 1/u.
        val u = if (d == MasteryDifficulty.HARD) listOf(3, 4).random(rng) else 2
        val edges = when (d) {
            MasteryDifficulty.BASIC -> listOf(rng.nextInt(1, 4) * u, rng.nextInt(1, 3) * u, u)            // whole-unit edges
            MasteryDifficulty.MEDIUM -> listOf(rng.nextInt(1, 4) * u, rng.nextInt(1, 3) * u, 1)            // one edge is 1/2
            MasteryDifficulty.HARD -> listOf(rng.nextInt(1, 3) * u, rng.nextInt(1, u) + u, rng.nextInt(1, u)) // mixed fractional edges
        }
        val (cl, cw, ch) = Triple(edges[0], edges[1], edges[2])
        fun dim(c: Int) = fracText(c, u)
        val count = cl * cw * ch
        val cubeVol = u * u * u
        val volume = fracText(count, cubeVol)
        val prompt = "A box is ${dim(cl)} by ${dim(cw)} by ${dim(ch)} units. How many 1/$u-unit cubes fill it, and what is the volume in cubic units?"
        val correct = "$count cubes; volume $volume"
        val layer = cl * cw
        val wrongCount = (cl / u).coerceAtLeast(1) * (cw / u).coerceAtLeast(1) * ((ch / u).coerceAtLeast(1))
        return choices(
            id, s, sk, d, k, prompt, "$count cubes, V=$volume", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("$count cubes; volume $count", "forgot-small-volume", "Each small cube has volume 1/$cubeVol, so the volume is $count × 1/$cubeVol = $volume."),
                TaggedChoice("$layer cubes; volume ${fracText(layer, cubeVol)}", "one-layer", "That is only one layer. Multiply by the $ch layers that stack up the height."),
                TaggedChoice("$wrongCount cubes; volume $wrongCount", "whole-unit-cubes", "Count 1/$u-unit cubes, not whole-unit cubes: $u of them fit along each unit of length.")
            ),
            "Count the unit-fraction cubes along each edge, multiply, then multiply by one small cube’s volume. It matches l × w × h.",
            listOf(
                "$cl cubes fit along the length, $cw along the width, and $ch along the height.",
                "That is $cl × $cw × $ch = $count small cubes, each with volume 1/$cubeVol.",
                "$count × 1/$cubeVol = $volume, which matches ${dim(cl)} × ${dim(cw)} × ${dim(ch)}."
            ),
            rng
        )
    }

    private fun volumeFormulaFractional(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val lNum = 3
        val lDen = 2
        val w = 2 + rng.nextInt(0, 4)
        val hNum = 4
        val hDen = when (d) {
            MasteryDifficulty.BASIC -> 3
            MasteryDifficulty.MEDIUM -> 5
            MasteryDifficulty.HARD -> 6
        } + rng.nextInt(0, 3)
        val volNum = lNum * w * hNum
        val volDen = lDen * hDen
        val g = gcd(volNum, volDen)
        val ans = if (volDen / g == 1) "${volNum / g}" else "${volNum / g}/${volDen / g}"
        val prompt = "Find the volume of a right rectangular prism with edges $lNum/$lDen in, $w in, and $hNum/$hDen in."
        return numeric(
            id, s, sk, d, k, prompt, "V=lwh=$ans", ans, listOf(ans),
            "V = l × w × h works with fractional edges too.",
            listOf("V = ($lNum/$lDen) × $w × ($hNum/$hDen).", "Multiply the numerators and denominators.", "Simplify to $ans cubic inches.")
        )
    }

    private fun plotPolygon(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val x = 2 + d.ordinal + rng.nextInt(0, 4)
        val y = (2 + d.ordinal + rng.nextInt(0, 4)).let { if (it == x) it + 1 else it }
        val x0 = if (d == MasteryDifficulty.HARD) -rng.nextInt(1, 4) else rng.nextInt(0, 3)
        val y0 = if (d == MasteryDifficulty.BASIC) rng.nextInt(0, 3) else -rng.nextInt(0, 4)
        val prompt = "A triangle has vertices ($x0, $y0), (${x0 + x}, $y0), and ($x0, ${y0 + y}). What kind of triangle is it, and what are the leg lengths?"
        val correct = "A right triangle with legs $x and $y"
        return choices(
            id, s, sk, d, k, prompt, "legs $x and $y", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("A right triangle with legs ${x + 1} and ${y + 1}", "include-origin", "The horizontal leg runs from x = $x0 to x = ${x0 + x}, a length of $x."),
                TaggedChoice("An equilateral triangle with side $x", "equilateral", "Two sides are horizontal and vertical and have different lengths $x and $y."),
                TaggedChoice("A right triangle with hypotenuse $x and $y", "legs-hyp", "$x and $y are the perpendicular legs, not the hypotenuse.")
            ),
            "Plot the vertices and use shared coordinates to read horizontal and vertical side lengths.",
            listOf("The side from ($x0, $y0) to (${x0 + x}, $y0) is horizontal with length $x.", "The side from ($x0, $y0) to ($x0, ${y0 + y}) is vertical with length $y.", "Those legs meet at a right angle."),
            rng
        )
    }

    private fun sideLengthFromCoords(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val x = 2 + rng.nextInt(0, 6)
        val y1 = -1 - rng.nextInt(0, 4)
        val y2 = 3 + d.ordinal + rng.nextInt(0, 6)
        val length = abs(y2 - y1)
        val prompt = "A rectangle has vertices ($x, $y1), ($x, $y2), (${x + 4}, $y2), and (${x + 4}, $y1). What is the length of each vertical side?"
        return numeric(
            id, s, sk, d, k, prompt, "|$y2−($y1)|=$length", "$length", listOf("$length"),
            "A vertical side shares an x-coordinate, so its length is the absolute difference of the y-coordinates.",
            listOf("($x, $y1) and ($x, $y2) share x = $x.", "Length = |$y2 − ($y1)|.", "Each vertical side is $length units long.")
        )
    }

    private fun identifyNets(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        data class Solid(val name: String, val ask: String, val correct: String, val wrong: List<String>)
        val solid = when (d) {
            MasteryDifficulty.BASIC -> listOf(
                Solid("cube", "How many squares are in a net for a cube?", "6 squares", listOf("4 squares", "8 squares", "5 squares")),
                Solid("rectangular prism", "How many rectangles are in a net for a rectangular prism?", "6 rectangles", listOf("4 rectangles", "8 rectangles", "5 rectangles"))
            )
            MasteryDifficulty.MEDIUM -> listOf(
                Solid("triangular prism", "How many rectangles and triangles are in a net for a triangular prism?", "3 rectangles and 2 triangles", listOf("2 rectangles and 3 triangles", "3 rectangles and 3 triangles", "6 rectangles")),
                Solid("square pyramid", "What faces are in a net for a square pyramid?", "1 square and 4 triangles", listOf("2 squares and 4 triangles", "1 square and 3 triangles", "5 squares"))
            )
            MasteryDifficulty.HARD -> listOf(
                Solid("triangular pyramid", "How many triangular faces are in a net for a triangular pyramid (tetrahedron)?", "4 triangles", listOf("3 triangles", "5 triangles", "6 triangles")),
                Solid("pentagonal prism", "What faces are in a net for a pentagonal prism?", "2 pentagons and 5 rectangles", listOf("1 pentagon and 5 rectangles", "2 pentagons and 4 rectangles", "5 pentagons and 2 rectangles")),
                Solid("hexagonal pyramid", "What faces are in a net for a hexagonal pyramid?", "1 hexagon and 6 triangles", listOf("2 hexagons and 6 triangles", "1 hexagon and 5 triangles", "6 hexagons"))
            )
        }.random(rng)
        return choices(
            id, s, sk, d, k, solid.ask, "net faces", solid.correct,
            listOf(TaggedChoice(solid.correct)) + solid.wrong.mapIndexed { i, w ->
                TaggedChoice(w, "wrong-count-$i", "Count every face of the ${solid.name}. The net must include all of them, once each.")
            },
            "A net shows all the faces, flattened, in a foldable arrangement.",
            listOf("Name the solid and list its faces.", "A net includes each face once.", "A ${solid.name} has ${solid.correct}."),
            rng
        )
    }
    private fun surfaceAreaFromNet(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val side = 3 + d.ordinal + rng.nextInt(0, 6)
        val area = 6 * side * side
        val prompt = "A net of a cube has 6 square faces of side $side cm. What is the surface area?"
        return numeric(
            id, s, sk, d, k, prompt, "6×$side²=$area", "$area", listOf("$area", "$area cm^2"),
            "Add the areas of all faces in the net.",
            listOf("Each face has area $side × $side = ${side * side} cm².", "There are 6 faces.", "Surface area = 6 × ${side * side} = $area cm².")
        )
    }

    private fun statisticalVsNot(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val yes = "Yes, because you anticipate variability in the data"
        val no = "No, because it has a single definite answer and no anticipated variability"
        val (question, isStat) = when (d) {
            MasteryDifficulty.BASIC -> listOf(
                "How old are the students in my school?" to true,
                "How many letters are in my first name?" to false,
                "What are the favorite colors of students in my class?" to true
            )
            MasteryDifficulty.MEDIUM -> listOf(
                "How old am I?" to false,
                "How many hours do sixth graders sleep on school nights?" to true,
                "How many days are in March?" to false
            )
            MasteryDifficulty.HARD -> listOf(
                "What temperatures occur in this room over a month?" to true,
                "What was the high temperature in our town yesterday?" to false,
                "How much did the dogs at the shelter weigh this week?" to true
            )
        }.random(rng)
        val correct = if (isStat) yes else no
        val opposite = if (isStat) "No, because the question uses a number" else "Yes, because any question with a number is statistical"
        return choices(
            id, s, sk, d, k, "Is “$question” a statistical question? Why?", "variability?", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice(opposite, "number-equals-stat", "A statistical question is about anticipated variability, not merely about numbers."),
                TaggedChoice("Yes, but only if you already know the mean", "need-mean", "You can recognize a statistical question before you compute a summary."),
                TaggedChoice("It depends only on how many people you ask", "sample-size", "The key is whether the question anticipates variability, not only the sample size.")
            ),
            "A statistical question anticipates variability in the data.",
            listOf("Ask whether you expect a range of answers.", if (isStat) "You do, so the question is statistical." else "There is one definite answer, so it is not statistical.", correct + "."),
            rng
        )
    }
    private fun anticipateVariability(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        return when (d) {
            MasteryDifficulty.BASIC, MasteryDifficulty.MEDIUM -> {
                val bank = if (d == MasteryDifficulty.BASIC) listOf(
                    Triple("How many books did students in this class read last month?", "book counts", "students"),
                    Triple("How tall are the sixth graders at our school?", "heights", "students"),
                    Triple("How many pets do families on our street have?", "pet counts", "families")
                ) else listOf(
                    Triple("How long does it take students in our class to get to school?", "travel times", "students"),
                    Triple("How many hours of sleep did students get last night?", "amounts of sleep", "students"),
                    Triple("How much does a backpack weigh for students in our grade?", "backpack weights", "students")
                )
                val (q, what, who) = bank.random(rng)
                val prompt = "For “$q”, what variability would you anticipate?"
                val correct = "Different $who will give different $what"
                choices(
                    id, s, sk, d, k, prompt, "variability", correct,
                    listOf(
                        TaggedChoice(correct),
                        TaggedChoice("Every one of the $who will give the same answer", "no-variability", "A statistical question expects the answers to vary."),
                        TaggedChoice("There will be no data to collect", "no-data", "You would collect one answer from each of the $who."),
                        TaggedChoice("Only one answer is possible, so it is not statistical", "single-answer", "Many different answers are possible, which is what makes it statistical.")
                    ),
                    "Name the kind of variability you expect in the answers.",
                    listOf("The question is asked of many $who, not about one fact.", "Their $what will differ.", "You anticipate a collection of different values."),
                    rng
                )
            }
            MasteryDifficulty.HARD -> {
                val (stat, notStat) = listOf(
                    "How many minutes do students in my class spend on homework each night?" to "How many minutes did I spend on homework last night?",
                    "What are the heights of the trees in the park?" to "How tall is the tallest tree in the park?",
                    "How many text messages do students in our grade send in a day?" to "How many students are in our grade?"
                ).random(rng)
                val prompt = "Which question is a statistical question that anticipates variability?"
                choices(
                    id, s, sk, d, k, prompt, "anticipates variability", stat,
                    listOf(
                        TaggedChoice(stat),
                        TaggedChoice(notStat, "single-answer", "This has one definite answer, so it does not anticipate variability."),
                        TaggedChoice("What is 25 × 4?", "number-equals-stat", "A question with a number in it is not automatically statistical; this has one answer."),
                        TaggedChoice("What day of the week is today?", "fact", "This is a single fact, with no variability in the answers.")
                    ),
                    "A statistical question expects a range of different answers.",
                    listOf("Ask whether you expect different answers from different people or objects.", "Only one choice collects many varying values.", "That one is the statistical question."),
                    rng
                )
            }
        }
    }

    private fun centerSpreadShape(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val (context, unit) = listOf("quiz scores" to "points", "jump distances" to "inches", "reaction times" to "hundredths of a second").random(rng)
        val center = when (d) {
            MasteryDifficulty.BASIC -> listOf(40, 50, 60).random(rng)
            MasteryDifficulty.MEDIUM -> listOf(65, 75, 85).random(rng)
            MasteryDifficulty.HARD -> listOf(52, 68, 74).random(rng)
        }
        val r = if (d == MasteryDifficulty.BASIC) 5 else rng.nextInt(3, 7)
        val lo = center - r
        val hi = center + r
        // BASIC: symmetric; MEDIUM/HARD: tail to one side.
        val tail = when (d) {
            MasteryDifficulty.BASIC -> 0
            else -> if (rng.nextBoolean()) -1 else 1
        }
        val tailText = when (tail) { -1 -> ", with a small tail of lower values"; 1 -> ", with a small tail of higher values"; else -> ", and it falls off evenly on both sides" }
        val shape = when (tail) { -1 -> "skewed left"; 1 -> "skewed right"; else -> "roughly symmetric" }
        val wrongShape = when (tail) { -1 -> "skewed right"; 1 -> "skewed left"; else -> "skewed right" }
        val prompt = "A set of $context ($unit) is bunched between $lo and $hi, with a typical value near $center$tailText. Which description of center, spread, and shape is best?"
        val correct = "Center near $center, most values from $lo to $hi, $shape"
        return choices(
            id, s, sk, d, k, prompt, "center/spread/shape", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("Center near $center, most values from $lo to $hi, $wrongShape", "tail-direction", "The shape is named for the side the tail is on${if (tail == 0) "; here there is no tail" else ""}."),
                TaggedChoice("Center near $lo, most values from 0 to ${hi * 2}, $shape", "center-at-edge", "The typical value is near $center, and most values sit between $lo and $hi."),
                TaggedChoice("No center can be described, because the values vary", "vary-no-center", "A distribution can have both a center and a spread.")
            ),
            "Describe a typical center, the spread, and the overall shape.",
            listOf("The typical value is near $center.", "Most values sit between $lo and $hi.", "The shape is $shape."),
            rng
        )
    }

    private fun describeDistribution(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val base = rng.nextInt(15, 24)
        val cluster = when (d) {
            MasteryDifficulty.BASIC -> listOf(base - 1, base, base, base + 1, base + 1, base + 2)
            MasteryDifficulty.MEDIUM -> listOf(base - 2, base - 1, base - 1, base, base, base + 1)
            MasteryDifficulty.HARD -> listOf(base - 2, base - 1, base, base, base, base + 1, base + 1, base + 2)
        }
        val jump = rng.nextInt(8, 13)
        val outlier = when (d) {
            MasteryDifficulty.BASIC -> null
            MasteryDifficulty.MEDIUM -> base + jump
            MasteryDifficulty.HARD -> base - jump
        }
        val values = (cluster + listOfNotNull(outlier)).sorted()
        val prompt = "Daily high temperatures (°C) were ${values.joinToString(", ")}. Which description in context is best?"
        val correct = when {
            outlier == null -> "Typical highs are about $base°C and closely grouped, with no unusual days"
            outlier > base -> "Typical highs are about $base°C, closely grouped, with one unusually warm day of $outlier°C"
            else -> "Typical highs are about $base°C, closely grouped, with one unusually cold day of $outlier°C"
        }
        val extreme = outlier ?: values.last()
        return choices(
            id, s, sk, d, k, prompt, "temps in context", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("Every day was about $extreme°C", "extreme-as-typical", "Most days are near $base°C; $extreme°C is ${if (outlier == null) "just the edge of the group" else "a single unusual day"}."),
                TaggedChoice("The temperatures have no pattern", "no-pattern", "There is a tight cluster near $base°C${if (outlier == null) "" else " plus one unusual day"}."),
                TaggedChoice("The temperatures are spread evenly from ${values.first()} to ${values.last()}°C", "uniform", "Most values bunch near $base°C instead of spreading evenly.")
            ),
            "Describe the center, the spread, and any striking deviations in the language of the situation.",
            listOfNotNull("Most highs are near ${cluster.first()}–${cluster.last()}°C.", "The center is about $base°C.", outlier?.let { "$it°C is far from the rest, so call it out." }),
            rng
        )
    }

    private fun measureOfCenter(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val median = 12 + d.ordinal * 3 + rng.nextInt(0, 5)
        val useMean = d == MasteryDifficulty.HARD && rng.nextBoolean()
        val measure = if (useMean) "mean" else "median"
        val prompt = "The $measure of a class’s travel times is $median minutes. What does that number summarize?"
        val correct = "It is a one-number summary of all the travel times"
        return choices(
            id, s, sk, d, k, prompt, "$measure=$median", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("It is the amount of variation in the travel times", "variation", "A $measure is a measure of center, not of variation."),
                TaggedChoice("It is each student’s travel time", "all-values", "A measure of center is one number, not the full list."),
                TaggedChoice("It is the number of students in the class", "count", "The $measure is a typical time, in minutes, not a head count.")
            ),
            "A measure of center summarizes all of the values with a single number.",
            listOf("The $measure is a measure of center.", "It is one number that summarizes the data set.", "It does not, by itself, describe the spread."),
            rng
        )
    }

    private fun measureOfVariation(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val small = rng.nextInt(1, 4)
        val big = small + rng.nextInt(4, 9)
        val aIsBig = rng.nextBoolean()
        val (madA, madB) = if (aIsBig) big to small else small to big
        val more = if (aIsBig) "Team A" else "Team B"
        val less = if (aIsBig) "Team B" else "Team A"
        return when (d) {
            MasteryDifficulty.BASIC -> choices(
                id, s, sk, d, k, "Two teams have the same mean score, but Team A has MAD $madA and Team B has MAD $madB. What does that say?", "MAD $madA vs $madB",
                "$more’s scores vary more than $less’s",
                listOf(
                    TaggedChoice("$more’s scores vary more than $less’s"),
                    TaggedChoice("$more has the higher typical score", "mad-as-center", "The means are the same. MAD measures variation, not center."),
                    TaggedChoice("The teams have the same variability", "ignore-mad", "A MAD of $big is larger than a MAD of $small."),
                    TaggedChoice("$less’s scores vary more than $more’s", "reversed", "A larger MAD means more variation, and $more has the larger MAD.")
                ),
                "A measure of variation is one number that describes how spread out the values are.",
                listOf("The means match.", "MAD $big is larger than MAD $small.", "$more’s scores are more spread out."),
                rng
            )
            MasteryDifficulty.MEDIUM -> choices(
                id, s, sk, d, k, "Two classes have the same median test score. Class A has IQR ${madA * 2} and Class B has IQR ${madB * 2}. Which statement is true?", "IQR",
                "The middle half of ${more.replace("Team", "Class")}’s scores is more spread out",
                listOf(
                    TaggedChoice("The middle half of ${more.replace("Team", "Class")}’s scores is more spread out"),
                    TaggedChoice("${more.replace("Team", "Class")} has a higher median score", "iqr-as-center", "The medians are the same. IQR measures spread."),
                    TaggedChoice("IQR ${big * 2} means ${big * 2} students took the test", "iqr-as-count", "IQR is a distance between quartiles, in points, not a head count."),
                    TaggedChoice("The middle half of ${less.replace("Team", "Class")}’s scores is more spread out", "reversed", "The larger IQR belongs to ${more.replace("Team", "Class")}.")
                ),
                "IQR = Q3 − Q1 measures the spread of the middle half of the data.",
                listOf("The medians match.", "IQR ${big * 2} is larger than IQR ${small * 2}.", "So the middle half of ${more.replace("Team", "Class")}’s scores is more spread out."),
                rng
            )
            MasteryDifficulty.HARD -> {
                val meanA = rng.nextInt(60, 75)
                val meanB = meanA + rng.nextInt(5, 15)
                val correct = "Team B scores higher on average, and $more’s scores vary more"
                choices(
                    id, s, sk, d, k, "Team A: mean $meanA, MAD $madA. Team B: mean $meanB, MAD $madB. Which statement is true?", "mean and MAD",
                    correct,
                    listOf(
                        TaggedChoice(correct),
                        TaggedChoice("Team B scores higher on average, and $less’s scores vary more", "reversed", "A larger MAD means more variation; $more has the larger MAD."),
                        TaggedChoice("Team A scores higher on average, because ${if (madA > madB) "its MAD is larger" else "its mean is listed first"}", "mad-as-center", "Compare the means for center: $meanB is greater than $meanA."),
                        TaggedChoice("The MADs show which team has more players", "mad-as-count", "MAD is the average distance from the mean, not a count.")
                    ),
                    "Use the mean to compare centers and the MAD to compare variation.",
                    listOf("Center: Team B’s mean $meanB is greater than $meanA.", "Variation: MAD $big is greater than MAD $small.", correct + "."),
                    rng
                )
            }
        }
    }

    private fun dotPlots(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val target = 4 + rng.nextInt(0, 6)
        val stack = 2 + rng.nextInt(1, 5)
        val extras = when (d) {
            MasteryDifficulty.BASIC -> listOf(target - 2, target - 1, target + 3)
            MasteryDifficulty.MEDIUM -> listOf(target - 2, target - 1, target - 1, target + 1, target + 3)
            MasteryDifficulty.HARD -> listOf(target - 3, target - 2, target - 1, target + 1, target + 1, target + 2, target + 4)
        }
        val values = (List(stack) { target } + extras).sorted()
        return when (d) {
            MasteryDifficulty.HARD -> {
                val above = values.count { it > target }
                numeric(
                    id, s, sk, d, k,
                    "The wait times ${values.joinToString(", ")} minutes are shown on a dot plot. How many dots are to the right of $target?",
                    "$above dots right of $target", "$above", listOf("$above"),
                    "Each observation is one dot. Count the dots at values greater than $target.",
                    listOf("Values greater than $target: ${values.filter { it > target }.joinToString(", ")}.", "Each is one dot.", "There are $above dots to the right of $target.")
                )
            }
            else -> numeric(
                id, s, sk, d, k,
                "The wait times ${values.joinToString(", ")} minutes will be shown on a dot plot. How many dots should be stacked at $target?",
                "$stack dots at $target", "$stack", listOf("$stack"),
                "A dot plot stacks one dot for each observation at that value.",
                listOf("The value $target appears $stack times in the list.", "Place $stack dots in a stack at $target.", "The other values get their own stacks.")
            )
        }
    }

    private fun histograms(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val count = 5 + d.ordinal * 2 + rng.nextInt(0, 4)
        val decade = listOf(60, 70, 80, 90).filter { it != count }.random(rng)
        val prompt = "Scores from 0 to 100 are grouped in intervals of 10. If $count students scored in the ${decade}s, how is that shown on a histogram?"
        val correct = "A bar of height $count over the ${decade}s interval"
        return choices(
            id, s, sk, d, k, prompt, "bar height $count", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("A single dot at $decade", "dot-plot", "A histogram uses bar height for the count in an interval, not one dot per interval."),
                TaggedChoice("A bar of height $decade over the interval $count", "swapped", "The bar’s height is the count $count, not the score $decade."),
                TaggedChoice("$count separate bars in the ${decade}s", "one-per-student", "All $count scores in that interval belong in one bar.")
            ),
            "A histogram’s bar height shows how many observations fall in the interval.",
            listOf("The ${decade}s is one numerical interval.", "Its bar height is the count $count.", "Neighboring bars touch because the axis is a number line."),
            rng
        )
    }

    private fun boxPlots(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val min = rng.nextInt(2, 6)
        val q1 = min + rng.nextInt(1, 4)
        val med = q1 + rng.nextInt(1, 4)
        val q3 = med + rng.nextInt(2, 4) + d.ordinal
        val max = q3 + rng.nextInt(2, 6) + d.ordinal
        val prompt = "A data set has minimum $min, first quartile $q1, median $med, third quartile $q3, and maximum $max. Which description of its box plot is correct?"
        val correct = "The box goes from $q1 to $q3 with a line at $med, and whiskers to $min and $max"
        return choices(
            id, s, sk, d, k, prompt, "five-number summary", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("The box goes from $min to $max with a line at $med", "box-is-range", "The box runs from the first quartile to the third quartile, not from min to max."),
                TaggedChoice("The box goes from $q1 to $q3 with a line at $min", "line-at-min", "The line inside the box marks the median, $med."),
                TaggedChoice("There are no whiskers on a box plot", "no-whiskers", "The whiskers reach the minimum and maximum in this five-number display.")
            ),
            "A box plot uses the minimum, quartiles, median, and maximum.",
            listOf("The box is from Q1 = $q1 to Q3 = $q3.", "The line in the box is the median $med.", "Whiskers reach $min and $max."),
            rng
        )
    }

    private fun reportObservations(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val extra = rng.nextInt(0, 5)
        val values = when (d) {
            MasteryDifficulty.BASIC -> listOf(7, 7, 8, 8, 8, 9)
            MasteryDifficulty.MEDIUM -> listOf(6, 7, 7, 7, 8, 8, 9, 10)
            MasteryDifficulty.HARD -> listOf(5, 5, 6, 6, 6, 7, 8, 8, 9, 11)
        } + List(extra) { 6 + d.ordinal + it }
        val prompt = "The recorded times ${values.joinToString(", ")} hours were collected from a group. How many observations are there?"
        val n = values.size
        return numeric(
            id, s, sk, d, k, prompt, "n=$n", "$n", listOf("$n"),
            "Repeated values still count as separate observations.",
            listOf("Count every recorded time, including repeats.", "There are $n numbers in the list.", "The number of observations is $n.")
        )
    }

    private fun attributeUnits(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        data class Ctx(val values: String, val attr: String, val unit: String, val method: String, val wrongAttr: String)
        val bank = when (d) {
            MasteryDifficulty.BASIC -> listOf(
                Ctx("32, 28, 31, 30", "Midday temperature", "°C", "read from a thermometer", "Air pressure in kilopascals"),
                Ctx("142, 150, 147, 139", "Student height", "cm", "measured with a tape measure", "Student weight in kilograms")
            )
            MasteryDifficulty.MEDIUM -> listOf(
                Ctx("12.4, 11.9, 13.1, 12.7", "100-meter run time", "seconds", "timed with a stopwatch", "Distance run in meters"),
                Ctx("4.2, 5.0, 3.8, 4.6", "Backpack mass", "kg", "weighed on a bathroom scale", "Number of books in each backpack")
            )
            MasteryDifficulty.HARD -> listOf(
                Ctx("18, 22, 25, 19", "Plant height after 3 weeks", "cm", "measured from the soil to the top leaf", "Number of leaves on each plant"),
                Ctx("35, 41, 38, 44", "Daily rainfall", "mm", "collected in a rain gauge", "Number of rainy days")
            )
        }
        val c = bank.random(rng)
        val prompt = "A data set is ${c.values}. The teacher says each value is a ${c.attr.lowercase()} in ${c.unit}, ${c.method}. How should you describe the attribute?"
        val correct = "${c.attr} in ${c.unit}, ${c.method}"
        return choices(
            id, s, sk, d, k, prompt, "attribute + units", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("The numbers ${c.values}, with no units", "no-units", "A summary should name the attribute, how it was measured, and the units."),
                TaggedChoice(c.wrongAttr, "wrong-attr", "The teacher said each value is a ${c.attr.lowercase()} in ${c.unit}."),
                TaggedChoice("${c.attr}, but the unit cannot be known", "units-unknown", "The unit was given: ${c.unit}.")
            ),
            "Name the attribute, how it was measured, and the units.",
            listOf("The attribute is ${c.attr.lowercase()}.", "It was ${c.method}.", "The unit is ${c.unit}."),
            rng
        )
    }

    private fun centerAndVariability(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val m = rng.nextInt(10, 20)
        val cluster = when (d) {
            MasteryDifficulty.BASIC -> listOf(m - 2, m - 1, m, m, m + 1, m + 2)
            MasteryDifficulty.MEDIUM -> listOf(m - 2, m - 1, m, m, m + 1)
            MasteryDifficulty.HARD -> listOf(m - 3, m - 1, m - 1, m, m, m + 1, m + 2)
        }
        val outlier = when (d) {
            MasteryDifficulty.BASIC -> null
            MasteryDifficulty.MEDIUM -> m + rng.nextInt(20, 30)
            MasteryDifficulty.HARD -> if (rng.nextBoolean()) m + rng.nextInt(20, 30) else (m - rng.nextInt(7, 9)).coerceAtLeast(1)
        }
        val values = (cluster + listOfNotNull(outlier)).sorted()
        val med = medianText(values)
        val iqr = iqrText(values)
        val prompt = "Walking times in minutes are ${values.joinToString(", ")}. The median is $med and the IQR is $iqr. Which summary in context is best?"
        val correct = when {
            outlier == null -> "Walks typically took about $med minutes with little spread and no unusual walks"
            outlier > m -> "Walks typically took about $med minutes with little spread, except one much longer $outlier-minute walk"
            else -> "Walks typically took about $med minutes with little spread, except one much shorter $outlier-minute walk"
        }
        val extreme = outlier ?: values.last()
        return choices(
            id, s, sk, d, k, prompt, "median $med, IQR $iqr", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("Every walk took about $extreme minutes", "outlier-only", "Most walks are near $med minutes; $extreme is not typical."),
                TaggedChoice("The IQR of $iqr means $iqr people walked", "iqr-as-count", "IQR is a measure of spread, in minutes, not a head count."),
                TaggedChoice("There is no overall pattern in the times", "no-pattern", "Most times cluster near $med minutes.")
            ),
            "Give a center, a measure of variability, the overall pattern, and any striking deviations, in context.",
            listOfNotNull("The median walk is $med minutes.", "An IQR of $iqr minutes shows a tight middle spread.", outlier?.let { "$it minutes is a striking deviation." }),
            rng
        )
    }

    private fun chooseMeasure(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        return when (d) {
            MasteryDifficulty.BASIC -> {
                val (thing, outlierText) = listOf(
                    "House prices in a neighborhood" to "one extremely expensive house",
                    "Weekly allowances in a class" to "one student who gets far more than everyone else",
                    "Commute times for a group of workers" to "one worker with a very long commute"
                ).random(rng)
                val correct = "The median, because the mean would be pulled toward the extreme value"
                choices(
                    id, s, sk, d, k, "$thing are mostly close together, with $outlierText. Which measure of center might you prefer, and why?", "median vs mean", correct,
                    listOf(
                        TaggedChoice(correct),
                        TaggedChoice("The mean, because an extreme value should define the typical value", "mean-pulled", "One extreme value pulls the mean, so the median often better describes a typical value."),
                        TaggedChoice("Neither measure can be used when values vary", "no-measure", "Variation is expected; you still choose a center that fits the shape."),
                        TaggedChoice("The IQR, because it is a measure of center", "iqr-center", "IQR measures variability, not center.")
                    ),
                    "Let the shape and the context help you choose a measure, and explain the choice.",
                    listOf("Most values are close together.", "One extreme value would pull the mean.", "The median better describes a typical value here."),
                    rng
                )
            }
            MasteryDifficulty.MEDIUM -> {
                val thing = listOf("Test scores in a class", "Heights of players on a team", "Daily temperatures in a week").random(rng)
                val correct = "The mean, because the data are roughly symmetric with no outliers, so it uses every value fairly"
                choices(
                    id, s, sk, d, k, "$thing form a roughly symmetric distribution with no outliers. Which measure of center works well, and why?", "symmetric", correct,
                    listOf(
                        TaggedChoice(correct),
                        TaggedChoice("The median, because the mean can never be used", "median-always", "With symmetric data and no outliers, the mean and median are close, and the mean is a fine choice."),
                        TaggedChoice("The range, because it shows the typical value", "range-center", "The range is a measure of spread, not center."),
                        TaggedChoice("The largest value, because it is the most important", "max-center", "A measure of center describes a typical value, not the largest.")
                    ),
                    "For symmetric data without outliers, the mean is a good summary of center.",
                    listOf("The distribution is roughly symmetric.", "There are no outliers to pull the mean.", "The mean works well and uses every value."),
                    rng
                )
            }
            MasteryDifficulty.HARD -> {
                val thing = listOf("Hours of video games played per week", "Number of songs on students’ phones", "Minutes spent waiting for a bus").random(rng)
                val correct = "Median and IQR, because the outlier would distort the mean and MAD"
                choices(
                    id, s, sk, d, k, "$thing are mostly clustered, but the data are skewed with one extreme value. Which pair of measures best describes center and spread?", "median & IQR", correct,
                    listOf(
                        TaggedChoice(correct),
                        TaggedChoice("Mean and MAD, because they use every value, including the outlier", "mean-mad-skewed", "Because they use every value, the mean and MAD are pulled by the outlier."),
                        TaggedChoice("Median and MAD, because any two measures can be mixed", "mixed-pair", "Pair the median with the IQR; the MAD is measured from the mean."),
                        TaggedChoice("Mean and IQR, because the IQR ignores the outlier", "half-fix", "The mean would still be pulled by the outlier.")
                    ),
                    "For skewed data or outliers, use the median with the IQR. For symmetric data, the mean with the MAD.",
                    listOf("The data are skewed with an extreme value.", "The median and IQR resist extreme values.", "Use the median for center and the IQR for spread."),
                    rng
                )
            }
        }
    }

    private fun fracText(num: Int, den: Int): String {
        val g = gcd(num, den)
        val n = num / g
        val dd = den / g
        return if (dd == 1) "$n" else "$n/$dd"
    }

    /** Decimal form of num/den when it terminates within 3 places (e.g. 3/2 -> "1.5"), else null. */
    private fun decimalAlias(num: Int, den: Int): String? {
        val g = gcd(num, den)
        var r = den / g
        while (r % 2 == 0) r /= 2
        while (r % 5 == 0) r /= 5
        if (r != 1 || den / g == 1) return null
        val text = trimDec(num.toDouble() / den)
        return if (abs(text.toDouble() - num.toDouble() / den) < 1e-9) text else null
    }

    private fun medianOf(sorted: List<Int>): Double {
        val n = sorted.size
        return if (n % 2 == 1) sorted[n / 2].toDouble() else (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0
    }

    private fun medianText(values: List<Int>): String = trimDec(medianOf(values.sorted()))

    private fun iqrText(values: List<Int>): String {
        val v = values.sorted()
        val half = v.size / 2
        val lower = v.take(half)
        val upper = v.takeLast(half)
        return trimDec(medianOf(upper) - medianOf(lower))
    }

    private fun choices(
        id: String,
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        prompt: String,
        formula: String,
        correct: String,
        tagged: List<TaggedChoice>,
        hint: String,
        steps: List<String>,
        rng: Random
    ): MathProblem {
        val unique = tagged
            .filter { it.misconceptionId == null || it.answer.trim() != correct.trim() }
            .distinctBy { it.answer.trim() }
        val shuffled = unique.shuffled(rng)
        return MathProblem(
            id = id,
            tier = standard.tier,
            topicTag = "[${standard.code}] ${subSkill.title}",
            prompt = prompt,
            formulaDisplay = formula,
            inputType = ProblemInputType.CHOICE,
            options = shuffled.map { it.answer },
            correctAnswer = correct,
            hint = if (kind == MasteryItemKind.GUIDED || kind == MasteryItemKind.PRACTICE) hint else "",
            solutionSteps = steps,
            complexity = complexity(difficulty),
            masteryMeta = MasteryProblemMeta(
                standardCode = standard.code,
                subSkillId = subSkill.id,
                difficulty = difficulty,
                itemKind = kind,
                hintsAllowed = kind == MasteryItemKind.GUIDED || kind == MasteryItemKind.PRACTICE,
                taggedChoices = shuffled,
                skillTitle = subSkill.title,
                stepLabel = MasteryTargetedProblems.defaultStepLabel(kind, difficulty)
            )
        )
    }

    private fun numeric(
        id: String,
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        prompt: String,
        formula: String,
        correct: String,
        aliases: List<String>,
        hint: String,
        steps: List<String>
    ): MathProblem = PreSubmitCopy.sanitized(MathProblem(
        id = id,
        tier = standard.tier,
        topicTag = "[${standard.code}] ${subSkill.title}",
        prompt = GeneratorGuards.promptWithAnswerFormat(prompt, correct),
        formulaDisplay = formula,
        inputType = ProblemInputType.NUMERIC,
        correctAnswer = correct,
        acceptedAliases = aliases.distinct(),
        hint = if (kind == MasteryItemKind.GUIDED || kind == MasteryItemKind.PRACTICE) hint else "",
        solutionSteps = steps,
        complexity = complexity(difficulty),
        masteryMeta = MasteryProblemMeta(
            standardCode = standard.code,
            subSkillId = subSkill.id,
            difficulty = difficulty,
            itemKind = kind,
            hintsAllowed = kind == MasteryItemKind.GUIDED || kind == MasteryItemKind.PRACTICE,
            skillTitle = subSkill.title,
            stepLabel = MasteryTargetedProblems.defaultStepLabel(kind, difficulty)
        )
    ))

    private fun complexity(difficulty: MasteryDifficulty): ProblemComplexity = when (difficulty) {
        MasteryDifficulty.BASIC -> ProblemComplexity.STANDARD
        MasteryDifficulty.MEDIUM -> ProblemComplexity.MULTI_STEP
        MasteryDifficulty.HARD -> ProblemComplexity.SYNTHESIS
    }

    private fun gcd(a: Int, b: Int): Int {
        var x = abs(a)
        var y = abs(b)
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return x.coerceAtLeast(1)
    }

    private fun powInt(base: Int, exp: Int): Int {
        var v = 1
        repeat(exp) { v *= base }
        return v
    }

    private fun trimDec(value: Double): String {
        val rounded = (value * 1000.0).roundToInt() / 1000.0
        return if (abs(rounded - rounded.roundToInt()) < 1e-9) {
            rounded.roundToInt().toString()
        } else {
            String.format(java.util.Locale.US, "%.3f", rounded).trimEnd('0').trimEnd('.')
        }
    }
}
