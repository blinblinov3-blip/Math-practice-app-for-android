package com.example.domain.curriculum

import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemInputType
import java.util.Locale
import kotlin.random.Random

object UniversityGenerators {

    fun generate(tier: MathTier, variant: Int, rng: Random, id: String): MathProblem = when (tier) {
        MathTier.UNI_CALCULUS -> genUniCalculus(variant, rng, id)
        MathTier.UNI_LINEAR_ALGEBRA -> genUniLinearAlgebra(variant, rng, id)
        MathTier.UNI_MULTIVARIABLE -> genUniMultivariable(variant, rng, id)
        MathTier.UNI_ODES_NUMERICAL -> genUniOdesNumerical(variant, rng, id)
        MathTier.UNI_PROB_STATS -> genUniProbStats(variant, rng, id)
        MathTier.UNI_FOURIER_PDES -> genUniFourierPdes(variant, rng, id)
        else -> genUniCalculus(variant, rng, id)
    }

    // Tier 11: ABET & NCEES FE — Analytic Geometry & Calculus I-II (FE-CAL1 .. FE-CAL4)
    private fun genUniCalculus(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 4)) {
            0 -> { // FE-CAL1: Analytic Geometry, Conics & L'Hôpital's Rule
                val a = rng.nextInt(2, 7)
                val b = rng.nextInt(2, 6)
                // lim_{x->0} (e^(ax) - 1) / (bx) -> a/b, or pick a = b*k so exact integer k!
                val k = rng.nextInt(2, 6)
                val numCoeff = k * b
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_CALCULUS,
                    topicTag = "[FE-CAL1] L'Hôpital's Rule & Analytic Limits",
                    prompt = "Evaluate the indeterminate 0/0 limit using L'Hôpital's Rule.",
                    formulaDisplay = "lim_{x→0} (e^(${numCoeff}x) − 1) / (${b}x)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$k",
                    hint = "Differentiate numerator and denominator separately with respect to x, then set x = 0.",
                    solutionSteps = listOf(
                        "Direct substitution gives (1 − 1)/0 = 0/0.",
                        "Apply L'Hôpital's Rule: lim_{x→0} (${numCoeff}e^(${numCoeff}x)) / $b = $numCoeff / $b = $k."
                    )
                )
            }
            1 -> { // FE-CAL2: Derivatives, Optimization & Related Rates
                val a = rng.nextInt(1, 4)
                val xOpt = rng.nextInt(2, 8)
                val b = 2 * a * xOpt
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_CALCULUS,
                    topicTag = "[FE-CAL2] Derivative Optimization",
                    prompt = "Find the critical point x that maximizes f(x) = −${a}x² + ${b}x − 9.",
                    formulaDisplay = "f'(x) = 0  for  f(x) = −${a}x² + ${b}x − 9",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$xOpt",
                    hint = "Compute f'(x) = −${2 * a}x + $b and set f'(x) = 0.",
                    solutionSteps = listOf(
                        "Differentiate: f'(x) = −${2 * a}x + $b.",
                        "Set f'(x) = 0 ⇒ ${2 * a}x = $b ⇒ x = $xOpt (with f'' = −${2 * a} < 0, confirming maximum)."
                    )
                )
            }
            2 -> { // FE-CAL3: Definite Integrals, U-Sub & Integration by Parts
                val a = rng.nextInt(1, 4)
                val c = rng.nextInt(2, 5)
                val b = rng.nextInt(2, 4)
                val ans = a * b * b * b + c * b * b
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_CALCULUS,
                    topicTag = "[FE-CAL3] Definite Integral Evaluation",
                    prompt = "Evaluate the definite integral.",
                    formulaDisplay = "∫₀^$b (${3 * a}x² + ${2 * c}x) dx",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$ans",
                    hint = "Find the antiderivative F(x) = ${a}x³ + ${c}x² and compute F($b) − F(0).",
                    solutionSteps = listOf(
                        "Antiderivative: F(x) = ${a}x³ + ${c}x².",
                        "F($b) − F(0) = $a(${b * b * b}) + $c(${b * b}) = $ans."
                    )
                )
            }
            else -> { // FE-CAL4: Volumes of revolution, Arc length & Centroids
                // Area under y = c on [0, L] revolved around x-axis: V = π r^2 L, or arc length of line y = 3/4 x on [0, 4*k] -> 5*k!
                val k = rng.nextInt(2, 6)
                val upperX = 4 * k
                val arcLen = 5 * k
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_CALCULUS,
                    topicTag = "[FE-CAL4] Arc Length & Revolution Centroids",
                    prompt = "Compute the exact arc length L of y = (3/4)x over [0, $upperX] using L = ∫ √(1 + (y')²) dx.",
                    formulaDisplay = "L = ∫₀^$upperX √(1 + (3/4)²) dx",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$arcLen",
                    hint = "Note y' = 3/4 is constant, so √(1 + 9/16) = 5/4.",
                    solutionSteps = listOf(
                        "Integrand simplifies: √(1 + 9/16) = √(25/16) = 5/4.",
                        "Integrate constant 5/4 from 0 to $upperX: L = (5/4) × $upperX = $arcLen."
                    )
                )
            }
        }
    }

    // Tier 12: ABET & NCEES FE — Engineering Linear Algebra & Vectors (FE-LA1, FE-LA2, FE-VEC)
    private fun genUniLinearAlgebra(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 3)) {
            0 -> { // FE-LA1: Matrix Determinants & Inverses
                val a = rng.nextInt(2, 6)
                val b = rng.nextInt(1, 5)
                val c = rng.nextInt(1, 4)
                val d = rng.nextInt(2, 7)
                val det = a * d - b * c
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_LINEAR_ALGEBRA,
                    topicTag = "[FE-LA1] Matrix Operations & Determinants",
                    prompt = "Compute det(A) for the 2×2 engineering stiffness matrix A.",
                    formulaDisplay = "A = [[$a, $b], [$c, $d]]",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$det",
                    hint = "Compute ad − bc.",
                    solutionSteps = listOf(
                        "ad = $a × $d = ${a * d},  bc = $b × $c = ${b * c}.",
                        "det(A) = ${a * d} − ${b * c} = $det."
                    )
                )
            }
            1 -> { // FE-LA2: Eigenvalues, Eigenvectors & Trace Identities
                val l1 = rng.nextInt(2, 7)
                val l2 = rng.nextInt(l1 + 1, l1 + 6)
                val off = rng.nextInt(1, 5)
                val tr = l1 + l2
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_LINEAR_ALGEBRA,
                    topicTag = "[FE-LA2] Eigenvalues & Trace Identities",
                    prompt = "Find the sum of all eigenvalues (λ₁ + λ₂) of matrix A.",
                    formulaDisplay = "A = [[$l1, $off], [0, $l2]]",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$tr",
                    hint = "The sum of a matrix's eigenvalues always equals its trace tr(A) = a₁₁ + a₂₂.",
                    solutionSteps = listOf(
                        "For upper triangular A, eigenvalues are $l1 and $l2.",
                        "Sum = tr(A) = $l1 + $l2 = $tr."
                    )
                )
            }
            else -> { // FE-VEC: 3D Vector Dot / Cross Products & Projections
                val u1 = rng.nextInt(1, 5)
                val u2 = rng.nextInt(2, 6)
                val u3 = rng.nextInt(1, 4)
                val v1 = rng.nextInt(2, 5)
                val v2 = rng.nextInt(1, 5)
                val v3 = rng.nextInt(-3, 4)
                val dot = u1 * v1 + u2 * v2 + u3 * v3
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_LINEAR_ALGEBRA,
                    topicTag = "[FE-VEC] 3D Vector Products & Projections",
                    prompt = "Compute the dot product u · v of force and displacement vectors.",
                    formulaDisplay = "u = ⟨$u1, $u2, $u3⟩,   v = ⟨$v1, $v2, $v3⟩",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$dot",
                    hint = "Compute u₁v₁ + u₂v₂ + u₃v₃.",
                    solutionSteps = listOf(
                        "u · v = ($u1)($v1) + ($u2)($v2) + ($u3)($v3).",
                        "Result = ${u1 * v1} + ${u2 * v2} + (${u3 * v3}) = $dot."
                    )
                )
            }
        }
    }

    // Tier 13: ABET & NCEES FE — Multivariable & Vector Calculus (FE-MVC1 .. FE-MVC3)
    private fun genUniMultivariable(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 3)) {
            0 -> { // FE-MVC1: Partial derivatives & directional gradients
                val a = rng.nextInt(2, 5)
                val b = rng.nextInt(2, 6)
                val x0 = rng.nextInt(1, 4)
                val y0 = rng.nextInt(1, 4)
                val fx = 2 * a * x0 + b * y0
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_MULTIVARIABLE,
                    topicTag = "[FE-MVC1] Partial Derivatives & Gradients",
                    prompt = "Compute the partial derivative ∂f/∂x at (x, y) = ($x0, $y0).",
                    formulaDisplay = "f(x, y) = ${a}x² + ${b}xy + 3y²",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$fx",
                    hint = "Hold y constant while differentiating with respect to x.",
                    solutionSteps = listOf(
                        "∂f/∂x = ${2 * a}x + ${b}y.",
                        "Plug in ($x0, $y0): ${2 * a}($x0) + $b($y0) = $fx."
                    )
                )
            }
            1 -> { // FE-MVC2: Divergence & Curl of vector fields
                val a = rng.nextInt(2, 6)
                val b = rng.nextInt(1, 5)
                val c = rng.nextInt(2, 5)
                val x0 = rng.nextInt(1, 4)
                val y0 = rng.nextInt(1, 4)
                val div = 2 * a * x0 + b + c
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_MULTIVARIABLE,
                    topicTag = "[FE-MVC2] Divergence & Vector Fields",
                    prompt = "Evaluate the divergence div(F) = ∇ · F at ($x0, $y0, 1).",
                    formulaDisplay = "F(x, y, z) = ⟨${a}x², ${b}y, ${c}z⟩",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$div",
                    hint = "Compute ∂F₁/∂x + ∂F₂/∂y + ∂F₃/∂z.",
                    solutionSteps = listOf(
                        "∇ · F = ${2 * a}x + $b + $c.",
                        "At x = $x0: ${2 * a}($x0) + $b + $c = $div."
                    )
                )
            }
            else -> { // FE-MVC3: Double Integrals & Path Line Integrals
                val a = rng.nextInt(1, 4)
                val b = rng.nextInt(1, 4)
                val xMax = rng.nextInt(2, 4)
                val yMax = rng.nextInt(2, 4)
                val ans = (a * xMax * xMax * yMax) + (b * xMax * yMax * yMax)
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_MULTIVARIABLE,
                    topicTag = "[FE-MVC3] Multiple & Line Integrals",
                    prompt = "Evaluate the double integral over rectangle [0, $xMax] × [0, $yMax].",
                    formulaDisplay = "∫₀^$yMax ∫₀^$xMax (${2 * a}x + ${2 * b}y) dx dy",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$ans",
                    hint = "Integrate with respect to x on [0, $xMax] first, then y on [0, $yMax].",
                    solutionSteps = listOf(
                        "Inner integral over x: [${a}x² + ${2 * b}xy]₀^$xMax = ${a * xMax * xMax} + ${2 * b * xMax}y.",
                        "Outer integral over y: ${a * xMax * xMax}($yMax) + ${b * xMax}($yMax)² = $ans."
                    )
                )
            }
        }
    }

    // Tier 14: ABET & NCEES FE — Differential Equations & Numerical Methods (FE-ODE1, FE-ODE2, FE-NUM1, FE-NUM2)
    private fun genUniOdesNumerical(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 4)) {
            0 -> { // FE-ODE1: Constant-coefficient linear ODE steady-state / characteristic
                val a = rng.nextInt(2, 6)
                val yInf = rng.nextInt(3, 12)
                val b = a * yInf
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_ODES_NUMERICAL,
                    topicTag = "[FE-ODE1] First & Second-Order Linear ODEs",
                    prompt = "Find the steady-state limit lim_{t→∞} y(t) for the linear ODE.",
                    formulaDisplay = "dy/dt + ${a}y = $b,   y(0) = 1",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$yInf",
                    hint = "At steady state dy/dt → 0, leaving ${a}y_∞ = $b.",
                    solutionSteps = listOf(
                        "Exact solution: y(t) = $yInf + (1 − $yInf)e^(−${a}t).",
                        "As t → ∞, e^(−${a}t) → 0, so y_∞ = $b / $a = $yInf."
                    )
                )
            }
            1 -> { // FE-ODE2: Laplace & Inverse Laplace Transforms
                val k = rng.nextInt(2, 6)
                val a = rng.nextInt(2, 7)
                // L{k e^(-at)} = k / (s + a). Evaluate at s = 1 -> wait: keep clean fraction or inverse pole!
                // Even cleaner: L{y'(t)} at s = 2 for y(t) where L{y}(s) = k / (s + a), or pole/DC gain:
                // Use Final Value Theorem: lim_{t->∞} y(t) = lim_{s->0} s·Y(s) for s·Y(s) = k / (s + 1) -> k!
                val c = rng.nextInt(3, 12)
                val denom = rng.nextInt(2, 6)
                val num = c * denom
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_ODES_NUMERICAL,
                    topicTag = "[FE-ODE2] Laplace Transforms & Final Value",
                    prompt = "A control system has Laplace response Y(s) = $num / [s(s + $denom)]. Use the Final Value Theorem to find lim_{t→∞} y(t).",
                    formulaDisplay = "y_∞ = lim_{s→0} s · [$num / (s(s + $denom))]",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$c",
                    hint = "Cancel s in numerator and denominator, then substitute s = 0.",
                    solutionSteps = listOf(
                        "Multiply by s: s·Y(s) = $num / (s + $denom).",
                        "Evaluate at s → 0: $num / $denom = $c."
                    )
                )
            }
            2 -> { // FE-NUM1: Newton-Raphson root finding iteration x_{1} = x_0 - f(x_0)/f'(x_0)
                // f(x) = x^2 - c, x_0 = k -> f(x_0) = k^2 - c, f'(x_0) = 2k -> pick c so (k^2 - c) is divisible by 2k!
                // e.g. x_0 = 4, f'(4) = 8, pick c = 8 -> f(4) = 16 - 8 = 8 -> x_1 = 4 - 8/8 = 3!
                // General: x_0 = 2*m, f(x) = x^2 - (2*m^2? No): f'(x_0) = 4m. If c = 4m^2 - 4m, f(x_0) = 4m -> x_1 = 2m - 1!
                val m = rng.nextInt(2, 5)
                val x0 = 2 * m
                val c = x0 * x0 - 2 * x0 // f(x0) = 2*x0, f'(x0) = 2*x0 -> f(x0)/f'(x0) = 1 -> x1 = x0 - 1
                val x1 = x0 - 1
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_ODES_NUMERICAL,
                    topicTag = "[FE-NUM1] Newton-Raphson Iteration",
                    prompt = "Apply one Newton-Raphson step to f(x) = x² − $c starting from x₀ = $x0 to find x₁.",
                    formulaDisplay = "x₁ = x₀ − f(x₀) / f'(x₀)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$x1",
                    hint = "Compute f($x0) = $x0² − $c and f'($x0) = 2($x0), then subtract f(x₀)/f'(x₀) from $x0.",
                    solutionSteps = listOf(
                        "f($x0) = ${x0 * x0} − $c = ${2 * x0}, and f'($x0) = 2($x0) = ${2 * x0}.",
                        "x₁ = $x0 − (${2 * x0} / ${2 * x0}) = $x1."
                    )
                )
            }
            else -> { // FE-NUM2: Trapezoidal & Simpson's 1/3 Quadrature
                // Simpson's 1/3 rule on [0, 2h] with y0, y1, y2: I ≈ (h/3)(y0 + 4 y1 + y2). Pick h = 3 -> factor h/3 = 1!
                val y0 = rng.nextInt(1, 5)
                val y1 = rng.nextInt(3, 8)
                val y2 = rng.nextInt(2, 6)
                val approx = y0 + 4 * y1 + y2
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_ODES_NUMERICAL,
                    topicTag = "[FE-NUM2] Trapezoidal & Simpson Quadrature",
                    prompt = "Using Simpson's 1/3 rule with step h = 3 and node values y₀ = $y0, y₁ = $y1, y₂ = $y2, approximate the integral.",
                    formulaDisplay = "I ≈ (h / 3) · (y₀ + 4y₁ + y₂)   (h = 3)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$approx",
                    hint = "Substitute h = 3 into (h/3)(y₀ + 4y₁ + y₂).",
                    solutionSteps = listOf(
                        "Step factor h / 3 = 3 / 3 = 1.",
                        "Weighted sum: $y0 + 4($y1) + $y2 = $y0 + ${4 * y1} + $y2 = $approx."
                    )
                )
            }
        }
    }

    // Tier 15: ABET & NCEES FE — Engineering Probability & Statistics (FE-PS1 .. FE-PS5)
    private fun genUniProbStats(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 5)) {
            0 -> { // FE-PS1: Descriptive Statistics, Sample Variance s^2 & Coefficient of Variation CV
                // Sample {a - d, a, a + d} -> mean = a, sum sq dev = 2 d^2, n - 1 = 2 -> s^2 = d^2, s = d!
                // CV = (s / mean) * 100% -> pick d = 3*k, a = 10*k -> CV = 30%! Or let's ask for sample variance s^2 = d^2!
                val mean = rng.nextInt(10, 30)
                val d = rng.nextInt(3, 9)
                val s2 = d * d
                val vals = listOf(mean - d, mean, mean + d)
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_PROB_STATS,
                    topicTag = "[FE-PS1] Sample Variance & Dispersion",
                    prompt = "Compute the unbiased sample variance s² for the measurements {${vals.joinToString(", ")}}.",
                    formulaDisplay = "s² = ∑ (xᵢ − x̄)² / (n − 1)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$s2",
                    hint = "Find the sample mean x̄ = $mean, square each deviation from $mean, and divide by n − 1 = 2.",
                    solutionSteps = listOf(
                        "Sample mean x̄ = (${vals[0]} + ${vals[1]} + ${vals[2]}) / 3 = $mean.",
                        "Sum of squared deviations = (−$d)² + 0² + ($d)² = ${2 * s2}.",
                        "Divide by n − 1 = 2: s² = ${2 * s2} / 2 = $s2."
                    )
                )
            }
            1 -> { // FE-PS2: Conditional Probability & Bayes' Theorem
                // P(D) = 0.2, P(+|D) = 0.9, P(+|~D) = 0.05 -> P(+) = 0.18 + 0.04 = 0.22 -> messy?
                // Clean numbers: P(M1) = 0.4 with defect 0.03 (= 0.012), P(M2) = 0.6 with defect 0.02 (= 0.012) -> P(M1|Defect) = 0.012/0.024 = 0.5!
                // Or ratio 1:2 -> P(M1) = 0.5, d1 = 0.06 (=0.03), P(M2) = 0.5, d2 = 0.02 (=0.01) -> P(M1|D) = 0.03 / 0.04 = 0.75!
                val useSplitThree = rng.nextBoolean()
                val ansStr = if (useSplitThree) "0.75" else "0.5"
                val d1 = if (useSplitThree) "6%" else "3%"
                val d2 = if (useSplitThree) "2%" else "2%"
                val p1 = if (useSplitThree) "50%" else "40%"
                val p2 = if (useSplitThree) "50%" else "60%"
                val numStr = if (useSplitThree) "0.030" else "0.012"
                val denStr = if (useSplitThree) "0.040" else "0.024"
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_PROB_STATS,
                    topicTag = "[FE-PS2] Conditional Probability & Bayes",
                    prompt = "Line A produces $p1 of units ($d1 defect rate) and Line B produces $p2 ($d2 defect rate). Given a defective unit, find P(Line A | Defective) as a decimal.",
                    formulaDisplay = "P(A | D) = P(D | A)P(A) / [P(D | A)P(A) + P(D | B)P(B)]",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = ansStr,
                    acceptedAliases = if (useSplitThree) listOf("3/4", "75%") else listOf("1/2", "50%"),
                    hint = "Apply Bayes' Theorem: numerator is P(A)·P(D|A), denominator is total defect probability.",
                    solutionSteps = listOf(
                        "Joint probability P(A ∩ D) = $numStr.",
                        "Total defect rate P(D) = $denStr.",
                        "P(A | D) = $numStr / $denStr = $ansStr."
                    )
                )
            }
            2 -> { // FE-PS3: Binomial, Poisson, Normal & t-Distributions (Poisson Var = λ or Normal Z)
                // For X ~ Poisson(λ), E[X] = Var(X) = λ. Or Z = (x - μ)/σ. Let's use Poisson E[X^2] = Var(X) + E[X]^2 = λ + λ^2!
                val lambda = rng.nextInt(3, 8)
                val secondMoment = lambda + lambda * lambda
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_PROB_STATS,
                    topicTag = "[FE-PS3] Poisson & Discrete Distributions",
                    prompt = "Arrivals follow a Poisson process X ~ Poisson(λ = $lambda). Compute the second moment E[X²] = Var(X) + (E[X])².",
                    formulaDisplay = "E[X] = λ,   Var(X) = λ  ⇒  E[X²] = ?",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$secondMoment",
                    hint = "For a Poisson distribution, both mean and variance equal λ = $lambda.",
                    solutionSteps = listOf(
                        "Identify E[X] = $lambda and Var(X) = $lambda.",
                        "E[X²] = Var(X) + (E[X])² = $lambda + $lambda² = $secondMoment."
                    )
                )
            }
            3 -> { // FE-PS4: CLT, Confidence Intervals & Hypothesis Tests (margin of error E = z * σ / √n)
                val zVal = 2 // 95.4% or z_alpha/2 = 2
                val nRoot = rng.nextInt(4, 8)
                val n = nRoot * nRoot
                val k = rng.nextInt(2, 6)
                val sigma = k * nRoot
                val margin = zVal * k
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_PROB_STATS,
                    topicTag = "[FE-PS4] CLT & Confidence Intervals",
                    prompt = "Using z = 2 for a confidence interval with population σ = $sigma and sample size n = $n, compute the margin of error E = z · (σ / √n).",
                    formulaDisplay = "CI = x̄ ± z · (σ / √n)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$margin",
                    hint = "Compute standard error σ / √n = $sigma / $nRoot first, then multiply by z = 2.",
                    solutionSteps = listOf(
                        "Central Limit Theorem standard error = $sigma / √$n = $sigma / $nRoot = $k.",
                        "Margin of error E = 2 × $k = $margin."
                    )
                )
            }
            else -> { // FE-PS5: Least-Squares Regression R² & One-Way ANOVA F-Ratio
                // ANOVA: MS_between = SS_between / df1, MS_within = SS_within / df2, F = MS_between / MS_within
                val dfBetween = rng.nextInt(2, 5)
                val dfWithin = rng.nextInt(8, 16)
                val msWithin = rng.nextInt(2, 6)
                val fTarget = rng.nextInt(3, 9)
                val msBetween = fTarget * msWithin
                val ssBetween = msBetween * dfBetween
                val ssWithin = msWithin * dfWithin
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_PROB_STATS,
                    topicTag = "[FE-PS5] One-Way ANOVA F-Statistic",
                    prompt = "In a one-way ANOVA, SS_between = $ssBetween (df₁ = $dfBetween) and SS_within = $ssWithin (df₂ = $dfWithin). Compute the F-statistic.",
                    formulaDisplay = "F = (SS_between / df₁) / (SS_within / df₂)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$fTarget",
                    hint = "Divide each Sum of Squares by its degrees of freedom to get MS_between and MS_within, then compute MS_between / MS_within.",
                    solutionSteps = listOf(
                        "MS_between = $ssBetween / $dfBetween = $msBetween.",
                        "MS_within = $ssWithin / $dfWithin = $msWithin.",
                        "F = $msBetween / $msWithin = $fTarget."
                    )
                )
            }
        }
    }

    // Tier 16: ABET Advanced — Fourier Boundary Problems & PDEs (ABET-BVP, ABET-PDE1, ABET-PDE2)
    private fun genUniFourierPdes(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 3)) {
            0 -> { // ABET-BVP: Sturm-Liouville Eigenmodes & Fourier Series
                val n = rng.nextInt(2, 6)
                val c = rng.nextInt(2, 5)
                val l = c * n
                val factor = c * c // wait: on [0, L] with λ_n = (nπ/L)^2 = (π/c)^2 -> L = π? Let's keep [0, π]: λ_n = n^2!
                val ans = n * n
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_FOURIER_PDES,
                    topicTag = "[ABET-BVP] Sturm-Liouville Eigenvalues",
                    prompt = "For X'' + λX = 0 on [0, π] with X(0) = X(π) = 0, compute the ${n}th Dirichlet eigenvalue λ_$n.",
                    formulaDisplay = "Xₙ(x) = sin(${n}x)  ⇒  λ_$n = ?",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$ans",
                    hint = "Differentiate X_$n(x) = sin(${n}x) twice and substitute into X'' + λX = 0.",
                    solutionSteps = listOf(
                        "X_$n''(x) = −${n * n} sin(${n}x) = −λ_$n X_$n(x).",
                        "Therefore λ_$n = $n² = $ans (used with $l-cm test bars)."
                    )
                )
            }
            1 -> { // ABET-PDE1: Elliptic, Parabolic & Hyperbolic Classification (B^2 - 4AC)
                val a = rng.nextInt(1, 4)
                val c = rng.nextInt(1, 5)
                val b = 2 * rng.nextInt(2, 6)
                val disc = b * b - 4 * a * c
                val classification = when {
                    disc > 0 -> "Hyperbolic"
                    disc == 0 -> "Parabolic"
                    else -> "Elliptic"
                }
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_FOURIER_PDES,
                    topicTag = "[ABET-PDE1] PDE Classification",
                    prompt = "Classify the second-order PDE ${a}u_xx + ${b}u_xy + ${c}u_yy = 0 using discriminant B² − 4AC.",
                    formulaDisplay = "Δ = B² − 4AC = $b² − 4($a)($c)",
                    inputType = ProblemInputType.CHOICE,
                    options = listOf("Hyperbolic", "Parabolic", "Elliptic", "Separable Degenerate"),
                    correctAnswer = classification,
                    hint = "Evaluate Δ = B² − 4AC: Δ > 0 is Hyperbolic, Δ = 0 is Parabolic, Δ < 0 is Elliptic.",
                    solutionSteps = listOf(
                        "Compute Δ = ${b * b} − ${4 * a * c} = $disc.",
                        "Since Δ ${if (disc > 0) "> 0" else if (disc == 0) "= 0" else "< 0"}, the PDE is $classification."
                    )
                )
            }
            else -> { // ABET-PDE2: Heat, Wave & Laplace Separation of Variables
                val alpha = rng.nextInt(2, 5)
                val n = rng.nextInt(2, 5)
                val coeff = n * n * alpha
                MathProblem(
                    id = id,
                    tier = MathTier.UNI_FOURIER_PDES,
                    topicTag = "[ABET-PDE2] Heat PDE Separation of Variables",
                    prompt = "For 1D Heat PDE u_t = ${alpha}u_xx on [0, 1] with u(0, t) = u(1, t) = 0, mode n = $n decays as e^(−K·π²t). Find K.",
                    formulaDisplay = "T'($n) = −${alpha}(${n}π)² T($n)  ⇒  K = ?",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$coeff",
                    hint = "With spatial mode sin(${n}πx), X'' = −(${n}π)² X, so T'/T = −α(${n}π)².",
                    solutionSteps = listOf(
                        "Spatial eigenvalue on [0, 1] is λ_$n = (${n}π)² = ${n * n}π².",
                        "Thermal decay coefficient K = α · n² = $alpha × ${n * n} = $coeff."
                    )
                )
            }
        }
    }
}
