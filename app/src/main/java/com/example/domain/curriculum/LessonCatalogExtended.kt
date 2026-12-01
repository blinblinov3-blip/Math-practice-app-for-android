package com.example.domain.curriculum

import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.InteractiveLesson
import com.example.domain.model.LessonVisualType
import com.example.domain.model.MathTier
import com.example.domain.model.ParameterSpec
import com.example.domain.model.WorkedExample

internal object LessonCatalogExtended {

    private val rawFurtherAndUniversityLessons: Map<MathTier, InteractiveLesson> = mapOf(
        MathTier.FURTHER_PURE_1 to InteractiveLesson(
            id = "lesson_tier_7",
            tier = MathTier.FURTHER_PURE_1,
            title = "Polynomial Roots, 3×3 Matrices & Polar Curves",
            subtitle = "CAIE 9231 Paper 1: Vieta symmetry, rational asymptotes, series differences & 3D planes",
            intuition = "Symmetric root sums relate polynomial coefficients to root powers without factoring. Meanwhile, 3×3 linear transformations scale volumes by det(M), and polar integrals sum infinitesimal sectors (1/2)r² dθ.",
            keyFormula = "∑α = −b/a,  ∑αβ = c/a   |   A_polar = (1/2)∫r² dθ",
            engineeringNote = "Control characteristic polynomials, 3D CAD mesh determinants, and polar antenna patterns rely directly on Further Pure I.",
            visualType = LessonVisualType.MATRIX_TRANSFORM,
            param1 = ParameterSpec(label = "Scale a", min = 0.4f, max = 2.2f, defaultValue = 1.4f),
            param2 = ParameterSpec(label = "Shear b", min = -1.4f, max = 1.4f, defaultValue = 0.5f),
            workedExample = WorkedExample(
                problem = "For x³ − 5x² + 6x − 2 = 0 with roots α, β, γ, compute α² + β² + γ².",
                steps = listOf(
                    "Read Vieta sums: ∑α = 5 and ∑αβ = 6.",
                    "Apply identity α² + β² + γ² = (∑α)² − 2∑αβ = 5² − 2(6) = 25 − 12."
                ),
                conclusion = "α² + β² + γ² = 13"
            ),
            checkQuestion = "For cubic 2x³ − 8x² + 5x − 6 = 0, what is the root sum α + β + γ?",
            checkOptions = listOf("4", "−4", "2.5", "3"),
            checkCorrectIndex = 0,
            checkExplanation = "By Vieta's formulas, α + β + γ = −b/a = −(−8)/2 = 4.",
            standardBadge = MathTier.FURTHER_PURE_1.standardBadge,
            standardTopics = MathTier.FURTHER_PURE_1.topics
        ),
        MathTier.FURTHER_PURE_2 to InteractiveLesson(
            id = "lesson_tier_8",
            tier = MathTier.FURTHER_PURE_2,
            title = "Hyperbolics, De Moivre, Eigen-Diagonalisation & ODEs",
            subtitle = "CAIE 9231 Paper 2: e^(iθ), Maclaurin series, reduction integrals & damped ODEs",
            intuition = "Hyperbolic functions mirror circular trig on the hyperbola cosh²x − sinh²x = 1, while Euler's e^(iθ) = cos θ + i sin θ unifies powers of complex numbers and oscillatory ODE solutions.",
            keyFormula = "(cos θ + i sin θ)ⁿ = cos(nθ) + i sin(nθ)   |   A = PDP⁻¹",
            engineeringNote = "Catenary suspension cables, AC phasor harmonics, and modal structural decoupling rely on Further Pure II.",
            visualType = LessonVisualType.EIGEN_STRETCH,
            param1 = ParameterSpec(label = "λ₁ (Mode 1)", min = 0.4f, max = 2.4f, defaultValue = 1.7f),
            param2 = ParameterSpec(label = "λ₂ (Mode 2)", min = 0.4f, max = 2.4f, defaultValue = 0.8f),
            workedExample = WorkedExample(
                problem = "Simplify (cos 15° + i sin 15°)⁶ using De Moivre's theorem.",
                steps = listOf(
                    "Multiply the argument by power n = 6: 6 × 15° = 90°.",
                    "Evaluate cos 90° + i sin 90° = 0 + i(1)."
                ),
                conclusion = "Result = i"
            ),
            checkQuestion = "What is the value of cosh²(x) − sinh²(x) for any real x?",
            checkOptions = listOf("1", "0", "e^(2x)", "cosh(2x)"),
            checkCorrectIndex = 0,
            checkExplanation = "By definition of cosh and sinh via exponentials, cosh²(x) − sinh²(x) = 1 identically.",
            standardBadge = MathTier.FURTHER_PURE_2.standardBadge,
            standardTopics = MathTier.FURTHER_PURE_2.topics
        ),
        MathTier.FURTHER_MECHANICS to InteractiveLesson(
            id = "lesson_tier_9",
            tier = MathTier.FURTHER_MECHANICS,
            title = "Projectiles, Circular Motion, Hooke's Law & Impacts",
            subtitle = "CAIE 9231 Paper 3: Trajectory envelopes, rigid equilibrium, v(dv/dx) & restitution",
            intuition = "Under gravity, horizontal velocity stays constant while vertical velocity changes linearly, carving a parabolic trajectory. Elastic springs store (1/2)kx² potential energy, and Newton's restitution law e governs collision rebound.",
            keyFormula = "y = x tan α − gx²/(2u² cos²α)   |   e = (v₂ − v₁)/(u₁ − u₂)",
            engineeringNote = "Ballistic guidance, centrifuge rotors, rail-car crash buffers, and robotic arm dynamics use Further Mechanics.",
            visualType = LessonVisualType.MECHANICS_PROJECTILE,
            param1 = ParameterSpec(label = "Launch Speed v₀", min = 8f, max = 24f, defaultValue = 16f, unit = "m/s"),
            param2 = ParameterSpec(label = "Angle θ", min = 15f, max = 75f, defaultValue = 45f, unit = "°"),
            workedExample = WorkedExample(
                problem = "A ball moving at 10 m/s strikes a wall perpendicularly with restitution e = 0.6. Find its rebound speed.",
                steps = listOf(
                    "Apply Newton's impact law against a stationary wall (u₂ = v₂ = 0): v_rebound = e · u.",
                    "Multiply: v_rebound = 0.6 × 10 = 6 m/s."
                ),
                conclusion = "Rebound speed = 6 m/s"
            ),
            checkQuestion = "A particle of mass 2 kg moves in a horizontal circle of radius 3 m at ω = 4 rad/s. What centripetal force acts on it?",
            checkOptions = listOf("96 N", "24 N", "48 N", "32 N"),
            checkCorrectIndex = 0,
            checkExplanation = "F = m·r·ω² = 2 × 3 × 4² = 6 × 16 = 96 N.",
            standardBadge = MathTier.FURTHER_MECHANICS.standardBadge,
            standardTopics = MathTier.FURTHER_MECHANICS.topics
        ),
        MathTier.FURTHER_STATS to InteractiveLesson(
            id = "lesson_tier_10",
            tier = MathTier.FURTHER_STATS,
            title = "Continuous PDFs, χ² Tests, Non-Parametric & PGFs",
            subtitle = "CAIE 9231 Paper 4: Moments, t-inference, goodness-of-fit, Wilcoxon/Mann-Whitney & G_X(t)",
            intuition = "A continuous PDF integrates to 1 over its support, and its moments E[X] and Var(X) measure center and spread. Chi-squared tests measure discrepancy (O − E)²/E, while probability generating functions encode discrete moments in G'_X(1).",
            keyFormula = "χ² = ∑ (O − E)² / E   |   E[X] = G'_X(1)",
            engineeringNote = "Reliability quality audits, A/B contingency tables, and queuing theory PGFs belong to Further Statistics.",
            visualType = LessonVisualType.DISTRIBUTION_CURVE,
            param1 = ParameterSpec(label = "Mean (μ)", min = -2f, max = 2f, defaultValue = 0f),
            param2 = ParameterSpec(label = "Std Dev (σ)", min = 0.5f, max = 2f, defaultValue = 1.0f),
            workedExample = WorkedExample(
                problem = "Find degrees of freedom ν for a 3×4 contingency table χ² test.",
                steps = listOf(
                    "Identify table dimensions r = 3 rows and c = 4 columns.",
                    "Compute ν = (r − 1)(c − 1) = (3 − 1)(4 − 1) = 2 × 3."
                ),
                conclusion = "ν = 6 degrees of freedom"
            ),
            checkQuestion = "For any valid probability generating function G_X(t), what is G_X(1)?",
            checkOptions = listOf("1", "0", "E[X]", "Var(X)"),
            checkCorrectIndex = 0,
            checkExplanation = "G_X(1) = ∑ P(X = k) · 1^k = ∑ P(X = k) = 1.",
            standardBadge = MathTier.FURTHER_STATS.standardBadge,
            standardTopics = MathTier.FURTHER_STATS.topics
        ),
        MathTier.UNI_CALCULUS to InteractiveLesson(
            id = "lesson_tier_11",
            tier = MathTier.UNI_CALCULUS,
            title = "ABET/FE Calculus I & II: Derivatives to Volumes",
            subtitle = "NCEES FE Math: Conics, L'Hôpital's rule, optimization, integration by parts & centroids",
            intuition = "Derivatives capture local tangent rates and extrema f'(x) = 0, while definite integrals accumulate slices into work, arc length, volumes of revolution, and geometric centroids.",
            keyFormula = "d/dx[f(g(x))] = f'(g(x))g'(x)   |   ∫_a^b f(x)dx = F(b) − F(a)",
            engineeringNote = "FE Mechanical, Civil, and Electrical exams test tangent slopes, related rates, solids of revolution, and centroids.",
            visualType = LessonVisualType.TANGENT_DERIVATIVE,
            param1 = ParameterSpec(label = "Point x₀", min = -2.2f, max = 2.2f, defaultValue = 1.1f),
            param2 = ParameterSpec(label = "Cubic Scale (c)", min = 0.2f, max = 1.2f, defaultValue = 0.5f),
            workedExample = WorkedExample(
                problem = "Evaluate lim_{x→0} (e^(3x) − 1) / x using L'Hôpital's rule.",
                steps = listOf(
                    "Confirm 0/0 form at x = 0.",
                    "Differentiate numerator and denominator: lim_{x→0} 3e^(3x) / 1 = 3."
                ),
                conclusion = "Limit = 3"
            ),
            checkQuestion = "What is the exact value of ∫₀² 3x² dx?",
            checkOptions = listOf("8", "6", "12", "4"),
            checkCorrectIndex = 0,
            checkExplanation = "An antiderivative of 3x² is x³. Evaluating from 0 to 2 gives 2³ − 0³ = 8.",
            standardBadge = MathTier.UNI_CALCULUS.standardBadge,
            standardTopics = MathTier.UNI_CALCULUS.topics
        ),
        MathTier.UNI_LINEAR_ALGEBRA to InteractiveLesson(
            id = "lesson_tier_12",
            tier = MathTier.UNI_LINEAR_ALGEBRA,
            title = "Engineering Linear Algebra & 3D Vectors",
            subtitle = "NCEES FE Math: Matrix inverses, determinants, eigenvalues & 3D vector projections",
            intuition = "Eigenvectors satisfy Av = λv: directions invariant under matrix multiplication. Meanwhile, 3D dot products project forces onto displacements, and cross products u × v yield orthogonal torque vectors.",
            keyFormula = "det(A − λI) = 0   |   proj_v(u) = [(u·v)/(v·v)] v",
            engineeringNote = "Structural stiffness matrices, principal stress tensors, and 3D statics moments all use FE Linear Algebra.",
            visualType = LessonVisualType.EIGEN_STRETCH,
            param1 = ParameterSpec(label = "λ₁ (X-Stretch)", min = 0.4f, max = 2.5f, defaultValue = 1.8f),
            param2 = ParameterSpec(label = "λ₂ (Y-Stretch)", min = 0.4f, max = 2.5f, defaultValue = 0.7f),
            workedExample = WorkedExample(
                problem = "Find the eigenvalues of A = [[5, 1], [0, 3]].",
                steps = listOf(
                    "Form det(A − λI) = (5 − λ)(3 − λ) = 0.",
                    "Read roots directly from the upper-triangular diagonal."
                ),
                conclusion = "Eigenvalues λ₁ = 5, λ₂ = 3"
            ),
            checkQuestion = "For vectors u = ⟨2, 3, 0⟩ and v = ⟨4, −1, 5⟩, what is u · v?",
            checkOptions = listOf("5", "8", "11", "−3"),
            checkCorrectIndex = 0,
            checkExplanation = "u · v = 2(4) + 3(−1) + 0(5) = 8 − 3 = 5.",
            standardBadge = MathTier.UNI_LINEAR_ALGEBRA.standardBadge,
            standardTopics = MathTier.UNI_LINEAR_ALGEBRA.topics
        ),
        MathTier.UNI_MULTIVARIABLE to InteractiveLesson(
            id = "lesson_tier_13",
            tier = MathTier.UNI_MULTIVARIABLE,
            title = "Gradients, Divergence, Curl & Multiple Integrals",
            subtitle = "NCEES FE Math: Directional derivatives, conservative potentials & surface integrals",
            intuition = "The gradient ∇f = ⟨∂f/∂x, ∂f/∂y⟩ points perpendicular to level contours toward steepest ascent. Divergence ∇·F measures outward flux density, while curl ∇×F measures local rotation.",
            keyFormula = "∇f = ⟨∂f/∂x, ∂f/∂y, ∂f/∂z⟩   |   D_u f = ∇f · u",
            engineeringNote = "Maxwell's equations, fluid continuity, heat flux laws, and multivariable optimization depend on vector calculus.",
            visualType = LessonVisualType.GRADIENT_CONTOUR,
            param1 = ParameterSpec(label = "Anisotropy (k)", min = 0.4f, max = 2.5f, defaultValue = 1.2f),
            param2 = ParameterSpec(label = "Vector Scale", min = 0.5f, max = 2f, defaultValue = 1f),
            workedExample = WorkedExample(
                problem = "Find ∇f(1, 2) for f(x, y) = x² + 3xy.",
                steps = listOf(
                    "∂f/∂x = 2x + 3y ⇒ 2(1) + 3(2) = 8.",
                    "∂f/∂y = 3x ⇒ 3(1) = 3."
                ),
                conclusion = "∇f(1, 2) = ⟨8, 3⟩"
            ),
            checkQuestion = "For f(x, y) = x²y + 3y, what is ∂f/∂x at (2, 4)?",
            checkOptions = listOf("16", "7", "8", "12"),
            checkCorrectIndex = 0,
            checkExplanation = "Holding y constant, ∂f/∂x = 2xy. At (2, 4), 2(2)(4) = 16.",
            standardBadge = MathTier.UNI_MULTIVARIABLE.standardBadge,
            standardTopics = MathTier.UNI_MULTIVARIABLE.topics
        ),
        MathTier.UNI_ODES_NUMERICAL to InteractiveLesson(
            id = "lesson_tier_14",
            tier = MathTier.UNI_ODES_NUMERICAL,
            title = "Differential Equations, Laplace & Numerical Methods",
            subtitle = "NCEES FE Math: 1st/2nd ODEs, Laplace L{y}, Newton-Raphson & Trapezoidal/Simpson rules",
            intuition = "Linear ODEs balance exponential relaxation and damped oscillation, while Laplace transforms turn calculus into algebra in s-space. When closed forms fail, Newton-Raphson tangents and Simpson quadrature yield fast numerical accuracy.",
            keyFormula = "x_{n+1} = x_n − f(x_n)/f'(x_n)   |   L{e^(−at)} = 1/(s + a)",
            engineeringNote = "RLC transient circuits, PID control s-plane poles, and finite-difference simulation solvers use FE ODEs & Numerical Methods.",
            visualType = LessonVisualType.NUMERICAL_APPROX,
            param1 = ParameterSpec(label = "Newton Guess x₀", min = 1.0f, max = 3.2f, defaultValue = 2.6f),
            param2 = ParameterSpec(label = "Quad Panels (N)", min = 2f, max = 16f, defaultValue = 4f),
            workedExample = WorkedExample(
                problem = "Perform one Newton-Raphson step on f(x) = x² − 5 starting at x₀ = 2.",
                steps = listOf(
                    "Compute f(2) = 4 − 5 = −1 and f'(2) = 2(2) = 4.",
                    "Apply x₁ = 2 − (−1)/4 = 2.25."
                ),
                conclusion = "x₁ = 2.25 (closer to √5 ≈ 2.236)"
            ),
            checkQuestion = "What is the Laplace transform L{e^(−3t)}?",
            checkOptions = listOf("1 / (s + 3)", "1 / (s − 3)", "3 / (s² + 9)", "s / (s + 3)"),
            checkCorrectIndex = 0,
            checkExplanation = "By standard Laplace pair, L{e^(−at)} = 1 / (s + a), giving 1 / (s + 3).",
            standardBadge = MathTier.UNI_ODES_NUMERICAL.standardBadge,
            standardTopics = MathTier.UNI_ODES_NUMERICAL.topics
        ),
        MathTier.UNI_PROB_STATS to InteractiveLesson(
            id = "lesson_tier_15",
            tier = MathTier.UNI_PROB_STATS,
            title = "Engineering Probability, Inference & ANOVA",
            subtitle = "NCEES FE Prob & Stats: Dispersion, Bayes, Binomial/Poisson/Normal/t, CI, Regression & F-test",
            intuition = "Bayesian inference updates prior failure probabilities with test evidence. The Central Limit Theorem makes sample means approximately Normal with standard error σ/√n, powering confidence intervals, t-tests, and ANOVA F-ratios.",
            keyFormula = "z = (x̄ − μ₀) / (σ/√n)   |   F = MS_B / MS_W",
            engineeringNote = "Six-Sigma manufacturing, reliability fault trees, sensor regression calibration, and ABET lab statistics rely on FE Prob & Stats.",
            visualType = LessonVisualType.DISTRIBUTION_CURVE,
            param1 = ParameterSpec(label = "Mean (μ)", min = -2f, max = 2f, defaultValue = 0.2f),
            param2 = ParameterSpec(label = "Std Dev (σ)", min = 0.5f, max = 2f, defaultValue = 0.9f),
            workedExample = WorkedExample(
                problem = "Compute standard error and z-score for x̄ = 106, μ₀ = 100, σ = 12, n = 16.",
                steps = listOf(
                    "Standard error SE = σ / √n = 12 / √16 = 3.",
                    "Test statistic z = (106 − 100) / 3 = 2."
                ),
                conclusion = "z = 2.0 (outside 95% z = ±1.96 band)"
            ),
            checkQuestion = "For a Poisson random variable X with parameter λ = 7, what are E[X] and Var(X)?",
            checkOptions = listOf("E[X] = 7, Var(X) = 7", "E[X] = 7, Var(X) = 49", "E[X] = 7, Var(X) = √7", "E[X] = 1/7, Var(X) = 1/49"),
            checkCorrectIndex = 0,
            checkExplanation = "A defining property of Poisson(λ) is that both its mean and variance equal λ = 7.",
            standardBadge = MathTier.UNI_PROB_STATS.standardBadge,
            standardTopics = MathTier.UNI_PROB_STATS.topics
        ),
        MathTier.UNI_FOURIER_PDES to InteractiveLesson(
            id = "lesson_tier_16",
            tier = MathTier.UNI_FOURIER_PDES,
            title = "Fourier BVP, PDE Classification & Heat/Wave Diffusion",
            subtitle = "ABET Advanced: Sturm-Liouville modes, B² − 4AC classification & separation of variables",
            intuition = "Separation of variables splits u(x, t) = X(x)T(t), producing orthogonal Sturm-Liouville Fourier modes in space and exponential or oscillatory modes in time. Higher harmonics decay proportionally to n², smoothing spikes fast.",
            keyFormula = "∂u/∂t = α ∂²u/∂x²   ⇒   u(x,t) = ∑ Bₙ sin(nπx/L) e^(−(nπ/L)² α t)",
            engineeringNote = "Microchip thermal dissipation, Black-Scholes financial PDEs, structural acoustics, and CFD solvers build on Fourier PDEs.",
            visualType = LessonVisualType.PDE_HEAT,
            param1 = ParameterSpec(label = "Time (t)", min = 0f, max = 1.5f, defaultValue = 0.15f),
            param2 = ParameterSpec(label = "Diffusivity (α)", min = 0.1f, max = 1.2f, defaultValue = 0.4f),
            workedExample = WorkedExample(
                problem = "Classify the PDE u_xx + 4u_xy + u_yy = 0 using discriminant B² − 4AC.",
                steps = listOf(
                    "Identify A = 1, B = 4, C = 1.",
                    "Compute Δ = 4² − 4(1)(1) = 16 − 4 = 12 > 0."
                ),
                conclusion = "Hyperbolic PDE (since B² − 4AC > 0)"
            ),
            checkQuestion = "In the 1D Heat Equation with u(0,t)=u(L,t)=0, which spatial mode decays FASTER?",
            checkOptions = listOf(
                "n = 3 mode (decays 9× faster than n = 1)",
                "n = 1 mode (fundamental decays fastest)",
                "All modes decay at the same rate α",
                "n = 2 mode oscillates without decaying"
            ),
            checkCorrectIndex = 0,
            checkExplanation = "The decay exponent is −(nπ/L)²αt, proportional to n². Thus n = 3 decays 3² = 9× faster than n = 1.",
            standardBadge = MathTier.UNI_FOURIER_PDES.standardBadge,
            standardTopics = MathTier.UNI_FOURIER_PDES.topics
        )
    )

    val furtherAndUniversityLessons: Map<MathTier, InteractiveLesson> =
        rawFurtherAndUniversityLessons.mapValues { (_, lesson) ->
            val standards = StandardMiniLessonsFurtherMath.forLessonId(lesson.id)
                .ifEmpty { StandardMiniLessonsUniversity.forLessonId(lesson.id) }
            lesson.copy(
                standardLessons = standards,
                theorySpec = GradePedagogyAdvanced.forLessonId(lesson.id)
            )
        }
}
