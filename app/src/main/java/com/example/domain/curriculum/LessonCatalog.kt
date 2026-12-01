package com.example.domain.curriculum

import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.InteractiveLesson
import com.example.domain.model.LessonVisualType
import com.example.domain.model.MathTier
import com.example.domain.model.ParameterSpec
import com.example.domain.model.WorkedExample

object LessonCatalog {

    private val middleAndCcssmHighLessons: Map<MathTier, InteractiveLesson> = mapOf(
        MathTier.GRADE_6_CCSSM to InteractiveLesson(
            id = "lesson_tier_1",
            tier = MathTier.GRADE_6_CCSSM,
            title = "Ratios, Unit Rates & Algebraic Balance",
            subtitle = "CCSSM Grade 6: Connecting proportional unit rates to linear balance and spread",
            intuition = "A ratio a : b defines a constant unit rate m = b/a. Plotting equivalent ratios forms a straight line through the origin, while adding a starting value b shifts the line to y = mx + b.",
            keyFormula = "y = m·x + b   |   Unit Rate = Δy / Δx",
            engineeringNote = "Sensor scaling, unit conversions, and financial hourly billing start with Grade 6 ratio and expression balance.",
            visualType = LessonVisualType.LINEAR_SLOPE,
            param1 = ParameterSpec(label = "Unit Rate (m)", min = -3f, max = 3f, defaultValue = 1.5f),
            param2 = ParameterSpec(label = "Base Offset (b)", min = -4f, max = 4f, defaultValue = 1f),
            workedExample = WorkedExample(
                problem = "Solve 3x + 5 = 26 for x.",
                steps = listOf(
                    "Subtract 5 from both sides to isolate the variable term: 3x = 26 − 5 = 21.",
                    "Divide both sides by 3: x = 21 / 3 = 7."
                ),
                conclusion = "x = 7"
            ),
            checkQuestion = "If 4 liters of coolant cost 24 dollars, what is the unit price per liter?",
            checkOptions = listOf("6 dollars/L", "4 dollars/L", "8 dollars/L", "20 dollars/L"),
            checkCorrectIndex = 0,
            checkExplanation = "Divide total cost by quantity: 24 / 4 = 6 dollars per liter.",
            standardBadge = MathTier.GRADE_6_CCSSM.standardBadge,
            standardTopics = MathTier.GRADE_6_CCSSM.topics
        ),
        MathTier.GRADE_7_CCSSM to InteractiveLesson(
            id = "lesson_tier_2",
            tier = MathTier.GRADE_7_CCSSM,
            title = "Proportionality, 2-Step Equations & Circles",
            subtitle = "CCSSM Grade 7: Constant k = y/x, signed rationals, circle area & chance",
            intuition = "Proportional quantities scale by a constant k (y = kx). On a circle of radius r, circumference scales linearly with r (2πr) while area scales quadratically (πr²).",
            keyFormula = "y = k·x   |   C = 2πr,  A = πr²",
            engineeringNote = "Retail markups, scale blueprints, pipe cross-sections, and sampling audits use Grade 7 proportionality.",
            visualType = LessonVisualType.GEOMETRY_CIRCLE,
            param1 = ParameterSpec(label = "Radius (r)", min = 1.0f, max = 2.8f, defaultValue = 2.0f),
            param2 = ParameterSpec(label = "Sector Angle", min = 30f, max = 300f, defaultValue = 90f, unit = "°"),
            workedExample = WorkedExample(
                problem = "Solve 4x − 7 = 21 for x.",
                steps = listOf(
                    "Add 7 to both sides: 4x = 28.",
                    "Divide by 4: x = 28 / 4 = 7."
                ),
                conclusion = "x = 7"
            ),
            checkQuestion = "A circle has radius r = 5 cm. What is its exact area in terms of π?",
            checkOptions = listOf("25π cm²", "10π cm²", "5π cm²", "50π cm²"),
            checkCorrectIndex = 0,
            checkExplanation = "Area A = πr² = π(5²) = 25π cm².",
            standardBadge = MathTier.GRADE_7_CCSSM.standardBadge,
            standardTopics = MathTier.GRADE_7_CCSSM.topics
        ),
        MathTier.GRADE_8_CCSSM to InteractiveLesson(
            id = "lesson_tier_3",
            tier = MathTier.GRADE_8_CCSSM,
            title = "Linear Functions, 2×2 Systems & Pythagoras",
            subtitle = "CCSSM Grade 8: Intersecting lines, integer exponents, right triangles & trend lines",
            intuition = "A 2×2 linear system compares two lines on the plane. Unless their slopes match (parallel), they cross at one exact equilibrium (x*, y*) that satisfies both constraints simultaneously.",
            keyFormula = "y = m₁x + b₁  ∩  y = m₂x + b₂   |   a² + b² = c²",
            engineeringNote = "Cloud break-even pricing, circuit node analysis, and Pythagorean cable spans rely on Grade 8 math.",
            visualType = LessonVisualType.SYSTEM_INTERSECT,
            param1 = ParameterSpec(label = "Line 1 Slope (m₁)", min = -2.5f, max = 2.5f, defaultValue = 1.2f),
            param2 = ParameterSpec(label = "Line 2 Slope (m₂)", min = -2.5f, max = 2.5f, defaultValue = -0.8f),
            workedExample = WorkedExample(
                problem = "Find the intersection of y = 2x − 1 and y = −x + 5.",
                steps = listOf(
                    "Equate y-expressions: 2x − 1 = −x + 5 ⇒ 3x = 6 ⇒ x = 2.",
                    "Substitute back: y = 2(2) − 1 = 3."
                ),
                conclusion = "Intersection point (2, 3)"
            ),
            checkQuestion = "When do two lines y = m₁x + b₁ and y = m₂x + b₂ (with b₁ ≠ b₂) have NO solution?",
            checkOptions = listOf(
                "When m₁ = m₂ (parallel slopes)",
                "When m₁ = −m₂",
                "When b₁ + b₂ = 0",
                "When m₁ · m₂ = −1"
            ),
            checkCorrectIndex = 0,
            checkExplanation = "Equal slopes with distinct y-intercepts produce parallel lines that never intersect.",
            standardBadge = MathTier.GRADE_8_CCSSM.standardBadge,
            standardTopics = MathTier.GRADE_8_CCSSM.topics
        ),
        MathTier.GRADE_9_HS to InteractiveLesson(
            id = "lesson_tier_4_ccssm",
            tier = MathTier.GRADE_9_HS,
            title = "Algebra I: Quadratics, Exponentials & Residuals",
            subtitle = "CCSSM Traditional Grade 9: Parabola vertex symmetry, factoring & S-ID statistics",
            intuition = "Every quadratic y = a(x − h)² + k is symmetric about x = h. Factoring finds its x-intercepts, while exponential models b^x grow by constant percentage multipliers rather than constant differences.",
            keyFormula = "x = [−b ± √(b² − 4ac)] / (2a)   |   h = −b / (2a)",
            engineeringNote = "Projectile height trajectories, solar panel sizing, and profit optimization start in Algebra I.",
            visualType = LessonVisualType.PARABOLA_VERTEX,
            param1 = ParameterSpec(label = "Curvature (a)", min = -2f, max = 2f, defaultValue = 0.8f),
            param2 = ParameterSpec(label = "Vertex Shift (h)", min = -3f, max = 3f, defaultValue = 1f),
            workedExample = WorkedExample(
                problem = "Find the vertex and roots of f(x) = x² − 6x + 5.",
                steps = listOf(
                    "Axis of symmetry h = −(−6)/(2·1) = 3, k = f(3) = 9 − 18 + 5 = −4.",
                    "Factor (x − 1)(x − 5) = 0 to get roots x = 1, 5."
                ),
                conclusion = "Vertex (3, −4), roots x = 1 and x = 5"
            ),
            checkQuestion = "For y = 2(x − 3)² − 8, what are the coordinates of the vertex?",
            checkOptions = listOf("(3, −8)", "(−3, −8)", "(3, 8)", "(2, −8)"),
            checkCorrectIndex = 0,
            checkExplanation = "In vertex form y = a(x − h)² + k, the vertex is directly (h, k) = (3, −8).",
            standardBadge = MathTier.GRADE_9_HS.standardBadge,
            standardTopics = MathTier.GRADE_9_HS.topics
        ),
        MathTier.GRADE_10_HS to InteractiveLesson(
            id = "lesson_tier_5_ccssm",
            tier = MathTier.GRADE_10_HS,
            title = "Geometry: Congruence, Trig Ratios & Circles",
            subtitle = "CCSSM Traditional Grade 10: Right-triangle trig, arcs/sectors, coordinate circles & 3D solids",
            intuition = "Similar right triangles preserve side ratios sin θ, cos θ, tan θ regardless of size. In the coordinate plane, a circle of radius r centered at (h, k) obeys Pythagoras: (x − h)² + (y − k)² = r².",
            keyFormula = "sin²θ + cos²θ = 1   |   (x − h)² + (y − k)² = r²",
            engineeringNote = "CAD blueprints, radar sector coverage, crane geometry, and 3D tank density modeling use Geometry.",
            visualType = LessonVisualType.GEOMETRY_CIRCLE,
            param1 = ParameterSpec(label = "Radius (r)", min = 1.0f, max = 2.8f, defaultValue = 2.2f),
            param2 = ParameterSpec(label = "Arc Angle (θ)", min = 30f, max = 300f, defaultValue = 120f, unit = "°"),
            workedExample = WorkedExample(
                problem = "A sector of radius 6 cm spans 60°. Find its area.",
                steps = listOf(
                    "Compute fraction of full circle: 60° / 360° = 1/6.",
                    "Multiply by full circle area π(6²) = 36π ⇒ 36π / 6 = 6π."
                ),
                conclusion = "Sector area = 6π cm²"
            ),
            checkQuestion = "In a right triangle with hypotenuse 13 and opposite leg 5, what is cos(θ)?",
            checkOptions = listOf("12/13", "5/13", "5/12", "13/12"),
            checkCorrectIndex = 0,
            checkExplanation = "Adjacent leg = √(13² − 5²) = √144 = 12, so cos(θ) = 12/13.",
            standardBadge = MathTier.GRADE_10_HS.standardBadge,
            standardTopics = MathTier.GRADE_10_HS.topics
        ),
        MathTier.GRADE_11_HS to InteractiveLesson(
            id = "lesson_tier_6_ccssm",
            tier = MathTier.GRADE_11_HS,
            title = "Algebra II: Complex Numbers, Logs & Unit-Circle Trig",
            subtitle = "CCSSM Traditional Grade 11: Polynomial remainder theorem, logarithms, waves & normal z-scores",
            intuition = "Logarithms invert exponential scaling (log_b(b^k) = k), while sinusoidal waves A sin(ωx) wrap circular rotation onto periodic waveforms. Complex conjugates a ± bi complete polynomial roots.",
            keyFormula = "y(x) = A · sin(ωx)   |   log_b(x) = y ⇔ b^y = x",
            engineeringNote = "AC impedance (Z = R + jX), decibel gain scales, and statistical z-score quality control live in Algebra II.",
            visualType = LessonVisualType.TRIG_WAVE,
            param1 = ParameterSpec(label = "Amplitude (A)", min = 0.4f, max = 2.5f, defaultValue = 1.4f),
            param2 = ParameterSpec(label = "Frequency (ω)", min = 0.5f, max = 4f, defaultValue = 1.8f),
            workedExample = WorkedExample(
                problem = "Solve log₂(8x) = 6 for x.",
                steps = listOf(
                    "Rewrite in exponential form: 8x = 2⁶ = 64.",
                    "Divide by 8: x = 64 / 8 = 8."
                ),
                conclusion = "x = 8"
            ),
            checkQuestion = "What is the remainder when P(x) = x² + 3x − 4 is divided by (x − 2)?",
            checkOptions = listOf("6", "−4", "0", "10"),
            checkCorrectIndex = 0,
            checkExplanation = "By the Remainder Theorem, remainder = P(2) = 2² + 3(2) − 4 = 4 + 6 − 4 = 6.",
            standardBadge = MathTier.GRADE_11_HS.standardBadge,
            standardTopics = MathTier.GRADE_11_HS.topics
        )
    )

    private val ibHighLessons: Map<MathTier, InteractiveLesson> = mapOf(
        MathTier.GRADE_9_HS to InteractiveLesson(
            id = "lesson_tier_4_ib",
            tier = MathTier.GRADE_9_HS,
            title = "IB MYP 4–5: Number, Sequences & Quadratics",
            subtitle = "IB Track Grade 9: Standard form, compound growth, simultaneous equations & coordinate geometry",
            intuition = "IB MYP links algebraic quadratics and sequences directly to financial compounding and coordinate modeling. Compound interest scales geometrically via P(1 + r)^n, while parabolic vertices locate optimal turning points.",
            keyFormula = "A = P(1 + r)ⁿ   |   u_n = u₁ + (n − 1)d",
            engineeringNote = "Financial compounding, drone coordinate links, and stepped telemetry sequences build IB MYP fluency.",
            visualType = LessonVisualType.PARABOLA_VERTEX,
            param1 = ParameterSpec(label = "Curvature (a)", min = -2f, max = 2f, defaultValue = 0.8f),
            param2 = ParameterSpec(label = "Vertex Shift (h)", min = -3f, max = 3f, defaultValue = 1f),
            workedExample = WorkedExample(
                problem = "Find the 10th term of arithmetic sequence 5, 9, 13, ...",
                steps = listOf(
                    "Identify first term u₁ = 5 and common difference d = 4.",
                    "Compute u₁₀ = 5 + (10 − 1)(4) = 5 + 36 = 41."
                ),
                conclusion = "u₁₀ = 41"
            ),
            checkQuestion = "An account invests 500 dollars at 10% compounded annually for 2 years. What is the balance?",
            checkOptions = listOf("605 dollars", "600 dollars", "550 dollars", "610 dollars"),
            checkCorrectIndex = 0,
            checkExplanation = "500 × (1.10)² = 500 × 1.21 = 605 dollars.",
            standardBadge = MathTier.GRADE_9_HS.displayStandardBadge(HighSchoolTrack.IB_MATHEMATICS),
            standardTopics = MathTier.GRADE_9_HS.standardTopics(HighSchoolTrack.IB_MATHEMATICS)
        ),
        MathTier.GRADE_10_HS to InteractiveLesson(
            id = "lesson_tier_5_ib",
            tier = MathTier.GRADE_10_HS,
            title = "IB DP Core: Functions, Sine/Cosine Rules & Vectors",
            subtitle = "IB Track Grade 10: Composite/inverse functions, radian sectors, 2D/3D vectors & correlation",
            intuition = "Functions compose step-by-step pipelines f(g(x)), while radians link arc length s = rθ linearly to radius. Vectors carry both magnitude and direction, measuring work via dot product a·b = |a||b|cos θ.",
            keyFormula = "s = rθ   |   a · b = a₁b₁ + a₂b₂   |   a/sin A = b/sin B",
            engineeringNote = "Signal pipelines, harbour navigation arcs, force work dot products, and Voronoi nearest-site cells use IB Core.",
            visualType = LessonVisualType.TRIG_WAVE,
            param1 = ParameterSpec(label = "Amplitude (A)", min = 0.4f, max = 2.5f, defaultValue = 1.3f),
            param2 = ParameterSpec(label = "Angular Freq (ω)", min = 0.5f, max = 4f, defaultValue = 1.6f),
            workedExample = WorkedExample(
                problem = "Given f(x) = 3x − 2 and g(x) = x + 4, evaluate f(g(2)).",
                steps = listOf(
                    "Compute inner function: g(2) = 2 + 4 = 6.",
                    "Apply outer function: f(6) = 3(6) − 2 = 16."
                ),
                conclusion = "f(g(2)) = 16"
            ),
            checkQuestion = "What is the dot product of vectors u = ⟨3, 4⟩ and v = ⟨2, −1⟩?",
            checkOptions = listOf("2", "10", "−2", "5"),
            checkCorrectIndex = 0,
            checkExplanation = "u · v = 3(2) + 4(−1) = 6 − 4 = 2.",
            standardBadge = MathTier.GRADE_10_HS.displayStandardBadge(HighSchoolTrack.IB_MATHEMATICS),
            standardTopics = MathTier.GRADE_10_HS.standardTopics(HighSchoolTrack.IB_MATHEMATICS)
        ),
        MathTier.GRADE_11_HS to InteractiveLesson(
            id = "lesson_tier_6_ib",
            tier = MathTier.GRADE_11_HS,
            title = "IB DP AA: Series, Binomial, Bayes & Intro Calculus",
            subtitle = "IB Track Grade 11: Limits, chain-rule derivatives, definite integrals & Argand complex form",
            intuition = "As the secant step Δx shrinks toward zero, average slope becomes the instantaneous derivative f'(x). Definite integrals reverse differentiation to sum area under curves, bridging IB Analysis & Approaches straight into Further Math.",
            keyFormula = "lim_{Δx→0} [f(x + Δx) − f(x)] / Δx   |   ∫_a^b f(x)dx = F(b) − F(a)",
            engineeringNote = "Binomial risk expansions, Bayes posterior alerts, instantaneous velocity, and energy integrals power IB DP AA.",
            visualType = LessonVisualType.LIMIT_SECANT,
            param1 = ParameterSpec(label = "Anchor x₀", min = -1.5f, max = 2f, defaultValue = 0.8f),
            param2 = ParameterSpec(label = "Step Δx", min = 0.05f, max = 2f, defaultValue = 1.2f),
            workedExample = WorkedExample(
                problem = "Evaluate lim_{x→2} (x² − 4) / (x − 2).",
                steps = listOf(
                    "Factor numerator: x² − 4 = (x − 2)(x + 2).",
                    "Cancel (x − 2) for x ≠ 2 and substitute x = 2: 2 + 2 = 4."
                ),
                conclusion = "Limit = 4"
            ),
            checkQuestion = "What is the exact value of ∫₀³ 2x dx?",
            checkOptions = listOf("9", "6", "3", "18"),
            checkCorrectIndex = 0,
            checkExplanation = "Antiderivative of 2x is x². Evaluating [x²]₀³ = 3² − 0² = 9.",
            standardBadge = MathTier.GRADE_11_HS.displayStandardBadge(HighSchoolTrack.IB_MATHEMATICS),
            standardTopics = MathTier.GRADE_11_HS.standardTopics(HighSchoolTrack.IB_MATHEMATICS)
        )
    )

    val lessonsByTier: Map<MathTier, InteractiveLesson> =
        (middleAndCcssmHighLessons.mapValues { (_, lesson) ->
            lesson.copy(
                standardLessons = StandardMiniLessonsSchool.forLessonId(lesson.id),
                theorySpec = GradePedagogySchool.forLessonId(lesson.id)
            )
        }) + LessonCatalogExtended.furtherAndUniversityLessons

    private val ibHighLessonsWithStandards: Map<MathTier, InteractiveLesson> =
        ibHighLessons.mapValues { (_, lesson) ->
            lesson.copy(
                standardLessons = StandardMiniLessonsSchool.forLessonId(lesson.id),
                theorySpec = GradePedagogySchool.forLessonId(lesson.id)
            )
        }

    fun lessonForTier(
        tier: MathTier,
        track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL
    ): InteractiveLesson {
        if (track == HighSchoolTrack.IB_MATHEMATICS && ibHighLessonsWithStandards.containsKey(tier)) {
            return ibHighLessonsWithStandards.getValue(tier)
        }
        return lessonsByTier.getValue(tier)
    }

    fun allModuleEntries(): List<Pair<HighSchoolTrack, InteractiveLesson>> =
        lessonsByTier.values.map { HighSchoolTrack.CCSSM_TRADITIONAL to it } +
            ibHighLessonsWithStandards.values.map { HighSchoolTrack.IB_MATHEMATICS to it }
}
