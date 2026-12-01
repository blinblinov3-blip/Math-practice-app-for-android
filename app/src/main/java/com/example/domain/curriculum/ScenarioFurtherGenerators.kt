package com.example.domain.curriculum

import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemComplexity
import com.example.domain.model.ProblemInputType
import kotlin.random.Random

internal object ScenarioFurtherGenerators {

    fun generate(
        tier: MathTier,
        slot: Int,
        level: Int,
        rng: Random,
        id: String
    ): MathProblem = when (tier) {
        MathTier.FURTHER_PURE_1 -> furtherPure1(slot, level, rng, id)
        MathTier.FURTHER_PURE_2 -> furtherPure2(slot, level, rng, id)
        MathTier.FURTHER_MECHANICS -> furtherMechanics(slot, level, rng, id)
        MathTier.FURTHER_STATS -> furtherStats(slot, level, rng, id)
        else -> furtherPure1(slot, level, rng, id)
    }

    // Tier 7: CAIE 9231 Paper 1
    private fun furtherPure1(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    val sumR = rng.nextInt(5, 11)
                    val pairProd = rng.nextInt(4, 12)
                    val sumSq = sumR * sumR - 2 * pairProd
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_PURE_1,
                        topicTag = "[9231.1.1] Scenario · Characteristic Modes",
                        prompt = "A 3-axis structural controller has cubic characteristic polynomial t³ − ${sumR}t² + ${pairProd}t − 6 = 0 whose roots α, β, γ are system decay rates. Using Vieta's symmetric relations, what is α² + β² + γ²?",
                        formulaDisplay = "α² + β² + γ² = (α+β+γ)² − 2(αβ+βγ+γα) = $sumR² − 2($pairProd)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$sumSq",
                        hint = "Apply α² + β² + γ² = (∑α)² − 2∑αβ using ∑α = $sumR and ∑αβ = $pairProd.",
                        solutionSteps = listOf(
                            "Read Vieta sums from t³ − ${sumR}t² + ${pairProd}t − 6 = 0: ∑α = $sumR, ∑αβ = $pairProd.",
                            "Expand identity: (∑α)² = α² + β² + γ² + 2∑αβ.",
                            "Compute $sumR² − 2($pairProd) = ${sumR * sumR} − ${2 * pairProd} = $sumSq."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                1 -> {
                    val a = rng.nextInt(2, 5)
                    val d = rng.nextInt(2, 6)
                    val b = rng.nextInt(1, 5)
                    val c = rng.nextInt(1, 4)
                    val detVal = a * d - b * c
                    val areaBefore = rng.nextInt(5, 12)
                    val areaAfter = kotlin.math.abs(detVal) * areaBefore
                    val frameTag = rng.nextInt(10, 40)
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_PURE_1,
                        topicTag = "[9231.1.4] Scenario · Robotic Mesh Scaling",
                        prompt = "On CAD frame #$frameTag, a finite-element triangle of area $areaBefore cm² undergoes linear transformation matrix M = [[$a, $b], [$c, $d]]. What is the transformed triangle's area in cm²?",
                        formulaDisplay = "|det(M)| = |$a·$d − $b·$c|;   A' = |det(M)| · $areaBefore",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$areaAfter",
                        hint = "Ignore frame #$frameTag. Compute |det(M)| = |ad − bc| and multiply by the original area $areaBefore cm².",
                        solutionSteps = listOf(
                            "Filter distractor: CAD frame #$frameTag is a label.",
                            "Compute matrix determinant: det(M) = ($a)($d) − ($b)($c) = $detVal.",
                            "Take absolute area scale factor: |det(M)| = ${kotlin.math.abs(detVal)}.",
                            "Multiply original area: ${kotlin.math.abs(detVal)} × $areaBefore = $areaAfter cm²."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                else -> {
                    val n = rng.nextInt(4, 9)
                    // Sum_{r=1}^n (1/(r(r+1))) = n / (n+1), or telescoping Sum_{r=1}^n (2r + 1) = n(n+2)
                    val telescope = n * (n + 2)
                    val vietaSum = rng.nextInt(4, 8)
                    val total = telescope + vietaSum
                    val batchTag = rng.nextInt(30, 70)
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_PURE_1,
                        topicTag = "[9231.1.3] Scenario · Series & Roots",
                        prompt = "Signal processor #$batchTag evaluates cumulative gain ∑_{r=1}^{$n} [(r+1)² − r²] alongside a quadratic filter t² − ${vietaSum}t + 3 = 0 with roots α, β. What is the sum of the telescoping gain and (α + β)?",
                        formulaDisplay = "∑_{r=1}^$n [(r+1)² − r²] = ($n+1)² − 1;   α + β = $vietaSum",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$total",
                        hint = "Ignore processor #$batchTag. Telescope the sum to ($n+1)² − 1, add the Vieta root sum α + β = $vietaSum.",
                        solutionSteps = listOf(
                            "Filter distractor: processor #$batchTag is an ID.",
                            "Apply method of differences: ∑_{r=1}^$n [(r+1)² − r²] = ($n+1)² − 1² = $telescope.",
                            "Extract Vieta root sum from t² − ${vietaSum}t + 3 = 0: α + β = $vietaSum.",
                            "Add both quantities: $telescope + $vietaSum = $total."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Method of Differences (9231.1.3)", "Roots of Equations (9231.1.1)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
            }
        } else {
            when (level) {
                0 -> {
                    val n = rng.nextInt(3, 6)
                    val sumCubes = (n * (n + 1) / 2) * (n * (n + 1) / 2)
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_PURE_1,
                        topicTag = "[9231.1.3] Scenario · Cubic Load Sum",
                        prompt = "A multi-layer neural cache stores r³ weights in layer r for r = 1, 2, ..., $n. What is the total number of weights across all $n layers?",
                        formulaDisplay = "∑_{r=1}^$n r³ = [ $n($n+1) / 2 ]²",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$sumCubes",
                        hint = "Use the standard summation identity ∑ r³ = [n(n+1)/2]² with n = $n.",
                        solutionSteps = listOf(
                            "Compute triangular number T_$n = $n($n + 1)/2 = ${n * (n + 1) / 2}.",
                            "Square the result: (${n * (n + 1) / 2})² = $sumCubes.",
                            "Total stored weights = $sumCubes."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
                1 -> {
                    val k = rng.nextInt(2, 5)
                    val c = k * k
                    // Cross product u = <k, 0, 0> x <0, k, 0> = <0, 0, k^2>, plane normal dot
                    val vx = rng.nextInt(1, 4)
                    val vy = rng.nextInt(2, 5)
                    val crossMag = vx * vx + vy * vy // wait: orthogonal u=<vx, vy, 0> and v=<0, 0, k> -> |u x v| = k * sqrt(...) -> make integer with 3-4-5!
                    val scale = rng.nextInt(1, 4)
                    val ax = 3 * scale
                    val ay = 4 * scale
                    val area = 5 * scale * k
                    val bayId = rng.nextInt(11, 35)
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_PURE_1,
                        topicTag = "[9231.1.6] Scenario · Vector Truss Plane",
                        prompt = "At structural bay #$bayId, two truss struts span vectors u = ⟨$ax, $ay, 0⟩ and v = ⟨0, 0, $k⟩ meters. What is the area in square meters of the parallelogram spanned by u and v (equal to |u × v|)?",
                        formulaDisplay = "|u × v| = |⟨${ay * k}, −${ax * k}, 0⟩| = √(${ay * k}² + ${ax * k}²)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$area",
                        hint = "Ignore bay #$bayId. Compute u × v, then take its Euclidean magnitude.",
                        solutionSteps = listOf(
                            "Filter distractor: bay #$bayId is a location code.",
                            "Compute cross product: u × v = ⟨$ay·$k, −$ax·$k, 0⟩.",
                            "Factor $k: |u × v| = $k · √($ax² + $ay²) = $k × ${5 * scale}.",
                            "Parallelogram area = $area m²."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                else -> {
                    val r = rng.nextInt(2, 5) * 2
                    // Polar area of r = a over theta in [0, pi/2] is (1/2) * a^2 * (pi/2) = a^2 * pi / 4
                    val sectorCoeff = (r * r) / 4
                    val a11 = rng.nextInt(2, 5)
                    val a22 = rng.nextInt(3, 6)
                    val det = a11 * a22
                    val combo = sectorCoeff + det
                    val radarTag = rng.nextInt(70, 99)
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_PURE_1,
                        topicTag = "[9231.1.5] Scenario · Polar Scan & Matrix",
                        prompt = "Radar dome #$radarTag sweeps a constant polar radius r = $r from θ = 0 to θ = π/2, and feeds data into a diagonal gain matrix [[$a11, 0], [0, $a22]]. What is the sum of the π-coefficient of the swept polar area and det(G)?",
                        formulaDisplay = "A = (1/2)∫₀^(π/2) $r² dθ = ${sectorCoeff}π;   det(G) = $a11·$a22",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$combo",
                        hint = "Ignore dome #$radarTag. Evaluate polar area A = (1/2)r²(π/2) for the π-coefficient, compute det(G) = $a11×$a22, and add.",
                        solutionSteps = listOf(
                            "Filter distractor: dome #$radarTag is a label.",
                            "Polar area A = (1/2)($r)²(π/2) = ${sectorCoeff}π ⇒ π-coefficient is $sectorCoeff.",
                            "Matrix determinant det(G) = $a11 × $a22 = $det.",
                            "Combined total: $sectorCoeff + $det = $combo."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Polar Areas (9231.1.5)", "Matrix Determinants (9231.1.4)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
            }
        }
    }

    // Tier 8: CAIE 9231 Paper 2
    private fun furtherPure2(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    val l1 = rng.nextInt(3, 8)
                    val l2 = rng.nextInt(2, 7)
                    val off = rng.nextInt(1, 5)
                    val trace = l1 + l2
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_PURE_2,
                        topicTag = "[9231.2.2] Scenario · Principal Stress Trace",
                        prompt = "A 2D stress-tensor matrix [[$l1, $off], [0, $l2]] acts on a composite wing spar. What is the sum of its two principal eigenvalues λ₁ + λ₂?",
                        formulaDisplay = "λ₁ + λ₂ = tr(A) = $l1 + $l2",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$trace",
                        hint = "For an upper-triangular matrix, the eigenvalues sit on the main diagonal (and their sum equals the matrix trace).",
                        solutionSteps = listOf(
                            "Write characteristic equation ($l1 − λ)($l2 − λ) = 0.",
                            "Identify eigenvalues λ₁ = $l1 and λ₂ = $l2.",
                            "Sum λ₁ + λ₂ = $l1 + $l2 = $trace."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                1 -> {
                    val n = rng.nextInt(3, 6)
                    val r = 2
                    // De Moivre: (2(cos theta + i sin theta))^n has modulus 2^n
                    val modPow = 1 shl n
                    val thetaDeg = rng.nextInt(12, 30)
                    val cableNo = rng.nextInt(4, 15)
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_PURE_2,
                        topicTag = "[9231.2.5] Scenario · Harmonic Phasor Power",
                        prompt = "On AC feeder #$cableNo, a phasor z = $r(cos $thetaDeg° + i sin $thetaDeg°) passes through $n cascaded nonlinear stages producing z^$n. By De Moivre's theorem, what is the modulus |z^$n|?",
                        formulaDisplay = "|z^$n| = |z|^$n = $r^$n",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$modPow",
                        hint = "Ignore feeder #$cableNo and angle $thetaDeg°. By De Moivre's theorem, |z^n| = |z|^n.",
                        solutionSteps = listOf(
                            "Filter distractor: feeder #$cableNo and phase $thetaDeg° do not alter the modulus.",
                            "Read base modulus |z| = $r.",
                            "Apply De Moivre's modulus law: |z^$n| = $r^$n.",
                            "Evaluate $r^$n = $modPow."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
                else -> {
                    val a = rng.nextInt(2, 5)
                    val b = rng.nextInt(3, 7)
                    // cosh^2(x) - sinh^2(x) = 1, and Maclaurin of e^(ax) x^2 coeff is a^2 / 2!
                    val aEven = 2 * rng.nextInt(1, 4) // even so a^2 / 2 is integer
                    val macCoeff = (aEven * aEven) / 2
                    val combo = macCoeff + b
                    val sensorId = rng.nextInt(20, 60)
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_PURE_2,
                        topicTag = "[9231.2.3] Scenario · Hyperbolic & Series",
                        prompt = "Channel #$sensorId expands response e^(${aEven}x) as a Maclaurin series while clamping a hyperbolic bridge cable with cosh²(u) − sinh²(u) = 1 scaled by $b. What is the sum of the x² Maclaurin coefficient of e^(${aEven}x) and $b(cosh²u − sinh²u)?",
                        formulaDisplay = "Coeff(x²) in e^(${aEven}x) = $aEven² / 2!;   $b(cosh²u − sinh²u) = $b",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$combo",
                        hint = "Ignore channel #$sensorId. Use e^(kx) = 1 + kx + k²x²/2! + ... and cosh²u − sinh²u = 1.",
                        solutionSteps = listOf(
                            "Filter distractor: channel #$sensorId is an identifier.",
                            "Find x² coefficient of e^(${aEven}x): $aEven² / 2 = $macCoeff.",
                            "Simplify hyperbolic term: $b(cosh²u − sinh²u) = $b(1) = $b.",
                            "Add both values: $macCoeff + $b = $combo."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Maclaurin Series (9231.2.3)", "Hyperbolic Identities (9231.2.1)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
            }
        } else {
            when (level) {
                0 -> {
                    val a = rng.nextInt(2, 6)
                    val b = rng.nextInt(2, 5) * a
                    val yInf = b / a
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_PURE_2,
                        topicTag = "[9231.2.6] Scenario · Steady-State Yield",
                        prompt = "A continuous compounding fund balance satisfies dy/dt + ${a}y = $b. What equilibrium balance y_∞ does the fund approach as t → ∞?",
                        formulaDisplay = "y_∞ = $b / $a",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$yInf",
                        hint = "At steady state dy/dt → 0, leaving ${a}y_∞ = $b.",
                        solutionSteps = listOf(
                            "Set derivative dy/dt = 0 for steady-state equilibrium.",
                            "Solve ${a}y_∞ = $b.",
                            "Equilibrium y_∞ = $yInf."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
                1 -> {
                    val r1 = rng.nextInt(2, 6)
                    val r2 = rng.nextInt(1, 5)
                    val traceSum = r1 + r2
                    val prod = r1 * r2
                    val dampNote = rng.nextInt(15, 45)
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_PURE_2,
                        topicTag = "[9231.2.6] Scenario · Second-Order Characteristic",
                        prompt = "With $dampNote grams of test ballast, a 2nd-order mechanical relay follows y'' + ${traceSum}y' + ${prod}y = 0. What is the PRODUCT of the two characteristic roots r₁ · r₂?",
                        formulaDisplay = "r² + ${traceSum}r + $prod = 0  ⇒  r₁r₂ = $prod",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$prod",
                        hint = "Ignore $dampNote grams. Form r² + ${traceSum}r + $prod = 0 and find r₁·r₂ (constant term).",
                        solutionSteps = listOf(
                            "Filter distractor: ballast $dampNote g is already baked into the coefficients.",
                            "Form characteristic polynomial r² + ${traceSum}r + $prod = 0.",
                            "Factor (r + $r1)(r + $r2) = 0 ⇒ roots −$r1 and −$r2.",
                            "Product (−$r1)(−$r2) = $prod."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                else -> {
                    val a = 2
                    val upper = 100 // improper integral int_0^inf a * e^(-a x) dx = 1, wait let's vary amplitude k
                    val k = rng.nextInt(4, 12)
                    val p = rng.nextInt(2, 5)
                    // Improper integral int_0^inf k * e^(-x) dx = k; plus sum of squares of eigenvalues [[p, 0],[0, 1]] -> p^2 + 1
                    val eigSq = p * p + 1
                    val total = k + eigSq
                    val runTag = rng.nextInt(10, 40)
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_PURE_2,
                        topicTag = "[9231.2.4] Scenario · Improper Decay & Modes",
                        prompt = "Run #$runTag integrates total thermal pulse ∫₀^∞ ${k}e^(−x) dx while diagonalising a 2×2 matrix [[$p, 0], [0, 1]] to compute λ₁² + λ₂². What is the sum of the improper integral and λ₁² + λ₂²?",
                        formulaDisplay = "∫₀^∞ ${k}e^(−x) dx = $k;   λ₁² + λ₂² = $p² + 1²",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$total",
                        hint = "Ignore Run #$runTag. Evaluate lim_{B→∞} [−${k}e^(−x)]₀^B = $k, add $p² + 1².",
                        solutionSteps = listOf(
                            "Filter distractor: Run #$runTag is an identifier.",
                            "Evaluate improper integral: lim_{B→∞} $k(1 − e^(−B)) = $k.",
                            "Read eigenvalues λ₁ = $p, λ₂ = 1 ⇒ λ₁² + λ₂² = ${p * p + 1}.",
                            "Combined sum: $k + ${p * p + 1} = $total."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Improper Integrals (9231.2.4)", "Eigenvalues (9231.2.2)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
            }
        }
    }

    // Tier 9: CAIE 9231 Paper 3 (Further Mechanics)
    private fun furtherMechanics(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    val m = rng.nextInt(2, 6)
                    val r = rng.nextInt(2, 5)
                    val omega = rng.nextInt(3, 7)
                    val force = m * r * omega * omega
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_MECHANICS,
                        topicTag = "[9231.3.3] Scenario · Centrifuge Tension",
                        prompt = "A $m-kilogram test capsule rotates in a horizontal circle of radius $r meters at constant angular speed $omega radians per second. What centripetal tension force in newtons is required?",
                        formulaDisplay = "F = m·r·ω² = $m · $r · $omega²",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$force",
                        hint = "Apply circular motion formula F = mrω².",
                        solutionSteps = listOf(
                            "Identify mass m = $m kg, radius r = $r m, angular velocity ω = $omega rad/s.",
                            "Compute ω² = ${omega * omega} rad²/s².",
                            "Centripetal force F = $m × $r × ${omega * omega} = $force N."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
                1 -> {
                    val k = rng.nextInt(4, 10) * 2 // even k for EPE = 1/2 k x^2
                    val x = rng.nextInt(2, 5)
                    val epe = (k * x * x) / 2
                    val naturalLen = rng.nextInt(3, 8)
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_MECHANICS,
                        topicTag = "[9231.3.4] Scenario · Elastic Buffer Energy",
                        prompt = "A spring bumper of natural length $naturalLen meters and stiffness modulus-over-length k = $k newtons per meter is compressed by $x meters. How many joules of elastic potential energy are stored?",
                        formulaDisplay = "EPE = (1/2) · k · x² = 0.5 · $k · $x²",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$epe",
                        hint = "Ignore natural length $naturalLen m when k = $k N/m and compression x = $x m are given directly. Use EPE = (1/2)kx².",
                        solutionSteps = listOf(
                            "Filter distractor: natural length $naturalLen m is unneeded since compression x = $x m and k = $k N/m are given.",
                            "Square compression: x² = ${x * x} m².",
                            "Multiply: (1/2) × $k × ${x * x} = $epe joules."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                else -> {
                    // Projectile + Collision impulse synthesis
                    val u = rng.nextInt(4, 10) * 2
                    val vAfter = u / 2 // e = 0.5 against wall
                    val vx = 30
                    val vy = 40
                    val tPeak = vy / 10 // g = 10 -> 4 s
                    val range = vx * (2 * tPeak) // 240 m
                    // Make clean variable version:
                    val vx0 = rng.nextInt(10, 20)
                    val vy0 = 10 * rng.nextInt(2, 5) // g = 10 m/s^2
                    val tFlight = (2 * vy0) / 10
                    val horizRange = vx0 * tFlight
                    val mBall = 2
                    val vRebound = vx0 / 2 // if vx0 even? Let's make vx0 = 2 * rng.nextInt(5, 10)
                    val vxEven = 2 * rng.nextInt(5, 10)
                    val rangeClean = vxEven * tFlight
                    val speedRebound = vxEven / 2 // e = 0.5
                    val ans = rangeClean + speedRebound
                    val benchId = rng.nextInt(12, 30)
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_MECHANICS,
                        topicTag = "[9231.3.1] Scenario · Projectile & Impact",
                        prompt = "At range #$benchId (using g = 10 m/s²), a ball launches from flat ground with horizontal speed $vxEven m/s and vertical speed $vy0 m/s, hitting a vertical target wall at the end of its flight with coefficient of restitution e = 0.5. What is the SUM of its horizontal flight distance in meters and its horizontal rebound speed in m/s?",
                        formulaDisplay = "R = $vxEven · (2·$vy0 / 10);   v_rebound = 0.5 · $vxEven",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$ans",
                        hint = "Ignore range #$benchId. Find flight time T = 2($vy0)/10, range R = ${vxEven}T, and rebound speed e·$vxEven = ${vxEven/2}, then add them.",
                        solutionSteps = listOf(
                            "Filter distractor: range #$benchId is a label.",
                            "Flight time to ground level: T = 2($vy0) / 10 = $tFlight seconds.",
                            "Horizontal range: R = $vxEven × $tFlight = $rangeClean meters.",
                            "Newton's restitution law: horizontal rebound speed = 0.5 × $vxEven = $speedRebound m/s.",
                            "Sum: $rangeClean + $speedRebound = $ans."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Projectile Motion (9231.3.1)", "Elastic Restitution (9231.3.6)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
            }
        } else {
            when (level) {
                0 -> {
                    val m1 = rng.nextInt(2, 5)
                    val x1 = rng.nextInt(1, 4)
                    val m2 = rng.nextInt(2, 5)
                    val totalM = m1 + m2
                    val x2 = x1 + totalM // ensures integer CM = x1 + m2!
                    val cm = (m1 * x1 + m2 * x2) / totalM
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_MECHANICS,
                        topicTag = "[9231.3.2] Scenario · Beam Center of Mass",
                        prompt = "A light rigid rod carries a $m1-kg sensor at x = $x1 m and a $m2-kg battery at x = $x2 m. At what coordinate x (in meters) is the system's center of mass located?",
                        formulaDisplay = "x̄ = ($m1·$x1 + $m2·$x2) / ($m1 + $m2)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$cm",
                        hint = "Compute the weighted average (m₁x₁ + m₂x₂) / (m₁ + m₂).",
                        solutionSteps = listOf(
                            "Compute total moment: $m1($x1) + $m2($x2) = ${m1 * x1 + m2 * x2} kg·m.",
                            "Compute total mass: $m1 + $m2 = $totalM kg.",
                            "Center of mass x̄ = ${m1 * x1 + m2 * x2} / $totalM = $cm m."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                1 -> {
                    // Variable force: a(x) = 2k*x, v(0) = 0 -> 1/2 v^2 = k x^2 -> v(x) = sqrt(2k)*x
                    val c = rng.nextInt(2, 6)
                    val x = rng.nextInt(2, 5)
                    val vel = c * x // if a(x) = c^2 * x, then 1/2 v^2 = 1/2 c^2 x^2 -> v = c*x
                    val coeff = c * c
                    val trackId = rng.nextInt(4, 18)
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_MECHANICS,
                        topicTag = "[9231.3.5] Scenario · Variable Thrust Track",
                        prompt = "On magnetic sled track #$trackId, a cart starts from rest at x = 0 and accelerates with variable acceleration a(x) = ${coeff}x m/s². Using v(dv/dx) = a(x), what is its positive speed in m/s at x = $x m?",
                        formulaDisplay = "∫₀^v u du = ∫₀^$x ${coeff}x dx  ⇒  (1/2)v² = (1/2)${coeff}·$x²",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$vel",
                        hint = "Ignore track #$trackId. Integrate v dv = ${coeff}x dx from 0 to $x.",
                        solutionSteps = listOf(
                            "Filter distractor: track #$trackId is a label.",
                            "Set up variable-force ODE: v dv/dx = ${coeff}x.",
                            "Integrate: (1/2)v² = (1/2)${coeff}x² ⇒ v² = ${coeff}($x)² = ${vel * vel}.",
                            "Positive speed v = $vel m/s."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
                else -> {
                    val k = 2 * rng.nextInt(2, 6)
                    val x = rng.nextInt(2, 4)
                    val epe = (k * x * x) / 2
                    val m = 2 // 1/2 m v^2 = EPE -> v^2 = EPE, let's make k = 2 * c^2 * 2? Even simpler: m = 1, k = 2 * s^2 -> EPE = s^2 x^2 -> v = sqrt(2)*... no, m = 2, k = 2 * s^2 -> EPE = s^2 x^2 -> 1/2 (2) v^2 = s^2 x^2 -> v = s*x!
                    val s = rng.nextInt(2, 5)
                    val kClean = 2 * s * s
                    val epeClean = (kClean * x * x) / 2
                    val launchVel = s * x
                    val ans = epeClean + launchVel
                    val labNo = rng.nextInt(3, 19)
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_MECHANICS,
                        topicTag = "[9231.3.4] Scenario · Spring Catapult Energy",
                        prompt = "In prototype launcher #$labNo, a 2-kg puck compresses a spring of stiffness k = $kClean N/m by $x meters and is released onto a frictionless rail. What is the SUM of the stored elastic energy (in joules) and the puck's release speed (in m/s)?",
                        formulaDisplay = "E = (1/2)$kClean($x)² = $epeClean J;   (1/2)(2)v² = $epeClean ⇒ v = $launchVel m/s",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$ans",
                        hint = "Ignore launcher #$labNo. Compute EPE = 0.5·$kClean·$x², equate (1/2)(2)v² = EPE to get v, and sum EPE + v.",
                        solutionSteps = listOf(
                            "Filter distractor: launcher #$labNo is an identifier.",
                            "Compute stored elastic energy: EPE = (1/2)($kClean)($x²) = $epeClean joules.",
                            "Convert all energy to kinetic energy: (1/2)(2)v² = $epeClean ⇒ v = $launchVel m/s.",
                            "Sum energy and speed: $epeClean + $launchVel = $ans."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Hooke's Elastic Energy (9231.3.4)", "Work-Energy Variable Motion (9231.3.5)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
            }
        }
    }

    // Tier 10: CAIE 9231 Paper 4 (Further Probability & Statistics)
    private fun furtherStats(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    // PDF f(x) = k x^2 on [0, 3] -> k * 27/3 = 9k = 1 -> wait for integer answer: f(x) = (2/k)x or ask for 1/k or E[X] = int_0^2 x * (x/2) dx = ... -> integer: E[X] on uniform [a, b] or f(x) = 3x^2 / 8 on [0, 2] -> P(X <= 2) = 1 or int_0^3 2x/9 dx
                    val b = 2 * rng.nextInt(2, 5)
                    val mean = b / 2 // symmetric linear/uniform on [0, b] -> f(x) = 1/b -> E[X] = b/2!
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_STATS,
                        topicTag = "[9231.4.1] Scenario · Uniform Sensor Latency",
                        prompt = "Queue delay X is modeled by a continuous uniform PDF f(x) = 1/$b on [0, $b] milliseconds. What is the expected delay E[X] in milliseconds?",
                        formulaDisplay = "E[X] = ∫₀^$b x · (1/$b) dx = $b / 2",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$mean",
                        hint = "Integrate x·(1/$b) from 0 to $b (or take the midpoint of [0, $b]).",
                        solutionSteps = listOf(
                            "Set up expectation integral E[X] = ∫₀^$b (x / $b) dx.",
                            "Evaluate [x² / (2·$b)]₀^$b = ${b * b} / ${2 * b}.",
                            "Expected delay E[X] = $mean ms."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
                1 -> {
                    // Chi-square expected frequency + contribution
                    val total = 100 * rng.nextInt(2, 5)
                    val expected = total / 4
                    val obs = expected + 20
                    // (obs - exp)^2 / exp = 400 / exp; let total = 200 -> exp = 50 -> 400/50 = 8; total = 400 -> exp = 100 -> 400/100 = 4!
                    val cleanTotal = 200 * rng.nextInt(1, 3)
                    val expCell = cleanTotal / 4
                    val obsCell = expCell + 20
                    val chiContrib = 400 / expCell
                    val auditYear = rng.nextInt(2022, 2026)
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_STATS,
                        topicTag = "[9231.4.3] Scenario · Chi-Squared Quality Audit",
                        prompt = "In $auditYear, $cleanTotal circuit boards are sorted across 4 equal-probability defect categories (25% expected each). Category 1 recorded $obsCell boards. What is Category 1's individual χ² contribution (O − E)² / E?",
                        formulaDisplay = "E = 0.25 · $cleanTotal = $expCell;   χ²₁ = ($obsCell − $expCell)² / $expCell",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$chiContrib",
                        hint = "Ignore the year $auditYear. Compute expected count E = 25% of $cleanTotal, then evaluate (O − E)² / E.",
                        solutionSteps = listOf(
                            "Filter distractor: year $auditYear does not enter the test statistic.",
                            "Compute expected frequency: E = $cleanTotal / 4 = $expCell.",
                            "Squared residual: (O − E)² = ($obsCell − $expCell)² = 400.",
                            "Cell contribution: 400 / $expCell = $chiContrib."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                else -> {
                    // PGF G_X(t) = (p + q t)^n -> G'(1) = E[X] = n q, plus Var or Normal sample CI half-width z * sigma / sqrt(n)
                    val n = rng.nextInt(2, 5) * 10
                    val mean = 2 * n // wait: PGF G_X(t) = (0.4 + 0.6 t)^10 -> E[X] = 6; let's use polynomial PGF G_X(t) = 0.2 + 0.3t + 0.5t^2 -> E[X] = 0.3 + 1.0 = 1.3; or G_X(t) = (1/2 + t/2)^2k -> E[X] = k!
                    val trials = 2 * rng.nextInt(3, 8)
                    val expX = trials / 2
                    val sigma = rng.nextInt(4, 9)
                    val sampleN = 16 // sqrt(n) = 4, z = 2 -> SE = sigma / 4 -> let sigma = 4 * m
                    val m = rng.nextInt(1, 4)
                    val sigmaClean = 4 * m
                    val marginZ2 = 2 * (sigmaClean / 4) // 2 * m
                    val totalAns = expX + marginZ2
                    val batchCode = rng.nextInt(10, 40)
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_STATS,
                        topicTag = "[9231.4.5] Scenario · PGF & Z-Interval",
                        prompt = "Batch #$batchCode models daily sensor triggers with PGF G_X(t) = (0.5 + 0.5t)^$trials while sampling n = 16 readings from a Normal voltage population (σ = $sigmaClean V). What is the SUM of E[X] = G'_X(1) and the 2-sigma confidence margin 2σ/√n?",
                        formulaDisplay = "E[X] = G'(1) = $trials·(0.5);   Margin = 2·($sigmaClean / √16)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$totalAns",
                        hint = "Ignore Batch #$batchCode. Differentiate G_X(t) at t = 1 for E[X], compute 2σ/√16 for the margin, and add them.",
                        solutionSteps = listOf(
                            "Filter distractor: Batch #$batchCode is an identifier.",
                            "Differentiate PGF: G'_X(t) = $trials(0.5)(0.5 + 0.5t)^${trials - 1} ⇒ E[X] = G'_X(1) = $expX.",
                            "Compute 2-sigma margin: 2 × ($sigmaClean / 4) = $marginZ2.",
                            "Sum both statistical quantities: $expX + $marginZ2 = $totalAns."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Probability Generating Functions (9231.4.5)", "Normal Inference Margin (9231.4.2)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
            }
        } else {
            when (level) {
                0 -> {
                    // Chi-squared degrees of freedom (r-1)(c-1)
                    val r = rng.nextInt(3, 6)
                    val c = rng.nextInt(3, 6)
                    val df = (r - 1) * (c - 1)
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_STATS,
                        topicTag = "[9231.4.3] Scenario · Contingency Table DoF",
                        prompt = "A market analyst builds a $r-by-$c contingency table comparing $r portfolio strategies against $c risk tiers. How many degrees of freedom ν apply to the χ² independence test?",
                        formulaDisplay = "ν = ($r − 1)($c − 1)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$df",
                        hint = "Degrees of freedom for an r × c contingency table is (r − 1)(c − 1).",
                        solutionSteps = listOf(
                            "Identify rows r = $r and columns c = $c.",
                            "Subtract 1 from each dimension: ($r − 1) = ${r - 1} and ($c − 1) = ${c - 1}.",
                            "Multiply: ν = ${r - 1} × ${c - 1} = $df."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
                1 -> {
                    val sampleA = rng.nextInt(3, 6)
                    val sampleB = rng.nextInt(3, 6)
                    val minRankSum = sampleA * (sampleA + 1) / 2
                    val actualSum = minRankSum + rng.nextInt(2, 9)
                    val uStat = actualSum - minRankSum
                    val labRoom = rng.nextInt(101, 199)
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_STATS,
                        topicTag = "[9231.4.4] Scenario · Mann-Whitney U Audit",
                        prompt = "In lab $labRoom, a non-parametric Mann-Whitney test compares n₁ = $sampleA alloy A rods and n₂ = $sampleB alloy B rods. If the rank sum for alloy A is R₁ = $actualSum, what is U₁ = R₁ − n₁(n₁+1)/2?",
                        formulaDisplay = "U₁ = $actualSum − $sampleA($sampleA + 1)/2",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$uStat",
                        hint = "Ignore lab $labRoom. Compute minimum rank sum n₁(n₁+1)/2 and subtract it from R₁ = $actualSum.",
                        solutionSteps = listOf(
                            "Filter distractor: lab $labRoom is a room number.",
                            "Compute baseline rank sum: $sampleA($sampleA + 1)/2 = $minRankSum.",
                            "Subtract from observed rank sum R₁ = $actualSum.",
                            "Mann-Whitney statistic U₁ = $uStat."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                else -> {
                    val xBar = rng.nextInt(50, 80)
                    val s = 3 * rng.nextInt(2, 5)
                    val n = 9 // sqrt(9) = 3 -> SE = s/3
                    val se = s / 3
                    val mu0 = xBar - 2 * se // t-stat = 2!
                    val df = n - 1 // 8
                    val ans = 2 + df // 10
                    val siteId = rng.nextInt(10, 40)
                    MathProblem(
                        id = id,
                        tier = MathTier.FURTHER_STATS,
                        topicTag = "[9231.4.2] Scenario · Student's t Hypothesis",
                        prompt = "At plant #$siteId, a sample of n = $n bearings yields mean lifetime $xBar hours and sample standard deviation s = $s hours against target μ₀ = $mu0 hours. Combining Student's t-statistic t = (x̄ − μ₀)/(s/√n) with degrees of freedom ν = n − 1, what is t + ν?",
                        formulaDisplay = "t = ($xBar − $mu0) / ($s / √$n) = 2;   ν = $n − 1 = $df",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$ans",
                        hint = "Ignore plant #$siteId. Compute standard error s/√$n = $se, divide ($xBar − $mu0) by $se for t, and add ν = $n − 1.",
                        solutionSteps = listOf(
                            "Filter distractor: plant #$siteId is a location code.",
                            "Compute standard error SE = $s / √$n = $se.",
                            "Compute t-statistic: t = ($xBar − $mu0) / $se = 2.",
                            "Degrees of freedom ν = $n − 1 = $df ⇒ t + ν = $ans."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Student's t-Test (9231.4.2)", "Degrees of Freedom (9231.4.3)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
            }
        }
    }
}
