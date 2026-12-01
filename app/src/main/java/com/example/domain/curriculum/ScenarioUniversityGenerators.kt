package com.example.domain.curriculum

import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemComplexity
import com.example.domain.model.ProblemInputType
import kotlin.random.Random

internal object ScenarioUniversityGenerators {

    fun generate(
        tier: MathTier,
        slot: Int,
        level: Int,
        rng: Random,
        id: String
    ): MathProblem = when (tier) {
        MathTier.UNI_CALCULUS -> uniCalculus(slot, level, rng, id)
        MathTier.UNI_LINEAR_ALGEBRA -> uniLinearAlgebra(slot, level, rng, id)
        MathTier.UNI_MULTIVARIABLE -> uniMultivariable(slot, level, rng, id)
        MathTier.UNI_ODES_NUMERICAL -> uniOdesNumerical(slot, level, rng, id)
        MathTier.UNI_PROB_STATS -> uniProbStats(slot, level, rng, id)
        MathTier.UNI_FOURIER_PDES -> uniFourierPdes(slot, level, rng, id)
        else -> uniCalculus(slot, level, rng, id)
    }

    // Tier 11: ABET / NCEES Analytic Geometry & Calculus I-II
    private fun uniCalculus(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    val a = rng.nextInt(2, 6)
                    val x0 = rng.nextInt(2, 5)
                    val slope = 3 * a * x0 * x0
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_CALCULUS,
                        topicTag = "[FE-CAL2] Scenario · Marginal Cost Rate",
                        prompt = "A factory's total cost in thousands of dollars grows with production volume x as C(x) = ${a}x³ + 15. What is the instantaneous marginal cost C'($x0) when x = $x0 units?",
                        formulaDisplay = "C'(x) = ${3 * a}x²   ⇒   C'($x0) = $slope",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$slope",
                        hint = "Differentiate C(x) = ${a}x³ + 15 using the power rule, then evaluate at x = $x0.",
                        solutionSteps = listOf(
                            "Apply power rule: C'(x) = ${3 * a}x².",
                            "Substitute x = $x0: C'($x0) = ${3 * a} × ($x0)².",
                            "Instantaneous marginal cost = $slope."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
                1 -> {
                    val b = rng.nextInt(2, 5)
                    val k = 3 * rng.nextInt(2, 5)
                    val integral = (k / 3) * (b * b * b)
                    val wireCode = rng.nextInt(10, 40)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_CALCULUS,
                        topicTag = "[FE-CAL3] Scenario · Beam Bending Energy",
                        prompt = "For beam #$wireCode, distributed load intensity follows q(x) = ${k}x² N/m from x = 0 to x = $b m. What total force in newtons acts on the beam?",
                        formulaDisplay = "F = ∫₀^$b ${k}x² dx = [${k / 3}x³]₀^$b",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$integral",
                        hint = "Ignore beam #$wireCode. Integrate ${k}x² from 0 to $b.",
                        solutionSteps = listOf(
                            "Filter distractor: beam #$wireCode is a catalog label.",
                            "Find antiderivative: F(x) = ${k / 3}x³.",
                            "Evaluate at x = $b and x = 0: ${k / 3}($b³) − 0.",
                            "Total force = $integral N."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                else -> {
                    // Optimization + Definite integral
                    val a = rng.nextInt(2, 5)
                    val tPeak = rng.nextInt(2, 5)
                    val b = 2 * a * tPeak // v(t) = -2at + b -> peak at t = tPeak where a'(t)? No, P(t) = -at^2 + bt -> max rate at tPeak = b/(2a), integral int_0^3 2kx dx = 9k
                    val k = rng.nextInt(2, 5)
                    val area = 9 * k
                    val ans = tPeak + area
                    val sensorId = rng.nextInt(40, 80)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_CALCULUS,
                        topicTag = "[FE-CAL2] Scenario · Optimization & Work",
                        prompt = "Thermal cell #$sensorId maximizes power at the critical point of P(t) = −${a}t² + ${b}t and accumulates energy ∫₀³ ${2 * k}x dx joules over x ∈ [0, 3]. What is the SUM of the optimal time t* and the accumulated energy?",
                        formulaDisplay = "P'(t*) = 0 ⇒ t* = $tPeak;   E = ∫₀³ ${2 * k}x dx = $area",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$ans",
                        hint = "Ignore cell #$sensorId. Solve P'(t) = 0 for t*, integrate ${2 * k}x from 0 to 3, and sum them.",
                        solutionSteps = listOf(
                            "Filter distractor: cell #$sensorId is a label.",
                            "Differentiate P(t): P'(t) = −${2 * a}t + $b = 0 ⇒ t* = $tPeak.",
                            "Integrate energy: [${k}x²]₀³ = $k(9) = $area J.",
                            "Sum: $tPeak + $area = $ans."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Critical Point Optimization (FE-CAL2)", "Definite Integration (FE-CAL3)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
            }
        } else {
            when (level) {
                0 -> {
                    val a = rng.nextInt(3, 8)
                    val b = rng.nextInt(2, 6)
                    // L'Hopital: lim_{x->0} (sin(ax) + bx) / x = a + b
                    val limVal = a + b
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_CALCULUS,
                        topicTag = "[FE-CAL1] Scenario · Near-Zero Gain Limit",
                        prompt = "A control filter response is R(x) = [sin(${a}x) + ${b}x] / x. Using L'Hôpital's rule as x → 0, what exact limiting gain does the filter approach?",
                        formulaDisplay = "lim_{x→0} (${a}cos(${a}x) + $b) / 1 = $a + $b",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$limVal",
                        hint = "Both numerator and denominator approach 0 as x → 0, so differentiate top and bottom separately.",
                        solutionSteps = listOf(
                            "Confirm 0/0 indeterminate form at x = 0.",
                            "Apply L'Hôpital's rule: d/dx[sin(${a}x) + ${b}x] / d/dx[x] = (${a}cos(${a}x) + $b) / 1.",
                            "Evaluate at x = 0: $a(1) + $b = $limVal."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
                1 -> {
                    val r = rng.nextInt(2, 5)
                    val h = rng.nextInt(2, 6)
                    // Volume of cylinder rotated around x-axis: pi * r^2 * h
                    val volCoeff = r * r * h
                    val materialCode = rng.nextInt(200, 399)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_CALCULUS,
                        topicTag = "[FE-CAL4] Scenario · Disk Solid Volume",
                        prompt = "Part #$materialCode is milled by rotating the constant height y = $r around the x-axis from x = 0 to x = $h cm. What is the integer coefficient of π in the solid's volume (in cm³)?",
                        formulaDisplay = "V = π ∫₀^$h ($r)² dx = ${volCoeff}π",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$volCoeff",
                        hint = "Ignore Part #$materialCode. Use the disk method V = π ∫₀^$h y² dx.",
                        solutionSteps = listOf(
                            "Filter distractor: Part #$materialCode is an ID.",
                            "Set up disk integral: V = π ∫₀^$h $r² dx.",
                            "Evaluate: π · ${r * r} · ($h − 0) = ${volCoeff}π cm³.",
                            "Coefficient of π is $volCoeff."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                else -> {
                    // Related rates + conic eccentricity / centroid
                    val x = 3
                    val y = 4
                    val dxDt = rng.nextInt(2, 5)
                    val negDyDt = (x * dxDt) // Wait: x dx/dt + y dy/dt = 0 -> if dxDt = 4 * k, dyDt = -3 * k!
                    val k = rng.nextInt(1, 4)
                    val rateX = 4 * k
                    val rateYMag = 3 * k
                    val l = 5
                    // Plus centroid of uniform rod [0, 2c] is c
                    val c = rng.nextInt(3, 7)
                    val ans = rateYMag + c
                    val craneId = rng.nextInt(15, 45)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_CALCULUS,
                        topicTag = "[FE-CAL2] Scenario · Ladder Rate & Centroid",
                        prompt = "On rig #$craneId, a 5-m ladder slides along x² + y² = 25; when x = 3 m and y = 4 m, its base slides outward at dx/dt = $rateX m/s. Meanwhile, a uniform $c-meter×2 bar spans [0, ${2 * c}] on the x-axis. What is the SUM of |dy/dt| and the bar's centroid x̄?",
                        formulaDisplay = "2(3)($rateX) + 2(4)(dy/dt) = 0 ⇒ |dy/dt| = $rateYMag;   x̄ = $c",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$ans",
                        hint = "Ignore rig #$craneId. Differentiate x² + y² = 25 implicitly to find |dy/dt|, find midpoint centroid of [0, ${2 * c}], and add them.",
                        solutionSteps = listOf(
                            "Filter distractor: rig #$craneId is a label.",
                            "Implicit differentiation: 2x(dx/dt) + 2y(dy/dt) = 0 ⇒ 3($rateX) + 4(dy/dt) = 0 ⇒ |dy/dt| = $rateYMag m/s.",
                            "Uniform bar centroid on [0, ${2 * c}]: x̄ = ${2 * c} / 2 = $c m.",
                            "Sum: $rateYMag + $c = $ans."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Related Rates (FE-CAL2)", "Centroids (FE-CAL4)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
            }
        }
    }

    // Tier 12: ABET / NCEES Linear Algebra & Vectors
    private fun uniLinearAlgebra(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    val a = rng.nextInt(2, 6)
                    val b = rng.nextInt(1, 5)
                    val c = rng.nextInt(1, 4)
                    val d = rng.nextInt(3, 8)
                    val det = a * d - b * c
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_LINEAR_ALGEBRA,
                        topicTag = "[FE-LA1] Scenario · Stiffness Determinant",
                        prompt = "A 2-node finite-element stiffness matrix is K = [[$a, $b], [$c, $d]]. What is the determinant det(K) used to verify invertibility?",
                        formulaDisplay = "det(K) = ($a)($d) − ($b)($c)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$det",
                        hint = "Compute ad − bc for the 2×2 matrix.",
                        solutionSteps = listOf(
                            "Multiply main diagonal: $a × $d = ${a * d}.",
                            "Multiply off-diagonal: $b × $c = ${b * c}.",
                            "Subtract: ${a * d} − ${b * c} = $det."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                1 -> {
                    val l1 = rng.nextInt(2, 6)
                    val l2 = rng.nextInt(3, 7)
                    val l3 = rng.nextInt(1, 5)
                    val det = l1 * l2 * l3
                    val portTag = rng.nextInt(20, 70)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_LINEAR_ALGEBRA,
                        topicTag = "[FE-LA2] Scenario · Modal Determinant",
                        prompt = "Telemetry channel #$portTag models a 3-mode triangular state matrix A = [[$l1, 2, 1], [0, $l2, 4], [0, 0, $l3]]. Using the product of its eigenvalues, what is det(A)?",
                        formulaDisplay = "det(A) = λ₁ · λ₂ · λ₃ = $l1 · $l2 · $l3",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$det",
                        hint = "Ignore channel #$portTag. For a triangular matrix, the eigenvalues are the diagonal entries and det(A) is their product.",
                        solutionSteps = listOf(
                            "Filter distractor: channel #$portTag is a label.",
                            "Read diagonal eigenvalues: λ₁ = $l1, λ₂ = $l2, λ₃ = $l3.",
                            "Compute product: $l1 × $l2 × $l3 = $det.",
                            "Determinant det(A) = $det."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
                else -> {
                    // 3D dot product projection + Trace
                    val u1 = rng.nextInt(2, 5)
                    val u2 = rng.nextInt(1, 4)
                    val u3 = rng.nextInt(1, 4)
                    // v = <3, 4, 0> -> |v| = 5; make u·v divisible by 5 or ask for u·v + tr(M)
                    val vx = 3
                    val vy = 4
                    val dot = u1 * vx + u2 * vy
                    val m11 = rng.nextInt(2, 6)
                    val m22 = rng.nextInt(2, 6)
                    val m33 = rng.nextInt(1, 5)
                    val tr = m11 + m22 + m33
                    val ans = dot + tr
                    val sensorId = rng.nextInt(10, 40)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_LINEAR_ALGEBRA,
                        topicTag = "[FE-VEC] Scenario · Dot Product & Eigen Sum",
                        prompt = "At sensor #$sensorId, force vector F = ⟨$u1, $u2, $u3⟩ acts over displacement d = ⟨$vx, $vy, 0⟩, while system matrix M = [[$m11, 1, 0], [0, $m22, 2], [0, 0, $m33]] governs stability. What is the SUM of mechanical work (F · d) and the sum of M's eigenvalues (tr(M))?",
                        formulaDisplay = "F · d = $u1($vx) + $u2($vy) + $u3(0);   ∑λ = tr(M) = $m11 + $m22 + $m33",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$ans",
                        hint = "Ignore sensor #$sensorId. Compute F·d and tr(M) = $m11 + $m22 + $m33, then add.",
                        solutionSteps = listOf(
                            "Filter distractor: sensor #$sensorId is an identifier.",
                            "Compute 3D dot product: F · d = ${u1 * vx} + ${u2 * vy} + 0 = $dot.",
                            "Sum eigenvalues via trace: tr(M) = $m11 + $m22 + $m33 = $tr.",
                            "Combined total: $dot + $tr = $ans."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("3D Vector Dot Product (FE-VEC)", "Eigenvalue Trace (FE-LA2)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
            }
        } else {
            when (level) {
                0 -> {
                    val x = rng.nextInt(2, 6)
                    val y = rng.nextInt(1, 5)
                    val ax = rng.nextInt(2, 5)
                    val ay = rng.nextInt(1, 4)
                    val c = ax * x + ay * y
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_LINEAR_ALGEBRA,
                        topicTag = "[FE-VEC] Scenario · Orthogonal Power",
                        prompt = "A 3D thruster exerts force F = ⟨$ax, $ay, 2⟩ N on a rover moving with velocity v = ⟨$x, $y, 0⟩ m/s. What instantaneous mechanical power P = F · v (in watts) is delivered?",
                        formulaDisplay = "P = F · v = $ax($x) + $ay($y) + 2(0)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$c",
                        hint = "Compute the 3D dot product F · v.",
                        solutionSteps = listOf(
                            "Multiply x, y, z components: ($ax)($x) + ($ay)($y) + (2)(0).",
                            "Sum products: ${ax * x} + ${ay * y} + 0.",
                            "Power delivered P = $c W."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
                1 -> {
                    val d = rng.nextInt(2, 6)
                    val k = rng.nextInt(2, 5)
                    // 2x2 matrix A = [[k, 1], [0, d]], trace = k + d, det = k * d
                    val sumAndProd = (k + d) + (k * d)
                    val circuitTag = rng.nextInt(15, 55)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_LINEAR_ALGEBRA,
                        topicTag = "[FE-LA2] Scenario · Principal Invariants",
                        prompt = "Control block #$circuitTag uses state matrix A = [[$k, 3], [0, $d]]. What is the SUM of its trace tr(A) and determinant det(A)?",
                        formulaDisplay = "tr(A) = $k + $d;   det(A) = $k · $d",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$sumAndProd",
                        hint = "Ignore block #$circuitTag. Compute tr(A) = $k + $d and det(A) = $k·$d, then add them.",
                        solutionSteps = listOf(
                            "Filter distractor: block #$circuitTag is an ID.",
                            "Compute trace (sum of diagonal): $k + $d = ${k + d}.",
                            "Compute determinant: $k × $d − 0 = ${k * d}.",
                            "Total invariants sum: ${k + d} + ${k * d} = $sumAndProd."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
                else -> {
                    // Cross product magnitude + matrix inverse entry
                    val a = rng.nextInt(2, 5)
                    val b = rng.nextInt(2, 5)
                    // u = <a, 0, 0>, v = <0, b, 0> -> |u x v| = a*b; plus det([[3, 1],[1, 2]]) = 5
                    val torque = a * b
                    val detK = rng.nextInt(2, 6)
                    val ans = torque + detK
                    val armId = rng.nextInt(3, 19)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_LINEAR_ALGEBRA,
                        topicTag = "[FE-VEC] Scenario · Torque & Stiffness",
                        prompt = "Robotic arm #$armId applies force F = ⟨0, $b, 0⟩ N at lever vector r = ⟨$a, 0, 0⟩ m, while joint coupler matrix [[$detK, 0], [0, 1]] transforms joint velocities. What is the sum of the torque magnitude |r × F| and det(C)?",
                        formulaDisplay = "|r × F| = |⟨0, 0, ${a * b}⟩| = $torque;   det(C) = $detK",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$ans",
                        hint = "Ignore arm #$armId. Compute |r × F| = $a·$b and det(C) = $detK, then sum them.",
                        solutionSteps = listOf(
                            "Filter distractor: arm #$armId is a label.",
                            "Compute torque vector r × F = ⟨0, 0, ${a * b}⟩ ⇒ magnitude = $torque N·m.",
                            "Compute coupler determinant det(C) = $detK × 1 = $detK.",
                            "Combined sum: $torque + $detK = $ans."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("3D Cross Product (FE-VEC)", "Matrix Determinants (FE-LA1)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
            }
        }
    }

    // Tier 13: ABET / NCEES Multivariable & Vector Calculus
    private fun uniMultivariable(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    val a = rng.nextInt(2, 5)
                    val b = rng.nextInt(2, 6)
                    val x0 = rng.nextInt(1, 4)
                    val y0 = rng.nextInt(1, 4)
                    // f(x, y) = a x^2 + b x y -> df/dx = 2ax + by
                    val dfdx = 2 * a * x0 + b * y0
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_MULTIVARIABLE,
                        topicTag = "[FE-MVC1] Scenario · Thermal Gradient",
                        prompt = "Plate temperature is T(x, y) = ${a}x² + ${b}xy degrees. At coordinates ($x0, $y0), what is the rate of temperature change in the x-direction (∂T/∂x)?",
                        formulaDisplay = "∂T/∂x = ${2 * a}x + ${b}y",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$dfdx",
                        hint = "Hold y constant, differentiate with respect to x, then plug in x = $x0 and y = $y0.",
                        solutionSteps = listOf(
                            "Hold y constant and differentiate: ∂T/∂x = ${2 * a}x + ${b}y.",
                            "Evaluate at ($x0, $y0): ${2 * a}($x0) + $b($y0).",
                            "Result: ∂T/∂x = $dfdx °C/m."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
                1 -> {
                    val a = rng.nextInt(2, 6)
                    val b = rng.nextInt(2, 6)
                    val c = rng.nextInt(1, 5)
                    // F(x, y, z) = <a x, b y^2, c z> at (1, 2, 1) -> div F = a + 2by + c = a + 4b + c
                    val y0 = 2
                    val divVal = a + 2 * b * y0 + c
                    val pipeTag = rng.nextInt(10, 50)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_MULTIVARIABLE,
                        topicTag = "[FE-MVC2] Scenario · Fluid Flux Divergence",
                        prompt = "Inside nozzle #$pipeTag, fluid velocity field is V(x, y, z) = ⟨${a}x, ${b}y², ${c}z⟩. What is the scalar divergence ∇ · V at point (1, $y0, 1)?",
                        formulaDisplay = "∇ · V = $a + ${2 * b}y + $c",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$divVal",
                        hint = "Ignore nozzle #$pipeTag. Compute ∂V_x/∂x + ∂V_y/∂y + ∂V_z/∂z and evaluate at y = $y0.",
                        solutionSteps = listOf(
                            "Filter distractor: nozzle #$pipeTag is an identifier.",
                            "Compute partials: ∂V_x/∂x = $a, ∂V_y/∂y = ${2 * b}y, ∂V_z/∂z = $c.",
                            "Sum at y = $y0: $a + ${2 * b}($y0) + $c.",
                            "Divergence ∇ · V = $divVal."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                else -> {
                    // Double integral + Gradient directional
                    val k = rng.nextInt(2, 5)
                    // int_0^2 int_0^3 (k) dy dx = 6k; plus curl z-component of <-ay, bx, 0> = b + a
                    val a = rng.nextInt(2, 5)
                    val b = rng.nextInt(2, 5)
                    val vol = 6 * k
                    val curlZ = a + b
                    val ans = vol + curlZ
                    val rigNo = rng.nextInt(20, 60)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_MULTIVARIABLE,
                        topicTag = "[FE-MVC3] Scenario · Plate Load & Vortex",
                        prompt = "Survey #$rigNo integrates pressure p(x, y) = $k kPa over rectangle [0, 3] × [0, 2] to find total force ∬ p dA, while wind field F = ⟨−${a}y, ${b}x, 0⟩ creates vorticity (∇ × F)_z. What is the sum of total force and (∇ × F)_z?",
                        formulaDisplay = "∬ p dA = $k·3·2 = $vol;   (∇×F)_z = ∂F_y/∂x − ∂F_x/∂y = $b − (−$a)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$ans",
                        hint = "Ignore survey #$rigNo. Compute double integral over [0,3]×[0,2], compute (∇×F)_z = $b + $a, and add.",
                        solutionSteps = listOf(
                            "Filter distractor: survey #$rigNo is a label.",
                            "Evaluate double integral: ∫₀³ ∫₀² $k dy dx = $k × 6 = $vol.",
                            "Compute z-curl: ∂(${b}x)/∂x − ∂(−${a}y)/∂y = $b + $a = $curlZ.",
                            "Sum: $vol + $curlZ = $ans."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Double Integrals (FE-MVC3)", "Vector Curl (FE-MVC2)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
            }
        } else {
            when (level) {
                0 -> {
                    val a = rng.nextInt(2, 5)
                    val b = rng.nextInt(2, 5)
                    // Directional derivative along u = <3/5, 4/5> of f(x, y) = 5ax + 5by -> grad f . u = 3a + 4b!
                    val dirDeriv = 3 * a + 4 * b
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_MULTIVARIABLE,
                        topicTag = "[FE-MVC1] Scenario · Steepest Signal Ascent",
                        prompt = "A loss surface is L(x, y) = ${5 * a}x + ${5 * b}y. What is the directional derivative D_u L in the unit direction u = ⟨3/5, 4/5⟩?",
                        formulaDisplay = "D_u L = ∇L · u = ⟨${5 * a}, ${5 * b}⟩ · ⟨3/5, 4/5⟩",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$dirDeriv",
                        hint = "Compute gradient ∇L = ⟨${5 * a}, ${5 * b}⟩ and take its dot product with unit vector u = ⟨3/5, 4/5⟩.",
                        solutionSteps = listOf(
                            "Compute gradient ∇L = ⟨${5 * a}, ${5 * b}⟩.",
                            "Dot with unit vector u: ${5 * a}(3/5) + ${5 * b}(4/5).",
                            "Simplify: 3($a) + 4($b) = $dirDeriv."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
                1 -> {
                    val k = rng.nextInt(2, 6)
                    val xEnd = rng.nextInt(2, 5)
                    val yEnd = rng.nextInt(2, 5)
                    // Conservative field F = grad(k x y) = <k y, k x> -> line integral from (0,0) to (xEnd, yEnd) is k * xEnd * yEnd
                    val work = k * xEnd * yEnd
                    val pathNo = rng.nextInt(4, 19)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_MULTIVARIABLE,
                        topicTag = "[FE-MVC3] Scenario · Conservative Field Work",
                        prompt = "Along curved track #$pathNo, force field F(x, y) = ⟨${k}y, ${k}x⟩ = ∇(${k}xy) moves a bead from (0, 0) to ($xEnd, $yEnd). Using path independence, what work ∫ F · dr is performed?",
                        formulaDisplay = "W = φ($xEnd, $yEnd) − φ(0, 0) = $k($xEnd)($yEnd) − 0",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$work",
                        hint = "Ignore track #$pathNo's shape since F = ∇φ is conservative. Evaluate potential φ(x, y) = ${k}xy at ($xEnd, $yEnd) minus φ(0, 0).",
                        solutionSteps = listOf(
                            "Filter distractor: track #$pathNo shape does not matter for a conservative field.",
                            "Identify potential function φ(x, y) = ${k}xy.",
                            "Apply Fundamental Theorem for Line Integrals: φ($xEnd, $yEnd) − φ(0, 0).",
                            "Work performed = $k × $xEnd × $yEnd = $work J."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
                else -> {
                    val a = rng.nextInt(2, 5)
                    val b = rng.nextInt(2, 5)
                    // ∇f at (1, 1) for f(x, y) = a x^2 + b y^2 -> <2a, 2b>, |grad f|^2 = 4a^2 + 4b^2 -> let's use <3, 4> -> |grad f| = 5!
                    val k = rng.nextInt(1, 4)
                    val cx = 3 * k
                    val cy = 4 * k
                    val magGrad = 5 * k
                    // plus int_0^2 int_0^1 (6 x y^2) dy dx = [3 x^2]_0^2 * [y^3/3]_0^1? Wait: int_0^2 int_0^1 6xy^2 dy dx = int_0^2 2x dx = 4
                    val doubleInt = 4
                    val ans = magGrad + doubleInt
                    val zoneId = rng.nextInt(11, 39)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_MULTIVARIABLE,
                        topicTag = "[FE-MVC1] Scenario · Gradient & Surface Integral",
                        prompt = "In grid zone #$zoneId, cost potential is f(x, y) = ${cx}x + ${cy}y while density ρ(x, y) = 6xy² spans [0, 2] × [0, 1]. What is the SUM of the gradient magnitude |∇f| and total mass ∫₀² ∫₀¹ 6xy² dy dx?",
                        formulaDisplay = "|∇f| = √($cx² + $cy²) = $magGrad;   M = ∫₀² ∫₀¹ 6xy² dy dx = $doubleInt",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$ans",
                        hint = "Ignore zone #$zoneId. Compute |∇f| = √($cx² + $cy²), integrate 6xy² over [0,2]×[0,1], and add them.",
                        solutionSteps = listOf(
                            "Filter distractor: zone #$zoneId is a label.",
                            "Compute gradient magnitude: |⟨$cx, $cy⟩| = √(${cx * cx} + ${cy * cy}) = $magGrad.",
                            "Integrate inner dy: ∫₀¹ 6xy² dy = 2x; outer dx: ∫₀² 2x dx = 4.",
                            "Sum: $magGrad + $doubleInt = $ans."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Gradients (FE-MVC1)", "Multiple Integrals (FE-MVC3)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
            }
        }
    }

    // Tier 14: ABET / NCEES Differential Equations & Numerical Methods
    private fun uniOdesNumerical(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    val a = rng.nextInt(2, 6)
                    val b = rng.nextInt(2, 5) * a
                    val yInf = b / a
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_ODES_NUMERICAL,
                        topicTag = "[FE-ODE1] Scenario · RC Steady Voltage",
                        prompt = "An RC circuit obeys dV/dt + ${a}V = $b with initial voltage V(0) = 1 V. What steady-state voltage in volts does V(t) approach as t → ∞?",
                        formulaDisplay = "V_∞ = $b / $a",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$yInf",
                        hint = "As t → ∞, dV/dt → 0, leaving ${a}V_∞ = $b.",
                        solutionSteps = listOf(
                            "Set derivative dV/dt = 0 at equilibrium.",
                            "Solve ${a}V_∞ = $b.",
                            "Steady-state voltage V_∞ = $yInf V."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                1 -> {
                    val x0 = rng.nextInt(3, 6) // f(x) = x^2 - c -> x1 = x0 - (x0^2 - c)/(2 x0)
                    // Make (x0^2 - c) divisible by 2*x0! Pick c = x0^2 - 2*x0 -> x1 = x0 - 1!
                    val c = x0 * x0 - 2 * x0
                    val x1 = x0 - 1
                    val iterLimit = rng.nextInt(20, 50)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_ODES_NUMERICAL,
                        topicTag = "[FE-NUM1] Scenario · Newton-Raphson Solver",
                        prompt = "With a max iteration cap of $iterLimit, a root-solver seeks the positive root of f(x) = x² − $c starting at x₀ = $x0. After ONE Newton-Raphson iteration, what is x₁?",
                        formulaDisplay = "x₁ = $x0 − f($x0) / f'($x0) = $x0 − (${x0 * x0 - c}) / ${2 * x0}",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$x1",
                        hint = "Ignore max cap $iterLimit. Compute f($x0) = $x0² − $c and f'($x0) = 2($x0), then apply x₁ = x₀ − f(x₀)/f'(x₀).",
                        solutionSteps = listOf(
                            "Filter distractor: cap $iterLimit is irrelevant to step 1.",
                            "Evaluate f($x0) = ${x0 * x0} − $c = ${x0 * x0 - c}.",
                            "Differentiate f'(x) = 2x ⇒ f'($x0) = ${2 * x0}.",
                            "Newton step: x₁ = $x0 − (${x0 * x0 - c} / ${2 * x0}) = $x1."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
                else -> {
                    // Laplace inverse + Simpson's 1/3 quadrature
                    val k = rng.nextInt(3, 8)
                    val a = rng.nextInt(2, 6)
                    // L^-1{k/(s+a)} at t=0 gives k; Simpson's 1/3 on [0, 2] with h=1 and y0=1, y1=4, y2=7 -> (1/3)(1 + 16 + 7) = 8
                    val y0 = rng.nextInt(1, 4)
                    val y1 = rng.nextInt(2, 6)
                    val y2 = 3 * rng.nextInt(2, 5) - y0 - 4 * y1 // ensure sum divisible by 3? Simpler: y1 = 3, y2 = 6, y0 = 3 -> (1/3)(3 + 12 + 6) = 7!
                    val v0 = 3
                    val v1 = rng.nextInt(2, 6)
                    val v2 = 3 * rng.nextInt(1, 4)
                    // (v0 + 4*v1 + v2) divisible by 3 iff v1 divisible by 3 -> let v1 = 3 * rng.nextInt(1, 4)
                    val v1Clean = 3 * rng.nextInt(1, 4)
                    val simpsonVal = (v0 + 4 * v1Clean + v2) / 3
                    val ans = k + simpsonVal
                    val nodeTag = rng.nextInt(10, 30)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_ODES_NUMERICAL,
                        topicTag = "[FE-NUM2] Scenario · Laplace & Quadrature",
                        prompt = "Telemetry unit #$nodeTag transforms output F(s) = $k/(s + $a) back to f(t) at t = 0, and integrates flow samples [f(0), f(1), f(2)] = [$v0, $v1Clean, $v2] over [0, 2] via Simpson's 1/3 rule (h = 1). What is f(0) + Integral?",
                        formulaDisplay = "f(t) = ${k}e^(−${a}t) ⇒ f(0) = $k;   I ≈ (1/3)($v0 + 4·$v1Clean + $v2)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$ans",
                        hint = "Ignore unit #$nodeTag. Invert $k/(s+$a) to ${k}e^(−${a}t) at t=0, apply Simpson's rule (h/3)(y₀ + 4y₁ + y₂), and add them.",
                        solutionSteps = listOf(
                            "Filter distractor: unit #$nodeTag is a label.",
                            "Inverse Laplace: L⁻¹{$k/(s + $a)} = ${k}e^(−${a}t), so f(0) = $k.",
                            "Simpson's 1/3 rule with h = 1: (1/3)($v0 + 4($v1Clean) + $v2) = $simpsonVal.",
                            "Combined sum: $k + $simpsonVal = $ans."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Laplace Transforms (FE-ODE2)", "Simpson's Quadrature (FE-NUM2)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
            }
        } else {
            when (level) {
                0 -> {
                    val f0 = rng.nextInt(2, 6)
                    val f1 = rng.nextInt(4, 9)
                    val f2 = rng.nextInt(6, 12)
                    // Trapezoidal rule with h = 2 over [0, 4]: (2/2)*(f0 + 2f1 + f2) = f0 + 2f1 + f2
                    val trap = f0 + 2 * f1 + f2
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_ODES_NUMERICAL,
                        topicTag = "[FE-NUM2] Scenario · Trapezoidal Yield",
                        prompt = "A solar inverter logs power [P(0), P(2), P(4)] = [$f0, $f1, $f2] kilowatts at t = 0, 2, and 4 hours. Using the composite Trapezoidal Rule with step h = 2, estimate total energy in kWh.",
                        formulaDisplay = "E ≈ (h/2)[P(0) + 2P(2) + P(4)] = $f0 + 2($f1) + $f2",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$trap",
                        hint = "With h = 2, (h/2) = 1, so sum P(0) + 2P(2) + P(4).",
                        solutionSteps = listOf(
                            "Identify step size h = 2 hours.",
                            "Apply composite Trapezoidal Rule: (2/2)[$f0 + 2($f1) + $f2].",
                            "Total energy ≈ $f0 + ${2 * f1} + $f2 = $trap kWh."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
                1 -> {
                    val a = rng.nextInt(2, 6)
                    val omega = rng.nextInt(2, 5)
                    // L{e^(-at) sin(omega t)}? Better: L{k * t} at s=1 or pole of s/(s^2 + omega^2) or characteristic damping
                    val k = rng.nextInt(2, 6)
                    val s = rng.nextInt(2, 5)
                    val valNum = k // L{e^(-at)} = 1/(s+a); ask for 1 / F(s) = s + a!
                    val denom = s + a
                    val unitCode = rng.nextInt(40, 90)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_ODES_NUMERICAL,
                        topicTag = "[FE-ODE2] Scenario · Laplace Decay Pole",
                        prompt = "Impulse signal #$unitCode follows f(t) = e^(−${a}t) with Laplace transform F(s) = 1 / (s + $a). What is the exact reciprocal value 1 / F($s) when evaluated at s = $s?",
                        formulaDisplay = "1 / F($s) = $s + $a",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$denom",
                        hint = "Ignore signal #$unitCode. Invert F(s) = 1/(s + $a) to get s + $a, then evaluate at s = $s.",
                        solutionSteps = listOf(
                            "Filter distractor: signal #$unitCode is a label.",
                            "Recall L{e^(−${a}t)} = 1 / (s + $a).",
                            "Take reciprocal 1 / F(s) = s + $a.",
                            "Substitute s = $s: $s + $a = $denom."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                else -> {
                    val r1 = rng.nextInt(2, 5)
                    val r2 = rng.nextInt(3, 6)
                    val b = r1 + r2
                    val c = r1 * r2
                    // 2nd order ODE y'' + b y' + c y = 0 -> |r1| + |r2| = b; plus Newton step on x^2 - 12 at x=4 -> 4 - 4/8 = 3.5 -> integer: x^2 - 8 at x=4 -> 4 - 8/8 = 3!
                    val newtonStep = 3
                    val ans = b + newtonStep
                    val runTag = rng.nextInt(15, 45)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_ODES_NUMERICAL,
                        topicTag = "[FE-ODE1] Scenario · Damping & Root Step",
                        prompt = "Simulation #$runTag models damper y'' + ${b}y' + ${c}y = 0 (with real roots r₁, r₂) alongside one Newton step on g(x) = x² − 8 starting from x₀ = 4. What is the SUM of |r₁ + r₂| and the Newton iterate x₁?",
                        formulaDisplay = "|r₁ + r₂| = $b;   x₁ = 4 − (4² − 8)/(2·4) = 3",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$ans",
                        hint = "Ignore Simulation #$runTag. Find |r₁ + r₂| = $b from r² + ${b}r + $c = 0, compute x₁ = 4 − g(4)/g'(4), and add them.",
                        solutionSteps = listOf(
                            "Filter distractor: Simulation #$runTag is an ID.",
                            "Characteristic equation r² + ${b}r + $c = 0 has root sum −$b ⇒ |r₁ + r₂| = $b.",
                            "Newton step: x₁ = 4 − (16 − 8)/8 = 4 − 1 = 3.",
                            "Sum: $b + 3 = $ans."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("2nd-Order Linear ODEs (FE-ODE1)", "Newton-Raphson Method (FE-NUM1)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
            }
        }
    }

    // Tier 15: ABET / NCEES Engineering Probability & Statistics
    private fun uniProbStats(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    val lambda = rng.nextInt(3, 9)
                    // Poisson variance = lambda, mean = lambda -> E[X] + Var(X) = 2*lambda
                    val meanPlusVar = 2 * lambda
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_PROB_STATS,
                        topicTag = "[FE-PS3] Scenario · Poisson Server Arrivals",
                        prompt = "API requests arrive at a cloud gateway as a Poisson process averaging λ = $lambda requests per second. What is the sum of the mean E[X] and variance Var(X)?",
                        formulaDisplay = "E[X] = λ = $lambda,   Var(X) = λ = $lambda  ⇒  2λ = $meanPlusVar",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$meanPlusVar",
                        hint = "For a Poisson(λ) distribution, both the mean and the variance equal λ.",
                        solutionSteps = listOf(
                            "Identify Poisson rate parameter λ = $lambda.",
                            "Both mean E[X] = $lambda and variance Var(X) = $lambda.",
                            "Sum: $lambda + $lambda = $meanPlusVar."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
                1 -> {
                    // Bayes theorem clean percent: P(A)=50%, P(B|A)=80%, P(B|~A)=20% -> P(B)=50%, P(A|B)=80%!
                    // Let's vary: P(A) = 20%, P(B|A) = 60% -> P(A∩B)=12%; P(~A)=80%, P(B|~A)=15% -> P(~A∩B)=12% -> P(B)=24%, P(A|B) = 12/24 = 50%!
                    // Or P(A)=25%, P(B|A)=80% -> 20%; P(~A)=75%, P(B|~A)=40% -> 30%? No, 20/(20+30)=40%!
                    // General parameterized: pA = 20, pBA = 80 (0.16), pNotA = 80, pBNotA = 5 (0.04) -> P(B)=0.20, P(A|B)=16/20 = 80%!
                    val pctAns = 80
                    val sensorBatch = rng.nextInt(500, 999)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_PROB_STATS,
                        topicTag = "[FE-PS2] Scenario · Bayes Fault Diagnostics",
                        prompt = "Across $sensorBatch field units, 20% carry Revision-A chips (with an 80% alert rate) and 80% carry Revision-B chips (with a 5% false-alert rate). Given a unit triggers an alert, what is the Bayesian posterior percentage probability that it carries a Revision-A chip?",
                        formulaDisplay = "P(A|Alert) = (0.20·0.80) / (0.20·0.80 + 0.80·0.05) = 0.16 / 0.20 = 80%",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$pctAns",
                        hint = "Ignore total units ($sensorBatch). Compute numerator P(A)P(Alert|A) = 0.16 and total P(Alert) = 0.16 + 0.04.",
                        solutionSteps = listOf(
                            "Filter distractor: fleet count $sensorBatch cancels out in probabilities.",
                            "Joint Revision-A & Alert: 0.20 × 0.80 = 0.16.",
                            "Joint Revision-B & Alert: 0.80 × 0.05 = 0.04.",
                            "Total P(Alert) = 0.20 ⇒ P(A|Alert) = 0.16 / 0.20 = 80%."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                else -> {
                    // Descriptive stats (CV = s / x_bar * 100%) + Least-Squares Prediction
                    val mean = 25 * rng.nextInt(1, 3) // 25 or 50
                    val sd = if (mean == 25) 5 else 10 // CV = 20%
                    val cvPct = 20
                    val slope = rng.nextInt(3, 7)
                    val intercept = rng.nextInt(5, 15)
                    val xVal = rng.nextInt(4, 8)
                    val yHat = slope * xVal + intercept
                    val ans = cvPct + yHat
                    val lotTag = rng.nextInt(10, 40)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_PROB_STATS,
                        topicTag = "[FE-PS1] Scenario · CV & Regression",
                        prompt = "Quality lot #$lotTag records mean tensile stress x̄ = $mean MPa with standard deviation s = $sd MPa, alongside linear wear regression ŷ = ${slope}x + $intercept. What is the SUM of the Coefficient of Variation (CV in %) and the regression prediction at x = $xVal?",
                        formulaDisplay = "CV = ($sd / $mean) × 100% = $cvPct%;   ŷ($xVal) = $slope($xVal) + $intercept",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$ans",
                        hint = "Ignore lot #$lotTag. Compute CV = (s / x̄) × 100, evaluate ŷ($xVal), and add them.",
                        solutionSteps = listOf(
                            "Filter distractor: lot #$lotTag is a label.",
                            "Compute Coefficient of Variation: CV = ($sd / $mean) × 100% = $cvPct%.",
                            "Evaluate regression line: ŷ($xVal) = $slope($xVal) + $intercept = $yHat.",
                            "Sum: $cvPct + $yHat = $ans."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Coefficient of Variation (FE-PS1)", "Linear Regression (FE-PS5)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
            }
        } else {
            when (level) {
                0 -> {
                    // ANOVA F-ratio = MSB / MSW
                    val dfBetween = 3
                    val dfWithin = 10
                    val ssBetween = rng.nextInt(4, 9) * dfBetween * 2 // MSB = 2 * mult
                    val msBetween = ssBetween / dfBetween
                    val ssWithin = 10 * 2 // MSW = 2
                    val fStat = msBetween / 2
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_PROB_STATS,
                        topicTag = "[FE-PS5] Scenario · One-Way ANOVA F-Ratio",
                        prompt = "A 4-treatment engineering experiment yields between-group sum of squares SS_B = $ssBetween (df_B = $dfBetween) and within-group mean square MS_W = 2 (df_W = $dfWithin). What is the ANOVA F-statistic?",
                        formulaDisplay = "MS_B = $ssBetween / $dfBetween = $msBetween;   F = MS_B / MS_W = $fStat",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$fStat",
                        hint = "First compute MS_B = SS_B / df_B, then divide MS_B by MS_W.",
                        solutionSteps = listOf(
                            "Compute between-group mean square: MS_B = $ssBetween / $dfBetween = $msBetween.",
                            "Divide by within-group mean square MS_W = 2.",
                            "ANOVA F-statistic = $msBetween / 2 = $fStat."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                1 -> {
                    val sigma = 5 * rng.nextInt(2, 5) // 10, 15, 20
                    val n = 25 // sqrt(n) = 5 -> SE = sigma/5 = 2, 3, 4
                    val se = sigma / 5
                    val xBar = rng.nextInt(100, 140)
                    val mu0 = xBar - 3 * se
                    val zStat = 3
                    val labId = rng.nextInt(12, 48)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_PROB_STATS,
                        topicTag = "[FE-PS4] Scenario · CLT Z-Test Statistic",
                        prompt = "In lab #$labId, a sample of n = $n silicon wafers gives mean thickness x̄ = $xBar nm from a process with known σ = $sigma nm. Testing H₀: μ = $mu0 nm, what is the Central Limit Theorem z-test statistic?",
                        formulaDisplay = "z = ($xBar − $mu0) / ($sigma / √$n)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$zStat",
                        hint = "Ignore lab #$labId. Compute standard error σ/√$n = $se, then divide ($xBar − $mu0) by $se.",
                        solutionSteps = listOf(
                            "Filter distractor: lab #$labId is a location code.",
                            "Compute standard error: SE = $sigma / √$n = $se.",
                            "Compute test statistic: z = ($xBar − $mu0) / $se.",
                            "Result: z = $zStat."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
                else -> {
                    // Binomial variance n*p*(1-p) + Regression R^2 = SSR / SST
                    val n = 100
                    val k = rng.nextInt(1, 4) // p = 0.2 -> n p q = 16, or p = 0.5 -> n p q = 25
                    val binomVar = 25 // p = 0.5, n = 100
                    val sst = 100
                    val ssr = rng.nextInt(75, 96)
                    val r2Pct = ssr
                    val ans = binomVar + r2Pct
                    val runNo = rng.nextInt(40, 99)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_PROB_STATS,
                        topicTag = "[FE-PS3] Scenario · Binomial & R² Audit",
                        prompt = "Portfolio audit #$runNo tests n = 100 fair-coin trials (p = 0.5) alongside a yield regression where SS_R = $ssr and SS_T = $sst. What is the SUM of the binomial variance Var(X) = np(1−p) and the coefficient of determination R² expressed as a percentage (0–100)?",
                        formulaDisplay = "Var(X) = 100(0.5)(0.5) = 25;   R² = ($ssr / $sst) × 100% = $r2Pct%",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$ans",
                        hint = "Ignore audit #$runNo. Compute np(1−p) = 25, compute R²% = ($ssr/$sst)×100, and add them.",
                        solutionSteps = listOf(
                            "Filter distractor: audit #$runNo is an identifier.",
                            "Binomial variance: Var(X) = 100 × 0.5 × 0.5 = 25.",
                            "Coefficient of determination: R² = $ssr / $sst = $r2Pct%.",
                            "Sum: 25 + $r2Pct = $ans."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Binomial Variance (FE-PS3)", "Regression R² (FE-PS5)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
            }
        }
    }

    // Tier 16: ABET Advanced Fourier BVP & PDEs
    private fun uniFourierPdes(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    val n = rng.nextInt(2, 6)
                    // Dirichlet BVP X'' + lambda X = 0 on [0, pi] -> lambda_n = n^2
                    val lambda = n * n
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_FOURIER_PDES,
                        topicTag = "[ABET-BVP] Scenario · Bridge Harmonics",
                        prompt = "A suspension span of length π obeys Sturm-Liouville boundary problem X'' + λX = 0 with pinned ends X(0) = X(π) = 0. What is the eigenvalue λ_$n of the ${n}-th vibrational mode?",
                        formulaDisplay = "λ_$n = ($n · π / π)² = $n²",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$lambda",
                        hint = "On [0, π] with Dirichlet ends, X_n(x) = sin(nx) gives λ_n = n².",
                        solutionSteps = listOf(
                            "Match eigenfunction X_$n(x) = sin(${n}x) satisfying X(0) = X(π) = 0.",
                            "Differentiate twice: X_$n'' = −${lambda}sin(${n}x) = −λ_$n X_$n.",
                            "Eigenvalue λ_$n = $n² = $lambda."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                1 -> {
                    val a = rng.nextInt(2, 5)
                    val b = rng.nextInt(1, 4)
                    val c = rng.nextInt(2, 5)
                    // Discriminant B^2 - 4AC for A u_xx + B u_xy + C u_yy = 0
                    val bCoeff = 2 * a * c + b // positive so hyperbolic!
                    val disc = bCoeff * bCoeff - 4 * a * c
                    val meshTag = rng.nextInt(100, 300)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_FOURIER_PDES,
                        topicTag = "[ABET-PDE1] Scenario · PDE Classification",
                        prompt = "Mesh solver #$meshTag analyzes the second-order PDE ${a}u_xx + ${bCoeff}u_xy + ${c}u_yy = 0. Compute its classification discriminant B² − 4AC.",
                        formulaDisplay = "Δ = $bCoeff² − 4($a)($c)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$disc",
                        hint = "Ignore solver #$meshTag. Identify A = $a, B = $bCoeff, C = $c and compute B² − 4AC.",
                        solutionSteps = listOf(
                            "Filter distractor: solver #$meshTag is a label.",
                            "Extract principal coefficients A = $a, B = $bCoeff, C = $c.",
                            "Compute B² = ${bCoeff * bCoeff} and 4AC = ${4 * a * c}.",
                            "Discriminant Δ = ${bCoeff * bCoeff} − ${4 * a * c} = $disc (> 0, hyperbolic)."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
                else -> {
                    val n = rng.nextInt(2, 5)
                    // Heat equation decay ratio mode n vs mode 1: n^2; plus wave speed c from u_tt = c^2 u_xx
                    val ratio = n * n
                    val c = rng.nextInt(3, 8)
                    val cSq = c * c
                    val ans = ratio + c
                    val labId = rng.nextInt(10, 30)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_FOURIER_PDES,
                        topicTag = "[ABET-PDE2] Scenario · Heat & Wave Coupling",
                        prompt = "Lab #$labId tests a rod of length π: thermal diffusion ∂u/∂t = α ∂²u/∂x² compares mode n = $n decay rate against mode n = 1, while elastic waves obey ∂²w/∂t² = $cSq ∂²w/∂x². What is the SUM of the decay-rate ratio (mode $n / mode 1) and the wave speed c?",
                        formulaDisplay = "(λ_$n / λ₁) = $n² = $ratio;   c = √$cSq = $c",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$ans",
                        hint = "Ignore Lab #$labId. Mode n decay rate scales as n², and wave equation u_tt = c²u_xx has speed c = √$cSq.",
                        solutionSteps = listOf(
                            "Filter distractor: Lab #$labId is a room code.",
                            "Heat decay rate ratio for mode $n vs mode 1: $n² / 1² = $ratio.",
                            "Extract wave speed from c² = $cSq ⇒ c = $c.",
                            "Sum: $ratio + $c = $ans."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Heat Mode Decay (ABET-PDE2)", "Wave Speed Extraction (ABET-PDE2)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
            }
        } else {
            when (level) {
                0 -> {
                    val b = rng.nextInt(2, 6)
                    val c = rng.nextInt(3, 8)
                    // Fourier mode n=1 energy amplitude squared or fundamental frequency
                    val a1 = rng.nextInt(2, 5)
                    val a3 = rng.nextInt(3, 6)
                    // Parseval energy sum: a1^2 + a3^2
                    val energy = a1 * a1 + a3 * a3
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_FOURIER_PDES,
                        topicTag = "[ABET-BVP] Scenario · Parseval Harmonic Energy",
                        prompt = "An audio spectrum decomposes into two orthogonal harmonics $a1·sin(x) + $a3·sin(3x) over [−π, π]. Using Parseval's orthogonality, what is the sum of squared modal amplitudes a₁² + a₃²?",
                        formulaDisplay = "E = $a1² + $a3²",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$energy",
                        hint = "Sum the squares of the orthogonal Fourier mode amplitudes $a1 and $a3.",
                        solutionSteps = listOf(
                            "Identify mode amplitudes a₁ = $a1 and a₃ = $a3.",
                            "Compute a₁² = ${a1 * a1} and a₃² = ${a3 * a3}.",
                            "Total modal energy sum = ${a1 * a1} + ${a3 * a3} = $energy."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
                1 -> {
                    val alpha = rng.nextInt(2, 5)
                    val n = rng.nextInt(2, 4)
                    // Separation exponent magnitude on [0, pi]: alpha * n^2
                    val rate = alpha * n * n
                    val chipTemp = rng.nextInt(45, 75)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_FOURIER_PDES,
                        topicTag = "[ABET-PDE2] Scenario · Thermal Chip Cooling",
                        prompt = "Starting at $chipTemp°C, a silicon strip of length π with diffusivity α = $alpha cools via ∂u/∂t = ${alpha}u_xx (zero ends). What is the exponential decay rate k in T(t) = e^(−kt) for the n = $n eigenmode?",
                        formulaDisplay = "k = α · n² = $alpha · $n²",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$rate",
                        hint = "Ignore starting temperature $chipTemp°C. On [0, π], mode n has eigenvalue n², so decay rate is α·n².",
                        solutionSteps = listOf(
                            "Filter distractor: initial temperature $chipTemp°C scales amplitude, not decay rate.",
                            "Spatial eigenvalue on [0, π] for mode n = $n is λ_$n = $n² = ${n * n}.",
                            "Multiply by thermal diffusivity α = $alpha.",
                            "Decay rate k = $alpha × ${n * n} = $rate."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                else -> {
                    // Black-Scholes / Finance PDE classification + Sturm-Liouville eigenvalue
                    val a = 1
                    val b = 0
                    val c = 1 // Laplace elliptic: u_xx + u_yy = 0 -> B^2 - 4AC = -4
                    val n = rng.nextInt(3, 6)
                    val lambda = n * n // on [0, pi]
                    // Sum of |B^2 - 4AC| = 4 and lambda_n = n^2
                    val ans = 4 + lambda
                    val gridCode = rng.nextInt(10, 50)
                    MathProblem(
                        id = id,
                        tier = MathTier.UNI_FOURIER_PDES,
                        topicTag = "[ABET-PDE1] Scenario · Steady Potential & Mode",
                        prompt = "Grid #$gridCode solves steady-state Laplace potential u_xx + u_yy = 0 (with discriminant Δ = B² − 4AC) alongside Sturm-Liouville mode n = $n on [0, π] (eigenvalue λ_$n). What is |Δ| + λ_$n?",
                        formulaDisplay = "|Δ| = |0² − 4(1)(1)| = 4;   λ_$n = $n² = $lambda",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$ans",
                        hint = "Ignore grid #$gridCode. Compute |B² − 4AC| for u_xx + u_yy = 0, find λ_$n = $n², and add them.",
                        solutionSteps = listOf(
                            "Filter distractor: grid #$gridCode is an identifier.",
                            "For u_xx + u_yy = 0, A = 1, B = 0, C = 1 ⇒ Δ = −4 ⇒ |Δ| = 4.",
                            "Sturm-Liouville eigenvalue for mode $n on [0, π]: λ_$n = $n² = $lambda.",
                            "Combined total: 4 + $lambda = $ans."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("PDE Classification (ABET-PDE1)", "Sturm-Liouville BVP (ABET-BVP)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
            }
        }
    }
}
