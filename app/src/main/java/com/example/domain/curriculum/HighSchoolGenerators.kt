package com.example.domain.curriculum

import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemInputType
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

object HighSchoolGenerators {

    fun generate(
        tier: MathTier,
        track: HighSchoolTrack,
        variant: Int,
        rng: Random,
        id: String
    ): MathProblem = when (track) {
        HighSchoolTrack.CCSSM_TRADITIONAL -> when (tier) {
            MathTier.GRADE_9_HS -> genCcssmAlgebra1(variant, rng, id)
            MathTier.GRADE_10_HS -> genCcssmGeometry(variant, rng, id)
            MathTier.GRADE_11_HS -> genCcssmAlgebra2(variant, rng, id)
            else -> genCcssmAlgebra1(variant, rng, id)
        }
        HighSchoolTrack.IB_MATHEMATICS -> when (tier) {
            MathTier.GRADE_9_HS -> genIbGrade9(variant, rng, id)
            MathTier.GRADE_10_HS -> genIbGrade10(variant, rng, id)
            MathTier.GRADE_11_HS -> genIbGrade11(variant, rng, id)
            else -> genIbGrade9(variant, rng, id)
        }
    }

    // CCSSM Grade 9: Algebra I
    private fun genCcssmAlgebra1(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 4)) {
            0 -> { // HSA-SSE: Factoring & vertex minimum
                val r1 = rng.nextInt(1, 5)
                val r2 = r1 + rng.nextInt(2, 6)
                val b = -(r1 + r2)
                val c = r1 * r2
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_9_HS,
                    topicTag = "[HSA-SSE] Quadratic Factoring",
                    prompt = "Find the larger root x of the quadratic equation.",
                    formulaDisplay = "x² − ${r1 + r2}x + $c = 0",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$r2",
                    hint = "Find two numbers multiplying to $c and summing to ${r1 + r2}.",
                    solutionSteps = listOf(
                        "Factor as (x − $r1)(x − $r2) = 0 (since $r1 + $r2 = ${-b} and $r1·$r2 = $c).",
                        "Roots are x = $r1 and x = $r2; the larger root is $r2."
                    )
                )
            }
            1 -> { // HSA-REI: Weighted linear system
                val x = rng.nextInt(2, 7)
                val y = rng.nextInt(2, 7)
                val c1 = 2 * x + y
                val c2 = x + 3 * y
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_9_HS,
                    topicTag = "[HSA-REI] Linear System Elimination",
                    prompt = "Solve the system of equations and enter the value of y.",
                    formulaDisplay = "2x + y = $c1\nx + 3y = $c2",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$y",
                    hint = "Multiply the second equation by 2 and subtract the first equation to eliminate x.",
                    solutionSteps = listOf(
                        "Double Eq. (2): 2x + 6y = ${2 * c2}.",
                        "Subtract Eq. (1): 5y = ${2 * c2 - c1} ⇒ y = $y (and x = $x)."
                    )
                )
            }
            2 -> { // HSF-LE: Exponential growth model
                val p0 = rng.nextInt(3, 10) * 10
                val base = rng.nextInt(2, 4)
                val t = rng.nextInt(2, 5)
                var pow = 1
                repeat(t) { pow *= base }
                val ans = p0 * pow
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_9_HS,
                    topicTag = "[HSF-LE] Exponential Growth Model",
                    prompt = "An exponential function is f(t) = $p0 · $base^t. Evaluate f($t).",
                    formulaDisplay = "f($t) = $p0 · $base^$t",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$ans",
                    hint = "Compute $base^$t first, then multiply by $p0.",
                    solutionSteps = listOf(
                        "Compute power: $base^$t = $pow.",
                        "Multiply by initial value $p0: f($t) = $p0 × $pow = $ans."
                    )
                )
            }
            else -> { // HSS-ID: Linear regression residual
                val m = rng.nextInt(2, 5)
                val b = rng.nextInt(3, 10)
                val x = rng.nextInt(2, 7)
                val predicted = m * x + b
                val res = rng.nextInt(2, 6)
                val observed = predicted + res
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_9_HS,
                    topicTag = "[HSS-ID] Linear Model Residual",
                    prompt = "The line of fit is ŷ = ${m}x + $b. If observed y = $observed at x = $x, find the residual (y − ŷ).",
                    formulaDisplay = "Residual = y − ŷ   at x = $x",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$res",
                    hint = "First compute the predicted value ŷ at x = $x, then subtract ŷ from observed y.",
                    solutionSteps = listOf(
                        "Compute predicted value: ŷ = $m($x) + $b = $predicted.",
                        "Residual = y − ŷ = $observed − $predicted = $res."
                    )
                )
            }
        }
    }

    // CCSSM Grade 10: Geometry
    private fun genCcssmGeometry(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 5)) {
            0 -> { // HSG-CO: Rigid transformation & polygon interior angles
                val sides = rng.nextInt(5, 10)
                val interiorSum = (sides - 2) * 180
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_10_HS,
                    topicTag = "[HSG-CO] Polygon Congruence & Angles",
                    prompt = "Compute the sum of interior angles (in degrees) of a convex $sides-sided polygon.",
                    formulaDisplay = "S = (n − 2) · 180°   (n = $sides)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$interiorSum",
                    hint = "Triangulate the $sides-gon into (n − 2) triangles.",
                    solutionSteps = listOf(
                        "Number of triangles = $sides − 2 = ${sides - 2}.",
                        "Interior angle sum = ${sides - 2} × 180° = $interiorSum°."
                    )
                )
            }
            1 -> { // HSG-SRT: Similarity & Right-Triangle Trig
                val scale = rng.nextInt(2, 5)
                val adj = 4 * scale
                val opp = 3 * scale
                val hyp = 5 * scale
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_10_HS,
                    topicTag = "[HSG-SRT] Right-Triangle Trigonometry",
                    prompt = "In right triangle ABC (∠C = 90°), side opposite θ is $opp and adjacent is $adj. Find cos(θ) as a decimal.",
                    formulaDisplay = "cos(θ) = adjacent / hypotenuse",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "0.8",
                    acceptedAliases = listOf("4/5", "$adj/$hyp"),
                    hint = "Find the hypotenuse via Pythagorean theorem ($adj² + $opp²), then divide adjacent by hypotenuse.",
                    solutionSteps = listOf(
                        "Hypotenuse c = √($adj² + $opp²) = $hyp.",
                        "cos(θ) = $adj / $hyp = 4/5 = 0.8."
                    )
                )
            }
            2 -> { // HSG-C: Circle inscribed angle & sector area
                val central = rng.nextInt(3, 10) * 12 // even, multiple of 12
                val inscribed = central / 2
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_10_HS,
                    topicTag = "[HSG-C] Circle Inscribed Angle Theorem",
                    prompt = "An intercepted arc on a circle measures ${central}°. Find the measure of the inscribed angle (in degrees).",
                    formulaDisplay = "θ_inscribed = ½ · m(arc AB)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$inscribed",
                    hint = "An inscribed angle measures exactly half its intercepted arc.",
                    solutionSteps = listOf(
                        "Apply the Inscribed Angle Theorem: θ = ½ × ${central}°.",
                        "θ = $inscribed°."
                    )
                )
            }
            3 -> { // HSG-GPE: Coordinate distance & perpendicular slope
                val dx = rng.nextInt(1, 3) * 3
                val dy = (dx / 3) * 4
                val x1 = rng.nextInt(1, 5)
                val y1 = rng.nextInt(1, 5)
                val x2 = x1 + dx
                val y2 = y1 + dy
                val dist = (dx / 3) * 5
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_10_HS,
                    topicTag = "[HSG-GPE] Coordinate Distance Proof",
                    prompt = "Find the Euclidean distance between A($x1, $y1) and B($x2, $y2).",
                    formulaDisplay = "d = √[(x₂ − x₁)² + (y₂ − y₁)²]",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$dist",
                    hint = "Subtract coordinates to get Δx = $dx and Δy = $dy, then compute √(Δx² + Δy²).",
                    solutionSteps = listOf(
                        "Δx = $x2 − $x1 = $dx,  Δy = $y2 − $y1 = $dy.",
                        "d = √($dx² + $dy²) = √${dx * dx + dy * dy} = $dist."
                    )
                )
            }
            else -> { // HSG-GMD: 3D Cylinder / Cone Volume Ratio & Density
                val r = rng.nextInt(3, 7)
                val h = rng.nextInt(3, 9) * 3
                // Volume of cone = (1/3) pi r^2 h -> coefficient of pi
                val coeff = (r * r * h) / 3
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_10_HS,
                    topicTag = "[HSG-GMD] 3D Cone Volume",
                    prompt = "A right circular cone has radius r = $r and height h = $h. If V = k·π, find k.",
                    formulaDisplay = "V = (1/3)π r² h = k·π",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$coeff",
                    hint = "Substitute r = $r and h = $h into (1/3)·r²·h.",
                    solutionSteps = listOf(
                        "Square radius: r² = ${r * r}.",
                        "Compute k = (${r * r} × $h) / 3 = $coeff."
                    )
                )
            }
        }
    }

    // CCSSM Grade 11: Algebra II
    private fun genCcssmAlgebra2(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 4)) {
            0 -> { // HSN-CN: Complex number product modulus / real part
                val a = rng.nextInt(2, 6)
                val b = rng.nextInt(1, 5)
                val c = rng.nextInt(2, 6)
                val d = rng.nextInt(1, 5)
                // Re((a+bi)(c+di)) = ac - bd
                val realPart = a * c - b * d
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_11_HS,
                    topicTag = "[HSN-CN] Complex Number Arithmetic",
                    prompt = "Compute the real part Re(z) of the product z = ($a + ${b}i)($c + ${d}i).",
                    formulaDisplay = "z = ($a + ${b}i)($c + ${d}i),  i² = −1",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$realPart",
                    hint = "Expand (a + bi)(c + di) = (ac − bd) + (ad + bc)i using i² = −1.",
                    solutionSteps = listOf(
                        "Multiply real terms: $a × $c = ${a * c}.",
                        "Multiply imaginary terms: (${b}i)(${d}i) = ${b * d}i² = −${b * d}.",
                        "Real part Re(z) = ${a * c} − ${b * d} = $realPart."
                    )
                )
            }
            1 -> { // HSA-APR: Polynomial Remainder Theorem
                val k = rng.nextInt(1, 4)
                val a = rng.nextInt(2, 5)
                val b = rng.nextInt(1, 6)
                val c = rng.nextInt(1, 9)
                // P(x) = x^3 - a x^2 + b x + c, remainder mod (x - k) = P(k)
                val rem = k * k * k - a * k * k + b * k + c
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_11_HS,
                    topicTag = "[HSA-APR] Polynomial Remainder Theorem",
                    prompt = "Find the remainder when P(x) = x³ − ${a}x² + ${b}x + $c is divided by (x − $k).",
                    formulaDisplay = "P($k) = ($k)³ − $a($k)² + $b($k) + $c",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$rem",
                    hint = "By the Remainder Theorem, dividing P(x) by (x − $k) leaves remainder P($k).",
                    solutionSteps = listOf(
                        "Evaluate P($k) = ${k * k * k} − ${a * k * k} + ${b * k} + $c.",
                        "Simplify: P($k) = $rem."
                    )
                )
            }
            2 -> { // HSF-TF: Logarithmic laws & unit-circle trig
                val base = rng.nextInt(2, 5)
                val k1 = rng.nextInt(1, 4)
                val k2 = rng.nextInt(1, 4)
                var x1 = 1
                repeat(k1) { x1 *= base }
                var x2 = 1
                repeat(k2) { x2 *= base }
                val ans = k1 + k2
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_11_HS,
                    topicTag = "[HSF-TF] Logarithmic Laws",
                    prompt = "Evaluate the logarithmic sum.",
                    formulaDisplay = "log_$base($x1) + log_$base($x2)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$ans",
                    hint = "Either evaluate each logarithm as an exponent of $base, or use log_b(M) + log_b(N) = log_b(MN).",
                    solutionSteps = listOf(
                        "Recognize $x1 = $base^$k1 and $x2 = $base^$k2.",
                        "Sum exponents: $k1 + $k2 = $ans."
                    )
                )
            }
            else -> { // HSS-CP: Conditional Probability & Z-score
                val mean = rng.nextInt(60, 81)
                val sd = rng.nextInt(4, 10)
                val z = rng.nextInt(1, 4)
                val score = mean + z * sd
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_11_HS,
                    topicTag = "[HSS-CP] Normal Distribution Z-Score",
                    prompt = "Test scores follow N(μ = $mean, σ = $sd). What is the z-score for an observation x = $score?",
                    formulaDisplay = "z = (x − μ) / σ",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$z",
                    hint = "Subtract the mean $mean from $score, then divide by standard deviation $sd.",
                    solutionSteps = listOf(
                        "Deviation x − μ = $score − $mean = ${score - mean}.",
                        "Divide by σ = $sd: z = ${score - mean} ÷ $sd = $z."
                    )
                )
            }
        }
    }

    // IB Track Grade 9 (MYP 4-5)
    private fun genIbGrade9(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 4)) {
            0 -> { // IB-NUM: Financial compound interest / standard form
                val principal = rng.nextInt(2, 8) * 100
                val ratePct = 10
                val years = 2
                // P * 1.1^2 = P * 1.21
                val amount = (principal * 1.21).roundToInt()
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_9_HS,
                    topicTag = "[IB-NUM] Financial Compounding",
                    prompt = "An account starts with \$$principal at $ratePct% annual compound interest. Find its balance after $years years.",
                    formulaDisplay = "FV = PV · (1 + r)^n = $principal · (1.10)²",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$amount",
                    hint = "Multiply $principal by 1.10² = 1.21.",
                    solutionSteps = listOf(
                        "Compute growth multiplier: (1 + 0.10)² = 1.21.",
                        "Multiply by PV: $principal × 1.21 = $amount."
                    )
                )
            }
            1 -> { // IB-ALG: Arithmetic sequence nth term & quadratic vertex
                val u1 = rng.nextInt(3, 12)
                val d = rng.nextInt(2, 6)
                val n = rng.nextInt(6, 12)
                val un = u1 + (n - 1) * d
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_9_HS,
                    topicTag = "[IB-ALG] Arithmetic Sequence Term",
                    prompt = "An arithmetic sequence has first term u₁ = $u1 and common difference d = $d. Find u_$n.",
                    formulaDisplay = "uₙ = u₁ + (n − 1)d",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$un",
                    hint = "Multiply (n − 1) by common difference $d, then add u₁.",
                    solutionSteps = listOf(
                        "Compute (n − 1)d = (${n - 1}) × $d = ${(n - 1) * d}.",
                        "Add u₁: u_$n = $u1 + ${(n - 1) * d} = $un."
                    )
                )
            }
            2 -> { // IB-GEO: Right-triangle trig & coordinate midpoint
                val opp = rng.nextInt(2, 5) * 3
                val adj = (opp / 3) * 4
                val hyp = (opp / 3) * 5
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_9_HS,
                    topicTag = "[IB-GEO] Right-Triangle Trigonometry",
                    prompt = "In a right triangle with opposite side $opp and adjacent side $adj, find sin(θ) as a decimal.",
                    formulaDisplay = "sin(θ) = opposite / hypotenuse",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "0.6",
                    acceptedAliases = listOf("3/5", "$opp/$hyp"),
                    hint = "Use Pythagoras to compute hypotenuse = √($opp² + $adj²), then divide $opp by hypotenuse.",
                    solutionSteps = listOf(
                        "Hypotenuse = √($opp² + $adj²) = $hyp.",
                        "sin(θ) = $opp / $hyp = 3/5 = 0.6."
                    )
                )
            }
            else -> { // IB-STAT: Grouped frequency mean
                val x1 = rng.nextInt(2, 6)
                val f1 = 2
                val x2 = x1 + 4
                val f2 = 4
                val x3 = x1 + 8
                val f3 = 2
                val mean = (x1 * f1 + x2 * f2 + x3 * f3) / (f1 + f2 + f3)
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_9_HS,
                    topicTag = "[IB-STAT] Grouped Frequency Mean",
                    prompt = "Compute the weighted mean of values {$x1, $x2, $x3} with frequencies {$f1, $f2, $f3}.",
                    formulaDisplay = "x̄ = (∑ fᵢ xᵢ) / (∑ fᵢ)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$mean",
                    hint = "Multiply each value by its frequency, sum them, and divide by total frequency ${f1 + f2 + f3}.",
                    solutionSteps = listOf(
                        "∑ fᵢxᵢ = $f1($x1) + $f2($x2) + $f3($x3) = ${x1 * f1 + x2 * f2 + x3 * f3}.",
                        "Total frequency = ${f1 + f2 + f3}, so x̄ = $mean."
                    )
                )
            }
        }
    }

    // IB Track Grade 10 (DP Core: Functions, Trig Rules, Vectors, Bivariate)
    private fun genIbGrade10(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 4)) {
            0 -> { // IB-FUNC: Inverse & Composite Functions
                val a = rng.nextInt(2, 6)
                val b = rng.nextInt(1, 9)
                val x = rng.nextInt(2, 7)
                val y = a * x + b
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_10_HS,
                    topicTag = "[IB-FUNC] Inverse Functions",
                    prompt = "Let f(x) = ${a}x + $b. Evaluate f⁻¹($y).",
                    formulaDisplay = "f(x) = ${a}x + $b  ⇒  f⁻¹($y) = ?",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$x",
                    hint = "Solve ${a}x + $b = $y for x.",
                    solutionSteps = listOf(
                        "Invert y = ${a}x + $b: f⁻¹(y) = (y − $b) / $a.",
                        "Evaluate at $y: ($y − $b) / $a = $x."
                    )
                )
            }
            1 -> { // IB-TRIG: Law of Cosines at 60° (cos 60° = 0.5)
                // c^2 = a^2 + b^2 - 2ab cos(60) = a^2 + b^2 - ab
                val pairs = listOf(Triple(3, 8, 7), Triple(5, 8, 7), Triple(7, 15, 13))
                val k = rng.nextInt(1, 3)
                val pick = pairs.random(rng)
                val a = pick.first * k
                val b = pick.second * k
                val c = pick.third * k
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_10_HS,
                    topicTag = "[IB-TRIG] Law of Cosines",
                    prompt = "In triangle ABC, sides a = $a, b = $b enclose angle C = 60°. Find side c.",
                    formulaDisplay = "c² = a² + b² − 2ab cos(60°)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$c",
                    hint = "Use cos(60°) = 0.5, so c² = a² + b² − ab.",
                    solutionSteps = listOf(
                        "Substitute a = $a, b = $b, cos(60°) = 1/2: c² = ${a * a} + ${b * b} − ${a * b} = ${c * c}.",
                        "Take positive square root: c = $c."
                    )
                )
            }
            2 -> { // IB-VEC: 3D Vector Dot Product
                val u1 = rng.nextInt(1, 5)
                val u2 = rng.nextInt(2, 6)
                val u3 = rng.nextInt(-3, 4)
                val v1 = rng.nextInt(2, 5)
                val v2 = rng.nextInt(1, 5)
                val v3 = rng.nextInt(1, 5)
                val dot = u1 * v1 + u2 * v2 + u3 * v3
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_10_HS,
                    topicTag = "[IB-VEC] 3D Vector Scalar Product",
                    prompt = "Compute the dot product u · v for u = ⟨$u1, $u2, $u3⟩ and v = ⟨$v1, $v2, $v3⟩.",
                    formulaDisplay = "u · v = u₁v₁ + u₂v₂ + u₃v₃",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$dot",
                    hint = "Multiply matching components and sum all three products.",
                    solutionSteps = listOf(
                        "Multiply components: ($u1·$v1) + ($u2·$v2) + ($u3·$v3) = ${u1 * v1} + ${u2 * v2} + (${u3 * v3}).",
                        "Sum: u · v = $dot."
                    )
                )
            }
            else -> { // IB-BIV: Regression line through mean point (x̄, ȳ)
                val m = rng.nextInt(2, 5)
                val xBar = rng.nextInt(4, 10)
                val yBar = rng.nextInt(15, 35)
                val c = yBar - m * xBar
                val xPred = xBar + rng.nextInt(2, 5)
                val yPred = m * xPred + c
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_10_HS,
                    topicTag = "[IB-BIV] Regression Mean Property",
                    prompt = "A regression line of slope m = $m passes through mean point (x̄, ȳ) = ($xBar, $yBar). Predict y at x = $xPred.",
                    formulaDisplay = "y − ȳ = m(x − x̄)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$yPred",
                    hint = "Every least-squares regression line passes through (x̄, ȳ).",
                    solutionSteps = listOf(
                        "Use point-slope through ($xBar, $yBar): y = $m(x − $xBar) + $yBar.",
                        "Plug in x = $xPred: y = $m(${xPred - xBar}) + $yBar = $yPred."
                    )
                )
            }
        }
    }

    // IB Track Grade 11 (DP AA: Series/Binomial, Complex/Logs, Bayes/Prob, Calculus Intro)
    private fun genIbGrade11(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 4)) {
            0 -> { // IB-AA1: Binomial expansion coefficient & geometric sum
                val n = rng.nextInt(4, 7)
                val k = 2
                val coeff = (n * (n - 1)) / 2
                val a = rng.nextInt(2, 4)
                val termCoeff = coeff * a * a
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_11_HS,
                    topicTag = "[IB-AA1] Binomial Theorem Coefficient",
                    prompt = "Find the coefficient of x² in the expansion of (1 + ${a}x)^$n.",
                    formulaDisplay = "C($n, 2) · (${a}x)^2",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$termCoeff",
                    hint = "Multiply C($n, $k) = $coeff by $a².",
                    solutionSteps = listOf(
                        "Binomial coefficient C($n, 2) = $n($n − 1)/2 = $coeff.",
                        "Multiply by $a² = ${a * a}: $coeff × ${a * a} = $termCoeff."
                    )
                )
            }
            1 -> { // IB-AA2: Complex modulus & exponential log equation
                val pairs = listOf(Triple(3, 4, 5), Triple(5, 12, 13), Triple(6, 8, 10))
                val pick = pairs.random(rng)
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_11_HS,
                    topicTag = "[IB-AA2] Complex Argand Modulus",
                    prompt = "Find the modulus |z| of complex number z = ${pick.first} + ${pick.second}i.",
                    formulaDisplay = "|z| = √(a² + b²)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "${pick.third}",
                    hint = "Compute √(${pick.first}² + ${pick.second}²).",
                    solutionSteps = listOf(
                        "|z|² = ${pick.first}² + ${pick.second}² = ${pick.third * pick.third}.",
                        "|z| = ${pick.third}."
                    )
                )
            }
            2 -> { // IB-AA4: Binomial expected value & variance
                val nClean = rng.nextInt(4, 12) * 4
                val exp = nClean / 4
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_11_HS,
                    topicTag = "[IB-AA4] Binomial Distribution Mean",
                    prompt = "Random variable X ~ B(n = $nClean, p = 0.25). Find the expected value E[X].",
                    formulaDisplay = "E[X] = n · p",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$exp",
                    hint = "For a Binomial distribution B(n, p), E[X] = n × p.",
                    solutionSteps = listOf(
                        "Multiply trials n = $nClean by success probability p = 0.25.",
                        "E[X] = $nClean × 0.25 = $exp."
                    )
                )
            }
            else -> { // IB-AA5: Derivative tangent & definite integral intro
                val a = rng.nextInt(2, 5)
                val b = rng.nextInt(2, 6)
                val upper = rng.nextInt(2, 4)
                // ∫_0^u (3a x^2 + 2b x) dx = a u^3 + b u^2
                val ans = a * upper * upper * upper + b * upper * upper
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_11_HS,
                    topicTag = "[IB-AA5] Definite Integral Calculus",
                    prompt = "Evaluate the definite integral.",
                    formulaDisplay = "∫₀^$upper (${3 * a}x² + ${2 * b}x) dx",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$ans",
                    hint = "Integrate term by term to get ${a}x³ + ${b}x², then evaluate at x = $upper.",
                    solutionSteps = listOf(
                        "Antiderivative: F(x) = ${a}x³ + ${b}x².",
                        "Evaluate F($upper) − F(0) = $a(${upper * upper * upper}) + $b(${upper * upper}) = $ans."
                    )
                )
            }
        }
    }
}
