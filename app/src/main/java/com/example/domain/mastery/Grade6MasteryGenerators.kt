package com.example.domain.mastery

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
            MasteryDifficulty.BASIC -> Triple(1, 2, 8)
            MasteryDifficulty.MEDIUM -> Triple(2, 3, 6)
            MasteryDifficulty.HARD -> Triple(3, 4, 8)
        }.let { (n, den, divDen) ->
            val nAdj = if (rng.nextBoolean() && d != MasteryDifficulty.BASIC) n + 1 else n
            Triple(nAdj, den, divDen)
        }
        val howMany = a * c / b
        val prompt = "What does ($a/$b) ÷ (1/$c) mean, and what is the quotient?"
        val correct = "How many 1/$c pieces fit into $a/$b; the quotient is $howMany"
        return choices(
            id, s, sk, d, k, prompt, "$a/$b ÷ 1/$c = $howMany", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("How many $a/$b pieces fit into 1/$c; the quotient is ${c} / ${a * c / b}", "flipped-order", "The first fraction is the amount you start with, not the size of each piece."),
                TaggedChoice("Add the fractions to get ${(a + 1)}/${b + c}", "added-fractions", "Division is not adding numerators and denominators."),
                TaggedChoice("The quotient is always smaller, so it is 1/${howMany}", "smaller-always", "Dividing by a unit fraction less than 1 makes a larger quotient.")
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
        val contexts = listOf(
            Triple("A thermometer uses 0 for the freezing point of water.", "The temperature at which water freezes", "There is no weather"),
            Triple("A bank account shows 0.", "No money owed and no money saved", "The account does not exist"),
            Triple("A hiking map uses 0 for sea level.", "The height of the sea’s surface", "The mountain does not exist")
        )
        val (setup, correct, trap) = contexts[d.ordinal % contexts.size]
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
            listOf("Identify the situation.", "Name the reference point that was called 0.", "The meaning of 0 is: $correct."),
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
        val x = -1
        val yNum = when (d) {
            MasteryDifficulty.BASIC -> 1
            MasteryDifficulty.MEDIUM -> 3
            MasteryDifficulty.HARD -> 5
        }
        val yDen = 2
        val prompt = "How do you plot the point ($x, $yNum/$yDen) starting from the origin?"
        val correct = "Move ${-x} unit left and ${yNum.toDouble() / yDen} units up"
        return choices(
            id, s, sk, d, k, prompt, "($x, $yNum/$yDen)", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("Move ${-x} unit right and ${yNum.toDouble() / yDen} units up", "x-sign", "A negative x-coordinate is to the left of the origin."),
                TaggedChoice("Move ${-x} unit left and ${yNum.toDouble() / yDen} units down", "y-sign", "A positive y-coordinate is up, not down."),
                TaggedChoice("Move $yNum units left and $x units up", "swapped", "Plot x first, then y, using the given signs.")
            ),
            "From the origin, move x first (left if negative) and then y (up if positive).",
            listOf("x = $x means ${-x} unit left.", "y = $yNum/$yDen = ${yNum.toDouble() / yDen} means that many units up.", "Plot the point there."),
            rng
        )
    }

    private fun inequalityPosition(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val larger = when (d) {
            MasteryDifficulty.BASIC -> -1
            MasteryDifficulty.MEDIUM -> -3
            MasteryDifficulty.HARD -> -2
        }
        val smaller = larger - (2 + d.ordinal)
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
            MasteryDifficulty.BASIC -> -3
            MasteryDifficulty.MEDIUM -> -1
            MasteryDifficulty.HARD -> 0
        }
        val cold = warm - (3 + d.ordinal)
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
        val largeDebt = smallDebt + 10 + d.ordinal * 5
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
            MasteryDifficulty.BASIC -> 4
            MasteryDifficulty.MEDIUM -> 7
            MasteryDifficulty.HARD -> 12
        }
        val b = a + 3
        val prompt = "Write an expression for \"$b more than the product of $a and n.\""
        val correct = "${a}n + $b"
        return choices(
            id, s, sk, d, k, prompt, correct, correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("${a}n − $b", "minus", "'More than' means addition, not subtraction."),
                TaggedChoice("$a + $b n", "wrong-product", "The product of $a and n is ${a}n, and then you add $b."),
                TaggedChoice("$b n + $a", "swapped", "The product uses $a, and $b is the amount added.")
            ),
            "The product of $a and n is ${a}n. Then add $b.",
            listOf("Product of $a and n: ${a}n.", "Add $b more.", "The expression is ${a}n + $b."),
            rng
        )
    }

    private fun expressionParts(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val coef = 2 + d.ordinal
        val a = 8
        val b = 7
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
        val sValNum = 1
        val sValDen = rng.nextInt(2, 7)
        val prompt = "A cube has side length s = $sValNum/$sValDen. Use A = 6s^2 to find the surface area."
        val areaNum = 6 * sValNum * sValNum
        val areaDen = sValDen * sValDen
        val g = gcd(areaNum, areaDen)
        val ans = if (areaDen / g == 1) "${areaNum / g}" else "${areaNum / g}/${areaDen / g}"
        return numeric(
            id, s, sk, d, k, prompt, "A=6($sValNum/$sValDen)^2=$ans", ans, listOf(ans, "1.5"),
            "Substitute, evaluate the exponent, then multiply.",
            listOf("A = 6($sValNum/$sValDen)^2.", "($sValNum/$sValDen)^2 = $sValNum/$areaDen.", "6 × that value is $ans.")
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
        val count = 3 + d.ordinal
        val prompt = "Write " + (List(count) { "y" }.joinToString(" + ")) + " as a single term."
        val correct = "${count}y"
        return choices(
            id, s, sk, d, k, prompt, correct, correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("$count + y", "added-to-letter", "The terms are all y, so you add the coefficients to get ${count}y."),
                TaggedChoice("y^$count", "exponent", "Repeated addition of y is a coefficient, not an exponent."),
                TaggedChoice("${count}y^$count", "both", "There are $count copies of y, not y raised to $count.")
            ),
            "Like terms add by combining coefficients.",
            listOf("There are $count terms of y.", "The coefficients add to $count.", "The equivalent expression is ${count}y."),
            rng
        )
    }

    private fun identifyEquivalent(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val a = 2 + d.ordinal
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
        val prompt = "Are 3x and x + 3 equivalent? Test x = 0 and x = 2."
        val correct = "No; they disagree at x = 0 (and also at x = 2)"
        return choices(
            id, s, sk, d, k, prompt, "3x vs x+3", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("Yes; they both equal 3 when x = 1, so they are equivalent", "one-hit", "Agreement at one value is not enough. They already disagree at x = 0."),
                TaggedChoice("Yes; both expressions use x and 3", "looks-like", "The operations are different, and substitution shows they are not equivalent."),
                TaggedChoice("You cannot tell from only two values", "cant-tell", "A single disagreement is already a counterexample.")
            ),
            "A counterexample proves two expressions are not equivalent.",
            listOf("At x = 0, 3x = 0 and x + 3 = 3.", "The values disagree, so the expressions are not equivalent.", "x = 2 also disagrees (6 versus 5)."),
            rng
        )
    }

    private fun substitutionTruth(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val p = 3 + d.ordinal
        val x = 5
        val q = x + p
        val decoy = x + 3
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
            MasteryDifficulty.BASIC -> 5
            MasteryDifficulty.MEDIUM -> 6
            MasteryDifficulty.HARD -> 8
        }
        val set = listOf(1, 3, c, c + 2)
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
        val prompt = "In “let n be the number of sandwiches you buy,” what can n represent?"
        val correct = "A whole-number count of sandwiches in the allowed set"
        return choices(
            id, s, sk, d, k, prompt, "n = count", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("The price of one sandwich only", "price", "The sentence defines n as a count, not a price."),
                TaggedChoice("Any real length in meters", "length", "n stands for a number of sandwiches, a count."),
                TaggedChoice("A different quantity in each sentence of the problem", "switching", "The same letter should keep the same meaning in one problem.")
            ),
            "A variable stands for an unknown, or any number in a stated set, with a steady meaning.",
            listOf("Read what the sentence lets n stand for.", "n is a count of sandwiches.", "It can be any whole number in the allowed set."),
            rng
        )
    }

    private fun writeExpressionStory(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val price = 6 + d.ordinal * 2
        val coupon = 3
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
            id, s, sk, d, k, prompt, "${p}x=$qStr", ans, listOf(ans, "2.5"),
            "Undo multiplication by dividing both sides by $p.",
            listOf("${p}x = $qStr.", "x = ($qStr) ÷ $p = $ans.", "Check: $p × $ans = $qStr.")
        )
    }

    private fun writeInequality(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val c = when (d) {
            MasteryDifficulty.BASIC -> 48
            MasteryDifficulty.MEDIUM -> 12
            MasteryDifficulty.HARD -> 20
        }
        val (context, ineq) = if (d == MasteryDifficulty.HARD) {
            "A bag must weigh less than $c kg. Write an inequality for the weight w." to "w < $c"
        } else {
            "A ride requires you to be taller than $c inches. Write an inequality for a person’s height h." to "h > $c"
        }
        val wrong = if (ineq.contains(">")) "h < $c" else "w > $c"
        val include = if (ineq.contains(">")) "h ≥ $c" else "w ≤ $c"
        return choices(
            id, s, sk, d, k, context, ineq, ineq,
            listOf(
                TaggedChoice(ineq),
                TaggedChoice(wrong, "flipped", "Match 'more than' with > and 'less than' with <."),
                TaggedChoice(include, "inclusive", "The standard forms here are strict: x > c or x < c. 'Taller than' or 'less than' does not include the boundary."),
                TaggedChoice("h = $c", "equation", "A constraint like this is an inequality, not a single value.")
            ),
            "Translate the constraint into x > c or x < c.",
            listOf("Identify whether the story is 'more than' or 'less than.'", "Write the matching inequality.", "The boundary value itself is not included."),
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
        val prompt = "A bike travels at a constant speed, and you record distance after different times. Which variable is independent, and which is dependent?"
        val correct = "Time is independent; distance is dependent"
        return choices(
            id, s, sk, d, k, prompt, "d depends on t", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("Distance is independent; time is dependent", "swapped", "Distance changes in response to the time that has passed."),
                TaggedChoice("Both are independent", "both-in", "In this relationship, distance depends on time."),
                TaggedChoice("Neither is a variable, because speed is constant", "no-vars", "Time and distance still change together even when speed is constant.")
            ),
            "The independent variable is the input; the dependent variable responds to it.",
            listOf("You record distance after chosen times.", "Time is the input, so it is independent.", "Distance depends on time."),
            rng
        )
    }

    private fun writeEquationTwoVars(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val rate = when (d) {
            MasteryDifficulty.BASIC -> 12
            MasteryDifficulty.MEDIUM -> 20
            MasteryDifficulty.HARD -> 65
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
            MasteryDifficulty.BASIC -> 20
            MasteryDifficulty.MEDIUM -> 35
            MasteryDifficulty.HARD -> 65
        }
        val t = 2 + d.ordinal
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
        val area = base * height / 2
        val prompt = "A right triangle has legs $base cm and $height cm. What is its area?"
        return numeric(
            id, s, sk, d, k, prompt, "(1/2)×$base×$height=$area", "$area", listOf("$area", "$area cm^2"),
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
            id, s, sk, d, k, prompt, "$L×$W−$l×$w=$area", "$area", listOf("$area"),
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
            id, s, sk, d, k, prompt, "$base×$height=$area", "$area", listOf("$area", "$area m^2"),
            "A parallelogram has the same area as a rectangle with that base and height.",
            listOf("Area = base × height.", "$base × $height = $area.", "The area is $area square meters.")
        )
    }

    private fun packUnitFractionCubes(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val length = 2
        val width = 1
        val heightNum = 1
        val heightDen = 2
        val small = 2
        val countL = length * small
        val countW = width * small
        val countH = heightNum
        val count = countL * countW * countH
        val volume = length * width * heightNum / heightDen
        val prompt = "A box is $length by $width by $heightNum/$heightDen units. How many 1/$small-unit cubes fill it, and what is the volume?"
        val correct = "$count cubes; volume $volume"
        return choices(
            id, s, sk, d, k, prompt, "$count cubes, V=$volume", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("$count cubes; volume $count", "forgot-small-volume", "Each small cube has volume 1/8, so the volume is $count × 1/8 = $volume."),
                TaggedChoice("${count / 2} cubes; volume $volume", "undercount", "Count how many 1/2-unit cubes fit along each edge, then multiply."),
                TaggedChoice("$count cubes; volume ${length * width}", "ignored-height", "Include the height $heightNum/$heightDen when you compute the volume.")
            ),
            "Count the unit-fraction cubes, then multiply by the small cube’s volume; it matches lwh.",
            listOf("$countL cubes fit along the length, $countW along the width, and $countH along the height.", "That is $count small cubes of volume 1/8 each.", "$count × 1/8 = $volume, which matches $length × $width × $heightNum/$heightDen."),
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
        val x = 3 + d.ordinal
        val y = 4 + d.ordinal
        val prompt = "A triangle has vertices (1, 1), (${1 + x}, 1), and (1, ${1 + y}). What kind of triangle is it, and what are the leg lengths?"
        val correct = "A right triangle with legs $x and $y"
        return choices(
            id, s, sk, d, k, prompt, "legs $x and $y", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("A right triangle with legs ${x + 1} and ${y + 1}", "include-origin", "The horizontal leg runs from x = 1 to x = ${1 + x}, a length of $x."),
                TaggedChoice("An equilateral triangle with side $x", "equilateral", "Two sides are horizontal and vertical and have different lengths $x and $y."),
                TaggedChoice("A right triangle with hypotenuse $x and $y", "legs-hyp", "$x and $y are the perpendicular legs, not the hypotenuse.")
            ),
            "Plot the vertices and use shared coordinates to read horizontal and vertical side lengths.",
            listOf("The side from (1, 1) to (${1 + x}, 1) is horizontal with length $x.", "The side from (1, 1) to (1, ${1 + y}) is vertical with length $y.", "Those legs meet at a right angle."),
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
        val prompt = when (d) {
            MasteryDifficulty.BASIC -> "How many squares are in a net for a cube?"
            MasteryDifficulty.MEDIUM -> "How many rectangles and triangles are in a net for a triangular prism?"
            MasteryDifficulty.HARD -> "How many triangular faces are in a net for a triangular pyramid (tetrahedron)?"
        }
        val correct = when (d) {
            MasteryDifficulty.BASIC -> "6 squares"
            MasteryDifficulty.MEDIUM -> "3 rectangles and 2 triangles"
            MasteryDifficulty.HARD -> "4 triangles"
        }
        val distractors = when (d) {
            MasteryDifficulty.BASIC -> listOf("4 squares", "8 squares", "5 squares")
            MasteryDifficulty.MEDIUM -> listOf("2 rectangles and 3 triangles", "3 rectangles and 3 triangles", "6 rectangles")
            MasteryDifficulty.HARD -> listOf("3 triangles", "5 triangles", "4 rectangles")
        }
        return choices(
            id, s, sk, d, k, prompt, "net faces", correct,
            listOf(TaggedChoice(correct)) + distractors.mapIndexed { i, t ->
                TaggedChoice(t, "wrong-count-$i", "Count every face of the solid. The net must include all of them, once each.")
            },
            "A net shows all the faces, flattened, in a foldable arrangement.",
            listOf("Name the solid and list its faces.", "A net includes each face once.", "The correct face count is $correct."),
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
        val prompt = when (d) {
            MasteryDifficulty.BASIC -> "Is “How old are the students in my school?” a statistical question? Why?"
            MasteryDifficulty.MEDIUM -> "Is “How old am I?” a statistical question? Why?"
            MasteryDifficulty.HARD -> "Is “What temperatures occur in this room over a month?” a statistical question? Why?"
        }
        val correct = when (d) {
            MasteryDifficulty.BASIC, MasteryDifficulty.HARD ->
                "Yes, because you anticipate variability in the data"
            MasteryDifficulty.MEDIUM ->
                "No, because it has a single definite answer and no anticipated variability"
        }
        val opposite = if (correct.startsWith("Yes")) {
            "No, because the question uses a number"
        } else {
            "Yes, because any question with a number is statistical"
        }
        return choices(
            id, s, sk, d, k, prompt, "variability?", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice(opposite, "number-equals-stat", "A statistical question is about anticipated variability, not merely about numbers."),
                TaggedChoice("Yes, but only if you already know the mean", "need-mean", "You can recognize a statistical question before you compute a summary."),
                TaggedChoice("It depends only on how many people you ask", "sample-size", "The key is whether the question anticipates variability, not only the sample size.")
            ),
            "A statistical question anticipates variability in the data.",
            listOf("Ask whether you expect a range of answers.", "If you do, the question is statistical.", correct),
            rng
        )
    }

    private fun anticipateVariability(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val prompt = "For “How many books did students in this class read last month?”, what variability would you anticipate?"
        val correct = "Different students will have different book counts"
        return choices(
            id, s, sk, d, k, prompt, "variable counts", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("Every student will have read the same number of books", "no-variability", "A statistical question anticipates that the counts will vary."),
                TaggedChoice("There will be no data to collect", "no-data", "You would collect a count from each student."),
                TaggedChoice("The only possible answer is 0", "zero-only", "Some students may have read 0 books, but others may have read more.")
            ),
            "Name the kind of variability you expect in the answers.",
            listOf("The question is about many students, not one fact.", "Reading habits differ.", "You anticipate a collection of different counts."),
            rng
        )
    }

    private fun centerSpreadShape(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val prompt = "A set of quiz scores is bunched between 80 and 90, with a typical score near 85, and a small tail of lower scores. Which description of center, spread, and shape is best?"
        val correct = "Center near 85, tight spread around 80–90, slightly left-skewed"
        return choices(
            id, s, sk, d, k, prompt, "center/spread/shape", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("Center near 80, wide spread from 0 to 100, symmetric", "mismatch", "The scores are bunched from 80 to 90 with a typical value near 85 and a left tail."),
                TaggedChoice("No center can be described, because the scores vary", "vary-no-center", "A distribution can have both a center and a spread."),
                TaggedChoice("The shape is uniform from 80 to 90 with no tail", "no-tail", "The problem mentions a small tail of lower scores.")
            ),
            "Describe a typical center, the spread, and the overall shape.",
            listOf("The typical score is near 85.", "Most values sit between 80 and 90.", "A tail of lower scores makes the shape slightly left-skewed."),
            rng
        )
    }

    private fun describeDistribution(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val prompt = "Daily high temperatures (°C) are 18, 19, 19, 20, 20, 21, 29. Which description in context is best?"
        val correct = "Typical highs are about 20°C, closely grouped, with one unusually warm day of 29°C"
        return choices(
            id, s, sk, d, k, prompt, "temps in context", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("Every day was 29°C", "outlier-as-all", "29°C is a striking high; most days are near 20°C."),
                TaggedChoice("The temperatures have no pattern", "no-pattern", "There is a tight cluster near 20°C plus one high deviation."),
                TaggedChoice("The center is 18°C and the days are spread uniformly from 18 to 29", "uniform", "Six of the seven values sit from 18 to 21, not uniformly out to 29.")
            ),
            "Describe center, spread, and striking deviations in the language of the situation.",
            listOf("Most highs are near 19–21°C.", "The center is about 20°C.", "29°C is an unusually warm day."),
            rng
        )
    }

    private fun measureOfCenter(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val median = 12 + d.ordinal * 3
        val prompt = "The median of a class’s travel times is $median minutes. What does that number summarize?"
        val correct = "It is a one-number summary of all the travel times"
        return choices(
            id, s, sk, d, k, prompt, "median=$median", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("It is the amount of variation in the travel times", "variation", "A median is a measure of center, not of variation."),
                TaggedChoice("It is each student’s travel time", "all-values", "A measure of center is one number, not the full list."),
                TaggedChoice("It is the number of students in the class", "count", "The median is a typical time, in minutes, not a head count.")
            ),
            "A measure of center summarizes all of the values with a single number.",
            listOf("The median is a measure of center.", "It is one number that summarizes the data set.", "It does not, by itself, describe the spread."),
            rng
        )
    }

    private fun measureOfVariation(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val prompt = "Two teams have the same mean score, but Team A has MAD 2 and Team B has MAD 9. What does that say?"
        val correct = "Team B’s scores vary more than Team A’s"
        return choices(
            id, s, sk, d, k, prompt, "MAD 2 vs 9", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("Team A has the higher typical score", "mad-as-center", "The means are the same. MAD measures variation, not center."),
                TaggedChoice("The teams have the same variability", "ignore-mad", "A MAD of 9 is much larger than a MAD of 2."),
                TaggedChoice("Team B must have a larger mean", "force-mean", "The problem says the means are the same.")
            ),
            "A measure of variation is a single number describing how the values vary.",
            listOf("The centers (means) match.", "MAD 9 is larger than MAD 2.", "Team B’s scores are more spread out."),
            rng
        )
    }

    private fun dotPlots(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val target = 4 + rng.nextInt(0, 6)
        val stack = 2 + rng.nextInt(1, 5)
        val extras = listOf(target - 2, target - 1, target + 3).map { it.coerceAtLeast(1) }
        val values = (List(stack) { target } + extras + extras.take(1)).sorted()
        val prompt = "The wait times ${values.joinToString(", ")} minutes will be shown on a dot plot. How many dots should be stacked at $target?"
        return numeric(
            id, s, sk, d, k, prompt, "$stack dots at $target", "$stack", listOf("$stack"),
            "A dot plot stacks a dot for each observation at that value.",
            listOf("The value $target appears $stack times in the list.", "Place $stack dots in a stack at $target.", "The other values get their own stacks.")
        )
    }

    private fun histograms(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val count = 5 + d.ordinal * 2
        val prompt = "Scores from 0 to 100 are grouped in intervals of 10. If $count students scored in the 80s, how is that shown on a histogram?"
        val correct = "A bar of height $count over the 80s interval"
        return choices(
            id, s, sk, d, k, prompt, "bar height $count", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("A single dot at 80", "dot-plot", "A histogram uses bar height for the count in an interval, not one dot per interval."),
                TaggedChoice("A bar of height 80 over the interval $count", "swapped", "The bar’s height is the count $count, not the score 80."),
                TaggedChoice("$count separate bars in the 80s", "one-per-student", "All $count scores in that interval belong in one bar.")
            ),
            "A histogram’s bar height shows how many observations fall in the interval.",
            listOf("The 80s is one numerical interval.", "Its bar height is the count $count.", "Neighboring bars touch because the axis is a number line."),
            rng
        )
    }

    private fun boxPlots(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val min = 4
        val q1 = 6
        val med = 8
        val q3 = 11 + d.ordinal
        val max = 15 + d.ordinal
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
        val prompt = "A data set is 32, 28, 31, 30. The teacher says they are midday temperatures from a shaded thermometer in °C. How should you describe the attribute?"
        val correct = "Midday temperature in °C, measured with a shaded thermometer"
        return choices(
            id, s, sk, d, k, prompt, "attribute + units", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("The numbers 32, 28, 31, 30, with no units", "no-units", "A summary should name the attribute, how it was measured, and the units."),
                TaggedChoice("Air pressure in kilopascals", "wrong-attr", "The teacher said these are midday temperatures in °C."),
                TaggedChoice("Midday temperature, but the unit cannot be known", "units-unknown", "The unit was given: degrees Celsius.")
            ),
            "Name the attribute, the measurement method if known, and the units.",
            listOf("The attribute is midday temperature.", "It was measured with a shaded thermometer.", "The unit is °C."),
            rng
        )
    }

    private fun centerAndVariability(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val prompt = "Walking times in minutes are 10, 11, 12, 12, 13, 40. The median is 12 and the IQR is 2. Which summary in context is best?"
        val correct = "Walks typically took 12 minutes with little spread, except one much longer 40-minute walk"
        return choices(
            id, s, sk, d, k, prompt, "median 12, IQR 2", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("Every walk took 40 minutes", "outlier-only", "40 minutes is a striking deviation; the typical walk is 12 minutes."),
                TaggedChoice("The IQR of 2 means two people walked", "iqr-as-count", "IQR is a measure of variability, in minutes, not a head count."),
                TaggedChoice("There is no overall pattern in the times", "no-pattern", "Most times cluster near 12 minutes, with one striking deviation.")
            ),
            "Give a center, a variability measure, the overall pattern, and striking deviations, in context.",
            listOf("The median walk is 12 minutes.", "An IQR of 2 minutes shows a tight middle spread.", "40 minutes is a striking longer walk."),
            rng
        )
    }

    private fun chooseMeasure(s: MasteryStandard, sk: MasterySubSkill, d: MasteryDifficulty, k: MasteryItemKind, rng: Random, id: String): MathProblem {
        val prompt = "House prices in a neighborhood are mostly close together, with one extremely expensive house. Which measure of center might you prefer, and why?"
        val correct = "The median, because the mean would be pulled up by the expensive house"
        return choices(
            id, s, sk, d, k, prompt, "median vs mean", correct,
            listOf(
                TaggedChoice(correct),
                TaggedChoice("The mean, because an outlier should always define the typical price", "mean-pulled", "A single expensive house pulls the mean up, so the median often better describes a typical home."),
                TaggedChoice("Neither measure can be used when values vary", "no-measure", "Variation is expected; you still choose a center that fits the shape and context."),
                TaggedChoice("The IQR, because it is a measure of center", "iqr-center", "IQR is a measure of variability, not of center.")
            ),
            "Let the shape and the context help you choose a measure, and explain the choice.",
            listOf("The distribution is clustered with one striking high value.", "The mean would be pulled up.", "The median better describes a typical price here."),
            rng
        )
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
        val unique = tagged.distinctBy { it.answer }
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
    ): MathProblem = MathProblem(
        id = id,
        tier = standard.tier,
        topicTag = "[${standard.code}] ${subSkill.title}",
        prompt = prompt,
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
    )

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
