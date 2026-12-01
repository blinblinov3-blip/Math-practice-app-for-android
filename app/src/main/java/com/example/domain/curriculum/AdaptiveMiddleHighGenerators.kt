package com.example.domain.curriculum

import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemComplexity
import com.example.domain.model.ProblemInputType
import kotlin.random.Random

internal object AdaptiveMiddleHighGenerators {

    // region Middle School (CCSSM Grades 6-8) Multi-Step & Synthesis

    fun multiGrade6(variant: Int, rng: Random, id: String): MathProblem = if (variant % 2 == 0) {
        val k = rng.nextInt(2, 5)
        val p = rng.nextInt(2, 5)
        val q = rng.nextInt(2, 5)
        val denom = q * k
        val x = p * k
        val b = rng.nextInt(2, 7)
        val c = rng.nextInt(3, 10)
        val total = 3 * x + b * 2 - c
        MathProblem(
            id = id,
            tier = MathTier.GRADE_6_CCSSM,
            topicTag = "[6.RP] Proportional Balance Chain",
            prompt = "Find x from the equivalent ratio, substitute x into the expression, and compute the final value.",
            formulaDisplay = "$p : $q = x : $denom   ⇒   3x + 2($b) − $c = ?",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$total",
            hint = "Solve the ratio x = $p × ($denom ÷ $q) first, then evaluate 3x + ${2 * b} − $c.",
            solutionSteps = listOf(
                "Compute scale factor: $denom ÷ $q = $k.",
                "Find missing ratio quantity: x = $p × $k = $x.",
                "Substitute into expression: 3($x) + 2($b) − $c.",
                "Simplify: ${3 * x} + ${2 * b} − $c = $total."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    } else {
        val base = rng.nextInt(4, 9) * 2
        val height = rng.nextInt(3, 8)
        val area = (base * height) / 2
        val depth = rng.nextInt(3, 7)
        val volume = area * depth
        val unitWeight = rng.nextInt(2, 5)
        val totalMass = volume * unitWeight
        MathProblem(
            id = id,
            tier = MathTier.GRADE_6_CCSSM,
            topicTag = "[6.G] Prism Volume & Mass Chain",
            prompt = "A triangular prism has base $base cm, triangle height $height cm, length $depth cm, and density $unitWeight g/cm³. Find its total mass in grams.",
            formulaDisplay = "A = ½bh;  V = A·L;  M = ρ·V",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$totalMass",
            hint = "Compute triangle base area ½($base)($height), multiply by length $depth, then multiply by $unitWeight.",
            solutionSteps = listOf(
                "Find triangle area: A = ½ × $base × $height = $area cm².",
                "Multiply by prism length $depth cm: V = $area × $depth = $volume cm³.",
                "Apply density factor $unitWeight g/cm³: M = $volume × $unitWeight.",
                "Total mass = $totalMass grams."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    }

    fun synthGrade6(variant: Int, rng: Random, id: String): MathProblem = if (variant % 2 == 0) {
        val a = rng.nextInt(2, 5)
        val x = rng.nextInt(3, 8)
        val b = rng.nextInt(2, 9)
        val rhs = a * x + b
        val d = listOf(x, x + 2, x + 4, x + 6, x + 8)
        val mean = x + 4
        val ans = mean + x
        MathProblem(
            id = id,
            tier = MathTier.GRADE_6_CCSSM,
            topicTag = "[6.EE] Equation + [6.SP] Mean Synthesis",
            prompt = "Solve ${a}x + $b = $rhs for x, then find the mean of {x, x+2, x+4, x+6, x+8} and add it to x.",
            formulaDisplay = "${a}x + $b = $rhs;   x + mean({x, x+2, x+4, x+6, x+8}) = ?",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Solve for x first, substitute into the 5-element list, compute its mean, and add x.",
            solutionSteps = listOf(
                "Subtract $b: ${a}x = ${rhs - b} ⇒ x = $x.",
                "Build ordered list: {${d.joinToString(", ")}}.",
                "Notice symmetry around the middle value: mean = ${d[2]} = $mean.",
                "Add mean and x: $mean + $x = $ans."
            ),
            complexity = ProblemComplexity.SYNTHESIS,
            combinedConcepts = listOf("6.EE One-Step Equations", "6.SP Statistical Mean")
        )
    } else {
        val num1 = rng.nextInt(4, 10)
        val factor = rng.nextInt(2, 5)
        val ans = factor * 5 + 4
        MathProblem(
            id = id,
            tier = MathTier.GRADE_6_CCSSM,
            topicTag = "[6.NS] Fraction Division + [6.EE] Eval",
            prompt = "Compute k = (${num1 * factor}/7) ÷ ($num1/7), then evaluate 5k + 4.",
            formulaDisplay = "k = (${num1 * factor}/7) ÷ ($num1/7);   5k + 4 = ?",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Invert and multiply to cancel 7, find k, then plug into 5k + 4.",
            solutionSteps = listOf(
                "Invert divisor: (${num1 * factor}/7) × (7/$num1) = ${num1 * factor}/$num1.",
                "Divide numerator by denominator: k = $factor.",
                "Substitute into algebraic expression: 5($factor) + 4.",
                "Evaluate: ${5 * factor} + 4 = $ans."
            ),
            complexity = ProblemComplexity.SYNTHESIS,
            combinedConcepts = listOf("6.NS Fraction Division", "6.EE Expression Evaluation")
        )
    }

    fun multiGrade7(variant: Int, rng: Random, id: String): MathProblem = if (variant % 2 == 0) {
        val a = rng.nextInt(2, 5)
        val x = rng.nextInt(3, 9)
        val c = rng.nextInt(2, 6)
        val b = rng.nextInt(4, 12)
        val rhs = a * (x + c) - b
        val y = 2 * x - 3
        MathProblem(
            id = id,
            tier = MathTier.GRADE_7_CCSSM,
            topicTag = "[7.EE] Multi-Step Linear Chain",
            prompt = "Solve $a(x + $c) − $b = $rhs for x, then evaluate 2x − 3.",
            formulaDisplay = "$a(x + $c) − $b = $rhs   ⇒   2x − 3 = ?",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$y",
            hint = "Add $b to both sides first, divide by $a, subtract $c, and compute 2x − 3.",
            solutionSteps = listOf(
                "Add $b to both sides: $a(x + $c) = ${rhs + b}.",
                "Divide both sides by $a: x + $c = ${(rhs + b) / a}.",
                "Subtract $c: x = $x.",
                "Evaluate target expression: 2($x) − 3 = $y."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    } else {
        val k = rng.nextInt(3, 7)
        val x1 = rng.nextInt(2, 5)
        val y1 = k * x1
        val x2 = rng.nextInt(6, 10)
        val y2 = k * x2
        val bonus = rng.nextInt(5, 15)
        val ans = y2 + bonus
        MathProblem(
            id = id,
            tier = MathTier.GRADE_7_CCSSM,
            topicTag = "[7.RP] Proportional Constant + Offset",
            prompt = "Given y = kx with y($x1) = $y1, find k, predict y($x2), then add a $bonus-unit offset.",
            formulaDisplay = "y = kx,  y($x1) = $y1   ⇒   y($x2) + $bonus = ?",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Find k = $y1/$x1, multiply by $x2, and add $bonus.",
            solutionSteps = listOf(
                "Compute constant of proportionality: k = $y1 ÷ $x1 = $k.",
                "Write proportional rule: y = ${k}x.",
                "Evaluate at x = $x2: y($x2) = $k × $x2 = $y2.",
                "Add offset: $y2 + $bonus = $ans."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    }

    fun synthGrade7(variant: Int, rng: Random, id: String): MathProblem = if (variant % 2 == 0) {
        val x = rng.nextInt(20, 40)
        val a = 2
        val b = 180 - 3 * x
        val angle1 = a * x + b
        val diff = angle1 - x
        MathProblem(
            id = id,
            tier = MathTier.GRADE_7_CCSSM,
            topicTag = "[7.G] Angles + [7.EE] Algebra Synthesis",
            prompt = "Supplementary angles measure (2x + $b)° and x°. Solve for x and find the positive difference between the two angles.",
            formulaDisplay = "(2x + $b) + x = 180°   ⇒   |(2x + $b) − x| = ?",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$diff",
            hint = "Combine 3x + $b = 180 to find x, find the larger angle 2x + $b, and subtract x.",
            solutionSteps = listOf(
                "Set sum equal to 180°: 3x + ($b) = 180.",
                "Solve for x: 3x = ${180 - b} ⇒ x = $x°.",
                "Compute first angle: 2($x) + ($b) = $angle1°.",
                "Compute difference: $angle1 − $x = $diff°."
            ),
            complexity = ProblemComplexity.SYNTHESIS,
            combinedConcepts = listOf("7.G Supplementary Angles", "7.EE Linear Equations")
        )
    } else {
        val k = rng.nextInt(2, 5)
        val neg = -rng.nextInt(2, 6)
        val pos = rng.nextInt(4, 10)
        val valX = neg * k + pos
        val out = valX * 3 - 5
        MathProblem(
            id = id,
            tier = MathTier.GRADE_7_CCSSM,
            topicTag = "[7.NS] Signed Ops + [7.RP] Scaling Synthesis",
            prompt = "Compute x = ($neg)($k) + $pos, then scale and shift to find 3x − 5.",
            formulaDisplay = "x = ($neg)·($k) + $pos   ⇒   3x − 5 = ?",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$out",
            hint = "Compute ($neg)×($k) + $pos carefully with signs, then multiply by 3 and subtract 5.",
            solutionSteps = listOf(
                "Multiply signed values: ($neg) × ($k) = ${neg * k}.",
                "Add positive shift: x = ${neg * k} + $pos = $valX.",
                "Scale by 3: 3($valX) = ${3 * valX}.",
                "Subtract 5: ${3 * valX} − 5 = $out."
            ),
            complexity = ProblemComplexity.SYNTHESIS,
            combinedConcepts = listOf("7.NS Signed Arithmetic", "7.EE Linear Evaluation")
        )
    }

    fun multiGrade8(variant: Int, rng: Random, id: String): MathProblem = if (variant % 2 == 0) {
        val m = listOf(-3, -2, 2, 3, 4).random(rng)
        val x1 = rng.nextInt(1, 4)
        val y1 = rng.nextInt(2, 7)
        val dx = rng.nextInt(2, 4)
        val x2 = x1 + dx
        val y2 = y1 + m * dx
        val b = y1 - m * x1
        val xTarget = x2 + 2
        val yTarget = m * xTarget + b
        MathProblem(
            id = id,
            tier = MathTier.GRADE_8_CCSSM,
            topicTag = "[8.F] Line Reconstruction & Forecast",
            prompt = "Find the linear function y = mx + b passing through ($x1, $y1) and ($x2, $y2), then evaluate y($xTarget).",
            formulaDisplay = "P₁($x1, $y1),  P₂($x2, $y2)  ⇒  y($xTarget) = ?",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$yTarget",
            hint = "Compute slope m = Δy/Δx, solve for y-intercept b, then evaluate at x = $xTarget.",
            solutionSteps = listOf(
                "Compute slope: m = ($y2 − $y1) / ($x2 − $x1) = ${y2 - y1} / $dx = $m.",
                "Find intercept: $y1 = $m($x1) + b ⇒ b = $b.",
                "Write function: y = ${m}x + ($b).",
                "Evaluate at x = $xTarget: y($xTarget) = $m($xTarget) + ($b) = $yTarget."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    } else {
        val x0 = rng.nextInt(2, 6)
        val y0 = rng.nextInt(1, 5)
        val c1 = 2 * x0 + 3 * y0
        val c2 = 3 * x0 - 2 * y0
        val ans = 2 * x0 + y0
        MathProblem(
            id = id,
            tier = MathTier.GRADE_8_CCSSM,
            topicTag = "[8.EE] Scaled 2×2 Elimination",
            prompt = "Solve the 2×2 system for (x, y), then compute 2x + y.",
            formulaDisplay = "2x + 3y = $c1\n3x − 2y = $c2",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Scale equation (1) by 2 and equation (2) by 3 to eliminate y.",
            solutionSteps = listOf(
                "Multiply Eq. (1) by 2: 4x + 6y = ${2 * c1}.",
                "Multiply Eq. (2) by 3: 9x − 6y = ${3 * c2}.",
                "Add equations: 13x = ${2 * c1 + 3 * c2} ⇒ x = $x0.",
                "Substitute x = $x0 to get y = $y0, so 2x + y = $ans."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    }

    fun synthGrade8(variant: Int, rng: Random, id: String): MathProblem = if (variant % 2 == 0) {
        val x1 = rng.nextInt(1, 4)
        val y1 = rng.nextInt(1, 4)
        val k = rng.nextInt(1, 3)
        val x2 = x1 + 3 * k
        val y2 = y1 + 4 * k
        val dist = 5 * k
        val m = 2
        val b = 5
        val pred = m * dist + b
        MathProblem(
            id = id,
            tier = MathTier.GRADE_8_CCSSM,
            topicTag = "[8.G] Pythagoras + [8.SP] Trend Synthesis",
            prompt = "Find hypotenuse d between ($x1, $y1) and ($x2, $y2), then evaluate bivariate trend y = 2d + 5.",
            formulaDisplay = "d = √[(x₂ − x₁)² + (y₂ − y₁)²];   y = 2d + 5",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$pred",
            hint = "Use Pythagoras on legs Δx = ${3 * k} and Δy = ${4 * k} to get d, then plug d into y = 2d + 5.",
            solutionSteps = listOf(
                "Find horizontal and vertical legs: Δx = ${3 * k}, Δy = ${4 * k}.",
                "Apply Pythagorean theorem: d = √(${3 * k}² + ${4 * k}²) = $dist.",
                "Plug d = $dist into trend equation: y = 2($dist) + 5.",
                "Predicted y = $pred."
            ),
            complexity = ProblemComplexity.SYNTHESIS,
            combinedConcepts = listOf("8.G Pythagorean Theorem", "8.SP Bivariate Trend Line")
        )
    } else {
        val aExp = rng.nextInt(2, 5)
        val bExp = rng.nextInt(1, 3)
        val xSol = aExp + bExp
        val m = rng.nextInt(2, 5)
        val y0 = rng.nextInt(3, 8)
        val rhs = m * xSol + y0
        val out = xSol * y0
        MathProblem(
            id = id,
            tier = MathTier.GRADE_8_CCSSM,
            topicTag = "[8.EE] Exponents + [8.F] Linear Synthesis",
            prompt = "Solve 2^$aExp · 2^$bExp = 2^x for x, plug x into ${m}x + y = $rhs to find y, and enter x·y.",
            formulaDisplay = "2^x = 2^$aExp · 2^$bExp;   ${m}x + y = $rhs  ⇒  x·y = ?",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$out",
            hint = "Add exponents to find x, solve for y = $rhs − ${m}x, then multiply x·y.",
            solutionSteps = listOf(
                "Exponent addition: 2^$aExp · 2^$bExp = 2^($aExp + $bExp) ⇒ x = $xSol.",
                "Substitute x = $xSol: $m($xSol) + y = $rhs ⇒ ${m * xSol} + y = $rhs.",
                "Solve for y: y = $y0.",
                "Compute product x·y = $xSol × $y0 = $out."
            ),
            complexity = ProblemComplexity.SYNTHESIS,
            combinedConcepts = listOf("8.EE Exponent Laws", "8.F Linear Equations")
        )
    }

    // endregion

    // region High School (Grades 9-11: CCSSM Traditional & IB Mathematics Tracks)

    fun multiGrade9(track: HighSchoolTrack, variant: Int, rng: Random, id: String): MathProblem =
        if (track == HighSchoolTrack.IB_MATHEMATICS) {
            if (variant % 2 == 0) {
                val u1 = rng.nextInt(3, 8)
                val d = rng.nextInt(2, 5)
                val n = 4
                val u4 = u1 + 3 * d
                val s4 = (n * (u1 + u4)) / 2
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_9_HS,
                    topicTag = "[IB-ALG] Arithmetic Sequence Sum Chain",
                    prompt = "An arithmetic sequence has u₁ = $u1 and common difference d = $d. Find u₄ and then compute the partial sum S₄ = u₁ + u₂ + u₃ + u₄.",
                    formulaDisplay = "uₙ = u₁ + (n − 1)d;   Sₙ = (n/2)(u₁ + uₙ)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$s4",
                    hint = "Compute u₄ = $u1 + 3($d) first, then evaluate (4/2)(u₁ + u₄).",
                    solutionSteps = listOf(
                        "Apply arithmetic term formula: u₄ = $u1 + (4 − 1)($d).",
                        "Evaluate 4th term: u₄ = $u1 + ${3 * d} = $u4.",
                        "Pair first and last terms: u₁ + u₄ = $u1 + $u4 = ${u1 + u4}.",
                        "Compute partial sum: S₄ = (4/2)(${u1 + u4}) = 2(${u1 + u4}) = $s4."
                    ),
                    complexity = ProblemComplexity.MULTI_STEP
                )
            } else {
                val principal = rng.nextInt(2, 6) * 100
                val bal = (principal * 1.21).toInt()
                val fee = rng.nextInt(15, 45)
                val net = bal - fee
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_9_HS,
                    topicTag = "[IB-NUM] Compounding & Net Balance",
                    prompt = "An account starts at \$$principal, compounds at 10% annually for 2 years, and then incurs a \$$fee closing fee. Find the final payout.",
                    formulaDisplay = "Net = $principal·(1.10)² − $fee",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$net",
                    hint = "Compute 1.10² = 1.21, multiply by $principal, then subtract $fee.",
                    solutionSteps = listOf(
                        "Write two-year compounding multiplier: (1 + 0.10)² = 1.10².",
                        "Evaluate multiplier: 1.10 × 1.10 = 1.21.",
                        "Multiply by initial principal: $principal × 1.21 = $bal.",
                        "Subtract closing fee: $bal − $fee = $net."
                    ),
                    complexity = ProblemComplexity.MULTI_STEP
                )
            }
        } else {
            if (variant % 2 == 0) {
                val rDist = rng.nextInt(1, 4)
                val h = rDist + rng.nextInt(2, 5)
                val c = h * h - rDist * rDist
                val rootPlus = h + rDist
                val ans = h + rootPlus
                val cText = if (c >= 0) "+ $c" else "− ${-c}"
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_9_HS,
                    topicTag = "[HSA-SSE] Complete the Square & Root",
                    prompt = "Complete the square on y = x² − ${2 * h}x $cText to find vertex h and larger root r₊, then enter h + r₊.",
                    formulaDisplay = "y = x² − ${2 * h}x $cText = (x − h)² + k",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$ans",
                    hint = "Rewrite as (x − $h)² − ${rDist * rDist} = 0 to find h and solve for r₊.",
                    solutionSteps = listOf(
                        "Complete square: (x − $h)² − ${h * h} $cText = (x − $h)² − ${rDist * rDist}.",
                        "Read vertex coordinate: h = $h.",
                        "Solve (x − $h)² = ${rDist * rDist} ⇒ r₊ = $h + $rDist = $rootPlus.",
                        "Sum h + r₊ = $h + $rootPlus = $ans."
                    ),
                    complexity = ProblemComplexity.MULTI_STEP
                )
            } else {
                val a = rng.nextInt(2, 4)
                val r1 = rng.nextInt(1, 4)
                val diff = rng.nextInt(2, 5)
                val r2 = r1 + diff
                val b = -a * (r1 + r2)
                val c = a * r1 * r2
                val disc = b * b - 4 * a * c
                MathProblem(
                    id = id,
                    tier = MathTier.GRADE_9_HS,
                    topicTag = "[HSA-REI] Discriminant & Root Spread",
                    prompt = "Compute the discriminant Δ = b² − 4ac and find both roots to determine their positive difference r₂ − r₁.",
                    formulaDisplay = "${a}x² − ${-b}x + $c = 0",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$diff",
                    hint = "Compute Δ = ($b)² − 4($a)($c), then find r₂ − r₁ = √Δ / a.",
                    solutionSteps = listOf(
                        "Identify a = $a, b = $b, c = $c.",
                        "Compute discriminant: Δ = ${b * b} − ${4 * a * c} = $disc.",
                        "Apply quadratic formula to obtain roots r₁ = $r1 and r₂ = $r2.",
                        "Positive root difference: $r2 − $r1 = $diff."
                    ),
                    complexity = ProblemComplexity.MULTI_STEP
                )
            }
        }

    fun synthGrade9(track: HighSchoolTrack, variant: Int, rng: Random, id: String): MathProblem =
        if (track == HighSchoolTrack.IB_MATHEMATICS) {
            val k = rng.nextInt(2, 4)
            val adj = 4 * k
            val opp = 3 * k
            val hyp = 5 * k
            val listVals = listOf(opp, adj, hyp, hyp + k)
            val sumVals = listVals.sum()
            MathProblem(
                id = id,
                tier = MathTier.GRADE_9_HS,
                topicTag = "[IB-GEO] Trig + [IB-STAT] Mean Synthesis",
                prompt = "A right triangle has legs $opp and $adj. Find hypotenuse c, then compute the sum of { $opp, $adj, c, c + $k }.",
                formulaDisplay = "c = √($opp² + $adj²);   ∑ = $opp + $adj + c + (c + $k)",
                inputType = ProblemInputType.NUMERIC,
                correctAnswer = "$sumVals",
                hint = "Compute c = √($opp² + $adj²) = $hyp, then sum all four integers.",
                solutionSteps = listOf(
                    "Compute c² = $opp² + $adj² = ${hyp * hyp}.",
                    "Take root: c = $hyp.",
                    "Form full dataset: {${listVals.joinToString(", ")}}.",
                    "Compute total sum = $sumVals."
                ),
                complexity = ProblemComplexity.SYNTHESIS,
                combinedConcepts = listOf("IB-GEO Right-Triangle Geometry", "IB-STAT Summary Totals")
            )
        } else {
            val r1 = rng.nextInt(1, 4)
            val r2 = r1 + rng.nextInt(2, 5)
            val m = 2
            val x = r2
            val yModel = m * x + 3
            val resid = rng.nextInt(2, 6)
            val yObs = yModel + resid
            val ans = r2 + resid
            MathProblem(
                id = id,
                tier = MathTier.GRADE_9_HS,
                topicTag = "[HSA-SSE] Roots + [HSS-ID] Residual Synthesis",
                prompt = "Find the larger root r of x² − ${r1 + r2}x + ${r1 * r2} = 0, predict ŷ = 2r + 3, find residual (y_obs − ŷ) for y_obs = $yObs, and enter r + residual.",
                formulaDisplay = "x² − ${r1 + r2}x + ${r1 * r2} = 0;  ŷ = 2r + 3;  res = $yObs − ŷ",
                inputType = ProblemInputType.NUMERIC,
                correctAnswer = "$ans",
                hint = "Factor the quadratic to get r = $r2, evaluate ŷ = 2($r2) + 3, subtract from $yObs, then add r + res.",
                solutionSteps = listOf(
                    "Factor quadratic: (x − $r1)(x − $r2) = 0 ⇒ larger root r = $r2.",
                    "Predict linear value: ŷ = 2($r2) + 3 = $yModel.",
                    "Compute residual: res = $yObs − $yModel = $resid.",
                    "Combine r + res = $r2 + $resid = $ans."
                ),
                complexity = ProblemComplexity.SYNTHESIS,
                combinedConcepts = listOf("HSA-SSE Factoring", "HSS-ID Linear Residuals")
            )
        }

    fun multiGrade10(track: HighSchoolTrack, variant: Int, rng: Random, id: String): MathProblem =
        if (track == HighSchoolTrack.IB_MATHEMATICS) {
            val k = rng.nextInt(1, 3)
            val a = 3 * k
            val b = 8 * k
            val c = 7 * k // c^2 = a^2 + b^2 - 2ab cos(60)
            val m = rng.nextInt(2, 4)
            val ans = m * c + 4
            MathProblem(
                id = id,
                tier = MathTier.GRADE_10_HS,
                topicTag = "[IB-TRIG] Cosine Rule → [IB-FUNC] Composite",
                prompt = "Use the Law of Cosines (C = 60°) for a = $a, b = $b to find c, then evaluate f(c) = ${m}c + 4.",
                formulaDisplay = "c = √($a² + $b² − 2($a)($b)cos 60°);   f(c) = ${m}c + 4",
                inputType = ProblemInputType.NUMERIC,
                correctAnswer = "$ans",
                hint = "With cos 60° = 0.5, compute c² = $a² + $b² − $a·$b, then plug c into ${m}c + 4.",
                solutionSteps = listOf(
                    "Apply cos 60° = 1/2: c² = ${a * a} + ${b * b} − ${a * b} = ${c * c}.",
                    "Take positive side length: c = $c.",
                    "Evaluate linear function f($c) = $m($c) + 4 = ${m * c} + 4.",
                    "Result = $ans."
                ),
                complexity = ProblemComplexity.MULTI_STEP
            )
        } else {
            val dx = rng.nextInt(1, 3) * 3
            val dy = (dx / 3) * 4
            val x1 = rng.nextInt(1, 5)
            val y1 = rng.nextInt(1, 5)
            val x2 = x1 + dx
            val y2 = y1 + dy
            val r = (dx / 3) * 5
            val h = 3
            val volCoeff = (r * r * h) / 3
            MathProblem(
                id = id,
                tier = MathTier.GRADE_10_HS,
                topicTag = "[HSG-GPE] Distance → [HSG-GMD] Cone Volume",
                prompt = "Find the circle radius r = d(A, B) for A($x1, $y1), B($x2, $y2), then find k where Cone Volume V = (1/3)πr²h = k·π for height h = $h.",
                formulaDisplay = "r = d(A, B);   V = (1/3)π r²($h) = k·π",
                inputType = ProblemInputType.NUMERIC,
                correctAnswer = "$volCoeff",
                hint = "Compute distance r between ($x1, $y1) and ($x2, $y2), then evaluate (1/3)·r²·$h.",
                solutionSteps = listOf(
                    "Compute coordinate differences: Δx = $dx, Δy = $dy.",
                    "Euclidean radius r = √($dx² + $dy²) = $r.",
                    "Substitute into cone volume coefficient: k = (1/3)·($r)²·($h).",
                    "Simplify: k = ${r * r} = $volCoeff."
                ),
                complexity = ProblemComplexity.MULTI_STEP
            )
        }

    fun synthGrade10(track: HighSchoolTrack, variant: Int, rng: Random, id: String): MathProblem =
        if (track == HighSchoolTrack.IB_MATHEMATICS) {
            val u1 = rng.nextInt(2, 5)
            val u2 = rng.nextInt(1, 4)
            val v1 = rng.nextInt(2, 5)
            val v2 = rng.nextInt(2, 5)
            val dot = u1 * v1 + u2 * v2
            val xPred = dot + 2
            val reg = 3 * xPred - 4
            MathProblem(
                id = id,
                tier = MathTier.GRADE_10_HS,
                topicTag = "[IB-VEC] Dot Product + [IB-BIV] Regression",
                prompt = "Compute dot product d = ⟨$u1, $u2⟩ · ⟨$v1, $v2⟩, then evaluate regression model ŷ = 3(d + 2) − 4.",
                formulaDisplay = "d = u·v;   ŷ = 3(d + 2) − 4",
                inputType = ProblemInputType.NUMERIC,
                correctAnswer = "$reg",
                hint = "Compute d = $u1($v1) + $u2($v2) first, then plug into 3(d + 2) − 4.",
                solutionSteps = listOf(
                    "Scalar dot product: d = $u1·$v1 + $u2·$v2 = ${u1 * v1} + ${u2 * v2} = $dot.",
                    "Shift input: d + 2 = $xPred.",
                    "Apply regression slope 3: 3($xPred) = ${3 * xPred}.",
                    "Subtract intercept 4: ŷ = ${3 * xPred} − 4 = $reg."
                ),
                complexity = ProblemComplexity.SYNTHESIS,
                combinedConcepts = listOf("IB-VEC Scalar Dot Product", "IB-BIV Linear Regression")
            )
        } else {
            val central = rng.nextInt(4, 9) * 12
            val inscribed = central / 2
            val polySides = 5
            val interiorSum = (polySides - 2) * 180
            val ans = interiorSum + inscribed
            MathProblem(
                id = id,
                tier = MathTier.GRADE_10_HS,
                topicTag = "[HSG-C] Circle Angles + [HSG-CO] Polygons",
                prompt = "Compute an inscribed angle subtending a ${central}° arc, then add the interior angle sum of a $polySides-sided polygon.",
                formulaDisplay = "θ = ½(${central}°) + ($polySides − 2)·180°",
                inputType = ProblemInputType.NUMERIC,
                correctAnswer = "$ans",
                hint = "Find ½(${central}°) and add (${polySides - 2})×180°.",
                solutionSteps = listOf(
                    "Inscribed Angle Theorem: θ = ½ × ${central}° = $inscribed°.",
                    "Polygon interior sum: ($polySides − 2) × 180° = $interiorSum°.",
                    "Combine both geometric totals: $inscribed + $interiorSum.",
                    "Total = $ans°."
                ),
                complexity = ProblemComplexity.SYNTHESIS,
                combinedConcepts = listOf("HSG-C Inscribed Angles", "HSG-CO Polygon Sum")
            )
        }

    fun multiGrade11(track: HighSchoolTrack, variant: Int, rng: Random, id: String): MathProblem =
        if (track == HighSchoolTrack.IB_MATHEMATICS) {
            val a = rng.nextInt(2, 4)
            val x0 = rng.nextInt(1, 3)
            val y0 = a * x0 * x0 * x0
            val slope = 3 * a * x0 * x0
            val yInt = y0 - slope * x0
            MathProblem(
                id = id,
                tier = MathTier.GRADE_11_HS,
                topicTag = "[IB-AA5] Tangent Line Intercept",
                prompt = "Find the tangent line y = mx + c to f(x) = ${a}x³ at x₀ = $x0, and enter its y-intercept c.",
                formulaDisplay = "f(x) = ${a}x³  at  x₀ = $x0  ⇒  c = f(x₀) − f'(x₀)x₀",
                inputType = ProblemInputType.NUMERIC,
                correctAnswer = "$yInt",
                hint = "Compute f($x0) and f'($x0) = ${3 * a}x₀², then solve c = f($x0) − m·$x0.",
                solutionSteps = listOf(
                    "Evaluate point of tangency: f($x0) = $a(${x0 * x0 * x0}) = $y0.",
                    "Differentiate: f'(x) = ${3 * a}x².",
                    "Tangent slope: m = f'($x0) = ${3 * a}(${x0 * x0}) = $slope.",
                    "Solve tangent intercept: c = $y0 − $slope($x0) = $yInt."
                ),
                complexity = ProblemComplexity.MULTI_STEP
            )
        } else {
            val p = rng.nextInt(1, 3)
            val q = p + rng.nextInt(1, 3)
            val r1 = 1 shl p
            val r2 = 1 shl q
            val k = p + q
            val d = r2 - r1
            MathProblem(
                id = id,
                tier = MathTier.GRADE_11_HS,
                topicTag = "[HSF-TF] Logarithmic Product Equation",
                prompt = "Combine the logarithms, convert to exponential form, and solve for the domain-valid x.",
                formulaDisplay = "log₂(x) + log₂(x − $d) = $k",
                inputType = ProblemInputType.NUMERIC,
                correctAnswer = "$r2",
                hint = "Use log₂(A) + log₂(B) = log₂(AB), solve the resulting quadratic, and require x > $d.",
                solutionSteps = listOf(
                    "Combine logarithms: log₂(x(x − $d)) = $k.",
                    "Rewrite in exponential form: x(x − $d) = 2^$k = ${1 shl k}.",
                    "Factor quadratic: (x − $r2)(x + $r1) = 0.",
                    "Reject x = −$r1 (outside log domain), leaving x = $r2."
                ),
                complexity = ProblemComplexity.MULTI_STEP
            )
        }

    fun synthGrade11(track: HighSchoolTrack, variant: Int, rng: Random, id: String): MathProblem =
        if (track == HighSchoolTrack.IB_MATHEMATICS) {
            val n = rng.nextInt(4, 7)
            val coeff = (n * (n - 1)) / 2
            val triples = listOf(Triple(3, 4, 5), Triple(5, 12, 13))
            val pick = triples.random(rng)
            val ans = coeff + pick.third
            MathProblem(
                id = id,
                tier = MathTier.GRADE_11_HS,
                topicTag = "[IB-AA1] Binomial + [IB-AA2] Argand Modulus",
                prompt = "Compute the x² coefficient in (1 + x)^$n, compute modulus |${pick.first} + ${pick.second}i|, and add both results.",
                formulaDisplay = "C($n, 2) + |${pick.first} + ${pick.second}i|",
                inputType = ProblemInputType.NUMERIC,
                correctAnswer = "$ans",
                hint = "Compute C($n, 2) = $n($n − 1)/2 and √(${pick.first}² + ${pick.second}²), then sum.",
                solutionSteps = listOf(
                    "Binomial coefficient C($n, 2) = $n × ${n - 1} / 2 = $coeff.",
                    "Complex modulus |z| = √(${pick.first}² + ${pick.second}²) = ${pick.third}.",
                    "Combine both terms: $coeff + ${pick.third} = $ans.",
                    "Final answer = $ans."
                ),
                complexity = ProblemComplexity.SYNTHESIS,
                combinedConcepts = listOf("IB-AA1 Binomial Theorem", "IB-AA2 Complex Modulus")
            )
        } else {
            val k = rng.nextInt(2, 4)
            val rem = k * k * k + 2 * k + 1
            val sd = 3
            val z = 2
            val xScore = rem + z * sd
            MathProblem(
                id = id,
                tier = MathTier.GRADE_11_HS,
                topicTag = "[HSA-APR] Remainder + [HSS-CP] Z-Score",
                prompt = "Let μ be the remainder of (x³ + 2x + 1) ÷ (x − $k). Find score x = μ + 2σ for σ = $sd.",
                formulaDisplay = "μ = P($k);   x = μ + 2($sd)",
                inputType = ProblemInputType.NUMERIC,
                correctAnswer = "$xScore",
                hint = "Evaluate μ = P($k) by the Remainder Theorem, then compute μ + 2($sd).",
                solutionSteps = listOf(
                    "Apply Polynomial Remainder Theorem: μ = P($k) = $k³ + 2($k) + 1.",
                    "Compute μ = ${k * k * k} + ${2 * k} + 1 = $rem.",
                    "Apply z-score formula x = μ + z·σ with z = 2, σ = $sd.",
                    "x = $rem + 6 = $xScore."
                ),
                complexity = ProblemComplexity.SYNTHESIS,
                combinedConcepts = listOf("HSA-APR Remainder Theorem", "HSS-CP Normal Z-Score")
            )
        }

    // endregion
}
