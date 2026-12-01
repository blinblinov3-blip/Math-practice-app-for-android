package com.example.domain.curriculum

import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemComplexity
import com.example.domain.model.ProblemInputType
import kotlin.random.Random

internal object AdaptiveFurtherUniGenerators {

    // region Cambridge A-Level Further Mathematics 9231 (Tiers 7-10)

    fun multiFurtherPure1(variant: Int, rng: Random, id: String): MathProblem = if (variant % 2 == 0) {
        val r1 = rng.nextInt(1, 4)
        val r2 = rng.nextInt(2, 5)
        val r3 = rng.nextInt(1, 4)
        val s1 = r1 + r2 + r3
        val s2 = r1 * r2 + r2 * r3 + r3 * r1
        val s3 = r1 * r2 * r3
        val sumSq = s1 * s1 - 2 * s2
        val sumCubes = s1 * (sumSq - s2) + 3 * s3
        MathProblem(
            id = id,
            tier = MathTier.FURTHER_PURE_1,
            topicTag = "[9231.1.1] Cubic Vieta Power Sums",
            prompt = "Roots α, β, γ of x³ − ${s1}x² + ${s2}x − $s3 = 0 satisfy ∑α² = (∑α)² − 2∑αβ. Compute α³ + β³ + γ³.",
            formulaDisplay = "∑α³ = 3αβγ + (∑α)(∑α² − ∑αβ)",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$sumCubes",
            hint = "Find ∑α = $s1, ∑αβ = $s2, αβγ = $s3, compute ∑α² = $sumSq, then apply Newton's cubic sum identity.",
            solutionSteps = listOf(
                "Vieta sums: ∑α = $s1, ∑αβ = $s2, αβγ = $s3.",
                "Sum of squares: ∑α² = $s1² − 2($s2) = $sumSq.",
                "Sum each shifted cubic equation: ∑α³ − $s1∑α² + $s2∑α − 3($s3) = 0.",
                "Solve: ∑α³ = $s1($sumSq) − $s2($s1) + 3($s3) = $sumCubes."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    } else {
        val a = rng.nextInt(2, 5)
        val b = rng.nextInt(2, 5)
        val c = rng.nextInt(1, 4)
        // u = (a, 0, 0), v = (0, b, c) -> n = (0, -ac, ab); norm^2 = a^2(b^2 + c^2)
        val normSq = a * a * (b * b + c * c)
        MathProblem(
            id = id,
            tier = MathTier.FURTHER_PURE_1,
            topicTag = "[9231.1.6] 3D Cross Product & Norm²",
            prompt = "Compute the plane normal n = u × v for u = ⟨$a, 0, 0⟩ and v = ⟨0, $b, $c⟩, then enter ‖n‖².",
            formulaDisplay = "n = u × v;   ‖n‖² = nₓ² + nᵧ² + n_z²",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$normSq",
            hint = "Evaluate the 3×3 determinant cross product n first, then sum the squares of its components.",
            solutionSteps = listOf(
                "Evaluate i-component: 0·$c − 0·$b = 0.",
                "Evaluate j-component: −($a·$c − 0) = ${-a * c}.",
                "Evaluate k-component: $a·$b − 0 = ${a * b}, so n = ⟨0, ${-a * c}, ${a * b}⟩.",
                "Squared norm: ‖n‖² = 0 + (${-a * c})² + (${a * b})² = $normSq."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    }

    fun synthFurtherPure1(variant: Int, rng: Random, id: String): MathProblem {
        val n = rng.nextInt(4, 8)
        val tel = n // sum_{r=1}^n (n+1)/[r(r+1)] = n
        val d1 = rng.nextInt(2, 4)
        val d2 = rng.nextInt(2, 4)
        val d3 = rng.nextInt(1, 4)
        val det = d1 * d2 * d3
        val ans = tel + det
        return MathProblem(
            id = id,
            tier = MathTier.FURTHER_PURE_1,
            topicTag = "[9231.1.3] Differences + [9231.1.4] 3×3 Matrix",
            prompt = "Compute telescoping sum S = ∑_{r=1}^{$n} ${n + 1}/[r(r + 1)], compute det(diag($d1, $d2, $d3)), and add S + det(M).",
            formulaDisplay = "S = ∑_{r=1}^{$n} ${n + 1}/[r(r+1)];   M = diag($d1, $d2, $d3)",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Telescope S = ${n + 1}(1 − 1/${n + 1}) = $n, multiply diagonal entries for det(M), then add.",
            solutionSteps = listOf(
                "Decompose 1/[r(r + 1)] = 1/r − 1/(r + 1) and telescope to $n/${n + 1}.",
                "Multiply by ${n + 1}: S = $n.",
                "Compute 3×3 determinant: det(M) = $d1 × $d2 × $d3 = $det.",
                "Sum S + det(M) = $n + $det = $ans."
            ),
            complexity = ProblemComplexity.SYNTHESIS,
            combinedConcepts = listOf("9231.1.3 Method of Differences", "9231.1.4 3×3 Determinant")
        )
    }

    fun multiFurtherPure2(variant: Int, rng: Random, id: String): MathProblem = if (variant % 2 == 0) {
        val l1 = rng.nextInt(1, 4)
        val l2 = l1 + rng.nextInt(2, 5)
        val a11 = 2 * l1 - l2
        val a12 = l2 - l1
        val a21 = 2 * l1 - 2 * l2
        val a22 = 2 * l2 - l1
        val tr = l1 + l2
        val det = l1 * l2
        val trA2 = l1 * l1 + l2 * l2
        MathProblem(
            id = id,
            tier = MathTier.FURTHER_PURE_2,
            topicTag = "[9231.2.2] Characteristic Roots & tr(A²)",
            prompt = "Find the eigenvalues of A by solving λ² − tr(A)λ + det(A) = 0, then compute tr(A²) = λ₁² + λ₂².",
            formulaDisplay = "A = [[$a11, $a12], [$a21, $a22]]",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$trA2",
            hint = "Compute trace tr(A) and det(A), solve λ₁, λ₂, then sum λ₁² + λ₂².",
            solutionSteps = listOf(
                "Compute tr(A) = $a11 + $a22 = $tr.",
                "Compute det(A) = ($a11)($a22) − ($a12)($a21) = $det.",
                "Factor characteristic polynomial λ² − ${tr}λ + $det = 0 ⇒ λ = $l1, $l2.",
                "Compute tr(A²) = $l1² + $l2² = $trA2."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    } else {
        val k = rng.nextInt(2, 5)
        val c1 = rng.nextInt(2, 5)
        val c2 = rng.nextInt(1, 4)
        val y0 = c1 + c2
        val yp0 = 2 * c2 + c1
        val ans = 3 * c1 + 2 * c2 + k
        MathProblem(
            id = id,
            tier = MathTier.FURTHER_PURE_2,
            topicTag = "[9231.2.6] 2nd-Order ODE Full IVP",
            prompt = "Solve y'' − 3y' + 2y = 0 with y(0) = $y0, y'(0) = $yp0 to find y(t) = C₁e^t + C₂e^(2t), then enter 3C₁ + 2C₂ + $k.",
            formulaDisplay = "r² − 3r + 2 = 0,   y(0) = $y0,  y'(0) = $yp0",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Factor (r − 1)(r − 2) = 0, solve C₁ + C₂ = $y0 and C₁ + 2C₂ = $yp0, then evaluate 3C₁ + 2C₂ + $k.",
            solutionSteps = listOf(
                "Characteristic roots: r = 1, 2 ⇒ y(t) = C₁e^t + C₂e^(2t).",
                "Apply y(0) = $y0: C₁ + C₂ = $y0.",
                "Differentiate and apply y'(0) = $yp0: C₁ + 2C₂ = $yp0 ⇒ C₂ = ${yp0 - y0} = $c2, C₁ = $c1.",
                "Evaluate 3($c1) + 2($c2) + $k = $ans."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    }

    fun synthFurtherPure2(variant: Int, rng: Random, id: String): MathProblem {
        val k = rng.nextInt(1, 4)
        val dm = -4 * k // k * (1 + i)^4
        val n = 4
        val fact4 = 24
        val ans = dm + fact4
        return MathProblem(
            id = id,
            tier = MathTier.FURTHER_PURE_2,
            topicTag = "[9231.2.5] De Moivre + [9231.2.4] Reduction",
            prompt = "Evaluate z = $k(1 + i)⁴ using De Moivre's Theorem, compute improper integral I_$n = ∫₀^∞ x^$n e^(−x) dx, and enter z + I_$n.",
            formulaDisplay = "$k(1 + i)⁴ + ∫₀^∞ x^$n e^(−x) dx",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Use (1 + i)⁴ = −4 and reduction formula I_$n = $n! = 24.",
            solutionSteps = listOf(
                "Convert 1 + i = √2(cos π/4 + i sin π/4) ⇒ (1 + i)⁴ = 4(cos π + i sin π) = −4.",
                "Scale by $k: z = −4 × $k = $dm.",
                "Apply gamma reduction I_n = n! for n = $n: I_4 = 4! = 24.",
                "Combine: $dm + 24 = $ans."
            ),
            complexity = ProblemComplexity.SYNTHESIS,
            combinedConcepts = listOf("9231.2.5 De Moivre's Theorem", "9231.2.4 Reduction Formulae")
        )
    }

    fun multiFurtherMechanics(variant: Int, rng: Random, id: String): MathProblem = if (variant % 2 == 0) {
        val k = rng.nextInt(2, 5)
        val u = 4 * k
        val vA = k
        val vB = 3 * k
        val m = 2
        val keBefore = (m * u * u) / 2
        val keAfter = (m * (vA * vA + vB * vB)) / 2
        val keLoss = keBefore - keAfter
        MathProblem(
            id = id,
            tier = MathTier.FURTHER_MECHANICS,
            topicTag = "[9231.3.6] Direct Impact & KE Loss",
            prompt = "A 2 kg sphere at $u m/s hits an equal stationary 2 kg sphere directly with e = 0.5. Find v_A, v_B, and the kinetic energy lost (J).",
            formulaDisplay = "v_A + v_B = $u,  v_B − v_A = 0.5($u)  ⇒  ΔKE = ?",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$keLoss",
            hint = "Solve v_A = $vA, v_B = $vB, then subtract ½(2)(v_A² + v_B²) from initial KE = ½(2)($u²).",
            solutionSteps = listOf(
                "Momentum conservation: v_A + v_B = $u; Restitution: v_B − v_A = ${2 * k}.",
                "Solve post-impact speeds: v_B = $vB m/s, v_A = $vA m/s.",
                "Initial KE = ½(2)($u)² = $keBefore J.",
                "Final KE = ½(2)($vA² + $vB²) = $keAfter J ⇒ KE loss = $keBefore − $keAfter = $keLoss J."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    } else {
        val natLen = 2
        val ext = rng.nextInt(2, 4)
        val mass = rng.nextInt(2, 5)
        // EPE = λ x^2 / (2 l0) = ½ m v^2 -> pick λ = 4 * mass * k^2 -> v = ext * sqrt(λ / (m l0)) = ext * k * sqrt(2)? Wait:
        // l0 = 2 -> 2 l0 = 4 -> EPE = λ x^2 / 4. Set ½ m v^2 = λ x^2 / 4 -> v^2 = λ x^2 / (2 m).
        // Pick λ = 2 * m * s^2 -> v = s * x!
        val s = rng.nextInt(2, 5)
        val lambda = 2 * mass * s * s
        val vMax = s * ext
        MathProblem(
            id = id,
            tier = MathTier.FURTHER_MECHANICS,
            topicTag = "[9231.3.4] Hooke Energy → Speed Chain",
            prompt = "A $mass kg mass is released from rest on an elastic string (l₀ = $natLen m, λ = $lambda N) stretched by x = $ext m. Find its speed v when the string returns to natural length.",
            formulaDisplay = "½ m v² = λ x² / (2 l₀)",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$vMax",
            hint = "Equate Elastic Potential Energy λx²/(2l₀) to Kinetic Energy ½mv² and solve for v.",
            solutionSteps = listOf(
                "Compute EPE = $lambda($ext)² / (2·$natLen) = ${(lambda * ext * ext) / 4} J.",
                "Set KE = EPE: ½($mass)v² = ${(lambda * ext * ext) / 4}.",
                "Solve v² = ${(s * ext) * (s * ext)}.",
                "Take positive speed v = $vMax m/s."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    }

    fun synthFurtherMechanics(variant: Int, rng: Random, id: String): MathProblem {
        val m = rng.nextInt(2, 5)
        val u = 10 * rng.nextInt(2, 4)
        val range = (u * u) / 10
        val r = 2
        val vCirc = r * rng.nextInt(2, 4)
        val tension = (m * vCirc * vCirc) / r
        val ans = range + tension
        return MathProblem(
            id = id,
            tier = MathTier.FURTHER_MECHANICS,
            topicTag = "[9231.3.1] Projectile + [9231.3.3] Circular",
            prompt = "Find 45°-launch projectile range R = u²/10 for u = $u m/s, find circular tension T = mv²/r for m = $m kg, r = $r m, v = $vCirc m/s, and add R + T.",
            formulaDisplay = "R = $u²/10;   T = $m·($vCirc)² / $r   ⇒   R + T = ?",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Compute R = ${u * u}/10 and T = $m·${vCirc * vCirc}/$r separately, then sum.",
            solutionSteps = listOf(
                "Projectile range at 45°: R = $u² / 10 = $range m.",
                "Centripetal acceleration: v²/r = ${vCirc * vCirc}/$r = ${(vCirc * vCirc) / r} m/s².",
                "Tension force: T = $m × ${(vCirc * vCirc) / r} = $tension N.",
                "Sum R + T = $range + $tension = $ans."
            ),
            complexity = ProblemComplexity.SYNTHESIS,
            combinedConcepts = listOf("9231.3.1 Projectile Range", "9231.3.3 Circular Tension")
        )
    }

    fun multiFurtherStats(variant: Int, rng: Random, id: String): MathProblem = if (variant % 2 == 0) {
        val b = 6
        // f(x) = c*x on [0, 6] -> c = 2/36 = 1/18. E[X] = 4, E[X^2] = ∫_0^6 (1/18) x^3 dx = (1/18)*(1296/4) = 324/18 = 18. Var(X) = 18 - 16 = 2!
        // Scaled by k: if f(x) on [0, 6k], E[X] = 4k, E[X^2] = 18 k^2, Var(X) = 2 k^2!
        val k = rng.nextInt(1, 4)
        val upper = 6 * k
        val varX = 2 * k * k
        MathProblem(
            id = id,
            tier = MathTier.FURTHER_STATS,
            topicTag = "[9231.4.1] Continuous RV Variance Chain",
            prompt = "Continuous RV X has PDF f(x) = c·x on [0, $upper]. Find normalizing constant c, E[X], E[X²], and enter Var(X) = E[X²] − (E[X])².",
            formulaDisplay = "∫₀^$upper c·x dx = 1  ⇒  Var(X) = E[X²] − (E[X])²",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$varX",
            hint = "Normalize c = 2/$upper², compute E[X] = 2($upper)/3 and E[X²] = $upper²/2, then compute Var(X).",
            solutionSteps = listOf(
                "Normalize: ½ c($upper)² = 1 ⇒ c = 2/${upper * upper}.",
                "Compute mean: E[X] = c($upper³/3) = 2($upper)/3 = ${4 * k}.",
                "Compute second moment: E[X²] = c($upper⁴/4) = $upper²/2 = ${18 * k * k}.",
                "Variance: Var(X) = ${18 * k * k} − (${4 * k})² = $varX."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    } else {
        val mu = rng.nextInt(50, 75)
        val sRoot = 4
        val n = sRoot * sRoot
        val k = rng.nextInt(2, 5)
        val s = k * sRoot
        val tTarget = rng.nextInt(2, 5)
        val xBar = mu + tTarget * k
        val ans = tTarget * tTarget + k
        MathProblem(
            id = id,
            tier = MathTier.FURTHER_STATS,
            topicTag = "[9231.4.2] t-Statistic & SE Chain",
            prompt = "A sample (n = $n, x̄ = $xBar, s = $s) tests H₀: μ = $mu. Find standard error SE = s/√n, t-statistic, and enter t² + SE.",
            formulaDisplay = "SE = s/√n;   t = (x̄ − μ)/SE   ⇒   t² + SE = ?",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Find SE = $s/√$n = $k, then t = ($xBar − $mu)/$k, then evaluate t² + SE.",
            solutionSteps = listOf(
                "Standard error SE = $s / √$n = $s / $sRoot = $k.",
                "Difference from null mean: x̄ − μ = $xBar − $mu = ${xBar - mu}.",
                "Compute t-statistic: t = ${xBar - mu} / $k = $tTarget.",
                "Evaluate t² + SE = ${tTarget * tTarget} + $k = $ans."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    }

    fun synthFurtherStats(variant: Int, rng: Random, id: String): MathProblem {
        val n = rng.nextInt(2, 5) * 5
        val pNum = rng.nextInt(1, 4)
        val pgfMean = (n * pNum) / 5
        val expected = 25
        val chi2 = 2 // +5, -5, +5, -5 -> 100/25 = 4; or +5, -5, 0, 0 -> 50/25 = 2!
        val ans = pgfMean + chi2
        val pStr = "0.${2 * pNum}"
        val qStr = "0.${10 - 2 * pNum}"
        return MathProblem(
            id = id,
            tier = MathTier.FURTHER_STATS,
            topicTag = "[9231.4.5] PGF + [9231.4.3] χ² Synthesis",
            prompt = "Find E[X] = G_X'(1) for G_X(t) = ($qStr + ${pStr}t)^$n, compute χ² for observed {30, 20, 25, 25} vs. E = 25, and enter E[X] + χ².",
            formulaDisplay = "E[X] = G'(1);   χ² = ∑(O − 25)² / 25",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Evaluate G'(1) = $n × $pStr and χ² = (5² + (−5)² + 0 + 0)/25 = 2, then sum.",
            solutionSteps = listOf(
                "Differentiate PGF at t = 1: G'(1) = $n · $pStr = $pgfMean.",
                "Compute χ² deviations: (30 − 25)² + (20 − 25)² = 25 + 25 = 50.",
                "Divide by E = 25: χ² = 50 / 25 = 2.",
                "Sum E[X] + χ² = $pgfMean + 2 = $ans."
            ),
            complexity = ProblemComplexity.SYNTHESIS,
            combinedConcepts = listOf("9231.4.5 PGF Mean", "9231.4.3 Chi-Squared Fit")
        )
    }

    // endregion

    // region University (ABET & NCEES FE Tiers 11-16)

    fun multiUniCalculus(variant: Int, rng: Random, id: String): MathProblem = if (variant % 2 == 0) {
        val a = rng.nextInt(2, 4)
        val b = rng.nextInt(1, 5)
        val x0 = rng.nextInt(1, 3)
        val base = a * x0 + b
        val ans = base * (2 * a + base)
        MathProblem(
            id = id,
            tier = MathTier.UNI_CALCULUS,
            topicTag = "[FE-CAL2] Product + Chain Rule",
            prompt = "Differentiate f(x) using Product and Chain Rules, then evaluate f'($x0).",
            formulaDisplay = "f(x) = (${a}x + $b)² · e^(x − $x0)",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Apply d/dx[u·v] = u'v + uv' with u = (${a}x + $b)²; at x = $x0, e⁰ = 1.",
            solutionSteps = listOf(
                "Chain rule on u(x): u'(x) = ${2 * a}(${a}x + $b).",
                "Product rule: f'(x) = ${2 * a}(${a}x + $b)e^(x−$x0) + (${a}x + $b)²e^(x−$x0).",
                "Evaluate at x = $x0 (e⁰ = 1): ${2 * a}($base) + ($base)².",
                "Compute ${2 * a * base} + ${base * base} = $ans."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    } else {
        val k = rng.nextInt(2, 6)
        val m = rng.nextInt(1, 5)
        val ans = k + m
        MathProblem(
            id = id,
            tier = MathTier.UNI_CALCULUS,
            topicTag = "[FE-CAL3] Integration by Parts Bounds",
            prompt = "Apply Integration by Parts on ln(x) and evaluate the definite integral from 1 to e.",
            formulaDisplay = "∫₁ᵉ ( ${k}·ln(x) + $m/x ) dx",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Use ∫ ln(x) dx = x·ln(x) − x and evaluate F(e) − F(1).",
            solutionSteps = listOf(
                "Integration by parts yields ∫ ln(x) dx = x·ln(x) − x.",
                "Full antiderivative: F(x) = $k(x·ln(x) − x) + $m·ln(x).",
                "At x = e: F(e) = $k(e − e) + $m(1) = $m.",
                "At x = 1: F(1) = $k(0 − 1) + 0 = −$k ⇒ F(e) − F(1) = $ans."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    }

    fun synthUniCalculus(variant: Int, rng: Random, id: String): MathProblem {
        val k = rng.nextInt(2, 5)
        val lim = 2 * k // lim_{x->0} (e^(2k x) - 1)/x = 2k
        val arc = 5 * rng.nextInt(1, 3) // arc length of 3/4 x on [0, 4m]
        val upperX = (arc / 5) * 4
        val ans = lim + arc
        return MathProblem(
            id = id,
            tier = MathTier.UNI_CALCULUS,
            topicTag = "[FE-CAL1] L'Hôpital + [FE-CAL4] Arc Length",
            prompt = "Evaluate L = lim_{x→0} (e^(${2 * k}x) − 1)/x and arc length s of y = (3/4)x on [0, $upperX], then enter L + s.",
            formulaDisplay = "L = lim_{x→0} (e^(${2 * k}x) − 1)/x;   s = ∫₀^$upperX √(1 + 9/16) dx",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Use L'Hôpital's rule for L = ${2 * k} and integrate constant √(25/16) = 5/4 on [0, $upperX].",
            solutionSteps = listOf(
                "Apply L'Hôpital's Rule: L = lim_{x→0} ${2 * k}e^(${2 * k}x) / 1 = $lim.",
                "Simplify arc-length integrand: √(1 + 9/16) = 5/4.",
                "Integrate over [0, $upperX]: s = (5/4) × $upperX = $arc.",
                "Sum L + s = $lim + $arc = $ans."
            ),
            complexity = ProblemComplexity.SYNTHESIS,
            combinedConcepts = listOf("FE-CAL1 L'Hôpital's Rule", "FE-CAL4 Arc Length")
        )
    }

    fun multiUniLinearAlgebra(variant: Int, rng: Random, id: String): MathProblem = if (variant % 2 == 0) {
        val l1 = rng.nextInt(1, 4)
        val l2 = l1 + rng.nextInt(2, 5)
        val a11 = 2 * l1 - l2
        val a12 = l2 - l1
        val a21 = 2 * l1 - 2 * l2
        val a22 = 2 * l2 - l1
        val tr = l1 + l2
        val det = l1 * l2
        val ans = l2 * l2 - l1 * l1
        MathProblem(
            id = id,
            tier = MathTier.UNI_LINEAR_ALGEBRA,
            topicTag = "[FE-LA2] Characteristic Roots & Gap",
            prompt = "Solve λ² − tr(A)λ + det(A) = 0 for eigenvalues λ₁ < λ₂, and compute λ₂² − λ₁².",
            formulaDisplay = "A = [[$a11, $a12], [$a21, $a22]]",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Compute trace tr(A) and determinant det(A) first, then factor the quadratic.",
            solutionSteps = listOf(
                "Compute trace: tr(A) = $a11 + $a22 = $tr.",
                "Compute determinant: det(A) = ($a11)($a22) − ($a12)($a21) = $det.",
                "Factor λ² − ${tr}λ + $det = 0 ⇒ λ₁ = $l1, λ₂ = $l2.",
                "Compute λ₂² − λ₁² = ${l2 * l2} − ${l1 * l1} = $ans."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    } else {
        val k = rng.nextInt(1, 4)
        val m = rng.nextInt(1, 3)
        val vx = k - 2 * m
        val vy = 2 * k + m
        val dotVu = vx + 2 * vy
        val residSq = m * m * 5
        MathProblem(
            id = id,
            tier = MathTier.UNI_LINEAR_ALGEBRA,
            topicTag = "[FE-VEC] Orthogonal Residual Norm²",
            prompt = "Compute p = proj_u(v), orthogonal residual r = v − p, and enter ‖r‖².",
            formulaDisplay = "u = ⟨1, 2⟩,   v = ⟨$vx, $vy⟩",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$residSq",
            hint = "Use p = ((v·u)/(u·u))·u, subtract p from v, then square and sum components.",
            solutionSteps = listOf(
                "Dot products: v · u = $dotVu,  u · u = 5.",
                "Projection: p = ($dotVu / 5)⟨1, 2⟩ = ⟨$k, ${2 * k}⟩.",
                "Residual: r = v − p = ⟨${-2 * m}, $m⟩.",
                "‖r‖² = (${-2 * m})² + $m² = $residSq."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    }

    fun synthUniLinearAlgebra(variant: Int, rng: Random, id: String): MathProblem {
        val a11 = rng.nextInt(2, 5)
        val a12 = 1
        val a21 = 1
        val a22 = rng.nextInt(3, 6)
        val det = a11 * a22 - a12 * a21
        val u1 = 2
        val u2 = 3
        val v1 = 1
        val v2 = 4
        val dot = u1 * v1 + u2 * v2
        val ans = det + dot
        return MathProblem(
            id = id,
            tier = MathTier.UNI_LINEAR_ALGEBRA,
            topicTag = "[FE-LA1] Matrix Det + [FE-VEC] Projection",
            prompt = "Compute det(A) for A = [[$a11, $a12], [$a21, $a22]] and dot product ⟨$u1, $u2⟩·⟨$v1, $v2⟩, then sum them.",
            formulaDisplay = "det(A) + ⟨$u1, $u2⟩·⟨$v1, $v2⟩",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Evaluate det(A) = $a11·$a22 − 1·1 and dot product $u1·$v1 + $u2·$v2.",
            solutionSteps = listOf(
                "Determinant: det(A) = $a11($a22) − 1 = $det.",
                "Vector dot product: $u1($v1) + $u2($v2) = $dot.",
                "Combine scalar invariants: $det + $dot = $ans.",
                "Total = $ans."
            ),
            complexity = ProblemComplexity.SYNTHESIS,
            combinedConcepts = listOf("FE-LA1 Determinant", "FE-VEC Dot Product")
        )
    }

    fun multiUniMultivariable(variant: Int, rng: Random, id: String): MathProblem = if (variant % 2 == 0) {
        val m = rng.nextInt(1, 4)
        val fx = 3 * m
        val fy = 4 * m
        val a = if (fy % 2 == 0) 2 else 1
        val b = (fy - a) / 2
        val c = 2 * a - fx
        val ans = 5 * m
        val bSign = if (b >= 0) "+ ${b}y²" else "− ${-b}y²"
        val cSign = if (c >= 0) "− ${c}x" else "+ ${-c}x"
        MathProblem(
            id = id,
            tier = MathTier.UNI_MULTIVARIABLE,
            topicTag = "[FE-MVC1] Directional Derivative",
            prompt = "Find ∇f(1, 1), normalize v = ⟨3, 4⟩ to û, and compute directional derivative D_u f(1, 1) = ∇f · û.",
            formulaDisplay = "f(x, y) = ${a}x²y $bSign $cSign,   v = ⟨3, 4⟩",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Find partials f_x, f_y at (1, 1), divide v by ‖v‖ = 5, and take dot product.",
            solutionSteps = listOf(
                "Partial derivatives give ∇f(1, 1) = ⟨$fx, $fy⟩.",
                "Normalize v: ‖v‖ = √(3² + 4²) = 5 ⇒ û = ⟨3/5, 4/5⟩.",
                "Dot product: (3($fx) + 4($fy)) / 5 = ${3 * fx + 4 * fy} / 5.",
                "Directional derivative = $ans."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    } else {
        val k = rng.nextInt(1, 4)
        val a = rng.nextInt(2, 4)
        val ans = 3 * k * a * a * a
        MathProblem(
            id = id,
            tier = MathTier.UNI_MULTIVARIABLE,
            topicTag = "[FE-MVC3] Triangular Iterated Integral",
            prompt = "Evaluate the iterated double integral over 0 ≤ y ≤ x, 0 ≤ x ≤ $a.",
            formulaDisplay = "∫₀^$a ∫₀ˣ (${6 * k}x + ${6 * k}y) dy dx",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Integrate wrt y from 0 to x first, then integrate wrt x from 0 to $a.",
            solutionSteps = listOf(
                "Inner antiderivative in y: ${6 * k}xy + ${3 * k}y².",
                "Evaluate y ∈ [0, x]: ${9 * k}x².",
                "Integrate outer variable: ∫₀^$a ${9 * k}x² dx = [${3 * k}x³]₀^$a.",
                "Result = ${3 * k}·($a)³ = $ans."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    }

    fun synthUniMultivariable(variant: Int, rng: Random, id: String): MathProblem {
        val a = rng.nextInt(2, 5)
        val b = rng.nextInt(2, 5)
        val c = rng.nextInt(1, 4)
        val x0 = 2
        val div = 2 * a * x0 + b + c
        val gx = a * x0 + b
        val ans = div + gx
        return MathProblem(
            id = id,
            tier = MathTier.UNI_MULTIVARIABLE,
            topicTag = "[FE-MVC2] Divergence + [FE-MVC1] Gradient",
            prompt = "Compute div(⟨${a}x², ${b}y, ${c}z⟩) at x = $x0 and ∂(${a}x²/2 + ${b}x)/∂x at x = $x0, then add them.",
            formulaDisplay = "(∇ · F + ∂g/∂x) at x = $x0",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Compute ∇·F = ${2 * a}x + $b + $c and ∂g/∂x = ${a}x + $b at x = $x0, then sum.",
            solutionSteps = listOf(
                "Divergence: ∇·F = ${2 * a}x + $b + $c ⇒ at x = $x0: $div.",
                "Partial derivative: ∂g/∂x = ${a}x + $b ⇒ at x = $x0: $gx.",
                "Verify individual components ($div and $gx).",
                "Combine: $div + $gx = $ans."
            ),
            complexity = ProblemComplexity.SYNTHESIS,
            combinedConcepts = listOf("FE-MVC2 Divergence", "FE-MVC1 Partial Gradients")
        )
    }

    fun multiUniOdesNumerical(variant: Int, rng: Random, id: String): MathProblem = if (variant % 2 == 0) {
        val r1 = rng.nextInt(1, 3)
        val r2 = r1 + rng.nextInt(1, 4)
        val c1 = rng.nextInt(1, 5)
        val c2 = rng.nextInt(1, 5)
        val y0 = c1 + c2
        val yp0 = r1 * c1 + r2 * c2
        val ans = 2 * c1 + c2
        MathProblem(
            id = id,
            tier = MathTier.UNI_ODES_NUMERICAL,
            topicTag = "[FE-ODE1] 2nd-Order Linear IVP",
            prompt = "Solve y(t) = C₁e^(${r1}t) + C₂e^(${r2}t) from the IVP below, then compute 2C₁ + C₂.",
            formulaDisplay = "y'' − ${r1 + r2}y' + ${r1 * r2}y = 0,  y(0) = $y0,  y'(0) = $yp0",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Factor the characteristic polynomial, solve C₁ + C₂ = $y0 and ${r1}C₁ + ${r2}C₂ = $yp0.",
            solutionSteps = listOf(
                "Characteristic roots: r = $r1, $r2.",
                "Initial conditions give C₁ + C₂ = $y0 and ${r1}C₁ + ${r2}C₂ = $yp0.",
                "Eliminate C₁: C₂ = $c2, so C₁ = $c1.",
                "Compute 2C₁ + C₂ = 2($c1) + $c2 = $ans."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    } else {
        // Two Newton-Raphson / Trapezoidal chained steps
        val m = rng.nextInt(2, 4)
        val x0 = 2 * m
        val c = x0 * x0 - 2 * x0 // f(x) = x^2 - c -> x1 = x0 - 1
        val x1 = x0 - 1
        val y0 = x1 * x1
        val y1 = x0 * x0
        // Trapezoidal area on [0, 2] with width h = 2: I = (h/2)(y0 + y1) = y0 + y1
        val trap = y0 + y1
        MathProblem(
            id = id,
            tier = MathTier.UNI_ODES_NUMERICAL,
            topicTag = "[FE-NUM1] Newton Step → [FE-NUM2] Trapezoidal",
            prompt = "Run 1 Newton-Raphson step on f(x) = x² − $c from x₀ = $x0 to get x₁, then compute Trapezoidal area I = ½(2)(x₁² + x₀²) on [0, 2].",
            formulaDisplay = "x₁ = x₀ − f(x₀)/f'(x₀);   I = (2/2)(x₁² + x₀²)",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$trap",
            hint = "Find x₁ = $x0 − 1 = $x1, square both x₁ and $x0, and sum them.",
            solutionSteps = listOf(
                "Evaluate f($x0) = ${2 * x0} and f'($x0) = ${2 * x0}.",
                "Newton step: x₁ = $x0 − 1 = $x1.",
                "Compute endpoint values: y₀ = $x1² = $y0,  y₁ = $x0² = $y1.",
                "Trapezoidal quadrature: I = (2/2)($y0 + $y1) = $trap."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    }

    fun synthUniOdesNumerical(variant: Int, rng: Random, id: String): MathProblem {
        val yInf = rng.nextInt(4, 10)
        val denom = rng.nextInt(2, 5)
        val num = yInf * denom
        val y0 = 2
        val y1 = 5
        val y2 = 3
        val simp = y0 + 4 * y1 + y2 // h = 3 -> (3/3)(y0 + 4y1 + y2)
        val ans = yInf + simp
        return MathProblem(
            id = id,
            tier = MathTier.UNI_ODES_NUMERICAL,
            topicTag = "[FE-ODE2] Laplace + [FE-NUM2] Simpson",
            prompt = "Find steady-state y_∞ = lim_{s→0} s·[$num / (s(s + $denom))] via Laplace FVT, find Simpson's 1/3 integral for h = 3, y = {$y0, $y1, $y2}, and add them.",
            formulaDisplay = "y_∞ + (3/3)($y0 + 4($y1) + $y2)",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Compute y_∞ = $num/$denom and Simpson integral = $y0 + 4($y1) + $y2, then sum.",
            solutionSteps = listOf(
                "Final Value Theorem: y_∞ = lim_{s→0} $num / (s + $denom) = $yInf.",
                "Simpson's 1/3 rule factor: h/3 = 3/3 = 1.",
                "Weighted sum: $y0 + 4($y1) + $y2 = $simp.",
                "Combine both outputs: $yInf + $simp = $ans."
            ),
            complexity = ProblemComplexity.SYNTHESIS,
            combinedConcepts = listOf("FE-ODE2 Laplace Final Value", "FE-NUM2 Simpson Quadrature")
        )
    }

    fun multiUniProbStats(variant: Int, rng: Random, id: String): MathProblem = if (variant % 2 == 0) {
        val mean = rng.nextInt(15, 25)
        val d = rng.nextInt(3, 7)
        val s2 = d * d
        val n = 9
        val margin = (2 * d) / 3
        // If d = 3 or 6 -> (2*d)/3 exact integer! Pick d = 3 or 6:
        val dClean = if (rng.nextBoolean()) 3 else 6
        val s2Clean = dClean * dClean
        val marginClean = (2 * dClean) / 3
        val ans = s2Clean + marginClean
        MathProblem(
            id = id,
            tier = MathTier.UNI_PROB_STATS,
            topicTag = "[FE-PS1] Variance → [FE-PS4] Confidence Bound",
            prompt = "Sample {${mean - dClean}, $mean, ${mean + dClean}} gives sample std dev s. For n = $n and z = 2, compute s² + Margin of Error (z·s/√n).",
            formulaDisplay = "s² = ∑(xᵢ − x̄)² / 2;   E = 2·(s / √9)",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Find s² = $dClean², take s = $dClean, compute E = 2($dClean/3), then add s² + E.",
            solutionSteps = listOf(
                "Sample mean x̄ = $mean; deviations are −$dClean, 0, +$dClean.",
                "Sample variance: s² = (${dClean * dClean} + 0 + ${dClean * dClean}) / 2 = $s2Clean, so s = $dClean.",
                "CLT margin of error (n = 9): E = 2($dClean / √9) = 2($dClean / 3) = $marginClean.",
                "Combine s² + E = $s2Clean + $marginClean = $ans."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    } else {
        val df1 = rng.nextInt(2, 5)
        val df2 = rng.nextInt(6, 12)
        val msW = rng.nextInt(2, 5)
        val fRatio = rng.nextInt(3, 8)
        val msB = fRatio * msW
        val ssB = msB * df1
        val ssW = msW * df2
        val total = msB + fRatio
        MathProblem(
            id = id,
            tier = MathTier.UNI_PROB_STATS,
            topicTag = "[FE-PS5] One-Way ANOVA Chain",
            prompt = "In ANOVA, SS_between = $ssB (df₁ = $df1) and SS_within = $ssW (df₂ = $df2). Compute MS_between, F-ratio, and enter MS_between + F.",
            formulaDisplay = "MS_B = SS_B/df₁;   F = MS_B / MS_W   ⇒   MS_B + F = ?",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$total",
            hint = "Compute MS_B = $ssB/$df1 and MS_W = $ssW/$df2, find F = MS_B/MS_W, then add MS_B + F.",
            solutionSteps = listOf(
                "Compute mean squares: MS_B = $ssB / $df1 = $msB.",
                "Compute error mean square: MS_W = $ssW / $df2 = $msW.",
                "Compute F-statistic: F = $msB / $msW = $fRatio.",
                "Enter MS_B + F = $msB + $fRatio = $total."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    }

    fun synthUniProbStats(variant: Int, rng: Random, id: String): MathProblem {
        val lambda = rng.nextInt(3, 7)
        val secondMoment = lambda + lambda * lambda
        val margin = 4 // z=2, sigma=10, n=25 -> E = 2*(10/5) = 4
        val ans = secondMoment + margin
        return MathProblem(
            id = id,
            tier = MathTier.UNI_PROB_STATS,
            topicTag = "[FE-PS3] Poisson + [FE-PS4] CLT CI",
            prompt = "Compute E[X²] for X ~ Poisson(λ = $lambda) and CI margin E = 2(σ/√n) for σ = 10, n = 25, then enter E[X²] + E.",
            formulaDisplay = "E[X²] = λ + λ²;   E = 2(10 / √25)",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Use Poisson identity Var(X) = E[X] = $lambda so E[X²] = $lambda + $lambda², and add E = 2(10/5) = 4.",
            solutionSteps = listOf(
                "For Poisson($lambda), E[X] = $lambda and Var(X) = $lambda.",
                "Second moment: E[X²] = $lambda + $lambda² = $secondMoment.",
                "Margin of error: E = 2 × (10 / √25) = 2 × 2 = 4.",
                "Sum E[X²] + E = $secondMoment + 4 = $ans."
            ),
            complexity = ProblemComplexity.SYNTHESIS,
            combinedConcepts = listOf("FE-PS3 Poisson Moments", "FE-PS4 CLT Margin")
        )
    }

    fun multiUniFourierPdes(variant: Int, rng: Random, id: String): MathProblem = if (variant % 2 == 0) {
        val n = rng.nextInt(2, 5)
        val alpha = rng.nextInt(2, 5)
        val amp = rng.nextInt(2, 6)
        val kDecay = n * n * alpha
        val ans = kDecay + amp
        MathProblem(
            id = id,
            tier = MathTier.UNI_FOURIER_PDES,
            topicTag = "[ABET-PDE2] Heat PDE IBVP Decay",
            prompt = "Separate u(x,t) = A·e^(−K·π²t)·sin(${n}πx) solving u_t = ${alpha}u_xx, u(0,t)=u(1,t)=0, u(x,0)=${amp}sin(${n}πx). Enter K + A.",
            formulaDisplay = "u_t = ${alpha}u_xx,   u(x, 0) = ${amp}·sin(${n}πx)",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Find λ_$n = (${n}π)², deduce K = ${alpha}·${n}², and match amplitude A = $amp.",
            solutionSteps = listOf(
                "Spatial BVP X'' + λX = 0 on [0, 1] yields λ_$n = ${n * n}π².",
                "Time ODE T'(t) = −${alpha}(${n * n}π²)T(t) gives K = ${alpha * n * n}.",
                "Match initial condition u(x, 0): A = $amp.",
                "Compute K + A = $kDecay + $amp = $ans."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    } else {
        val k = rng.nextInt(1, 5)
        val m = -6 * k
        MathProblem(
            id = id,
            tier = MathTier.UNI_FOURIER_PDES,
            topicTag = "[ABET-PDE2] Harmonic Laplace Polynomial",
            prompt = "Find constant m so that the quartic polynomial u(x, y) is harmonic everywhere (∇²u = 0).",
            formulaDisplay = "u(x, y) = ${k}x⁴ + m·x²y² + ${k}y⁴,   u_xx + u_yy = 0",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$m",
            hint = "Compute u_xx and u_yy, factor out (x² + y²), and set its coefficient to 0.",
            solutionSteps = listOf(
                "First partials: u_x = ${4 * k}x³ + 2m·xy²,  u_y = 2m·x²y + ${4 * k}y³.",
                "Second partials: u_xx = ${12 * k}x² + 2m·y²,  u_yy = 2m·x² + ${12 * k}y².",
                "Add for Laplacian: (${12 * k} + 2m)(x² + y²) = 0.",
                "Solve ${12 * k} + 2m = 0 ⇒ m = $m."
            ),
            complexity = ProblemComplexity.MULTI_STEP
        )
    }

    fun synthUniFourierPdes(variant: Int, rng: Random, id: String): MathProblem {
        val n = rng.nextInt(2, 5)
        val lambda = n * n
        val alpha = rng.nextInt(2, 4)
        val kDecay = n * n * alpha
        val ans = lambda + kDecay
        return MathProblem(
            id = id,
            tier = MathTier.UNI_FOURIER_PDES,
            topicTag = "[ABET-BVP] Eigenmode + [ABET-PDE2] Heat",
            prompt = "Compute Sturm-Liouville eigenvalue λ_$n for X'' + λX = 0 on [0, π], find Heat PDE decay factor K = ${alpha}·${n}², and enter λ_$n + K.",
            formulaDisplay = "λ_$n = $n²;   K = ${alpha}·$n²   ⇒   λ_$n + K = ?",
            inputType = ProblemInputType.NUMERIC,
            correctAnswer = "$ans",
            hint = "Find λ_$n = $n² and K = $alpha·$n², then add them.",
            solutionSteps = listOf(
                "Eigenfunction sin(${n}x) on [0, π] has eigenvalue λ_$n = $n² = $lambda.",
                "Heat mode decay factor on [0, 1] is K = $alpha × $lambda = $kDecay.",
                "Verify both spectral parameters ($lambda and $kDecay).",
                "Sum λ_$n + K = $lambda + $kDecay = $ans."
            ),
            complexity = ProblemComplexity.SYNTHESIS,
            combinedConcepts = listOf("ABET-BVP Sturm-Liouville", "ABET-PDE2 Thermal Decay")
        )
    }

    // endregion
}
