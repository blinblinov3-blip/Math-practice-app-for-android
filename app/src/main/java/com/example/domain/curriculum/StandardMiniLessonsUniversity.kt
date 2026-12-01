package com.example.domain.curriculum

import com.example.domain.model.StandardMiniLesson
import com.example.domain.model.WorkedExample

internal object StandardMiniLessonsUniversity {

    private fun miniLesson(
        standardCode: String,
        title: String,
        summary: String,
        keyFormula: String,
        miniExample: WorkedExample,
        realWorldApplication: String
    ): StandardMiniLesson {
        val triplet = StandardChecksUniversity.byCode.getValue(standardCode)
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
        "lesson_tier_11" to listOf(
            miniLesson(
                standardCode = "FE-CAL1",
                title = "Analytic Geometry, Conics & L'Hôpital's Rule",
                summary = "Conic equations Ax² + Cy² + Dx + Ey + F = 0 classify circles, ellipses, parabolas, and hyperbolas by eccentricity and sign. L'Hôpital's rule resolves 0/0 or ∞/∞ indeterminate limits by differentiating top and bottom.",
                keyFormula = "lim f/g = lim f'/g'  (for 0/0 or ∞/∞)   |   x²/a² + y²/b² = 1",
                miniExample = WorkedExample(
                    problem = "Evaluate lim_{x→0} sin(5x) / (2x).",
                    steps = listOf(
                        "Confirm 0/0 form at x = 0.",
                        "Differentiate top and bottom: lim_{x→0} 5 cos(5x) / 2 = 5/2."
                    ),
                    conclusion = "2.5"
                ),
                realWorldApplication = "Parabolic satellite dish reflectors, elliptical orbital mechanics, and asymptotic step-response limits in control circuits depend on conic geometry and L'Hôpital limit analysis."
            ),
            miniLesson(
                standardCode = "FE-CAL2",
                title = "Derivatives, Optimization & Related Rates",
                summary = "Critical points occur where f'(x) = 0 or is undefined, and the second derivative test f''(x) distinguishes minima (> 0) from maxima (< 0). Related rates differentiate implicit equations with respect to time t.",
                keyFormula = "f'(c) = 0 & f''(c) < 0 ⇒ Local Max   |   dV/dt = (dV/dr)(dr/dt)",
                miniExample = WorkedExample(
                    problem = "Find the maximum of f(x) = −2x² + 12x − 5.",
                    steps = listOf(
                        "Set derivative to zero: f'(x) = −4x + 12 = 0 ⇒ x = 3.",
                        "Check f''(3) = −4 < 0 (maximum), and f(3) = −18 + 36 − 5 = 13."
                    ),
                    conclusion = "Max value = 13 at x = 3"
                ),
                realWorldApplication = "Pressure-vessel minimum-surface material optimization, cylindrical tank drain-rate controllers, and maximum power transfer impedance matching rely on derivatives and related rates."
            ),
            miniLesson(
                standardCode = "FE-CAL3",
                title = "Definite Integrals, U-Sub & Integration by Parts",
                summary = "U-substitution reverses the chain rule for composite integrands, while integration by parts ∫ u dv = uv − ∫ v du reverses the product rule for products like x·e^x or x·sin x.",
                keyFormula = "∫ u dv = u·v − ∫ v du   |   ∫ f(g(x))g'(x)dx = ∫ f(u)du",
                miniExample = WorkedExample(
                    problem = "Evaluate ∫₀¹ 2x·e^(x²) dx.",
                    steps = listOf(
                        "Let u = x², so du = 2x dx; limits transform from x∈[0,1] to u∈[0,1].",
                        "Integrate ∫₀¹ e^u du = e¹ − e⁰ = e − 1."
                    ),
                    conclusion = "e − 1"
                ),
                realWorldApplication = "Signal-processing Fourier coefficient integrals, capacitor energy accumulation, and impulse-momentum integration apply u-substitution and integration by parts."
            ),
            miniLesson(
                standardCode = "FE-CAL4",
                title = "Volumes of Revolution, Arc Length & Centroids",
                summary = "Disk/washer integrals sum circular slices π[R(x)]² dx around an axis, while arc length integrates √(1 + [y']²) dx. Centroids average first moments ∫ x·y dx divided by total area.",
                keyFormula = "V_disk = π∫_a^b [f(x)]² dx   |   L = ∫_a^b √(1 + [f'(x)]²) dx",
                miniExample = WorkedExample(
                    problem = "Find the volume formed by revolving y = √x on [0, 4] about the x-axis.",
                    steps = listOf(
                        "Set up disk integral: V = π ∫₀⁴ (√x)² dx = π ∫₀⁴ x dx.",
                        "Evaluate: π[x²/2]₀⁴ = 8π."
                    ),
                    conclusion = "V = 8π"
                ),
                realWorldApplication = "Lathe-turned nozzle internal volumes, suspension-cable exact arc length sag, and structural I-beam cross-section centroids are computed via revolution and moment integrals."
            )
        ),
        "lesson_tier_12" to listOf(
            miniLesson(
                standardCode = "FE-LA1",
                title = "Matrix Operations, Determinants & Inverses",
                summary = "Matrix multiplication composes linear maps row-by-column (not commutative in general). Row reduction or cofactor expansion computes determinants and inverses for solving Ax = b.",
                keyFormula = "(AB)⁻¹ = B⁻¹A⁻¹   |   det(Aᵀ) = det(A)",
                miniExample = WorkedExample(
                    problem = "Invert A = [[4, 1], [7, 2]].",
                    steps = listOf(
                        "det(A) = 4(2) − 1(7) = 1.",
                        "Swap diagonal and negate off-diagonals: [[2, −1], [−7, 4]]."
                    ),
                    conclusion = "A⁻¹ = [[2, −1], [−7, 4]]"
                ),
                realWorldApplication = "Finite-element structural stiffness systems Ku = f, electrical nodal conductance networks Gv = i, and Kalman filter covariance updates invert linear systems."
            ),
            miniLesson(
                standardCode = "FE-LA2",
                title = "Eigenvalues, Eigenvectors & Trace Identities",
                summary = "Eigenvalues λ satisfy Av = λv and solve characteristic equation det(A − λI) = 0. Two rapid FE exam sanity checks always hold: the sum of eigenvalues equals trace(A) and their product equals det(A).",
                keyFormula = "∑ λ_i = trace(A)   |   ∏ λ_i = det(A)",
                miniExample = WorkedExample(
                    problem = "Find the second eigenvalue of B = [[6, 2], [2, 3]] given λ₁ = 7.",
                    steps = listOf(
                        "Compute trace(B) = 6 + 3 = 9.",
                        "Use λ₁ + λ₂ = 9 ⇒ λ₂ = 9 − 7 = 2 (check det: 18 − 4 = 14 = 7×2)."
                    ),
                    conclusion = "λ₂ = 2"
                ),
                realWorldApplication = "Principal stress axes in solid mechanics (Mohr's circle invariants), multi-degree-of-freedom natural frequencies, and dynamical stability checks track trace and determinant eigenvalues."
            ),
            miniLesson(
                standardCode = "FE-VEC",
                title = "3D Vector Dot/Cross Products & Projections",
                summary = "Dot product u·v extracts scalar alignment and projects u onto v, while cross product u × v computes perpendicular moments r × F and parallelogram areas |u × v|.",
                keyFormula = "proj_v(u) = [(u·v) / |v|²] v   |   |u × v| = |u||v| sin θ",
                miniExample = WorkedExample(
                    problem = "Find the scalar projection of u = ⟨6, 2, −3⟩ onto j = ⟨0, 1, 0⟩.",
                    steps = listOf(
                        "Since |j| = 1, scalar projection is u · j.",
                        "⟨6, 2, −3⟩ · ⟨0, 1, 0⟩ = 2."
                    ),
                    conclusion = "2"
                ),
                realWorldApplication = "3D wrench torque vectors τ = r × F on robotic manipulators, magnetic Lorentz force q(v × B), and orthogonal force decomposition along structural struts use dot and cross products."
            )
        ),
        "lesson_tier_13" to listOf(
            miniLesson(
                standardCode = "FE-MVC1",
                title = "Partial Derivatives & Directional Gradients",
                summary = "Partial derivatives differentiate along one coordinate axis while holding others constant. The gradient vector ∇f points in the direction of maximum rate of increase, and its dot product with unit vector u gives directional slope.",
                keyFormula = "∇f = ⟨f_x, f_y, f_z⟩   |   D_u f = ∇f · u  (|u| = 1)",
                miniExample = WorkedExample(
                    problem = "Find the maximum rate of change of f(x, y) = 3x² − 4y at (1, 2).",
                    steps = listOf(
                        "Gradient ∇f = ⟨6x, −4⟩; at (1, 2), ∇f(1, 2) = ⟨6, −4⟩.",
                        "Max rate equals |∇f| = √(6² + (−4)²) = √52."
                    ),
                    conclusion = "√52 ≈ 7.21"
                ),
                realWorldApplication = "Fourier heat-flux vectors q = −k∇T, electrostatic fields E = −∇V, and gradient-descent optimization in deep learning follow spatial gradients."
            ),
            miniLesson(
                standardCode = "FE-MVC2",
                title = "Divergence, Curl & Conservative Vector Fields",
                summary = "Divergence ∇·F = ∂F₁/∂x + ∂F₂/∂y + ∂F₃/∂z measures net source outflow, while curl ∇×F measures rotational circulation. A smooth field is conservative (F = ∇φ) iff curl F = 0 on a simply connected domain.",
                keyFormula = "∇·F = div F   |   ∇×(∇φ) = 0 identically",
                miniExample = WorkedExample(
                    problem = "Compute the divergence of F(x, y, z) = ⟨x², 3xy, z³⟩ at (1, 1, 2).",
                    steps = listOf(
                        "∇·F = ∂(x²)/∂x + ∂(3xy)/∂y + ∂(z³)/∂z = 2x + 3x + 3z² = 5x + 3z².",
                        "Evaluate at (1, 1, 2): 5(1) + 3(4) = 17."
                    ),
                    conclusion = "div F = 17"
                ),
                realWorldApplication = "Computational fluid dynamics enforces ∇·v = 0 for incompressible airflow, while Maxwell's equations link electric curl to changing magnetic flux."
            ),
            miniLesson(
                standardCode = "FE-MVC3",
                title = "Double Integrals & Path Line Integrals",
                summary = "Double integrals integrate functions over 2D regions using iterated limits or polar Jacobian r dr dθ. Work along a curve C integrates F·dr, which becomes path-independent φ(B) − φ(A) for conservative fields.",
                keyFormula = "∬_R f dA = ∫∫ f(r cos θ, r sin θ) r dr dθ   |   ∫_C ∇φ·dr = φ(B) − φ(A)",
                miniExample = WorkedExample(
                    problem = "Evaluate ∬_R (2x + 1) dA over rectangle 0 ≤ x ≤ 2, 0 ≤ y ≤ 3.",
                    steps = listOf(
                        "Inner integral in x: ∫₀² (2x + 1) dx = [x² + x]₀² = 6.",
                        "Outer integral in y: ∫₀³ 6 dy = 18."
                    ),
                    conclusion = "18"
                ),
                realWorldApplication = "Hydrostatic dam pressure forces integrate depth-varying loads over submerged plates, and work done moving charged particles in conservative fields evaluates potential differences."
            )
        ),
        "lesson_tier_14" to listOf(
            miniLesson(
                standardCode = "FE-ODE1",
                title = "1st & 2nd-Order Constant-Coefficient Linear ODEs",
                summary = "Characteristic roots r of ay'' + by' + cy = 0 govern transient response: real distinct roots decay/grow exponentially, repeated roots introduce t·e^(rt), and complex roots α ± iβ create damped oscillations.",
                keyFormula = "ar² + br + c = 0  ⇒  Δ = b² − 4ac classifies damping",
                miniExample = WorkedExample(
                    problem = "Classify the damping of y'' + 4y' + 13y = 0.",
                    steps = listOf(
                        "Solve r² + 4r + 13 = 0 ⇒ r = −2 ± 3i.",
                        "Complex roots with negative real part −2 indicate underdamped oscillation."
                    ),
                    conclusion = "Underdamped: y = e^(−2t)(C₁ cos 3t + C₂ sin 3t)"
                ),
                realWorldApplication = "MEMS accelerometer suspension damping, seismic building tuned-mass dampers, and second-order active electronic filters tune characteristic root discriminants."
            ),
            miniLesson(
                standardCode = "FE-ODE2",
                title = "Laplace & Inverse Laplace Transforms",
                summary = "Laplace transforms L{f(t)} = ∫₀^∞ e^(−st) f(t) dt map time-domain derivatives into algebraic powers of s, incorporating initial conditions y(0) and y'(0) automatically before partial-fraction inversion.",
                keyFormula = "L{y'} = sY(s) − y(0)   |   L{sin(ωt)} = ω / (s² + ω²)",
                miniExample = WorkedExample(
                    problem = "Find the inverse Laplace transform of F(s) = 4 / (s² + 16).",
                    steps = listOf(
                        "Match standard pair ω / (s² + ω²) with ω = 4.",
                        "Identify f(t) = sin(4t)."
                    ),
                    conclusion = "sin(4t)"
                ),
                realWorldApplication = "PID feedback controllers, switched-mode power supplies, and aerospace autopilot transfer functions analyze pole-zero stability directly in the Laplace s-domain."
            ),
            miniLesson(
                standardCode = "FE-NUM1",
                title = "Newton-Raphson Root Finding & Fixed-Point Error",
                summary = "Newton-Raphson follows the tangent line from x_n to the x-axis to refine roots of f(x) = 0 with quadratic convergence near simple roots—provided f'(x_n) ≠ 0.",
                keyFormula = "x_{n+1} = x_n − f(x_n) / f'(x_n)",
                miniExample = WorkedExample(
                    problem = "Take one Newton step for f(x) = x³ − 9 starting at x₀ = 2.",
                    steps = listOf(
                        "f(2) = 8 − 9 = −1, and f'(x) = 3x² ⇒ f'(2) = 12.",
                        "x₁ = 2 − (−1)/12 = 2 + 1/12 ≈ 2.083."
                    ),
                    conclusion = "x₁ ≈ 2.083"
                ),
                realWorldApplication = "Power-grid AC load-flow solvers, Colebrook pipe-friction factor solvers, and implicit finite-element nonlinear structural iterations converge rapidly via Newton-Raphson."
            ),
            miniLesson(
                standardCode = "FE-NUM2",
                title = "Trapezoidal Rule & Simpson's 1/3 Quadrature",
                summary = "Numerical quadrature approximates ∫_a^b f(x)dx from sampled ordinates: the Trapezoidal rule joins adjacent points linearly (weights 1, 2, ..., 2, 1), while Simpson's 1/3 rule fits parabolas across even subinterval counts n (weights 1, 4, 2, ..., 4, 1).",
                keyFormula = "T = (h/2)[y₀ + 2∑y_i + y_n]   |   S = (h/3)[y₀ + 4y₁ + 2y₂ + ... + y_n]",
                miniExample = WorkedExample(
                    problem = "Approximate ∫₀² x² dx with n = 2 panels (h = 1) using Trapezoidal rule.",
                    steps = listOf(
                        "Sample y₀ = 0, y₁ = 1, y₂ = 4.",
                        "T = (1/2)[0 + 2(1) + 4] = 3 (exact = 8/3 ≈ 2.67)."
                    ),
                    conclusion = "T = 3.0"
                ),
                realWorldApplication = "Civil earthwork cut-and-fill volume surveys, ship-hull displacement tables, and telemetry battery amp-hour integration estimate integrals from discrete sensor readings."
            )
        ),
        "lesson_tier_15" to listOf(
            miniLesson(
                standardCode = "FE-PS1",
                title = "Descriptive Stats, Sample Variance & CV",
                summary = "Sample variance s² divides squared deviations by n − 1 (Bessel's correction) for an unbiased spread estimate. Coefficient of variation CV = s / |x̄| normalizes spread relative to mean magnitude.",
                keyFormula = "s² = ∑(x_i − x̄)² / (n − 1)   |   CV = (s / x̄) × 100%",
                miniExample = WorkedExample(
                    problem = "Samples {2, 4, 6} have mean x̄ = 4. Find sample standard deviation s and CV.",
                    steps = listOf(
                        "s² = [(−2)² + 0² + 2²] / (3 − 1) = 8 / 2 = 4 ⇒ s = 2.",
                        "CV = 2 / 4 = 0.50 = 50%."
                    ),
                    conclusion = "s = 2, CV = 50%"
                ),
                realWorldApplication = "Structural concrete compressive strength batches and pharmaceutical assay repeatability compare batch consistency across scales using sample standard deviation and CV."
            ),
            miniLesson(
                standardCode = "FE-PS2",
                title = "Conditional Probability & Bayes' Theorem",
                summary = "Law of total probability partitions an event across mutually exclusive causes, and Bayes' theorem inverts conditional evidence P(E|H) to compute posterior probability P(H|E).",
                keyFormula = "P(H|E) = [P(E|H)·P(H)] / ∑ P(E|H_i)P(H_i)",
                miniExample = WorkedExample(
                    problem = "Machine A makes 60% of parts (2% defect rate); B makes 40% (3% defect). Given a defective part, find P(from A).",
                    steps = listOf(
                        "Total defect rate P(D) = 0.60(0.02) + 0.40(0.03) = 0.012 + 0.012 = 0.024.",
                        "P(A|D) = 0.012 / 0.024 = 0.50."
                    ),
                    conclusion = "P(A | D) = 0.50"
                ),
                realWorldApplication = "Multi-line factory fault root-cause attribution, automated fault-tree diagnostics, and radar target classification update fault probabilities via Bayes' theorem."
            ),
            miniLesson(
                standardCode = "FE-PS3",
                title = "Binomial, Poisson, Normal & t-Distributions",
                summary = "Binomial models fixed-n Bernoulli trials, Poisson models rare arrivals at average rate λ over time/space, and Normal/t distributions model continuous measurement noise and small-sample means.",
                keyFormula = "P_Pois(X = k) = λ^k e^(−λ) / k!   |   Z = (X − μ)/σ",
                miniExample = WorkedExample(
                    problem = "A server receives λ = 2 faults/hour (Poisson). Find P(0 faults in an hour).",
                    steps = listOf(
                        "Apply Poisson PMF at k = 0: 2⁰ e⁻² / 0!.",
                        "P(X = 0) = e⁻² ≈ 0.135."
                    ),
                    conclusion = "e⁻² ≈ 0.135"
                ),
                realWorldApplication = "Data-center packet arrival sizing, silicon wafer defect density modeling (Poisson), and precision tolerance stack-up (Normal) govern hardware reliability engineering."
            ),
            miniLesson(
                standardCode = "FE-PS4",
                title = "CLT, Confidence Intervals & z/t Hypothesis Tests",
                summary = "By the Central Limit Theorem, sample mean X̄ approaches N(μ, σ²/n) for large n. Two-sided confidence intervals bracket μ via x̄ ± z_{α/2}(σ/√n), rejecting H₀ when test statistics exceed critical bounds.",
                keyFormula = "CI = x̄ ± z_{α/2} · (σ / √n)   |   z = (x̄ − μ₀) / (σ/√n)",
                miniExample = WorkedExample(
                    problem = "Given x̄ = 40, σ = 8, n = 64, build a 95% confidence interval (z = 1.96).",
                    steps = listOf(
                        "Standard error SE = 8 / √64 = 1.0.",
                        "Margin of error = 1.96 × 1.0 = 1.96 ⇒ 40 ± 1.96."
                    ),
                    conclusion = "[38.04, 41.96]"
                ),
                realWorldApplication = "Regulatory emissions compliance audits and battery cycle-life qualification tests size sample counts via the CLT to certify mean thresholds with 95% confidence."
            ),
            miniLesson(
                standardCode = "FE-PS5",
                title = "Least-Squares Regression (R²) & One-Way ANOVA",
                summary = "Coefficient of determination R² = r² measures the fraction of y-variance explained by the regression line. One-way ANOVA tests whether group means differ by comparing Between-group variance (MS_B) against Within-group variance (MS_W) via F = MS_B / MS_W.",
                keyFormula = "R² = SS_Reg / SS_Total   |   F = MS_Between / MS_Within",
                miniExample = WorkedExample(
                    problem = "In ANOVA, MS_Between = 45 and MS_Within = 9. Find the F-statistic.",
                    steps = listOf(
                        "Divide between-group mean square by within-group mean square.",
                        "F = 45 / 9 = 5.0."
                    ),
                    conclusion = "F = 5.0"
                ),
                realWorldApplication = "Manufacturing DOE (Design of Experiments) compares alloy heat-treatment recipes via ANOVA F-ratios while sensor calibration curves verify linearity with R²."
            )
        ),
        "lesson_tier_16" to listOf(
            miniLesson(
                standardCode = "ABET-BVP",
                title = "Sturm-Liouville Eigenmodes & Fourier Series",
                summary = "Regular Sturm-Liouville boundary problems X'' + λX = 0 on [0, L] yield discrete eigenvalues λ_n and orthogonal eigenfunctions sin(nπx/L) or cos(nπx/L), enabling any piecewise-smooth profile to expand as a Fourier harmonic sum.",
                keyFormula = "X_n(x) = sin(nπx/L),  λ_n = (nπ/L)²   |   B_n = (2/L)∫₀^L f(x)sin(nπx/L)dx",
                miniExample = WorkedExample(
                    problem = "Find the first two eigenvalues of X'' + λX = 0 with X(0) = X(π) = 0.",
                    steps = listOf(
                        "Match L = π in λ_n = (nπ / L)² = n².",
                        "For n = 1, 2: λ₁ = 1, λ₂ = 4."
                    ),
                    conclusion = "λ₁ = 1, λ₂ = 4"
                ),
                realWorldApplication = "Optical waveguide resonant modes, acoustic string harmonics, and Parseval harmonic power spectral budgets decompose boundary-value signals into orthogonal eigenmodes."
            ),
            miniLesson(
                standardCode = "ABET-PDE1",
                title = "Elliptic, Parabolic & Hyperbolic PDE Classification",
                summary = "Second-order linear PDEs A u_xx + B u_xy + C u_yy + ... = 0 classify by discriminant Δ = B² − 4AC just like conic sections: Elliptic (< 0, steady Laplace), Parabolic (= 0, diffusion/heat), or Hyperbolic (> 0, wave propagation).",
                keyFormula = "Δ = B² − 4AC:  < 0 Elliptic,  = 0 Parabolic,  > 0 Hyperbolic",
                miniExample = WorkedExample(
                    problem = "Classify the 2D Laplace equation u_xx + u_yy = 0.",
                    steps = listOf(
                        "Read A = 1, B = 0, C = 1.",
                        "Δ = 0² − 4(1)(1) = −4 < 0."
                    ),
                    conclusion = "Elliptic PDE"
                ),
                realWorldApplication = "Multiphysics simulation solvers select specialized numerical meshes and time-stepping schemes depending on whether steady electrostatics (elliptic), diffusion (parabolic), or supersonic shockwaves (hyperbolic) govern the physics."
            ),
            miniLesson(
                standardCode = "ABET-PDE2",
                title = "Heat, Wave & Laplace Separation of Variables",
                summary = "Assuming product form u(x, t) = X(x)T(t) decouples a PDE into two ODEs linked by a separation constant −λ. Heat problems yield decaying exponentials e^(−λαt), whereas wave problems produce standing oscillations cos(c√λ t).",
                keyFormula = "u_heat(x,t) = ∑ B_n sin(nπx/L) e^(−α(nπ/L)²t)",
                miniExample = WorkedExample(
                    problem = "Separate variables for the wave equation u_tt = c² u_xx.",
                    steps = listOf(
                        "Substitute u = X(x)T(t): T''/(c²T) = X''/X = −λ.",
                        "Obtain spatial ODE X'' + λX = 0 and temporal ODE T'' + c²λT = 0."
                    ),
                    conclusion = "Decoupled spatial & oscillatory time ODEs"
                ),
                realWorldApplication = "Semiconductor chip transient thermal cooling profiles, bridge suspension-cable standing vibrations, and steady-state 2D heatsink temperature maps solve PDEs via separation of variables."
            )
        )
    )

    fun forLessonId(lessonId: String): List<StandardMiniLesson> = byLessonId[lessonId].orEmpty()
}
