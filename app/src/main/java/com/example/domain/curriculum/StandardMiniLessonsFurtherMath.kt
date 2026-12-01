package com.example.domain.curriculum

import com.example.domain.model.StandardMiniLesson
import com.example.domain.model.WorkedExample

internal object StandardMiniLessonsFurtherMath {

    private fun miniLesson(
        standardCode: String,
        title: String,
        summary: String,
        keyFormula: String,
        miniExample: WorkedExample,
        realWorldApplication: String
    ): StandardMiniLesson {
        val triplet = StandardChecksFurtherMath.byCode.getValue(standardCode)
        return StandardMiniLesson(
            standardCode = standardCode,
            title = title,
            summary = summary,
            keyFormula = keyFormula,
            miniExample = miniExample,
            realWorldApplication = realWorldApplication,
            regularChecks = triplet.regular,
            increasedChecks = triplet.increased,
            maximumChecks = triplet.maximum
        )
    }

    private val byLessonId: Map<String, List<StandardMiniLesson>> = mapOf(
        "lesson_tier_7" to listOf(
            miniLesson(
                standardCode = "9231.1.1",
                title = "Roots of Quadratic, Cubic & Quartic Equations",
                summary = "Vieta's relations link elementary symmetric sums of polynomial roots directly to coefficients. Substitutions like y = x² or y = 1/x transform a polynomial to produce new equations with transformed roots.",
                keyFormula = "∑α = −b/a,  ∑αβ = c/a,  αβγ = −d/a",
                miniExample = WorkedExample(
                    problem = "If α, β, γ solve x³ − 4x² + 7x − 3 = 0, find 1/α + 1/β + 1/γ.",
                    steps = listOf(
                        "Combine over common denominator: (αβ + βγ + γα) / (αβγ).",
                        "Substitute ∑αβ = 7 and αβγ = 3 ⇒ 7/3."
                    ),
                    conclusion = "7/3"
                ),
                realWorldApplication = "Control-system engineers inspect characteristic polynomial coefficients via Vieta sums to check damping sum and stability margins without numerically factoring high-order polynomials."
            ),
            miniLesson(
                standardCode = "9231.1.2",
                title = "Rational Functions & Asymptotic Bounds",
                summary = "Polynomial division isolates the oblique or horizontal asymptote of y = P(x)/Q(x), while vertical asymptotes occur at zeros of Q(x). Setting dy/dx = 0 or solving discriminant ≥ 0 locates stationary points and unattainable y-values.",
                keyFormula = "P(x)/Q(x) = Quotient(x) + Remainder(x)/Q(x)",
                miniExample = WorkedExample(
                    problem = "Find the oblique asymptote of y = (x² + 3x + 5) / (x + 1).",
                    steps = listOf(
                        "Divide: x² + 3x + 5 = (x + 1)(x + 2) + 3.",
                        "Write y = (x + 2) + 3/(x + 1); as |x| → ∞, remainder → 0."
                    ),
                    conclusion = "y = x + 2"
                ),
                realWorldApplication = "Chemical reactor yield curves and queuing latency models examine rational asymptotes and unattainable output bands to identify saturation ceilings and resonance poles."
            ),
            miniLesson(
                standardCode = "9231.1.3",
                title = "Series Summation & Method of Differences",
                summary = "Standard power sums (∑r, ∑r², ∑r³) combine linearly to sum polynomial series. Partial fractions split rational terms into f(r) − f(r + 1) so interior terms telescope cleanly to zero.",
                keyFormula = "∑_{r=1}^n [f(r) − f(r+1)] = f(1) − f(n+1)",
                miniExample = WorkedExample(
                    problem = "Evaluate ∑_{r=1}^n 1 / [r(r + 1)].",
                    steps = listOf(
                        "Decompose: 1/[r(r+1)] = 1/r − 1/(r+1).",
                        "Telescope from r = 1 to n: (1 − 1/2) + (1/2 − 1/3) + ... = 1 − 1/(n+1)."
                    ),
                    conclusion = "n / (n + 1)"
                ),
                realWorldApplication = "Algorithm runtime analysis sums nested loop costs via power sums, and actuarial present-value telescoping strips simplify multi-year bond cash flows."
            ),
            miniLesson(
                standardCode = "9231.1.4",
                title = "2×2 & 3×3 Matrix Inverses & Invariant Lines",
                summary = "A square matrix M is invertible iff det(M) ≠ 0, scaling areas or volumes by |det(M)|. A line y = mx is invariant under M if M maps every point on the line back onto the same line.",
                keyFormula = "M⁻¹ = (1 / det M) · adj(M)   |   Area' = |det M| · Area",
                miniExample = WorkedExample(
                    problem = "Find the area scale factor of M = [[3, 1], [2, 4]].",
                    steps = listOf(
                        "Compute determinant: det(M) = 3(4) − 1(2) = 12 − 2 = 10.",
                        "Take absolute value: |10| = 10."
                    ),
                    conclusion = "Scale factor = 10"
                ),
                realWorldApplication = "CAD 3D mesh deformation checks determinant sign to avoid inside-out elements, and robotics inverse kinematics inverts Jacobian matrices to map tool velocities back to joint torques."
            ),
            miniLesson(
                standardCode = "9231.1.5",
                title = "Polar Coordinates & Polar Sector Area",
                summary = "Polar coordinates locate points by radius r and angle θ via x = r cos θ and y = r sin θ. Integrating thin circular wedges sums enclosed polar sector area cleanly.",
                keyFormula = "x² + y² = r²,  tan θ = y/x   |   A = ½ ∫_α^β r² dθ",
                miniExample = WorkedExample(
                    problem = "Find the area enclosed by r = 2 from θ = 0 to θ = π/2.",
                    steps = listOf(
                        "Set up polar integral: A = ½ ∫₀^(π/2) 2² dθ = ½ ∫₀^(π/2) 4 dθ.",
                        "Integrate: 2[θ]₀^(π/2) = π."
                    ),
                    conclusion = "Area = π"
                ),
                realWorldApplication = "Phased-array antenna beam lobes, LiDAR 360° obstacle sweeps, and Keplerian orbital sweep areas integrate polar sector wedges directly."
            ),
            miniLesson(
                standardCode = "9231.1.6",
                title = "3D Vector Cross Product, Planes & Skew Distance",
                summary = "The cross product a × b produces a vector normal to both a and b with magnitude |a||b|sin θ. Planes take Cartesian form r·n = d, and projecting a connecting vector onto n₁ × n₂ finds shortest distance between skew lines.",
                keyFormula = "r · n = a · n   |   d_skew = |(a₂ − a₁) · (d₁ × d₂)| / |d₁ × d₂|",
                miniExample = WorkedExample(
                    problem = "Find a normal vector to the plane 3x − 2y + 5z = 11.",
                    steps = listOf(
                        "Write the plane as ⟨x, y, z⟩ · ⟨3, −2, 5⟩ = 11.",
                        "Read the normal vector directly from the coefficients."
                    ),
                    conclusion = "n = ⟨3, −2, 5⟩"
                ),
                realWorldApplication = "Aerospace corridor clearance checks minimum separation between skew flight paths, and 3D CAD rendering computes surface normals via cross products."
            ),
            miniLesson(
                standardCode = "9231.1.7",
                title = "Proof by Mathematical Induction",
                summary = "Induction proves a statement P(n) for all integers n ≥ n₀ in two rigorous stages: verify the base case P(n₀), then assume P(k) holds and deduce P(k + 1) algebraically.",
                keyFormula = "1) Base P(n₀)   2) Assume P(k) ⇒ Prove P(k+1)",
                miniExample = WorkedExample(
                    problem = "Show the inductive step for ∑_{r=1}^n (2r − 1) = n².",
                    steps = listOf(
                        "Assume ∑_{r=1}^k (2r − 1) = k².",
                        "Add the (k+1)-th term: k² + (2(k+1) − 1) = k² + 2k + 1 = (k + 1)²."
                    ),
                    conclusion = "P(k) ⇒ P(k + 1) holds"
                ),
                realWorldApplication = "Formal software verification proves recursive algorithm invariants, loop termination bounds, and cryptographic protocol security across arbitrary key or packet sizes using induction."
            )
        ),
        "lesson_tier_8" to listOf(
            miniLesson(
                standardCode = "9231.2.1",
                title = "Hyperbolic Identities & Inverse Derivatives",
                summary = "Hyperbolic functions cosh x = (e^x + e^(−x))/2 and sinh x = (e^x − e^(−x))/2 satisfy Osborn's rule (negating sin² products). Their inverses take logarithmic form and produce clean algebraic derivatives.",
                keyFormula = "cosh²x − sinh²x = 1   |   d/dx[arsinh x] = 1 / √(x² + 1)",
                miniExample = WorkedExample(
                    problem = "Compute arsinh(0) and cosh(0).",
                    steps = listOf(
                        "cosh(0) = (e⁰ + e⁰)/2 = 1.",
                        "Since sinh(0) = 0, arsinh(0) = ln(0 + √(0 + 1)) = ln(1) = 0."
                    ),
                    conclusion = "cosh(0) = 1, arsinh(0) = 0"
                ),
                realWorldApplication = "Suspension-bridge and power-line catenary cables hang along y = a cosh(x/a) curves, and special-relativity velocity additions compose naturally via tanh rapidities."
            ),
            miniLesson(
                standardCode = "9231.2.2",
                title = "Eigenvalues, Eigenvectors & Diagonalisation",
                summary = "Solving det(A − λI) = 0 yields eigenvalues λ, and (A − λI)v = 0 gives eigenvectors. Placing eigenvectors in P diagonalises A = PDP⁻¹, making matrix powers A^n = PD^nP⁻¹ effortless.",
                keyFormula = "det(A − λI) = 0   |   A = P D P⁻¹  ⇒  Aⁿ = P Dⁿ P⁻¹",
                miniExample = WorkedExample(
                    problem = "By Cayley-Hamilton, verify λ² − trace(A)λ + det(A) = 0 for A = [[2, 1], [1, 2]].",
                    steps = listOf(
                        "trace(A) = 2 + 2 = 4 and det(A) = 4 − 1 = 3.",
                        "λ² − 4λ + 3 = (λ − 1)(λ − 3) = 0 ⇒ λ = 1, 3."
                    ),
                    conclusion = "Eigenvalues λ = 1, 3"
                ),
                realWorldApplication = "Structural vibration modal decoupling, Google PageRank stationary Markov powers, and Principal Component Analysis (PCA) diagonalize symmetric matrices into orthogonal modes."
            ),
            miniLesson(
                standardCode = "9231.2.3",
                title = "Inverse Trig Derivatives, Leibniz & Maclaurin",
                summary = "Inverse trig functions differentiate into rational/radical forms, while Leibniz's rule differentiates products n times. Maclaurin series approximate smooth functions near x = 0 via derivatives f^(n)(0).",
                keyFormula = "d/dx[arctan x] = 1/(1 + x²)   |   f(x) = ∑ f^(n)(0) xⁿ / n!",
                miniExample = WorkedExample(
                    problem = "Write the Maclaurin expansion of e^(2x) up to x².",
                    steps = listOf(
                        "Use e^u = 1 + u + u²/2! + ... with u = 2x.",
                        "Substitute: 1 + 2x + (2x)²/2 = 1 + 2x + 2x²."
                    ),
                    conclusion = "1 + 2x + 2x²"
                ),
                realWorldApplication = "Embedded firmware microcontrollers compute trig, log, and exponential functions rapidly using truncated polynomial Maclaurin or Chebyshev series."
            ),
            miniLesson(
                standardCode = "9231.2.4",
                title = "Reduction Formulae & Improper Integrals",
                summary = "Integration by parts links higher-power integrals I_n to lower ones I_{n−1} or I_{n−2} recursively. Improper integrals evaluate limits as an endpoint approaches ∞ or an asymptote to test convergence.",
                keyFormula = "I_n = f(n) + c_n I_{n−1}   |   ∫_a^∞ g(x)dx = lim_{R→∞} ∫_a^R g(x)dx",
                miniExample = WorkedExample(
                    problem = "Evaluate improper integral ∫₁^∞ x⁻² dx.",
                    steps = listOf(
                        "Compute lim_{R→∞} [−x⁻¹]₁^R = lim_{R→∞} (−1/R + 1).",
                        "As R → ∞, 1/R → 0, leaving 1."
                    ),
                    conclusion = "Converges to 1"
                ),
                realWorldApplication = "Escape-velocity work integrals over infinite distance (r → ∞) and statistical tail-area normalization tests evaluate improper integrals for finite total energy or probability."
            ),
            miniLesson(
                standardCode = "9231.2.5",
                title = "De Moivre's Theorem, Roots of Unity & Argand Loci",
                summary = "De Moivre's theorem (cos θ + i sin θ)^n = cos(nθ) + i sin(nθ) powers complex numbers and finds n equally spaced roots on an Argand circle. Multi-angle identities follow from equating real and imaginary parts.",
                keyFormula = "zⁿ = rⁿ e^(inθ)   |   z_k = e^(i·2πk/n) for k = 0..n−1",
                miniExample = WorkedExample(
                    problem = "Find the sum of all 5th roots of unity: 1 + ω + ω² + ω³ + ω⁴.",
                    steps = listOf(
                        "The 5th roots satisfy z⁵ − 1 = 0 (coefficient of z⁴ is 0).",
                        "By Vieta's root sum, their sum is 0."
                    ),
                    conclusion = "0"
                ),
                realWorldApplication = "Fast Fourier Transform (FFT) butterflies in digital audio and 5G wireless modulation distribute frequency bins across roots of unity on the unit circle."
            ),
            miniLesson(
                standardCode = "9231.2.6",
                title = "Integrating Factor 1st-Order & 2nd-Order ODEs",
                summary = "First-order linear ODEs y' + P(x)y = Q(x) become exact derivatives after multiplying by μ(x) = e^(∫P dx). Second-order constant-coefficient ODEs combine a complementary function (from auxiliary roots) with a particular integral.",
                keyFormula = "μ(x) = e^(∫ P(x)dx)   |   ay'' + by' + cy = f(x) ⇒ y = y_CF + y_PI",
                miniExample = WorkedExample(
                    problem = "Find the complementary function of y'' − 5y' + 6y = 0.",
                    steps = listOf(
                        "Solve auxiliary equation r² − 5r + 6 = 0 ⇒ (r − 2)(r − 3) = 0.",
                        "Distinct real roots r = 2, 3 give exponentials."
                    ),
                    conclusion = "y = A e^(2x) + B e^(3x)"
                ),
                realWorldApplication = "RLC electrical circuit transient current response, automotive shock-absorber damping, and chemical mixing tanks with variable inflow solve 1st- and 2nd-order ODEs."
            )
        ),
        "lesson_tier_9" to listOf(
            miniLesson(
                standardCode = "9231.3.1",
                title = "Motion of a Projectile & Trajectory Envelope",
                summary = "Resolving motion into horizontal (constant u cos α) and vertical (acceleration −g) components yields a parabolic trajectory equation in x and y, plus the bounding safety envelope all launches stay beneath.",
                keyFormula = "y = x tan α − gx²/(2u² cos²α)   |   R_max = u²/g",
                miniExample = WorkedExample(
                    problem = "Find maximum horizontal range on level ground for u = 20 m/s (g = 10 m/s²).",
                    steps = listOf(
                        "Maximum range occurs at α = 45°, where sin(2α) = 1.",
                        "R_max = u² / g = 400 / 10 = 40 m."
                    ),
                    conclusion = "R_max = 40 m"
                ),
                realWorldApplication = "Firefighting water-cannon aiming, agricultural sprinkler reach envelopes, and robotic parcel toss planners compute parabolic trajectories and bounding safety envelopes."
            ),
            miniLesson(
                standardCode = "9231.3.2",
                title = "Rigid Body Equilibrium & Center of Mass",
                summary = "A rigid body is in static equilibrium when net horizontal force, net vertical force, and net torque (moment) about any pivot all equal zero. Composite centers of mass weight each part's centroid by its mass or area.",
                keyFormula = "∑ F = 0,  ∑ τ = 0   |   x̄ = ∑(m_i x_i) / ∑m_i",
                miniExample = WorkedExample(
                    problem = "Masses 2 kg at x = 1 m and 6 kg at x = 5 m sit on a light rod. Find x̄.",
                    steps = listOf(
                        "Sum moments: 2(1) + 6(5) = 2 + 30 = 32 kg·m.",
                        "Divide by total mass (2 + 6 = 8 kg): 32 / 8 = 4 m."
                    ),
                    conclusion = "x̄ = 4 m"
                ),
                realWorldApplication = "Tower crane counterweight balancing, aircraft weight-and-balance loading checks, and bridge pier reaction loads enforce static force and moment equilibrium."
            ),
            miniLesson(
                standardCode = "9231.3.3",
                title = "Horizontal & Vertical Circular Motion",
                summary = "Moving along a circle of radius r at speed v requires inward centripetal acceleration v²/r = rω². In vertical circles, energy conservation links speed changes to tension or normal contact reaction.",
                keyFormula = "a_c = v² / r = r·ω²   |   ½mv² + mgh = constant",
                miniExample = WorkedExample(
                    problem = "A 3 kg mass swings in a circle of radius 2 m at speed 4 m/s. Find centripetal force.",
                    steps = listOf(
                        "Apply F_c = m v² / r.",
                        "F_c = 3 × 4² / 2 = 48 / 2 = 24 N."
                    ),
                    conclusion = "24 N"
                ),
                realWorldApplication = "Banked highway curve speed limits, laboratory ultracentrifuge rotor stress design, and roller-coaster vertical loop minimum-speed safety checks depend on circular dynamics."
            ),
            miniLesson(
                standardCode = "9231.3.4",
                title = "Hooke's Law & Elastic Potential Energy",
                summary = "Hooke's law gives spring tension T = λx / l₀ = kx proportional to extension x. Work stored stretching or compressing an elastic string integrates force to give elastic potential energy ½kx².",
                keyFormula = "T = λ·x / l₀ = k·x   |   EPE = ½ k x² = λ x² / (2 l₀)",
                miniExample = WorkedExample(
                    problem = "A spring of stiffness k = 200 N/m is stretched by x = 0.3 m. Find stored EPE.",
                    steps = listOf(
                        "Substitute k = 200 and x = 0.3 into ½kx².",
                        "EPE = ½(200)(0.09) = 9 J."
                    ),
                    conclusion = "9 J"
                ),
                realWorldApplication = "Railway buffer shock absorbers, mechanical watch mainsprings, and bungee arrestor cables size elastic stiffness to absorb kinetic energy safely."
            ),
            miniLesson(
                standardCode = "9231.3.5",
                title = "Variable-Force Linear Motion (v dv/dx)",
                summary = "When acceleration a depends on position x rather than time t, rewrite dv/dt via the chain rule as v(dv/dx) so separable integration links velocity directly to displacement.",
                keyFormula = "a = dv/dt = v · (dv/dx) = d/dx(½v²)",
                miniExample = WorkedExample(
                    problem = "A particle moves from rest at x = 0 with a = 6x. Find v at x = 3 m.",
                    steps = listOf(
                        "Separate variables: ∫ v dv = ∫ 6x dx ⇒ ½v² = 3x² + C.",
                        "At x = 0, v = 0 ⇒ C = 0. At x = 3: ½v² = 27 ⇒ v = √54."
                    ),
                    conclusion = "v = 3√6 m/s"
                ),
                realWorldApplication = "Spacecraft orbital escape under inverse-square gravity and electromagnetic railgun acceleration across track position solve v(dv/dx) = a(x)."
            ),
            miniLesson(
                standardCode = "9231.3.6",
                title = "Direct & Oblique Impacts, Restitution & KE Loss",
                summary = "During collisions, total linear momentum along the line of centers is conserved while Newton's experimental law relates separation speed to approach speed via restitution e ∈ [0, 1]. For oblique impacts, velocity perpendicular to the line of impact stays unchanged.",
                keyFormula = "m₁u₁ + m₂u₂ = m₁v₁ + m₂v₂   |   v₂ − v₁ = e(u₁ − u₂)",
                miniExample = WorkedExample(
                    problem = "A 2 kg puck at 6 m/s hits a stationary 2 kg puck with e = 1 (elastic). Find their speeds after impact.",
                    steps = listOf(
                        "Momentum: 2(6) = 2v₁ + 2v₂ ⇒ v₁ + v₂ = 6.",
                        "Restitution e = 1: v₂ − v₁ = 6 ⇒ v₁ = 0 m/s, v₂ = 6 m/s."
                    ),
                    conclusion = "v₁ = 0 m/s, v₂ = 6 m/s"
                ),
                realWorldApplication = "Vehicle crash reconstruction, industrial sorting chutes, and physics game engines compute post-collision rebounds and energy dissipation via restitution coefficients."
            )
        ),
        "lesson_tier_10" to listOf(
            miniLesson(
                standardCode = "9231.4.1",
                title = "Continuous Random Variables (PDF, CDF, E[X], Var)",
                summary = "A continuous probability density function f(x) ≥ 0 integrates to 1 over its support, and its CDF F(x) = ∫_{-∞}^x f(t) dt tracks cumulative probability. Expectation and variance integrate x·f(x) and x²·f(x).",
                keyFormula = "∫ f(x) dx = 1   |   Var(X) = E[X²] − (E[X])²",
                miniExample = WorkedExample(
                    problem = "Find c if f(x) = c·x on [0, 2] is a valid PDF.",
                    steps = listOf(
                        "Integrate over support: ∫₀² cx dx = c[x²/2]₀² = 2c.",
                        "Set total probability 2c = 1 ⇒ c = 1/2."
                    ),
                    conclusion = "c = 1/2"
                ),
                realWorldApplication = "Wind-turbine power reliability models and mechanical component time-to-failure warranties integrate continuous PDFs and CDFs to predict expected lifetimes."
            ),
            miniLesson(
                standardCode = "9231.4.2",
                title = "Inference Using Normal & Student's t-Distributions",
                summary = "When population variance σ² is unknown and sample size is small, standardizing the sample mean uses sample standard deviation s and follows a Student's t-distribution with ν = n − 1 degrees of freedom.",
                keyFormula = "t = (x̄ − μ₀) / (s / √n),  ν = n − 1",
                miniExample = WorkedExample(
                    problem = "A sample of n = 10 rods has x̄ = 52 mm, s = 3 mm. Find degrees of freedom and standard error.",
                    steps = listOf(
                        "Degrees of freedom ν = n − 1 = 10 − 1 = 9.",
                        "Standard error s / √n = 3 / √10 ≈ 0.949 mm."
                    ),
                    conclusion = "ν = 9, SE ≈ 0.95 mm"
                ),
                realWorldApplication = "Destructive materials testing (where only 6–12 aerospace bolts can be snapped) uses Student's t-intervals to certify minimum tensile strength safely."
            ),
            miniLesson(
                standardCode = "9231.4.3",
                title = "Chi-Squared (χ²) Goodness-of-Fit & Contingency",
                summary = "The χ² statistic sums normalized squared deviations (O − E)² / E across cells (pooling small expected counts < 5). Larger χ² values indicate stronger evidence against the null model or independence.",
                keyFormula = "χ² = ∑ (O_i − E_i)² / E_i   |   ν = (r−1)(c−1)",
                miniExample = WorkedExample(
                    problem = "Observed counts are {25, 15} vs. expected {20, 20}. Compute χ².",
                    steps = listOf(
                        "Cell 1: (25 − 20)² / 20 = 25 / 20 = 1.25.",
                        "Cell 2: (15 − 20)² / 20 = 1.25 ⇒ Total χ² = 2.50."
                    ),
                    conclusion = "χ² = 2.50"
                ),
                realWorldApplication = "A/B product conversion audits, genetic Mendelian ratio verification, and hardware RNG uniformity checks apply χ² tests to compare observed counts against theory."
            ),
            miniLesson(
                standardCode = "9231.4.4",
                title = "Non-Parametric Wilcoxon & Mann-Whitney U Tests",
                summary = "When normality cannot be assumed, non-parametric tests rank data instead of relying on raw values. Wilcoxon signed-rank tests paired/single-sample medians, while Mann-Whitney U compares two independent samples.",
                keyFormula = "T = min(T⁺, T⁻)   |   U = R₁ − ½n₁(n₁ + 1)",
                miniExample = WorkedExample(
                    problem = "Paired differences are {+2, −1, +5, −4}. Find positive rank sum T⁺.",
                    steps = listOf(
                        "Rank |diff|: |−1|=1 (rank 1), |+2|=2 (rank 2), |−4|=4 (rank 3), |+5|=5 (rank 4).",
                        "Sum ranks of positive differences (+2 and +5): 2 + 4 = 6."
                    ),
                    conclusion = "T⁺ = 6"
                ),
                realWorldApplication = "Skewed clinical pain-score trials and noisy server tail-latency comparisons before/after a kernel patch rely on rank-sum tests unaffected by extreme outliers."
            ),
            miniLesson(
                standardCode = "9231.4.5",
                title = "Probability Generating Functions (PGFs)",
                summary = "For non-negative integer X, G_X(t) = E[t^X] = ∑ P(X = k)t^k encodes the entire distribution in one polynomial or power series. Differentiating at t = 1 extracts E[X] and factorial moments, and independent sums multiply PGFs.",
                keyFormula = "G_X(1) = 1,  G'_X(1) = E[X]   |   G_{X+Y}(t) = G_X(t)·G_Y(t)",
                miniExample = WorkedExample(
                    problem = "Given G_X(t) = (0.4 + 0.6t)³, find E[X].",
                    steps = listOf(
                        "Differentiate: G'_X(t) = 3(0.4 + 0.6t)² · 0.6 = 1.8(0.4 + 0.6t)².",
                        "Evaluate at t = 1: 1.8(1)² = 1.8."
                    ),
                    conclusion = "E[X] = 1.8"
                ),
                realWorldApplication = "Queueing-theory packet buffers, epidemic branching process extinction probabilities, and insurance aggregate claim counts multiply PGFs to sum independent random arrivals."
            )
        )
    )

    fun forLessonId(lessonId: String): List<StandardMiniLesson> = byLessonId[lessonId].orEmpty()
}
