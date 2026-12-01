package com.example.domain.curriculum

import com.example.domain.model.MisconceptionNote
import com.example.domain.model.PedagogicalTheorySpec

internal object GradePedagogySchool {

    private val specs: Map<String, PedagogicalTheorySpec> = mapOf(
        "lesson_tier_1" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "Ratio Equivalence Theorem (6.RP): Two ratios a:b and c:d are equivalent iff ∃k > 0 with c = ka, d = kb, preserving unit rate b/a.",
                "Rational Field Embedding (6.NS): Every fraction a/b (b ≠ 0) represents a ÷ b on the signed number line; dividing by p/q multiplies by reciprocal q/p.",
                "Equality Preservation (6.EE): Adding or multiplying both sides of an algebraic equation by a nonzero constant preserves its solution set.",
                "Area & Volume Additivity (6.G) and Distribution Center/Spread (6.SP): Mean balances residuals ∑(x_i − x̄) = 0 while median/IQR resist outliers."
            ),
            nctmConceptBridge = "NCTM Practice 6 (Conceptual → Procedural): Anchor unit-rate division b ÷ a and 'keep-change-flip' fraction division in tape diagrams and double number lines before automating symbolic equations.",
            nctmRepresentations = listOf(
                "Tape Diagrams & Double Number Lines connecting equivalent ratios to slope m = Δy/Δx.",
                "Balance Scale & Algebra Tiles modeling x + p = q and px = q.",
                "Dotplots & Boxplots comparing mean/MAD vs. median/IQR on skewed distributions."
            ),
            nctmInquiryPrompts = listOf(
                "Why does dividing 6 meters by 3/4 meter produce 8 pieces—a quotient larger than 6?",
                "When can two datasets share the exact same mean yet differ drastically in MAD or IQR?",
                "How do you decide whether x + 5 = 12 or 5x = 12 fits a given word scenario?"
            ),
            amteProgressionLink = "AMTE C.1.4 Progression: Bridges elementary whole-number multiplication/fractions into Grade 7 constant of proportionality y = kx and Grade 8 linear equations y = mx + b.",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Adding constant amounts to both terms of a ratio (e.g., 2:3 → 4:5).",
                    whyItHappens = "Confusing additive comparison with multiplicative ratio scaling.",
                    correctionStrategy = "Plot both pairs on a double number line and compare unit rates 2/3 ≠ 4/5."
                ),
                MisconceptionNote(
                    misconception = "Thinking division always makes a number smaller.",
                    whyItHappens = "Overgeneralizing whole-number division (>1 divisors) to proper fractions.",
                    correctionStrategy = "Model measurement division ('how many 1/4-cup scoops fit in 2 cups?') visually."
                )
            )
        ),
        "lesson_tier_2" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "Proportionality Criterion (7.RP): y is proportional to x iff y = kx has constant ratio k = y/x and contains (0, 0).",
                "Signed Rational Ring Laws (7.NS): Additive inverses satisfy p + (−p) = 0 and (−a)(−b) = ab to preserve distributivity.",
                "Linear Two-Step Inversion (7.EE): Solving px + q = r reverses order of operations via inverse subtraction then division.",
                "Euclidean Circle & Probability Axioms (7.G, 7.SP): C = 2πr, A = πr², triangle inequality a + b > c, and uniform event probability |E|/|S|."
            ),
            nctmConceptBridge = "NCTM Practice 3 (Connect Representations): Connect proportional equations y = kx, ratio tables, percent-change multipliers (1 ± r), and straight lines passing through the origin.",
            nctmRepresentations = listOf(
                "Signed Integer Counters & Number-Line Vectors showing distance |p − q|.",
                "Unit-Square Decomposition of Circle Sectors showing A = (1/2)Cr = πr².",
                "Tree Diagrams & Simulation Frequencies contrasting theoretical vs. empirical probability."
            ),
            nctmInquiryPrompts = listOf(
                "Why does doubling a circle's radius quadruple its area while only doubling its circumference?",
                "Why must (−2) × (−3) equal +6 if the distributive law holds for 2(3 + (−3)) = 0?",
                "How does an inequality direction behave when multiplying both sides of −2x < 10 by −1?"
            ),
            amteProgressionLink = "AMTE C.1.4 Progression: Formalizes constant rate of change k from Grade 6 unit rates and sets up Grade 8 affine lines y = mx + b and Grade 10 radian circle geometry.",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Forgetting to flip inequality sign when multiplying/dividing by a negative number.",
                    whyItHappens = "Applying equality balancing rules blindly without checking order reversal on the number line.",
                    correctionStrategy = "Test x = −6 in −2x > 8 after flipping vs. not flipping to verify truth values."
                ),
                MisconceptionNote(
                    misconception = "Confusing circle circumference 2πr with area πr².",
                    whyItHappens = "Both formulas share factor 2/exponent 2 and π.",
                    correctionStrategy = "Check dimensional units: r gives linear cm (circumference), r² gives square cm² (area)."
                )
            )
        ),
        "lesson_tier_3" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "Integer Exponent Group Laws (8.EE): a^m · a^n = a^(m+n), a⁰ = 1, a^(−n) = 1/a^n for a ≠ 0.",
                "2×2 Linear System Trichotomy: Two lines m₁x + b₁ and m₂x + b₂ have 1 intersection (m₁ ≠ m₂), 0 solutions (m₁ = m₂, b₁ ≠ b₂), or ∞ solutions (identical).",
                "Function Uniqueness & Rate of Change (8.F): Each input maps to one output; linear functions have constant Δy/Δx.",
                "Pythagorean Theorem & Rigid Congruence (8.G): a² + b² = c² in Euclidean right triangles; rigid motions preserve distance & angles."
            ),
            nctmConceptBridge = "NCTM Practice 2 (Reasoning Tasks): Use intersecting cost/revenue lines and right-triangle cable spans so learners see systems and Pythagoras as geometric constraints, not rote elimination scripts.",
            nctmRepresentations = listOf(
                "Dual-Line Intersection Plots revealing unique, parallel, and coincident systems.",
                "Pythagorean Square-Area Proof tiling a² + b² = c² around tilted right triangles.",
                "Bivariate Scatterplots with linear trend lines ŷ = mx + b and outlier analysis."
            ),
            nctmInquiryPrompts = listOf(
                "How can you predict without graphing whether 2x + 3y = 6 and 4x + 6y = 9 ever intersect?",
                "Why is √2 irrational yet constructs an exact diagonal of a 1×1 unit square?",
                "Why can a vertical line never represent y as a function of x?"
            ),
            amteProgressionLink = "AMTE C.1.4 Progression: Unifies Grade 7 proportionality and geometry into High School Algebra I quadratics/systems (Grade 9), Geometry congruence/trig (Grade 10), and Linear Algebra (Tier 12).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Writing a^(−2) = −a² instead of 1/a².",
                    whyItHappens = "Interpreting the negative exponent sign as negating the base value.",
                    correctionStrategy = "Extend the pattern 2³ = 8, 2² = 4, 2¹ = 2, 2⁰ = 1, 2⁻¹ = 1/2 by dividing by base 2."
                ),
                MisconceptionNote(
                    misconception = "Applying a² + b² = c² to non-right triangles or adding legs √(a² + b²) = a + b.",
                    whyItHappens = "Ignoring the 90° orthogonality hypothesis or distributing square roots over addition.",
                    correctionStrategy = "Check triangle angle and test 3-4-5 right triangle: √(9+16) = 5 ≠ 7."
                )
            )
        ),
        "lesson_tier_4_ccssm" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "Quadratic Equivalence Forms (A-SSE, F-IF): Standard ax²+bx+c, Factored a(x−r₁)(x−r₂), and Vertex a(x−h)²+k represent identical parabolas; discriminant Δ = b² − 4ac classifies real roots.",
                "Exponential Growth Law (F-LE): f(x) = a·b^x multiplies by constant factor b per unit Δx, contrasting constant additive Δy in linear models.",
                "System & Inequality Solution Regions (A-REI): Half-plane intersections satisfy simultaneous constraints.",
                "Least-Squares Residuals (S-ID): Residual r_i = y_i − ŷ_i diagnostics test linear model adequacy."
            ),
            nctmConceptBridge = "NCTM Practice 7 (Productive Struggle): Guide learners to complete the square visually with algebra tiles to derive vertex form and the Quadratic Formula rather than memorizing it disconnectedly.",
            nctmRepresentations = listOf(
                "Vertex vs. Factored Parabola Graphs linking roots, axis x = −b/(2a), and vertex extrema.",
                "Linear vs. Exponential Growth Tables comparing Δy vs. y_{n+1}/y_n.",
                "Residual Scatter Plots separating random noise from curved quadratic structure."
            ),
            nctmInquiryPrompts = listOf(
                "What does discriminant Δ = b² − 4ac tell you visually about a parabola's x-intercepts?",
                "If a linear model and exponential model start equal, why must the exponential eventually dominate for b > 1?",
                "How do residuals reveal when a linear fit is inappropriate even if correlation r is high?"
            ),
            amteProgressionLink = "AMTE C.1.4 Progression: Extends Grade 8 linear algebra into Algebra II complex roots/logs (Grade 11) and Calculus optimization/Taylor curvature (Tier 11).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Reading vertex of y = (x − 3)² + 5 as (−3, 5) instead of (3, 5).",
                    whyItHappens = "Misreading the subtraction sign in (x − h)².",
                    correctionStrategy = "Ask what x zeros out the squared term: x − 3 = 0 ⇒ x = 3."
                ),
                MisconceptionNote(
                    misconception = "Assuming high correlation r proves causation or linearity without checking residuals.",
                    whyItHappens = "Treating summary statistic r as complete model validation.",
                    correctionStrategy = "Always inspect the residual plot for U-shaped curvature or confounding variables."
                )
            )
        ),
        "lesson_tier_5_ccssm" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "Transformation Congruence (G-CO): Congruence is defined rigorously via rigid isometries preserving distance and angles.",
                "Similarity & Right-Triangle Trig (G-SRT): AA similarity guarantees constant ratios sin θ, cos θ, tan θ and identity sin²θ + cos²θ = 1.",
                "Circle Coordinate & Sector Theorems (G-C, G-GPE): (x − h)² + (y − k)² = r²; inscribed angle equals half intercepted arc; sector area = (θ/360)πr².",
                "3D Cavalieri Volume & Density (G-GMD, G-MG): Equal cross-sectional areas at every height yield equal volumes; ρ = m/V."
            ),
            nctmConceptBridge = "NCTM Practice 5 (Purposeful Questions): Ask why right-triangle trig ratios depend solely on angle θ and never triangle size, rooting trigonometry in AA similarity.",
            nctmRepresentations = listOf(
                "Dynamic Circle & Inscribed-Angle Diagrams connecting central angles, tangents, and sectors.",
                "Coordinate Midpoint/Slope Proofs verifying perpendicularity via m₁·m₂ = −1.",
                "3D Cross-Section Slicing connecting prisms, cylinders, pyramids, and cones (1/3 Bh)."
            ),
            nctmInquiryPrompts = listOf(
                "Why is an angle inscribed in a semicircle always 90°?",
                "How does Pythagoras on a unit hypotenuse prove sin²θ + cos²θ = 1?",
                "Why does a cone hold exactly 1/3 the volume of a cylinder with identical base and height?"
            ),
            amteProgressionLink = "AMTE C.1.4 Progression: Generalizes Grade 8 transformations/Pythagoras into Grade 11 unit-circle periodic waves, Grade 12 polar curves (Tier 7), and Engineering 3D vectors (Tier 12).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Writing circle equation center as (−h, −k) from (x − 4)² + (y + 2)² = 25.",
                    whyItHappens = "Sign confusion with coordinate distance formula √[(x − h)² + (y − k)²].",
                    correctionStrategy = "Rewrite (y + 2)² as (y − (−2))² so center (4, −2) matches distance zero."
                ),
                MisconceptionNote(
                    misconception = "Confusing complementary angle co-functions sin(θ) and cos(90° − θ).",
                    whyItHappens = "Memorizing SOH-CAH-TOA relative to one reference corner without switching corners.",
                    correctionStrategy = "Label opposite and adjacent from both acute angles of the same triangle."
                )
            )
        ),
        "lesson_tier_6_ccssm" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "Fundamental Theorem of Algebra & Remainder Theorem (N-CN, A-APR): Dividing P(x) by (x − c) leaves remainder P(c); degree-n polynomials admit n complex roots with conjugate pairs a ± bi.",
                "Logarithmic Duality (F-LE, F-BF): log_b(x) = y ⇔ b^y = x transforms products into sums: log(xy) = log x + log y.",
                "Unit-Circle Periodic Extension (F-TF): Redefines sin θ, cos θ as (cos θ, sin θ) on unit circle for all real radians θ ∈ ℝ.",
                "Normal Standardization & Statistical Inference (S-ID, S-IC): z = (x − μ)/σ maps normal distributions to N(0, 1); randomization permits causal inference."
            ),
            nctmConceptBridge = "NCTM Practice 3 & 6: Link logarithmic inversion directly to exponential reflection across y = x, and unwrap unit-circle vertical height onto sinusoidal time graphs.",
            nctmRepresentations = listOf(
                "Unit-Circle-to-Wave Unwrapping syncing angle ωt with amplitude A sin(ωt).",
                "Complex Argand Plane plotting conjugate pairs a ± bi symmetrically across the real axis.",
                "Bell-Curve Z-Score Shading mapping empirical 68-95-99.7 bands to probabilities."
            ),
            nctmInquiryPrompts = listOf(
                "Why can a real-coefficient cubic polynomial never have three non-real complex roots?",
                "Why is log_b(0) undefined regardless of positive base b ≠ 1?",
                "How does increasing angular frequency ω affect period T = 2π/ω on a wave graph?"
            ),
            amteProgressionLink = "AMTE C.1.4 Progression: Unifies high-school algebra, logs, and trig as the launchpad for CAIE Further Pure (Tiers 7–8), FE Calculus (Tier 11), and Fourier Analysis (Tier 16).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Assuming log(a + b) = log(a) + log(b).",
                    whyItHappens = "Applying linearity to logarithms instead of the product-to-sum exponent law.",
                    correctionStrategy = "Test log₁₀(10 + 10) = log₁₀(20) ≈ 1.30 ≠ log₁₀(10) + log₁₀(10) = 2."
                ),
                MisconceptionNote(
                    misconception = "Multiplying i² = −1 incorrectly as √(−4)·√(−9) = √36 = +6.",
                    whyItHappens = "Applying √(ab) = √a·√b outside nonnegative reals.",
                    correctionStrategy = "Always factor out i = √(−1) first: (2i)(3i) = 6i² = −6."
                )
            )
        ),
        "lesson_tier_4_ib" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "IB MYP Number & Standard Form (MYP 4–5): Scientific notation a × 10^k (1 ≤ |a| < 10) and compound growth A = P(1 + r/n)^(nt).",
                "Arithmetic & Geometric Sequences: u_n = u₁ + (n − 1)d and u_n = u₁ r^(n−1) with closed-form finite sums.",
                "Simultaneous Linear-Quadratic Systems & Coordinate Geometry: Distance, midpoint, perpendicular gradients m₁m₂ = −1."
            ),
            nctmConceptBridge = "NCTM Practice 2 (Problem Solving): Frame IB MYP compound finance and discrete sequence recursion against continuous graphs so formulas emerge from recursive steps.",
            nctmRepresentations = listOf(
                "Recursive Sequence Tables & Discrete Step Plots highlighting geometric vs. arithmetic jumps.",
                "Parabolic Vertex & Discriminant Sketches connecting algebraic roots to coordinate bounds.",
                "Coordinate Line-Intersection Diagrams verifying perpendicularity and midpoint bisectors."
            ),
            nctmInquiryPrompts = listOf(
                "Why does compounding monthly at 6% APR yield slightly more than 6% annually?",
                "How do you recognize from consecutive differences vs. ratios whether a sequence is arithmetic or geometric?"
            ),
            amteProgressionLink = "AMTE C.1.4 Progression: Prepares MYP 4–5 learners directly for IB DP Core Functions/Vectors (Tier 5) and IB DP AA Calculus (Tier 6).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Using n instead of (n − 1) in u_n = u₁ + (n − 1)d.",
                    whyItHappens = "Counting terms rather than steps between terms.",
                    correctionStrategy = "Check n = 1: u₁ must recover the initial term when 0 steps are added."
                )
            )
        ),
        "lesson_tier_5_ib" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "IB DP Core Functions: Composition (f ∘ g)(x), domain/range inversion, and vertical/horizontal asymptotes.",
                "Radian Circle Measure & Non-Right Trig: Arc s = rθ, sector (1/2)r²θ, Law of Sines a/sin A = b/sin B, Law of Cosines c² = a² + b² − 2ab cos C.",
                "2D/3D Euclidean Vectors & Voronoi Cells: Dot product a·b = |a||b|cos θ and perpendicular bisector nearest-site partitioning."
            ),
            nctmConceptBridge = "NCTM Practice 3 (Connections): Unify radian arc proportionality, cosine-law generalization of Pythagoras, and vector dot-product projection into one geometric framework.",
            nctmRepresentations = listOf(
                "Radian Arc Sector Overlay contrasting degree vs. radian simplicity s = rθ.",
                "2D/3D Vector Arrow & Orthogonal Projection Diagrams.",
                "Voronoi Site-Partition Maps showing perpendicular bisector boundaries."
            ),
            nctmInquiryPrompts = listOf(
                "How does the Law of Cosines reduce to the Pythagorean Theorem when C = 90°?",
                "What geometric information does the sign of dot product a · b reveal about the angle between vectors?"
            ),
            amteProgressionLink = "AMTE C.1.4 Progression: Bridges IB MYP into IB DP AA Limits/Calculus (Tier 6), CAIE Further Pure vectors/planes (Tier 7), and Engineering Linear Algebra (Tier 12).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Applying Law of Sines blindly in the SSA ambiguous case without checking the supplementary obtuse angle 180° − θ.",
                    whyItHappens = "sin(θ) = sin(180° − θ) has two solutions in (0°, 180°).",
                    correctionStrategy = "Always test whether θ_obtuse + given_angle < 180° before discarding the second triangle."
                )
            )
        ),
        "lesson_tier_6_ib" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "IB DP AA Series & Binomial Expansion: Convergent infinite geometric series S_∞ = u₁/(1 − r) for |r| < 1 and (a + b)^n binomial coefficients.",
                "Bayesian Conditional Probability & Argand Complex Numbers: P(A|B) = P(B|A)P(A)/P(B) and Euler polar form r e^(iθ).",
                "Limits, Differentiation & Integration: f'(x) = lim_{h→0} [f(x+h)−f(x)]/h, chain/product/quotient rules, and Fundamental Theorem ∫_a^b f(x)dx = F(b) − F(a)."
            ),
            nctmConceptBridge = "NCTM Practice 6: Animate secant slope Δy/Δx collapsing toward tangent slope f'(x) before introducing differentiation shortcuts.",
            nctmRepresentations = listOf(
                "Dynamic Secant-to-Tangent Canvas showing Δx → 0 convergence.",
                "Riemann Accumulation Rectangles bridging signed area to antiderivatives.",
                "Argand Polar Modulus-Argument Diagram connecting r(cos θ + i sin θ) to multiplication rotation."
            ),
            nctmInquiryPrompts = listOf(
                "Why can a function be continuous at x = 0 (like |x|) yet fail to be differentiable there?",
                "Why is |r| < 1 strictly necessary for an infinite geometric series to converge?"
            ),
            amteProgressionLink = "AMTE C.1.4 Progression: Leads seamlessly into CAIE Further Math 9231 (Tiers 7–10) and University Calculus/Differential Equations (Tiers 11–16).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Differentiating composite f(g(x)) as f'(g(x)) while dropping inner factor g'(x).",
                    whyItHappens = "Treating g(x) like plain variable x.",
                    correctionStrategy = "Use explicit chain substitution u = g(x), dy/dx = (dy/du)(du/dx)."
                )
            )
        )
    )

    fun forLessonId(lessonId: String): PedagogicalTheorySpec = specs[lessonId] ?: PedagogicalTheorySpec()
}
