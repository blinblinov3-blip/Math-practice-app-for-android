package com.example.domain.curriculum

import com.example.domain.model.StandardMiniLesson
import com.example.domain.model.WorkedExample

internal object StandardMiniLessonsSchool {

    private val allChecksByCode: Map<String, StandardCheckTriplet> =
        StandardChecksMiddle.byCode + StandardChecksHighSchool.byCode

    private fun miniLesson(
        standardCode: String,
        title: String,
        summary: String,
        keyFormula: String,
        miniExample: WorkedExample,
        realWorldApplication: String
    ): StandardMiniLesson {
        val triplet = allChecksByCode.getValue(standardCode)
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
        "lesson_tier_1" to listOf(
            miniLesson(
                standardCode = "6.RP",
                title = "Ratios, Unit Rates & Percent Reasoning",
                summary = "A ratio compares two quantities multiplicatively; dividing both parts by the second quantity yields a unit rate per 1 unit. Percents express ratios per 100, letting you scale parts and wholes cleanly.",
                keyFormula = "Unit Rate = a / b   |   Part = (Percent / 100) × Whole",
                miniExample = WorkedExample(
                    problem = "A cyclist rides 36 km in 3 hours. Find the distance covered in 5 hours at the same unit rate.",
                    steps = listOf(
                        "Compute unit speed: 36 / 3 = 12 km/h.",
                        "Multiply by 5 hours: 12 × 5 = 60 km."
                    ),
                    conclusion = "60 km"
                ),
                realWorldApplication = "Grocery unit-pricing tags ($/oz), fuel-efficiency comparisons (km/L or mpg), concrete mix ratios, and sales-tax or tip calculations all depend on converting raw quantities into unit rates and percentages."
            ),
            miniLesson(
                standardCode = "6.NS",
                title = "Fraction Division, GCF/LCM & Signed Numbers",
                summary = "Dividing by a fraction multiplies by its reciprocal because asking how many copies of c/d fit into a/b reverses fraction multiplication. Signed integers place opposites symmetrically around zero on the number line.",
                keyFormula = "(a / b) ÷ (c / d) = (a / b) × (d / c)",
                miniExample = WorkedExample(
                    problem = "Evaluate (3/4) ÷ (3/8).",
                    steps = listOf(
                        "Multiply by the reciprocal of 3/8, which is 8/3.",
                        "Simplify: (3 × 8) / (4 × 3) = 24 / 12 = 2."
                    ),
                    conclusion = "2"
                ),
                realWorldApplication = "Machinists cutting 3/8-inch spacers from 3/4-yard stock, transit dispatchers scheduling overlapping bus routes via LCM, and elevation or bank-ledger tracking above and below zero rely directly on rational division and signed integers."
            ),
            miniLesson(
                standardCode = "6.EE",
                title = "Equivalent Expressions & One-Step Equations",
                summary = "Variables stand for unknown or varying numbers, and the distributive property a(b + c) = ab + ac generates equivalent expressions. One-step equations isolate the variable using inverse operations on both sides.",
                keyFormula = "a(b + c) = ab + ac   |   x + p = q ⇒ x = q − p",
                miniExample = WorkedExample(
                    problem = "Solve x − 9 = 14.",
                    steps = listOf(
                        "Apply the inverse operation (add 9 to both sides).",
                        "x = 14 + 9 = 23."
                    ),
                    conclusion = "x = 23"
                ),
                realWorldApplication = "Spreadsheet billing formulas, cloud compute usage meters, and inventory reorder equations express unknown quantities as variables so any change in cost or stock automatically balances."
            ),
            miniLesson(
                standardCode = "6.G",
                title = "Polygon Area, Nets, Surface Area & Volume",
                summary = "Triangles occupy half the area of a matching parallelogram, and complex polygons decompose into rectangles and triangles. Right rectangular prism volume counts unit cubes across length × width × height.",
                keyFormula = "A_tri = ½ b·h   |   V_prism = l · w · h",
                miniExample = WorkedExample(
                    problem = "Find the volume of a box measuring 5 cm × 3 cm × 4 cm.",
                    steps = listOf(
                        "Compute base area: 5 × 3 = 15 cm².",
                        "Multiply by height 4: 15 × 4 = 60 cm³."
                    ),
                    conclusion = "60 cm³"
                ),
                realWorldApplication = "Packaging engineers use 2D cardboard nets to minimize corrugated waste (surface area) while shipping logistics teams maximize freight container capacity (rectangular volume)."
            ),
            miniLesson(
                standardCode = "6.SP",
                title = "Mean, Median, IQR & Statistical Variability",
                summary = "Center summarizes a dataset using the arithmetic mean (balance point) or median (middle value), while spread measures how tightly values cluster. Interquartile range (IQR = Q₃ − Q₁) captures the middle 50% without distortion from outliers.",
                keyFormula = "Mean = (∑ x_i) / n   |   IQR = Q₃ − Q₁",
                miniExample = WorkedExample(
                    problem = "Find the median and mean of {4, 6, 8, 10, 12}.",
                    steps = listOf(
                        "The ordered middle value is 8 (median = 8).",
                        "Sum = 4 + 6 + 8 + 10 + 12 = 40; divide by 5 to get mean = 8."
                    ),
                    conclusion = "Mean = 8, Median = 8"
                ),
                realWorldApplication = "Real-estate analysts and salary benchmarks report median and IQR instead of raw averages so a few extreme outliers do not distort typical neighborhood prices or pay."
            )
        ),
        "lesson_tier_2" to listOf(
            miniLesson(
                standardCode = "7.RP",
                title = "Proportional Constants, Markups & Scale Factors",
                summary = "Two quantities are proportional if their ratio y/x stays fixed at constant k, producing y = kx passing through (0, 0). Markups, discounts, and blueprint scales apply multiplicative factors (1 ± r).",
                keyFormula = "k = y / x   |   y = k·x   |   New = Original · (1 ± r)",
                miniExample = WorkedExample(
                    problem = "A $60 jacket is marked down by 20%. Find the sale price.",
                    steps = listOf(
                        "Compute multiplier: 1 − 0.20 = 0.80.",
                        "Multiply: 60 × 0.80 = 48."
                    ),
                    conclusion = "$48"
                ),
                realWorldApplication = "Architectural scale drawings, retail seasonal markdowns, currency exchange conversions, and chemical batch scaling rely on constant proportionality factors."
            ),
            miniLesson(
                standardCode = "7.NS",
                title = "Signed Rational Fractions & Decimal Operations",
                summary = "Subtracting a signed rational adds its opposite, while multiplying or dividing two negatives yields a positive result. Converting fractions to decimals reveals terminating or repeating patterns.",
                keyFormula = "a − (−b) = a + b   |   (−a)(−b) = +ab",
                miniExample = WorkedExample(
                    problem = "Evaluate −2.5 − (−4.0) + (−1.2).",
                    steps = listOf(
                        "Rewrite subtraction of a negative: −2.5 + 4.0 = 1.5.",
                        "Add −1.2: 1.5 − 1.2 = 0.3."
                    ),
                    conclusion = "0.3"
                ),
                realWorldApplication = "Cryogenic thermal drops, aviation altitude adjustments, and net portfolio gain/loss ledgers combine signed fractions and decimals to compute exact net change."
            ),
            miniLesson(
                standardCode = "7.EE",
                title = "Two-Step Equations & Linear Inequalities",
                summary = "Solving px + q = r undoes addition/subtraction before undoing multiplication/division. For inequalities, multiplying or dividing both sides by a negative number reverses the inequality sign.",
                keyFormula = "px + q = r ⇒ x = (r − q)/p   |   −ax > b ⇒ x < −b/a",
                miniExample = WorkedExample(
                    problem = "Solve −3x + 5 < 17.",
                    steps = listOf(
                        "Subtract 5 from both sides: −3x < 12.",
                        "Divide by −3 and flip inequality sign: x > −4."
                    ),
                    conclusion = "x > −4"
                ),
                realWorldApplication = "Sensor alert thresholds, rideshare fare calculators (base fee + per-mile rate), and budget caps translate real limits into two-step equations and inequalities."
            ),
            miniLesson(
                standardCode = "7.G",
                title = "Angle Relationships, Circle Area & Prism Volume",
                summary = "Supplementary angles sum to 180°, complementary angles sum to 90°, and vertical angles are congruent. Circles scale circumference by 2πr and area by πr², while prisms satisfy V = B·h.",
                keyFormula = "C = πd = 2πr   |   A = πr²   |   V = B·h",
                miniExample = WorkedExample(
                    problem = "A circular plate has diameter 12 cm. Find its area in terms of π.",
                    steps = listOf(
                        "Radius r = 12 / 2 = 6 cm.",
                        "Area A = π(6²) = 36π cm²."
                    ),
                    conclusion = "36π cm²"
                ),
                realWorldApplication = "Civil engineers calculate circular pipe cross-sectional flow area (πr²) and cylindrical tank capacity, while truss designers balance supplementary and vertical joint angles."
            ),
            miniLesson(
                standardCode = "7.SP",
                title = "Random Sampling & Compound Probability",
                summary = "Unbiased random samples let us generalize proportions to a full population. Independent compound events multiply individual probabilities to find joint likelihood across tree diagrams or tables.",
                keyFormula = "P(A and B) = P(A) · P(B) for independent events",
                miniExample = WorkedExample(
                    problem = "A fair coin is flipped and a fair 6-sided die is rolled. Find P(Heads and 4).",
                    steps = listOf(
                        "P(Heads) = 1/2 and P(4) = 1/6.",
                        "Multiply independent probabilities: (1/2)(1/6) = 1/12."
                    ),
                    conclusion = "1/12"
                ),
                realWorldApplication = "Factory quality-control inspectors sample random batches to estimate defect rates, and reliability engineers multiply independent component failure probabilities to size backup hardware."
            )
        ),
        "lesson_tier_3" to listOf(
            miniLesson(
                standardCode = "8.NS",
                title = "Irrational Numbers & Radical Approximations",
                summary = "Irrational numbers like √2 or π cannot be written as terminating or repeating decimals. Bounding a non-perfect square between consecutive perfect squares estimates its decimal value accurately.",
                keyFormula = "a² < n < (a + 1)²  ⇒  a < √n < a + 1",
                miniExample = WorkedExample(
                    problem = "Estimate √52 to the nearest integer.",
                    steps = listOf(
                        "Bracket 52 between perfect squares 49 = 7² and 64 = 8².",
                        "Since 52 is much closer to 49 than 64, √52 ≈ 7.2 ≈ 7."
                    ),
                    conclusion = "7 < √52 < 8 (nearest integer: 7)"
                ),
                realWorldApplication = "Carpenters checking diagonal squareness, audio engineers reading RMS signal voltage, and navigators estimating diagonal distances quickly bound square roots without a calculator."
            ),
            miniLesson(
                standardCode = "8.EE",
                title = "Exponents, Slope & 2×2 Linear Systems",
                summary = "Integer exponent laws combine powers via addition (a^m · a^n = a^(m+n)) and subtraction. Slope measures rise over run, while 2×2 systems locate where two linear equations share an (x, y) solution.",
                keyFormula = "a^m · a^n = a^(m+n)   |   m = (y₂ − y₁)/(x₂ − x₁)",
                miniExample = WorkedExample(
                    problem = "Simplify (2³ · 2⁴) / 2².",
                    steps = listOf(
                        "Add exponents in numerator: 2^(3+4) = 2⁷.",
                        "Subtract denominator exponent: 2^(7−2) = 2⁵ = 32."
                    ),
                    conclusion = "2⁵ = 32"
                ),
                realWorldApplication = "Cloud cost analysts solve 2×2 systems for break-even server pricing, and semiconductor engineers track transistor counts and nanometer feature sizes using scientific notation and integer exponents."
            ),
            miniLesson(
                standardCode = "8.F",
                title = "Linear vs. Nonlinear Functions & Rate Modeling",
                summary = "A function assigns exactly one output y to each input x. Linear functions have a constant rate of change m in y = mx + b, whereas nonlinear functions like y = x² change slope from interval to interval.",
                keyFormula = "y = m·x + b  (constant Δy / Δx)",
                miniExample = WorkedExample(
                    problem = "A battery starts at 20% and charges at 15% per hour. Write its linear charge function.",
                    steps = listOf(
                        "Initial value (y-intercept) b = 20.",
                        "Rate of change (slope) m = 15 ⇒ C(t) = 15t + 20."
                    ),
                    conclusion = "C(t) = 15t + 20"
                ),
                realWorldApplication = "EV battery charging curves, water-tank fill rates, and wind-tunnel calibration lines compare constant-rate linear models against accelerating nonlinear physical responses."
            ),
            miniLesson(
                standardCode = "8.G",
                title = "Congruence, Pythagorean Theorem & Cylinders/Cones/Spheres",
                summary = "Rigid motions preserve side lengths and angles (congruence), while right triangles obey a² + b² = c². Curved 3D volumes relate closely: a cone has 1/3 the volume of a matching cylinder.",
                keyFormula = "a² + b² = c²   |   V_cyl = πr²h,  V_cone = ⅓πr²h,  V_sphere = ⁴⁄₃πr³",
                miniExample = WorkedExample(
                    problem = "A right triangle has legs 6 cm and 8 cm. Find the hypotenuse.",
                    steps = listOf(
                        "Square and add legs: 6² + 8² = 36 + 64 = 100.",
                        "Take positive root: c = √100 = 10 cm."
                    ),
                    conclusion = "c = 10 cm"
                ),
                realWorldApplication = "Telecom tower guy-wire lengths use the Pythagorean theorem, while grain silos, conical hoppers, and spherical pressure vessels require cylinder, cone, and sphere volume formulas."
            ),
            miniLesson(
                standardCode = "8.SP",
                title = "Bivariate Scatter Plots, Trend Lines & Two-Way Tables",
                summary = "Scatter plots reveal positive, negative, or zero association between paired variables, and a linear line of best fit summarizes the trend. Two-way frequency tables compare categorical counts across subgroups.",
                keyFormula = "ŷ = m·x + b   |   Relative Freq = Cell Count / Row or Grand Total",
                miniExample = WorkedExample(
                    problem = "A trend line for study hours x vs. quiz score y is ŷ = 6x + 52. Predict the score for 5 hours.",
                    steps = listOf(
                        "Substitute x = 5 into the trend model.",
                        "ŷ = 6(5) + 52 = 30 + 52 = 82."
                    ),
                    conclusion = "Predicted score = 82"
                ),
                realWorldApplication = "Energy utilities correlate outdoor temperature against grid demand on scatter plots to forecast peak load, and public health teams inspect two-way tables to compare outcomes across groups."
            )
        ),
        "lesson_tier_4_ccssm" to listOf(
            miniLesson(
                standardCode = "HSA-SSE",
                title = "Expression Structure & Polynomial Factoring",
                summary = "Seeing structure inside algebraic expressions turns polynomials into products of simpler factors. Difference of squares (a² − b²) and quadratic trinomials factor cleanly to expose zeros.",
                keyFormula = "a² − b² = (a − b)(a + b)   |   x² + (p+q)x + pq = (x+p)(x+q)",
                miniExample = WorkedExample(
                    problem = "Factor x² − 5x − 14 completely.",
                    steps = listOf(
                        "Find two integers multiplying to −14 and summing to −5: −7 and +2.",
                        "Write as binomial product: (x − 7)(x + 2)."
                    ),
                    conclusion = "(x − 7)(x + 2)"
                ),
                realWorldApplication = "E-commerce revenue models and drone altitude curves rewrite expanded quadratics into factored or vertex form to read break-even prices and maximum apogee directly."
            ),
            miniLesson(
                standardCode = "HSA-REI",
                title = "Systems of Equations & Quadratic Roots",
                summary = "Elimination and substitution solve linear systems algebraically, while factoring, completing the square, or the quadratic formula finds all real roots where ax² + bx + c = 0. The discriminant Δ = b² − 4ac tells how many real roots exist.",
                keyFormula = "x = [−b ± √(b² − 4ac)] / (2a)   |   Δ = b² − 4ac",
                miniExample = WorkedExample(
                    problem = "Determine the number of real roots of 2x² − 4x + 5 = 0.",
                    steps = listOf(
                        "Compute discriminant Δ = (−4)² − 4(2)(5) = 16 − 40 = −24.",
                        "Since Δ < 0, there are zero real roots."
                    ),
                    conclusion = "0 real roots (Δ = −24 < 0)"
                ),
                realWorldApplication = "Photovoltaic array sizing and flight-path clearance checks solve quadratic equations and inspect discriminants to determine whether a trajectory meets a target height."
            ),
            miniLesson(
                standardCode = "HSF-LE",
                title = "Linear, Quadratic & Exponential Growth Models",
                summary = "Linear models add a constant amount per step, whereas exponential models y = a·b^x multiply by a constant growth factor b per step. Exponential growth eventually outpaces any polynomial.",
                keyFormula = "Linear: f(x) = mx + b   |   Exponential: f(x) = a · b^x",
                miniExample = WorkedExample(
                    problem = "A culture starts at 200 cells and triples every hour. Write N(t) and find N(3).",
                    steps = listOf(
                        "Initial value a = 200 and growth factor b = 3: N(t) = 200 · 3^t.",
                        "Evaluate at t = 3: 200 × 27 = 5,400 cells."
                    ),
                    conclusion = "5,400 cells"
                ),
                realWorldApplication = "Compound savings growth, battery degradation, viral traffic surges, and radioactive tracer decay distinguish linear wear from exponential growth or decay."
            ),
            miniLesson(
                standardCode = "HSS-ID",
                title = "Residuals, Standard Deviation & Data Distributions",
                summary = "Residuals e = y − ŷ measure vertical errors between observed data and a regression model; random scatter around zero confirms a good linear fit. Standard deviation σ quantifies typical distance from the mean.",
                keyFormula = "Residual = y_observed − ŷ_predicted",
                miniExample = WorkedExample(
                    problem = "A regression line predicts ŷ = 42 when the observed value is y = 47. Find the residual.",
                    steps = listOf(
                        "Subtract predicted from observed: e = 47 − 42.",
                        "Positive residual +5 means the actual point lies 5 units above the line."
                    ),
                    conclusion = "Residual = +5"
                ),
                realWorldApplication = "Machine-learning diagnostics inspect residual plots to detect model bias, while sensor calibration labs monitor standard deviation to certify instrument precision."
            )
        ),
        "lesson_tier_4_ib" to listOf(
            miniLesson(
                standardCode = "IB-NUM",
                title = "Scientific Notation, Surds & Compound Interest",
                summary = "Standard form a × 10^k (1 ≤ a < 10) streamlines very large and tiny measurements, while surds keep radical answers exact. Compound interest scales capital geometrically over n compounding periods.",
                keyFormula = "a × 10^k  (1 ≤ a < 10)   |   FV = PV (1 + r / (100k))^(kn)",
                miniExample = WorkedExample(
                    problem = "Simplify √50 + √18 as a single surd.",
                    steps = listOf(
                        "Factor perfect squares: √50 = 5√2 and √18 = 3√2.",
                        "Combine like surds: 5√2 + 3√2 = 8√2."
                    ),
                    conclusion = "8√2"
                ),
                realWorldApplication = "Treasury reserve compounding, astrophysical distances in scientific notation, and exact acoustic wavelength ratios in surd form rely on exact scaling without premature rounding."
            ),
            miniLesson(
                standardCode = "IB-ALG",
                title = "Simultaneous Equations, Quadratics & Sequences",
                summary = "IB MYP connects arithmetic (common difference d) and geometric (common ratio r) sequences with simultaneous systems and quadratic turning points.",
                keyFormula = "u_n = u₁ + (n−1)d   |   g_n = g₁ · r^(n−1)",
                miniExample = WorkedExample(
                    problem = "Find the 5th term of geometric sequence 3, 6, 12, ...",
                    steps = listOf(
                        "Identify g₁ = 3 and common ratio r = 6 / 3 = 2.",
                        "Compute g₅ = 3 · 2⁴ = 3 × 16 = 48."
                    ),
                    conclusion = "g₅ = 48"
                ),
                realWorldApplication = "Loan amortization schedules, stepped sensor polling intervals, and tiered manufacturing output targets model periodic changes with arithmetic and geometric sequences."
            ),
            miniLesson(
                standardCode = "IB-GEO",
                title = "Coordinate Distance, Midpoint & Right-Triangle Trig",
                summary = "Coordinate geometry combines midpoint averaging and Pythagorean distance, while SOH-CAH-TOA ratios solve unknown lengths and elevation angles in right triangles.",
                keyFormula = "d = √[(x₂−x₁)² + (y₂−y₁)²]   |   M = ((x₁+x₂)/2, (y₁+y₂)/2)",
                miniExample = WorkedExample(
                    problem = "Find the distance between A(1, 2) and B(4, 6).",
                    steps = listOf(
                        "Compute differences: Δx = 3, Δy = 4.",
                        "d = √(3² + 4²) = √25 = 5."
                    ),
                    conclusion = "d = 5"
                ),
                realWorldApplication = "Drone relay links compute line-of-sight range via 2D coordinate distance, and land surveyors measure building heights from ground baseline angles using tangent ratios."
            ),
            miniLesson(
                standardCode = "IB-STAT",
                title = "Grouped Mean, Box Plots & Experimental Probability",
                summary = "Grouped frequency tables estimate the mean using class midpoints, while box-and-whisker plots display the 5-number summary (min, Q₁, median, Q₃, max). Relative frequency estimates empirical probability.",
                keyFormula = "x̄ ≈ ∑(f_i · m_i) / ∑f_i   |   P_exp(E) = count(E) / N",
                miniExample = WorkedExample(
                    problem = "A spinner lands on red 18 times in 60 trials. Estimate P(red).",
                    steps = listOf(
                        "Divide favorable trials by total trials: 18 / 60.",
                        "Simplify fraction: 18 / 60 = 3 / 10 = 0.30."
                    ),
                    conclusion = "P(red) ≈ 0.30"
                ),
                realWorldApplication = "Network latency telemetry aggregates packet timings into histogram bins to estimate mean response time, and box plots flag server tail-latency spikes."
            )
        ),
        "lesson_tier_5_ccssm" to listOf(
            miniLesson(
                standardCode = "HSG-CO",
                title = "Rigid Transformations, Parallel Lines & Congruence",
                summary = "Translations, rotations, and reflections are rigid motions (isometries) that preserve side lengths and angle measures. Parallel lines cut by a transversal create congruent alternate interior and corresponding angles.",
                keyFormula = "Triangle Congruence: SSS, SAS, ASA, AAS, HL",
                miniExample = WorkedExample(
                    problem = "Reflect point P(3, −5) across the y-axis.",
                    steps = listOf(
                        "Reflection across the y-axis negates the x-coordinate while keeping y unchanged.",
                        "(x, y) → (−x, y) sends (3, −5) to (−3, −5)."
                    ),
                    conclusion = "P'(−3, −5)"
                ),
                realWorldApplication = "2D game engines, CNC toolpath mirroring, and steel truss fabrication guarantee part interchangeability using congruence and rigid-motion transforms."
            ),
            miniLesson(
                standardCode = "HSG-SRT",
                title = "Similarity & Right-Triangle Trigonometry",
                summary = "Dilations produce similar triangles with congruent angles and proportional sides (AA, SAS, SSS similarity). Because side ratios depend only on acute angle θ, sin θ, cos θ, and tan θ stay invariant across all triangle scales.",
                keyFormula = "sin θ = Opp/Hyp   |   cos θ = Adj/Hyp   |   tan θ = Opp/Adj",
                miniExample = WorkedExample(
                    problem = "In right △ABC (∠C = 90°), AC = 8 and BC = 15. Find sin A.",
                    steps = listOf(
                        "Hypotenuse AB = √(8² + 15²) = √289 = 17.",
                        "Side opposite ∠A is BC = 15, so sin A = 15/17."
                    ),
                    conclusion = "sin A = 15/17"
                ),
                realWorldApplication = "Crane boom span calculations, rooftop solar tilt geometry, and photogrammetry scale estimates use triangle similarity and sine/cosine component decomposition."
            ),
            miniLesson(
                standardCode = "HSG-C",
                title = "Inscribed Angles, Arc Length & Sector Area",
                summary = "A central angle equals its intercepted arc in degrees, whereas an inscribed angle measures exactly half its intercepted arc. Arc length and sector area scale full circumference/area by θ / 360°.",
                keyFormula = "m∠inscribed = ½ m(Arc)   |   s = (θ/360°)·2πr",
                miniExample = WorkedExample(
                    problem = "An inscribed angle intercepts an arc of 110°. Find the inscribed angle.",
                    steps = listOf(
                        "Apply inscribed angle theorem: ½ × intercepted arc.",
                        "½ × 110° = 55°."
                    ),
                    conclusion = "55°"
                ),
                realWorldApplication = "Radar sweep sector coverage, agricultural center-pivot irrigation areas, and curved highway banking arcs compute exact sector areas and arc lengths."
            ),
            miniLesson(
                standardCode = "HSG-GPE",
                title = "Coordinate Distance, Slopes & Circle Equations",
                summary = "Parallel lines share identical slopes while perpendicular lines have negative-reciprocal slopes (m₁·m₂ = −1). Applying Pythagoras to center (h, k) and radius r yields the standard circle equation.",
                keyFormula = "(x − h)² + (y − k)² = r²   |   m_⊥ = −1 / m",
                miniExample = WorkedExample(
                    problem = "Identify center and radius of (x + 2)² + (y − 5)² = 49.",
                    steps = listOf(
                        "Match (x − (−2))² + (y − 5)² = 7².",
                        "Read center (−2, 5) and radius r = √49 = 7."
                    ),
                    conclusion = "Center (−2, 5), radius r = 7"
                ),
                realWorldApplication = "Cell-tower geofencing circles, GPS radial coverage boundaries, and perpendicular utility corridor routing rely on coordinate slopes and circle equations."
            ),
            miniLesson(
                standardCode = "HSG-GMD",
                title = "3D Cross-Sections, Cones, Spheres & Density Modeling",
                summary = "Slicing 3D solids reveals 2D cross-sections, while rotating 2D regions generates cylinders, cones, and spheres. Engineering design multiplies volume by material density (Mass = ρ · V).",
                keyFormula = "V_cone = ⅓πr²h   |   V_sphere = ⁴⁄₃πr³   |   Mass = Density × Volume",
                miniExample = WorkedExample(
                    problem = "Find the volume of a sphere of radius 3 cm in terms of π.",
                    steps = listOf(
                        "Substitute r = 3 into V = (4/3)πr³.",
                        "V = (4/3)π(27) = 36π cm³."
                    ),
                    conclusion = "36π cm³"
                ),
                realWorldApplication = "Industrial hopper load ratings, CT-scan cross-sectional reconstructions, and aerospace propellant tank weight budgets link 3D solid volume with material density."
            )
        ),
        "lesson_tier_5_ib" to listOf(
            miniLesson(
                standardCode = "IB-FUNC",
                title = "Domain, Range, Inverse & Composite Functions",
                summary = "Domain restricts valid inputs (avoiding division by zero or negative square roots), while composite f∘g feeds g(x) into f. Inverse f⁻¹ reflects the graph across y = x and swaps inputs with outputs.",
                keyFormula = "(f ∘ g)(x) = f(g(x))   |   f(f⁻¹(x)) = x",
                miniExample = WorkedExample(
                    problem = "Find the inverse f⁻¹(x) of f(x) = 2x − 5.",
                    steps = listOf(
                        "Write y = 2x − 5 and swap x and y: x = 2y − 5.",
                        "Solve for y: 2y = x + 5 ⇒ y = (x + 5)/2."
                    ),
                    conclusion = "f⁻¹(x) = (x + 5) / 2"
                ),
                realWorldApplication = "Sensor calibration pipelines compose physical transducers with ADC scaling functions, while inverse functions recover physical units from raw digital readings."
            ),
            miniLesson(
                standardCode = "IB-TRIG",
                title = "Sine & Cosine Rules, Radian Arcs & Identities",
                summary = "Non-right triangles obey the Sine Rule (a/sin A = b/sin B) and Cosine Rule (c² = a² + b² − 2ab cos C). Radians measure arc length per unit radius, simplifying arc s = rθ and area A = ½r²θ.",
                keyFormula = "c² = a² + b² − 2ab cos C   |   A_tri = ½ab sin C   |   s = rθ",
                miniExample = WorkedExample(
                    problem = "Find the area of triangle ABC with a = 6, b = 10, and included angle C = 30°.",
                    steps = listOf(
                        "Apply A = ½ a b sin C.",
                        "A = ½(6)(10) sin 30° = 30 × 0.5 = 15."
                    ),
                    conclusion = "Area = 15"
                ),
                realWorldApplication = "Maritime triangulation, irregular land-parcel surveying, and curved railway track maintenance apply the Cosine Rule and radian arc-length formulas."
            ),
            miniLesson(
                standardCode = "IB-VEC",
                title = "2D/3D Vectors, Dot Products & Voronoi Distances",
                summary = "Vectors store displacement components ⟨x, y, z⟩ with magnitude √(x² + y² + z²). Dot product a·b tests perpendicularity (a·b = 0) and projects forces, while Voronoi diagrams partition space by nearest site.",
                keyFormula = "|v| = √(x² + y² + z²)   |   a · b = |a||b|cos θ",
                miniExample = WorkedExample(
                    problem = "Find the magnitude of v = ⟨2, −3, 6⟩.",
                    steps = listOf(
                        "Sum squares of components: 2² + (−3)² + 6² = 4 + 9 + 36 = 49.",
                        "Take square root: √49 = 7."
                    ),
                    conclusion = "|v| = 7"
                ),
                realWorldApplication = "Mechanical work along angled rails (F · d), 3D graphics lighting normal angles, and emergency ambulance dispatch zones (Voronoi nearest-station partitions) rely on vectors."
            ),
            miniLesson(
                standardCode = "IB-BIV",
                title = "Pearson Correlation, Regression & Tree Diagrams",
                summary = "Pearson's r (−1 ≤ r ≤ 1) measures linear correlation strength between two variables, and least-squares regression predicts y from x inside the observed range. Tree diagrams multiply branch probabilities for sequential events.",
                keyFormula = "r ∈ [−1, 1]   |   ŷ = mx + c   |   P(A ∩ B) = P(A)·P(B|A)",
                miniExample = WorkedExample(
                    problem = "A bag holds 3 red and 2 blue balls. Two are drawn without replacement. Find P(both red).",
                    steps = listOf(
                        "First draw P(R₁) = 3/5; second draw leaves 2 red of 4 total: P(R₂|R₁) = 2/4 = 1/2.",
                        "Multiply branches: (3/5) × (1/2) = 3/10."
                    ),
                    conclusion = "3/10"
                ),
                realWorldApplication = "Clinical screening risk trees and marketing spend regression models evaluate conditional outcomes and quantify how tightly two observed metrics move together."
            )
        ),
        "lesson_tier_6_ccssm" to listOf(
            miniLesson(
                standardCode = "HSN-CN",
                title = "Complex Number Arithmetic & Conjugate Roots",
                summary = "Extending real numbers with i² = −1 lets every quadratic have roots a ± bi. Multiplying numerator and denominator by the complex conjugate (a − bi) turns complex division into standard rectangular form.",
                keyFormula = "i² = −1   |   (a + bi)(a − bi) = a² + b²",
                miniExample = WorkedExample(
                    problem = "Multiply (3 + 2i)(1 − 4i).",
                    steps = listOf(
                        "Expand: 3 − 12i + 2i − 8i².",
                        "Substitute i² = −1: 3 − 10i + 8 = 11 − 10i."
                    ),
                    conclusion = "11 − 10i"
                ),
                realWorldApplication = "Electrical AC impedance (Z = R + jX), signal phase rotation, and RF power gain networks compute voltage and current division using complex conjugates."
            ),
            miniLesson(
                standardCode = "HSA-APR",
                title = "Polynomial Remainder Theorem, Rational & Radical Eqs",
                summary = "Dividing polynomial P(x) by (x − c) leaves remainder P(c); thus P(c) = 0 iff (x − c) is a factor. Solving rational or radical equations requires checking solutions to reject extraneous roots.",
                keyFormula = "P(x) = (x − c)Q(x) + P(c)",
                miniExample = WorkedExample(
                    problem = "Check whether (x − 3) is a factor of P(x) = x³ − 2x² − 5x + 6.",
                    steps = listOf(
                        "Evaluate P(3) = 27 − 18 − 15 + 6.",
                        "P(3) = 0, so (x − 3) divides P(x) evenly."
                    ),
                    conclusion = "Yes, remainder is 0"
                ),
                realWorldApplication = "Cyclic redundancy checks (CRC) in Ethernet and Wi-Fi frames evaluate polynomial remainders modulo divisors to catch single-bit transmission errors."
            ),
            miniLesson(
                standardCode = "HSF-TF",
                title = "Logarithmic Laws & Unit-Circle Trigonometry",
                summary = "Logarithms turn multiplication into addition: log_b(xy) = log_b(x) + log_b(y) and log_b(x^k) = k·log_b(x). On the unit circle, coordinates (cos θ, sin θ) trace periodic waves with period 2π.",
                keyFormula = "log_b(xy) = log_b(x) + log_b(y)   |   (cos θ, sin θ) on x² + y² = 1",
                miniExample = WorkedExample(
                    problem = "Evaluate log₃(27) + log₃(9).",
                    steps = listOf(
                        "Rewrite powers of 3: 27 = 3³ and 9 = 3².",
                        "Add exponents: 3 + 2 = 5 (equivalently log₃(243) = 5)."
                    ),
                    conclusion = "5"
                ),
                realWorldApplication = "Acoustic decibels, seismic Richter scales, RF antenna gain budgets, and AC sine-wave phase synchronization depend on logarithmic scaling and unit-circle periodicity."
            ),
            miniLesson(
                standardCode = "HSS-CP",
                title = "Conditional Probability, Normal Z-Scores & Sampling",
                summary = "Conditional probability P(A|B) = P(A ∩ B)/P(B) restricts the sample space to event B. Normal z-scores z = (x − μ)/σ measure how many standard deviations an observation lies from the mean.",
                keyFormula = "P(A|B) = P(A ∩ B) / P(B)   |   z = (x − μ) / σ",
                miniExample = WorkedExample(
                    problem = "Test scores follow N(75, 8²). Find the z-score of a score x = 91.",
                    steps = listOf(
                        "Subtract mean: 91 − 75 = 16.",
                        "Divide by σ = 8: z = 16 / 8 = +2.0."
                    ),
                    conclusion = "z = +2.0"
                ),
                realWorldApplication = "Six-Sigma manufacturing tolerances use z-scores to flag out-of-spec parts, and underwriting engines condition risk on observed prior events."
            )
        ),
        "lesson_tier_6_ib" to listOf(
            miniLesson(
                standardCode = "IB-AA1",
                title = "Arithmetic/Geometric Series, Binomial & Logs",
                summary = "Infinite geometric series with |r| < 1 converge to u₁/(1 − r), while Binomial coefficients C(n, k) expand (a + b)^n cleanly. Natural logarithms ln(x) invert e^x in continuous growth.",
                keyFormula = "S_∞ = u₁ / (1 − r) for |r| < 1   |   T_{k+1} = C(n,k) a^(n−k) b^k",
                miniExample = WorkedExample(
                    problem = "Find the infinite sum 12 + 4 + 4/3 + ...",
                    steps = listOf(
                        "First term u₁ = 12, common ratio r = 4 / 12 = 1/3 (|r| < 1).",
                        "S_∞ = 12 / (1 − 1/3) = 12 / (2/3) = 18."
                    ),
                    conclusion = "S_∞ = 18"
                ),
                realWorldApplication = "Perpetuity bond valuation, pharmaceutical steady-state drug dosing levels, and binomial tolerance expansions apply geometric series limits and binomial coefficients."
            ),
            miniLesson(
                standardCode = "IB-AA2",
                title = "Rational Asymptotes & Complex Argand Form",
                summary = "Rational functions f(x) = p(x)/q(x) have vertical asymptotes where q(x) = 0 and horizontal asymptotes given by leading-term limits. Complex numbers z = r(cos θ + i sin θ) rotate and scale on the Argand plane.",
                keyFormula = "|z| = √(a² + b²)   |   z = r·e^(iθ)",
                miniExample = WorkedExample(
                    problem = "Find the modulus |z| and horizontal asymptote of y = (6x + 1)/(2x − 4), z = 3 + 4i.",
                    steps = listOf(
                        "As x → ∞, y → 6x / 2x = 3 (horizontal asymptote y = 3).",
                        "Modulus |3 + 4i| = √(3² + 4²) = 5."
                    ),
                    conclusion = "Asymptote y = 3; |z| = 5"
                ),
                realWorldApplication = "Control-system frequency-response transfer functions map pole asymptotes and polar phase angles on the Argand plane to verify amplifier stability."
            ),
            miniLesson(
                standardCode = "IB-AA4",
                title = "Bayes' Theorem, Binomial & Normal Distributions",
                summary = "Bayes' theorem updates prior probabilities after observing test evidence. Discrete Binomial B(n, p) counts successes across n independent trials, while continuous Normal N(μ, σ²) standardizes via Z = (X − μ)/σ.",
                keyFormula = "P(A|B) = [P(B|A)P(A)] / P(B)   |   E[X] = np for Binomial",
                miniExample = WorkedExample(
                    problem = "X ~ B(20, 0.25). Find the mean and variance of X.",
                    steps = listOf(
                        "Mean E[X] = n·p = 20 × 0.25 = 5.",
                        "Variance Var(X) = n·p·(1 − p) = 5 × 0.75 = 3.75."
                    ),
                    conclusion = "E[X] = 5, Var(X) = 3.75"
                ),
                realWorldApplication = "Medical diagnostic false-positive analysis uses Bayes' theorem, while spam classifiers and sensor array reliability audits use Binomial and Normal models."
            ),
            miniLesson(
                standardCode = "IB-AA5",
                title = "Limits, Chain-Rule Derivatives & Definite Integrals",
                summary = "The chain rule differentiates nested functions outside-in: d/dx[f(g(x))] = f'(g(x))·g'(x). Definite integrals compute signed net area between a curve and the x-axis via antiderivatives.",
                keyFormula = "(f(g(x)))' = f'(g(x))·g'(x)   |   ∫ x^n dx = x^(n+1)/(n+1) + C",
                miniExample = WorkedExample(
                    problem = "Differentiate y = (3x + 1)⁴ with respect to x.",
                    steps = listOf(
                        "Outer derivative: 4(3x + 1)³.",
                        "Multiply by inner derivative (3): 12(3x + 1)³."
                    ),
                    conclusion = "dy/dx = 12(3x + 1)³"
                ),
                realWorldApplication = "Rocket telemetry integrates acceleration into velocity and position via definite integrals, while neural-network backpropagation applies the chain rule across layered functions."
            )
        )
    )

    fun forLessonId(lessonId: String): List<StandardMiniLesson> = byLessonId[lessonId].orEmpty()
}
