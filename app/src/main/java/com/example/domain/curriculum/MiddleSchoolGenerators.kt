package com.example.domain.curriculum

import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemInputType
import kotlin.random.Random

object MiddleSchoolGenerators {

    fun generate(tier: MathTier, variant: Int, rng: Random, id: String): MathProblem = when (tier) {
        MathTier.GRADE_6_CCSSM -> genGrade6(variant, rng, id)
        MathTier.GRADE_7_CCSSM -> genGrade7(variant, rng, id)
        MathTier.GRADE_8_CCSSM -> genGrade8(variant, rng, id)
        else -> genGrade6(variant, rng, id)
    }

    // Tier 1: Grade 6 CCSSM (6.RP, 6.NS, 6.EE, 6.G, 6.SP)
    private fun genGrade6(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 5)) {
            0 -> { // 6.RP: Ratios, unit rates & percents
                val k = rng.nextInt(3, 8)
                val p = rng.nextInt(2, 7)
                val q = rng.nextInt(3, 9)
                val denom = q * k
                val ans = p * k
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_6_CCSSM,
                    topicTag = "[6.RP] Ratios & Unit Rates",
                    prompt = "Find the missing quantity x that keeps the ratio equivalent.",
                    formulaDisplay = "$p : $q  =  x : $denom",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$ans",
                    hint = "Compare $denom to $q to find the constant multiplier k, then multiply $p by k.",
                    solutionSteps = listOf(
                        "Scale factor k = $denom ÷ $q = $k.",
                        "Multiply the numerator part by $k: x = $p × $k = $ans."
                    )
                )
            }
            1 -> { // 6.NS: Fraction division & signed numbers
                val a = rng.nextInt(2, 6)
                val b = rng.nextInt(3, 8)
                val factor = rng.nextInt(2, 5)
                val num1 = a * factor
                val c = factor * rng.nextInt(1, 4)
                // (num1 / b) ÷ (a / b) = factor
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_6_CCSSM,
                    topicTag = "[6.NS] Rational Fraction Division",
                    prompt = "Divide the fractions and enter the exact value.",
                    formulaDisplay = "($num1 / $b) ÷ ($a / $b)  [also note: |−$c| = $c]",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$factor",
                    hint = "Multiply by the reciprocal of the second fraction: ($num1/$b) × ($b/$a).",
                    solutionSteps = listOf(
                        "Invert the divisor: ($num1 / $b) × ($b / $a).",
                        "Cancel $b and divide: $num1 ÷ $a = $factor."
                    )
                )
            }
            2 -> { // 6.EE: Expressions & one-step equations
                val a = rng.nextInt(3, 9)
                val x = rng.nextInt(4, 15)
                val b = rng.nextInt(5, 19)
                val rhs = a * x + b
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_6_CCSSM,
                    topicTag = "[6.EE] Expressions & Equations",
                    prompt = "Use inverse operations to solve for x.",
                    formulaDisplay = "${a}x + $b = $rhs",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$x",
                    hint = "Subtract $b from $rhs first, then divide by $a.",
                    solutionSteps = listOf(
                        "Subtract $b from both sides: ${a}x = ${rhs - b}.",
                        "Divide by $a: x = ${rhs - b} ÷ $a = $x."
                    )
                )
            }
            3 -> { // 6.G: Polygon area & prism volume
                val base = rng.nextInt(4, 12) * 2
                val height = rng.nextInt(5, 13)
                val area = (base * height) / 2
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_6_CCSSM,
                    topicTag = "[6.G] Triangle Area & Geometry",
                    prompt = "Find the area of a triangle with base $base cm and height $height cm.",
                    formulaDisplay = "A = ½ · b · h   (b = $base, h = $height)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$area",
                    hint = "Multiply base × height, then divide by 2.",
                    solutionSteps = listOf(
                        "Compute b × h = $base × $height = ${base * height}.",
                        "Take half: A = ${base * height} ÷ 2 = $area cm²."
                    )
                )
            }
            else -> { // 6.SP: Mean, median & IQR
                val shift = rng.nextInt(4, 15)
                val d = listOf(shift, shift + 2, shift + 4, shift + 6, shift + 8, shift + 10, shift + 12)
                // Q1 = shift + 2, Q3 = shift + 10 -> IQR = 8
                val iqr = 8
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_6_CCSSM,
                    topicTag = "[6.SP] Variability & IQR",
                    prompt = "Find the interquartile range (IQR = Q₃ − Q₁) of the ordered dataset.",
                    formulaDisplay = "Data: {${d.joinToString(", ")}}",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$iqr",
                    hint = "Exclude the median (${d[3]}); find the median of the lower 3 values (Q₁) and upper 3 values (Q₃).",
                    solutionSteps = listOf(
                        "Lower half {${d[0]}, ${d[1]}, ${d[2]}} has Q₁ = ${d[1]}.",
                        "Upper half {${d[4]}, ${d[5]}, ${d[6]}} has Q₃ = ${d[5]}.",
                        "IQR = Q₃ − Q₁ = ${d[5]} − ${d[1]} = $iqr."
                    )
                )
            }
        }
    }

    // Tier 2: Grade 7 CCSSM (7.RP, 7.NS, 7.EE, 7.G, 7.SP)
    private fun genGrade7(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 5)) {
            0 -> { // 7.RP: Proportional constant & markup
                val k = rng.nextInt(3, 9)
                val x1 = rng.nextInt(2, 6)
                val y1 = k * x1
                val x2 = rng.nextInt(7, 13)
                val y2 = k * x2
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_7_CCSSM,
                    topicTag = "[7.RP] Proportional Constants",
                    prompt = "Quantity y is proportional to x (y = kx). If y = $y1 when x = $x1, find y when x = $x2.",
                    formulaDisplay = "k = $y1 / $x1  ⇒  y($x2) = ?",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$y2",
                    hint = "First compute the constant of proportionality k = y / x.",
                    solutionSteps = listOf(
                        "Find constant k = $y1 ÷ $x1 = $k.",
                        "Compute y = $k × $x2 = $y2."
                    )
                )
            }
            1 -> { // 7.NS: Signed rational arithmetic
                val a = -rng.nextInt(3, 10)
                val b = rng.nextInt(2, 7)
                val c = -rng.nextInt(2, 8)
                val ans = a * b - c
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_7_CCSSM,
                    topicTag = "[7.NS] Rational Number Arithmetic",
                    prompt = "Evaluate the signed rational expression.",
                    formulaDisplay = "($a) × $b − ($c)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$ans",
                    hint = "Multiply ($a) × $b first, and remember subtracting a negative adds a positive.",
                    solutionSteps = listOf(
                        "Multiply: ($a) × $b = ${a * b}.",
                        "Subtract $c: ${a * b} + ${-c} = $ans."
                    )
                )
            }
            2 -> { // 7.EE: Two-step equations & parentheses
                val a = rng.nextInt(2, 6)
                val x = rng.nextInt(3, 11)
                val c = rng.nextInt(2, 8)
                val rhs = a * (x - c)
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_7_CCSSM,
                    topicTag = "[7.EE] Two-Step Linear Equations",
                    prompt = "Solve for x.",
                    formulaDisplay = "$a(x − $c) = $rhs",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$x",
                    hint = "Divide both sides by $a first, then add $c.",
                    solutionSteps = listOf(
                        "Divide by $a: x − $c = ${rhs / a}.",
                        "Add $c: x = ${rhs / a} + $c = $x."
                    )
                )
            }
            3 -> { // 7.G: Supplementary angles & circle geometry
                val a = rng.nextInt(2, 5)
                val x = rng.nextInt(15, 35)
                val b = 180 - (a + 1) * x
                val angle1 = a * x + b
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_7_CCSSM,
                    topicTag = "[7.G] Supplementary Angle Geometry",
                    prompt = "Two supplementary angles measure (${a}x + $b)° and x°. Find x.",
                    formulaDisplay = "(${a}x + $b) + x = 180°",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$x",
                    hint = "Supplementary angles sum to 180°. Combine like terms in x first.",
                    solutionSteps = listOf(
                        "Combine terms: ${a + 1}x + ($b) = 180.",
                        "Isolate x: ${a + 1}x = ${180 - b} ⇒ x = $x (giving angles ${angle1}° and $x°)."
                    )
                )
            }
            else -> { // 7.SP: Compound probability
                val red = rng.nextInt(2, 5)
                val blue = rng.nextInt(2, 6)
                val total = red + blue
                // Two independent draws with replacement: P(both red) = (red/total)^2 = num/den
                val num = red * red
                val den = total * total
                val frac = (num.toDouble() / den.toDouble())
                val rounded = ((frac * 1000.0).toInt() / 1000.0)
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_7_CCSSM,
                    topicTag = "[7.SP] Compound Probability",
                    prompt = "A bag has $red red and $blue blue tokens. One is drawn, replaced, and drawn again. Enter P(both red) as a fraction a/b.",
                    formulaDisplay = "P(R, R) = ($red / $total) × ($red / $total)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$num/$den",
                    acceptedAliases = listOf(String.format(java.util.Locale.US, "%.4f", frac), "$rounded"),
                    hint = "With replacement, the two draws are independent: multiply P(red) × P(red).",
                    solutionSteps = listOf(
                        "Total tokens = $red + $blue = $total, so P(red) = $red/$total.",
                        "Multiply independent probabilities: ($red/$total)² = $num/$den."
                    )
                )
            }
        }
    }

    // Tier 3: Grade 8 CCSSM (8.NS, 8.EE, 8.F, 8.G, 8.SP)
    private fun genGrade8(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 5)) {
            0 -> { // 8.NS: Irrational square root bounding
                val n = rng.nextInt(3, 11)
                val target = n * n + rng.nextInt(2, 2 * n)
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_8_CCSSM,
                    topicTag = "[8.NS] Irrational Root Bounds",
                    prompt = "Find the largest integer k such that k < √$target.",
                    formulaDisplay = "k < √$target < k + 1",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$n",
                    hint = "Compare $target against consecutive perfect squares n² and (n + 1)².",
                    solutionSteps = listOf(
                        "Note $n² = ${n * n} and ${n + 1}² = ${(n + 1) * (n + 1)}.",
                        "Since ${n * n} < $target < ${(n + 1) * (n + 1)}, we have $n < √$target < ${n + 1}, so k = $n."
                    )
                )
            }
            1 -> { // 8.EE: 2x2 Linear Systems & Exponents
                val x = rng.nextInt(2, 8)
                val y = rng.nextInt(1, 7)
                val sum = x + y
                val diff = x - y
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_8_CCSSM,
                    topicTag = "[8.EE] Simultaneous Linear System",
                    prompt = "Solve the 2×2 system and enter the value of x.",
                    formulaDisplay = "x + y = $sum\nx − y = $diff",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$x",
                    hint = "Add both equations together to eliminate y immediately.",
                    solutionSteps = listOf(
                        "Add the equations: (x + y) + (x − y) = $sum + ($diff).",
                        "Simplify: 2x = ${sum + diff} ⇒ x = $x (and y = $y)."
                    )
                )
            }
            2 -> { // 8.F: Linear function comparison & slope
                val m = rng.nextInt(2, 7)
                val b = rng.nextInt(1, 10)
                val x1 = rng.nextInt(1, 4)
                val x2 = x1 + rng.nextInt(2, 5)
                val y1 = m * x1 + b
                val y2 = m * x2 + b
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_8_CCSSM,
                    topicTag = "[8.F] Linear Function Rate of Change",
                    prompt = "A linear function passes through ($x1, $y1) and ($x2, $y2). Find its rate of change (slope m).",
                    formulaDisplay = "m = (y₂ − y₁) / (x₂ − x₁)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$m",
                    hint = "Divide the change in y by the change in x.",
                    solutionSteps = listOf(
                        "Δy = $y2 − $y1 = ${y2 - y1},  Δx = $x2 − $x1 = ${x2 - x1}.",
                        "Slope m = ${y2 - y1} ÷ ${x2 - x1} = $m."
                    )
                )
            }
            3 -> { // 8.G: Pythagorean theorem & 3D volume
                val triples = listOf(
                    Triple(3, 4, 5),
                    Triple(5, 12, 13),
                    Triple(6, 8, 10),
                    Triple(8, 15, 17),
                    Triple(9, 12, 15)
                )
                val k = rng.nextInt(1, 3)
                val base = triples.random(rng)
                val a = base.first * k
                val b = base.second * k
                val c = base.third * k
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_8_CCSSM,
                    topicTag = "[8.G] Pythagorean Theorem",
                    prompt = "Find the hypotenuse c of a right triangle with legs a = $a and b = $b.",
                    formulaDisplay = "a² + b² = c²   (a = $a, b = $b)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$c",
                    hint = "Compute √($a² + $b²).",
                    solutionSteps = listOf(
                        "Square both legs: $a² + $b² = ${a * a} + ${b * b} = ${c * c}.",
                        "Take the positive square root: c = √${c * c} = $c."
                    )
                )
            }
            else -> { // 8.SP: Line of best fit bivariate prediction
                val m = rng.nextInt(2, 6)
                val b = rng.nextInt(4, 15)
                val x = rng.nextInt(5, 12)
                val y = m * x + b
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_8_CCSSM,
                    topicTag = "[8.SP] Bivariate Scatter Trend Line",
                    prompt = "A scatter plot trend line is modeled by y = ${m}x + $b. Predict y when x = $x.",
                    formulaDisplay = "ŷ = ${m}($x) + $b",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$y",
                    hint = "Substitute x = $x into the line of best fit equation.",
                    solutionSteps = listOf(
                        "Multiply slope by x: $m × $x = ${m * x}.",
                        "Add intercept $b: ŷ = ${m * x} + $b = $y."
                    )
                )
            }
        }
    }
}
