package com.example.domain.curriculum

import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemInputType
import java.util.Locale
import kotlin.random.Random

object FurtherMathGenerators {

    fun generate(tier: MathTier, variant: Int, rng: Random, id: String): MathProblem = when (tier) {
        MathTier.FURTHER_PURE_1 -> genFurtherPure1(variant, rng, id)
        MathTier.FURTHER_PURE_2 -> genFurtherPure2(variant, rng, id)
        MathTier.FURTHER_MECHANICS -> genFurtherMechanics(variant, rng, id)
        MathTier.FURTHER_STATS -> genFurtherStats(variant, rng, id)
        else -> genFurtherPure1(variant, rng, id)
    }

    // Tier 7: CAIE 9231 Paper 1 — Further Pure Mathematics 1 (9231.1.1 .. 9231.1.7)
    private fun genFurtherPure1(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 7)) {
            0 -> { // 9231.1.1: Roots of cubic via Vieta (sum of squares)
                val r1 = rng.nextInt(1, 4)
                val r2 = rng.nextInt(2, 5)
                val r3 = rng.nextInt(1, 4)
                val s1 = r1 + r2 + r3
                val s2 = r1 * r2 + r2 * r3 + r3 * r1
                val s3 = r1 * r2 * r3
                val sumSq = s1 * s1 - 2 * s2
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_PURE_1,
                    topicTag = "[9231.1.1] Cubic Roots & Vieta Sums",
                    prompt = "The cubic equation x³ − ${s1}x² + ${s2}x − $s3 = 0 has roots α, β, γ. Compute α² + β² + γ².",
                    formulaDisplay = "α² + β² + γ² = (∑α)² − 2∑αβ",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$sumSq",
                    hint = "By Vieta's formulas, ∑α = $s1 and ∑αβ = $s2.",
                    solutionSteps = listOf(
                        "Read Vieta's symmetric sums: ∑α = $s1 and ∑αβ = $s2.",
                        "Apply identity: α² + β² + γ² = ($s1)² − 2($s2) = ${s1 * s1} − ${2 * s2} = $sumSq."
                    )
                )
            }
            1 -> { // 9231.1.2: Rational functions & oblique asymptote intercept
                val k = rng.nextInt(1, 5)
                val m = rng.nextInt(2, 8)
                val p = m - k
                val q = rng.nextInt(2, 9)
                val pStr = if (p >= 0) "+ ${p}x" else "− ${-p}x"
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_PURE_1,
                    topicTag = "[9231.1.2] Rational Function Asymptotes",
                    prompt = "Find the y-intercept c of the oblique asymptote y = x + c for f(x) = (x² $pStr + $q) / (x − $k).",
                    formulaDisplay = "f(x) = (x² $pStr + $q) / (x − $k) = x + c + R/(x − $k)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$m",
                    hint = "Perform polynomial division of (x² $pStr + $q) by (x − $k) to read the linear quotient x + c.",
                    solutionSteps = listOf(
                        "Write x² $pStr + $q = (x − $k)(x + $m) + ${q + k * m}.",
                        "Thus f(x) = x + $m + ${q + k * m}/(x − $k). As x → ±∞, y → x + $m, so c = $m."
                    )
                )
            }
            2 -> { // 9231.1.3: Series summation & method of differences
                val n = rng.nextInt(6, 15)
                val c = rng.nextInt(2, 6)
                // Sum_{r=1}^n [c/(r(r+1))] = c * (1 - 1/(n+1)) = c*n / (n+1)
                // Even cleaner: Sum_{r=1}^n [(r+1)^2 - r^2] * ... OR Sum_{r=1}^n c*(1/r - 1/(r+1)) -> let c = n+1 so exact integer = n!
                val scale = n + 1
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_PURE_1,
                    topicTag = "[9231.1.3] Method of Differences",
                    prompt = "Use the method of differences to evaluate the telescoping sum ∑_{r=1}^{$n} $scale / [r(r + 1)].",
                    formulaDisplay = "∑_{r=1}^{$n} $scale · (1/r − 1/(r + 1))",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$n",
                    hint = "Decompose 1/[r(r+1)] = 1/r − 1/(r+1) and cancel intermediate terms from r = 1 to $n.",
                    solutionSteps = listOf(
                        "Telescope: ∑_{r=1}^{$n} (1/r − 1/(r + 1)) = 1 − 1/${n + 1} = $n/${n + 1}.",
                        "Multiply by $scale: $scale × ($n/$scale) = $n."
                    )
                )
            }
            3 -> { // 9231.1.4: 3x3 Matrix determinant / inverse & invariant lines
                val d1 = rng.nextInt(2, 5)
                val d2 = rng.nextInt(2, 5)
                val d3 = rng.nextInt(1, 4)
                val off1 = rng.nextInt(1, 5)
                val off2 = rng.nextInt(1, 4)
                // Upper triangular matrix [[d1, off1, 0], [0, d2, off2], [0, 0, d3]] -> det = d1*d2*d3
                val det = d1 * d2 * d3
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_PURE_1,
                    topicTag = "[9231.1.4] 3×3 Matrix Determinant",
                    prompt = "Compute det(M) for the 3×3 transformation matrix M (volume scale factor).",
                    formulaDisplay = "M = [[$d1, $off1, 0], [0, $d2, $off2], [0, 0, $d3]]",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$det",
                    hint = "Expand along the first column or multiply the main diagonal of an upper-triangular matrix.",
                    solutionSteps = listOf(
                        "Cofactor expansion along column 1 yields $d1 × det([[$d2, $off2], [0, $d3]]).",
                        "Compute $d1 × ($d2 × $d3 − $off2 × 0) = $det."
                    )
                )
            }
            4 -> { // 9231.1.5: Polar sector area A = 1/2 ∫ r^2 dθ
                // r = a -> Area from θ=0 to π/2 is 1/2 * a^2 * (π/2) = a^2 * π / 4. Let a = 2*k -> coeff of π is k^2!
                val k = rng.nextInt(2, 7)
                val rConst = 2 * k
                val coeff = k * k
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_PURE_1,
                    topicTag = "[9231.1.5] Polar Coordinate Area",
                    prompt = "For polar curve r = ${rConst}√(cos θ) over 0 ≤ θ ≤ π/2, Area = ½ ∫ r² dθ = k. Find k.",
                    formulaDisplay = "A = ½ ∫₀^(π/2) ${rConst * rConst} cos(θ) dθ",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "${2 * coeff}",
                    hint = "Integrate cos(θ) from 0 to π/2 (which equals 1), then multiply by ½ · ${rConst * rConst}.",
                    solutionSteps = listOf(
                        "Substitute r² = ${rConst * rConst} cos(θ): A = ${2 * coeff} ∫₀^(π/2) cos(θ) dθ.",
                        "Since [sin θ]₀^(π/2) = 1 − 0 = 1, Area = ${2 * coeff}."
                    )
                )
            }
            5 -> { // 9231.1.6: 3D Vector cross product magnitude & plane normal
                val a = rng.nextInt(2, 5)
                val b = rng.nextInt(2, 5)
                val c = rng.nextInt(1, 4)
                // u = (a, 0, 0), v = (0, b, c) -> u x v = (0, -a*c, a*b), dot with (0, 0, 1) = a*b
                val ans = a * b
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_PURE_1,
                    topicTag = "[9231.1.6] 3D Vector Cross Product & Planes",
                    prompt = "Let u = ⟨$a, 0, 0⟩ and v = ⟨0, $b, $c⟩ span a plane through the origin. Find the z-component of normal n = u × v.",
                    formulaDisplay = "n = u × v = ⟨$a, 0, 0⟩ × ⟨0, $b, $c⟩",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$ans",
                    hint = "The k-component of u × v is u₁v₂ − u₂v₁.",
                    solutionSteps = listOf(
                        "Compute u × v = ⟨0·$c − 0·$b, 0·0 − $a·$c, $a·$b − 0·0⟩ = ⟨0, ${-a * c}, $ans⟩.",
                        "Thus the z-component of the normal vector n is $ans."
                    )
                )
            }
            else -> { // 9231.1.7: Proof by mathematical induction (divisibility / closed form step)
                val n = rng.nextInt(4, 9)
                // Induction formula sum_{r=1}^n r(r+1) = n(n+1)(n+2)/3
                val ans = (n * (n + 1) * (n + 2)) / 3
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_PURE_1,
                    topicTag = "[9231.1.7] Mathematical Induction Formula",
                    prompt = "By induction, ∑_{r=1}^n r(r + 1) = n(n + 1)(n + 2)/3. Evaluate this closed form for n = $n.",
                    formulaDisplay = "P($n): ∑_{r=1}^{$n} r(r + 1) = $n($n + 1)($n + 2) / 3",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$ans",
                    hint = "Substitute n = $n into n(n + 1)(n + 2) / 3.",
                    solutionSteps = listOf(
                        "Compute numerator: $n × ${n + 1} × ${n + 2} = ${n * (n + 1) * (n + 2)}.",
                        "Divide by 3: $ans."
                    )
                )
            }
        }
    }

    // Tier 8: CAIE 9231 Paper 2 — Further Pure Mathematics 2 (9231.2.1 .. 9231.2.6)
    private fun genFurtherPure2(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 6)) {
            0 -> { // 9231.2.1: Hyperbolic identity cosh^2(x) - sinh^2(x) = 1
                val k = rng.nextInt(2, 6)
                // Given cosh(x) = 5/4 (or 13/12), find k * sinh(x) -> let cosh(x) = 5/4, sinh(x) = 3/4, k=4 -> ans = 3
                val ans = 3 * k
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_PURE_2,
                    topicTag = "[9231.2.1] Hyperbolic Functions",
                    prompt = "For x > 0 with cosh(x) = 5/4, use cosh²(x) − sinh²(x) = 1 to evaluate ${4 * k}·sinh(x).",
                    formulaDisplay = "cosh²(x) − sinh²(x) = 1,   cosh(x) = 5/4",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$ans",
                    hint = "Solve sinh²(x) = (5/4)² − 1 = 9/16, take sinh(x) > 0, and multiply by ${4 * k}.",
                    solutionSteps = listOf(
                        "sinh²(x) = 25/16 − 1 = 9/16 ⇒ sinh(x) = 3/4 (since x > 0).",
                        "Multiply by ${4 * k}: ${4 * k} × (3/4) = $ans."
                    )
                )
            }
            1 -> { // 9231.2.2: Eigenvalues & diagonalisation A = P D P^-1
                val l1 = rng.nextInt(2, 5)
                val l2 = rng.nextInt(4, 9)
                val trA = l1 + l2
                val detA = l1 * l2
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_PURE_2,
                    topicTag = "[9231.2.2] Matrix Diagonalisation & Eigenvalues",
                    prompt = "Matrix A is diagonalisable with eigenvalues λ₁ = $l1 and λ₂ = $l2. Find tr(A²) = λ₁² + λ₂².",
                    formulaDisplay = "A = P·diag($l1, $l2)·P⁻¹  ⇒  tr(A²) = ?",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "${l1 * l1 + l2 * l2}",
                    hint = "Eigenvalues of A² are λ₁² and λ₂², and trace equals the sum of eigenvalues (also tr(A)² − 2·det(A)).",
                    solutionSteps = listOf(
                        "Since A² = P·diag($l1², $l2²)·P⁻¹, its eigenvalues are ${l1 * l1} and ${l2 * l2}.",
                        "tr(A²) = ${l1 * l1} + ${l2 * l2} = ${l1 * l1 + l2 * l2} (check: $trA² − 2·$detA)."
                    )
                )
            }
            2 -> { // 9231.2.3: Maclaurin / Inverse trig derivative
                val k = rng.nextInt(2, 6)
                // d/dx [k * arctan(2x)] at x = 0 -> 2k
                val ans = 2 * k
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_PURE_2,
                    topicTag = "[9231.2.3] Inverse Trig Derivatives & Maclaurin",
                    prompt = "Find the Maclaurin coefficient a₁ = f'(0) for f(x) = $k·arctan(2x).",
                    formulaDisplay = "f(x) = $k·arctan(2x) ≈ a₁x + a₃x³ + ⋯",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$ans",
                    hint = "Recall d/du [arctan(u)] = 1 / (1 + u²) and apply the chain rule for u = 2x.",
                    solutionSteps = listOf(
                        "Differentiate: f'(x) = $k · 2 / (1 + 4x²).",
                        "Evaluate at x = 0: f'(0) = $ans / 1 = $ans."
                    )
                )
            }
            3 -> { // 9231.2.4: Reduction formula & improper integral
                // ∫_0^∞ e^(-ax) dx = 1/a, or I_n = ∫_0^∞ x^n e^(-x) dx = n I_{n-1} = n!
                val n = rng.nextInt(3, 6)
                var fact = 1
                for (i in 2..n) fact *= i
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_PURE_2,
                    topicTag = "[9231.2.4] Reduction Formulae & Improper Integrals",
                    prompt = "Using the reduction formula I_n = n·I_{n−1} with I₀ = ∫₀^∞ e^(−x) dx = 1, evaluate I_$n = ∫₀^∞ x^$n e^(−x) dx.",
                    formulaDisplay = "I_n = ∫₀^∞ xⁿ e^(−x) dx = n·I_{n−1}",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$fact",
                    hint = "Apply I_n = n·(n−1)···1·I₀ = n!.",
                    solutionSteps = listOf(
                        "Base integral I₀ = [−e^(−x)]₀^∞ = 0 − (−1) = 1.",
                        "Recurrence yields I_$n = $n! = $fact."
                    )
                )
            }
            4 -> { // 9231.2.5: De Moivre's Theorem (cos θ + i sin θ)^n
                // Evaluate Re[(cos(π/6) + i sin(π/6))^6] -> cos(π) = -1, or scaled by k: r(cos(π/6) + i sin(π/6))^4? Wait:
                // (1 + i)^4 = (√2)^4 * (cos π + i sin π) = -4 -> exact integer! Or (1 + i)^2 = 2i, (1 + i)^4 = -4, (1 + i)^8 = 16
                val k = rng.nextInt(2, 5)
                val realAns = -4 * k
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_PURE_2,
                    topicTag = "[9231.2.5] De Moivre's Theorem & Argand",
                    prompt = "Apply De Moivre's Theorem to compute $k · (1 + i)⁴.",
                    formulaDisplay = "$k · [√2 (cos π/4 + i sin π/4)]⁴",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$realAns",
                    hint = "Compute r⁴ = (√2)⁴ = 4 and angle 4·(π/4) = π, where cos(π) + i sin(π) = −1.",
                    solutionSteps = listOf(
                        "Convert 1 + i to polar form: r = √2, θ = π/4.",
                        "Apply De Moivre: (√2)⁴ (cos π + i sin π) = 4(−1 + 0i) = −4.",
                        "Multiply by $k: $k × (−4) = $realAns."
                    )
                )
            }
            else -> { // 9231.2.6: 2nd-order linear ODE particular value
                val r1 = rng.nextInt(1, 3)
                val r2 = r1 + rng.nextInt(1, 4)
                val c1 = rng.nextInt(2, 5)
                val c2 = rng.nextInt(1, 4)
                val y0 = c1 + c2
                val yp0 = r1 * c1 + r2 * c2
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_PURE_2,
                    topicTag = "[9231.2.6] Linear Differential Equations",
                    prompt = "Solve y'' − ${r1 + r2}y' + ${r1 * r2}y = 0 with y(0) = $y0, y'(0) = $yp0. Enter C₁ − C₂ where y = C₁e^(${r1}t) + C₂e^(${r2}t).",
                    formulaDisplay = "r² − ${r1 + r2}r + ${r1 * r2} = 0",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "${c1 - c2}",
                    hint = "Solve C₁ + C₂ = $y0 and ${r1}C₁ + ${r2}C₂ = $yp0.",
                    solutionSteps = listOf(
                        "Characteristic roots are r = $r1 and r = $r2.",
                        "Solving the linear system gives C₁ = $c1 and C₂ = $c2, so C₁ − C₂ = ${c1 - c2}."
                    )
                )
            }
        }
    }

    // Tier 9: CAIE 9231 Paper 3 — Further Mechanics (9231.3.1 .. 9231.3.6)
    private fun genFurtherMechanics(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 6)) {
            0 -> { // 9231.3.1: Motion of a projectile (horizontal range R = u^2 sin(2θ) / g)
                // With g = 10, θ = 45° -> sin(90°) = 1 -> R = u^2 / 10. Pick u divisible by 10!
                val k = rng.nextInt(2, 6)
                val u = 10 * k
                val range = (u * u) / 10
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_MECHANICS,
                    topicTag = "[9231.3.1] Projectile Trajectory & Range",
                    prompt = "A particle is launched from level ground at u = $u m/s at θ = 45° (g = 10 m/s²). Find the horizontal range in meters.",
                    formulaDisplay = "R = u² sin(2θ) / g   (θ = 45°, g = 10)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$range",
                    hint = "At θ = 45°, sin(2θ) = sin(90°) = 1, so R = u² / g.",
                    solutionSteps = listOf(
                        "Compute u² = $u² = ${u * u}.",
                        "R = (${u * u} × sin 90°) / 10 = $range m."
                    )
                )
            }
            1 -> { // 9231.3.2: Rigid body center of mass along x-axis
                val m1 = rng.nextInt(2, 6)
                val x1 = rng.nextInt(1, 5)
                val m2 = rng.nextInt(2, 6)
                // Choose x2 so (m1*x1 + m2*x2) is divisible by (m1 + m2)
                val xBar = x1 + rng.nextInt(2, 5)
                val x2 = ((m1 + m2) * xBar - m1 * x1) / m2.coerceAtLeast(1)
                // Wait: ensure integer division! Better: choose totalMass = m1 + m2, set xBar, compute x2? No, set m1 = k, m2 = k or m2 = 2*m1:
                val mass1 = rng.nextInt(2, 5)
                val mass2 = mass1 * 2 // total = 3 * mass1
                val pos1 = rng.nextInt(1, 5)
                val delta = rng.nextInt(1, 4)
                val pos2 = pos1 + 3 * delta // bar x = (m1*p1 + 2m1*(p1+3d)) / 3m1 = p1 + 2d
                val cm = pos1 + 2 * delta
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_MECHANICS,
                    topicTag = "[9231.3.2] Rigid Body Center of Mass",
                    prompt = "Masses $mass1 kg at x = $pos1 m and $mass2 kg at x = $pos2 m lie on a light rigid rod. Find the center of mass x̄.",
                    formulaDisplay = "x̄ = (m₁x₁ + m₂x₂) / (m₁ + m₂)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$cm",
                    hint = "Take moments about the origin and divide by total mass ${mass1 + mass2} kg.",
                    solutionSteps = listOf(
                        "Total moment ∑ mᵢxᵢ = $mass1($pos1) + $mass2($pos2) = ${mass1 * pos1 + mass2 * pos2}.",
                        "Divide by total mass ${mass1 + mass2}: x̄ = $cm m."
                    )
                )
            }
            2 -> { // 9231.3.3: Horizontal circular motion centripetal tension T = m v^2 / r
                val m = rng.nextInt(2, 5)
                val r = rng.nextInt(2, 6)
                val v = r * rng.nextInt(2, 5)
                val tension = (m * v * v) / r
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_MECHANICS,
                    topicTag = "[9231.3.3] Circular Motion Dynamics",
                    prompt = "A $m kg mass moves in a horizontal circle of radius $r m at speed $v m/s. Find the centripetal tension T in Newtons.",
                    formulaDisplay = "T = m · v² / r",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$tension",
                    hint = "Use Newton's Second Law radially: T = m v² / r.",
                    solutionSteps = listOf(
                        "Compute v² / r = $v² / $r = ${(v * v) / r} m/s².",
                        "Multiply by mass $m kg: T = $m × ${(v * v) / r} = $tension N."
                    )
                )
            }
            3 -> { // 9231.3.4: Hooke's Law & Elastic Potential Energy EPE = λ x^2 / (2 l)
                val natLen = rng.nextInt(2, 5)
                val ext = rng.nextInt(1, 4)
                // Pick lambda divisible by 2 * natLen so EPE is exact integer
                val kMult = rng.nextInt(3, 9)
                val lambda = 2 * natLen * kMult
                val epe = kMult * ext * ext
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_MECHANICS,
                    topicTag = "[9231.3.4] Hooke's Law & Elastic Energy",
                    prompt = "An elastic string of natural length $natLen m and modulus λ = $lambda N is stretched by extension x = $ext m. Find Elastic Potential Energy (J).",
                    formulaDisplay = "EPE = λ x² / (2 l₀)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$epe",
                    hint = "Substitute λ = $lambda, x = $ext, and l₀ = $natLen into EPE = λx² / (2l₀).",
                    solutionSteps = listOf(
                        "Compute numerator λx² = $lambda × ${ext * ext} = ${lambda * ext * ext}.",
                        "Divide by 2l₀ = ${2 * natLen}: EPE = $epe J."
                    )
                )
            }
            4 -> { // 9231.3.5: Variable-force linear motion using v dv/dx = a(x)
                // Let a(x) = 3 * k * x^2, v(0) = 0 -> 1/2 v^2 = k x^3 -> pick x = 2, k = 2 -> 1/2 v^2 = 16 -> v^2 = 32? Better: a(x) = k*x -> 1/2 v^2 = 1/2 k x^2 -> v = x*sqrt(k)
                // Pick k = square! Let m^2 be the constant: a(x) = (m^2) * x, v(0) = 0 -> v^2 = m^2 x^2 -> v(x) = m*x
                val m = rng.nextInt(2, 6)
                val x = rng.nextInt(3, 8)
                val ans = m * x
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_MECHANICS,
                    topicTag = "[9231.3.5] Variable-Force Linear Motion",
                    prompt = "A particle starts from rest at x = 0 with acceleration a = ${m * m}x. Find its speed v at x = $x.",
                    formulaDisplay = "∫ v dv = ∫₀^$x ${m * m}x dx",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$ans",
                    hint = "Use a = v (dv/dx), integrate both sides from (x=0, v=0) to (x=$x, v), then take √(v²).",
                    solutionSteps = listOf(
                        "Separate: v dv = ${m * m}x dx ⇒ ½v² = ½(${m * m})x².",
                        "At x = $x: v² = (${m * m})(${x * x}) ⇒ v = $m × $x = $ans m/s."
                    )
                )
            }
            else -> { // 9231.3.6: Direct impact, Newton's law of restitution & momentum conservation
                // Equal masses m colliding: A moves at u, B at rest. Post-impact speeds vA = (1-e)u/2, vB = (1+e)u/2
                // Choose e = 0.5 (1/2) and u divisible by 4 -> vB = 3u/4
                val k = rng.nextInt(2, 6)
                val u = 4 * k
                val vB = 3 * k
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_MECHANICS,
                    topicTag = "[9231.3.6] Direct Impact & Restitution",
                    prompt = "Two equal-mass spheres collide directly: sphere A moves at $u m/s toward stationary sphere B with e = 0.5. Find B's post-impact speed.",
                    formulaDisplay = "v_A + v_B = $u,   v_B − v_A = 0.5($u)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$vB",
                    hint = "Add conservation of momentum (v_A + v_B = u) and restitution (v_B − v_A = e·u).",
                    solutionSteps = listOf(
                        "Momentum (equal masses): v_A + v_B = $u.",
                        "Newton's restitution: v_B − v_A = 0.5($u) = ${2 * k}.",
                        "Add both equations: 2v_B = ${u + 2 * k} ⇒ v_B = $vB m/s."
                    )
                )
            }
        }
    }

    // Tier 10: CAIE 9231 Paper 4 — Further Probability & Statistics (9231.4.1 .. 9231.4.5)
    private fun genFurtherStats(variant: Int, rng: Random, id: String): MathProblem {
        return when (Math.floorMod(variant, 5)) {
            0 -> { // 9231.4.1: Continuous RV PDF normalizing constant & E[X]
                // f(x) = c * x^2 on [0, 2] -> ∫_0^2 c x^2 dx = 8c/3 = 1 -> c = 3/8 -> E[X] = ∫_0^2 (3/8) x^3 dx = 3/8 * 4 = 1.5
                // Or f(x) = k * x on [0, b] -> ∫_0^b kx dx = k b^2 / 2 = 1 -> k = 2/b^2 -> E[X] = ∫_0^b (2/b^2) x^2 dx = 2b/3
                val m = rng.nextInt(2, 6)
                val b = 3 * m
                val mean = 2 * m // 2 * (3m) / 3 = 2m
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_STATS,
                    topicTag = "[9231.4.1] Continuous Random Variables (PDF/E[X])",
                    prompt = "Continuous RV X has PDF f(x) = c·x on [0, $b] (and 0 elsewhere). Compute the expected value E[X].",
                    formulaDisplay = "∫₀^$b c·x dx = 1,   E[X] = ∫₀^$b x·f(x) dx",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$mean",
                    hint = "First find c = 2/$b², then integrate c·x² from 0 to $b (giving 2·$b/3).",
                    solutionSteps = listOf(
                        "Normalize: c(${b * b}/2) = 1 ⇒ c = 2/${b * b}.",
                        "Compute E[X] = (2/${b * b})[x³/3]₀^$b = (2/$b²)·($b³/3) = 2($b)/3 = $mean."
                    )
                )
            }
            1 -> { // 9231.4.2: Normal & Student's t-distribution test statistic t = (x̄ - μ) / (s / √n)
                val mu = rng.nextInt(40, 70)
                val s = rng.nextInt(3, 8)
                val nRoot = rng.nextInt(3, 6)
                val n = nRoot * nRoot // n = 9, 16, or 25
                val tTarget = rng.nextInt(2, 5)
                val xBar = mu + tTarget * (s / 1) // Wait: s / nRoot might be fractional! Make s = k * nRoot
                val k = rng.nextInt(1, 4)
                val sClean = k * nRoot
                val xBarClean = mu + tTarget * k
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_STATS,
                    topicTag = "[9231.4.2] Normal & Student's t-Inference",
                    prompt = "A sample of size n = $n has mean x̄ = $xBarClean and unbiased std dev s = $sClean. Compute the t-test statistic against H₀: μ = $mu.",
                    formulaDisplay = "t = (x̄ − μ) / (s / √n)",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$tTarget",
                    hint = "Compute standard error s / √$n = $sClean / $nRoot = $k, then divide (x̄ − μ) by standard error.",
                    solutionSteps = listOf(
                        "Standard error SE = $sClean / √$n = $sClean / $nRoot = $k.",
                        "t = ($xBarClean − $mu) / $k = ${xBarClean - mu} / $k = $tTarget."
                    )
                )
            }
            2 -> { // 9231.4.3: Chi-squared (χ²) goodness-of-fit test statistic
                // Two or four categories with equal expected E = 20, observed differences ±d -> χ² = ∑ (O - E)^2 / E
                val expected = 25
                val d1 = rng.nextInt(2, 5) * 5 // 10, 15, or 20? Keep small: 5 or 10
                val delta = if (rng.nextBoolean()) 5 else 10
                val o1 = expected + delta
                val o2 = expected - delta
                val o3 = expected + 5
                val o4 = expected - 5
                // (delta^2 + delta^2 + 25 + 25) / 25
                val chi2 = (2 * delta * delta + 50) / 25
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_STATS,
                    topicTag = "[9231.4.3] Chi-Squared (χ²) Test",
                    prompt = "Observed counts across 4 equal classes are {$o1, $o2, $o3, $o4} when expected count is E = $expected each. Find χ².",
                    formulaDisplay = "χ² = ∑ (Oᵢ − Eᵢ)² / Eᵢ",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$chi2",
                    hint = "Square each deviation (Oᵢ − $expected), sum them, and divide by $expected.",
                    solutionSteps = listOf(
                        "Squared deviations: ($delta)² + (−$delta)² + 5² + (−5)² = ${2 * delta * delta + 50}.",
                        "Divide by E = $expected: χ² = ${2 * delta * delta + 50} / $expected = $chi2."
                    )
                )
            }
            3 -> { // 9231.4.4: Non-parametric Mann-Whitney U statistic
                // Sample A (size 3) ranks in combined sample, Sample B (size 3) -> R_A -> U_A = R_A - nA(nA+1)/2
                val nA = 3
                val r1 = rng.nextInt(1, 3)
                val r2 = r1 + rng.nextInt(1, 3)
                val r3 = 6
                val rSum = r1 + r2 + r3
                val minRank = (nA * (nA + 1)) / 2 // 6
                val uStat = rSum - minRank
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_STATS,
                    topicTag = "[9231.4.4] Mann-Whitney U Non-Parametric Test",
                    prompt = "In a Mann-Whitney test (n_A = 3, n_B = 3), Group A receives combined ranks {$r1, $r2, $r3}. Compute U_A = R_A − n_A(n_A + 1)/2.",
                    formulaDisplay = "U_A = ($r1 + $r2 + $r3) − 3(4)/2",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$uStat",
                    hint = "Sum Group A's ranks R_A, then subtract 3×4/2 = 6.",
                    solutionSteps = listOf(
                        "Rank sum R_A = $r1 + $r2 + $r3 = $rSum.",
                        "Subtract minimum rank sum 6: U_A = $rSum − 6 = $uStat."
                    )
                )
            }
            else -> { // 9231.4.5: Probability Generating Function G_X(t) -> E[X] = G'(1)
                // G_X(t) = (p t + q)^n -> G'_X(1) = n * p
                val n = rng.nextInt(2, 6) * 5
                val pNum = rng.nextInt(1, 5) // p = pNum/5, q = (5 - pNum)/5
                val qNum = 5 - pNum
                val exp = (n * pNum) / 5
                val pDec = String.format(Locale.US, "%.1f", pNum / 5.0)
                val qDec = String.format(Locale.US, "%.1f", qNum / 5.0)
                MathProblem(
                    id = id,
                    tier = MathTier.FURTHER_STATS,
                    topicTag = "[9231.4.5] Probability Generating Functions (PGFs)",
                    prompt = "A discrete RV X has PGF G_X(t) = ($qDec + ${pDec}t)^$n. Use E[X] = G_X'(1) to find E[X].",
                    formulaDisplay = "E[X] = d/dt [($qDec + ${pDec}t)^$n] at t = 1",
                    inputType = ProblemInputType.NUMERIC,
                    correctAnswer = "$exp",
                    hint = "Differentiate G_X(t) by chain rule and plug in t = 1 (note $qDec + $pDec = 1).",
                    solutionSteps = listOf(
                        "G_X'(t) = $n · ($qDec + ${pDec}t)^${n - 1} · $pDec.",
                        "At t = 1: G_X'(1) = $n × 1 × $pDec = $exp."
                    )
                )
            }
        }
    }
}
