package com.example.domain.curriculum

internal object StandardChecksHighSchool {

    val byCode: Map<String, StandardCheckTriplet> = mapOf(
        // Grade 9 CCSSM Algebra I
        "HSA-SSE" to StandardCheckTriplet(
            regular = listOf(
                reg("What is the factored form of 9x² − 16?", listOf("(3x − 4)(3x + 4)", "(9x − 4)(x + 4)", "(3x − 8)(3x + 2)"), 0, "Difference of squares: (3x)² − 4² = (3x − 4)(3x + 4)."),
                reg("Factor x² + 7x + 10.", listOf("(x + 2)(x + 5)", "(x − 2)(x − 5)", "(x + 1)(x + 10)"), 0, "2 + 5 = 7 and 2 × 5 = 10.")
            ),
            increased = listOf(
                inc("Factor completely: 2x² − 10x − 28.", listOf("2(x − 7)(x + 2)", "2(x + 7)(x − 2)", "(2x − 7)(x + 4)"), 0, "Factor out GCF 2: 2(x² − 5x − 14) = 2(x − 7)(x + 2)."),
                inc("Factor 3x² + 11x + 6.", listOf("(3x + 2)(x + 3)", "(3x + 3)(x + 2)", "(3x + 6)(x + 1)"), 0, "(3x + 2)(x + 3) = 3x² + 9x + 2x + 6.")
            ),
            maximum = listOf(
                maxQ("Factor x⁴ − 81 completely over the integers.", listOf("(x² + 9)(x − 3)(x + 3)", "(x² − 9)²", "(x − 3)⁴"), 0, "First (x² − 9)(x² + 9), then factor (x² − 9) = (x − 3)(x + 3)."),
                maxQ("Rewrite f(x) = x² + 8x + 5 in vertex form by completing the square.", listOf("(x + 4)² − 11", "(x + 4)² + 5", "(x + 8)² − 59"), 0, "(x² + 8x + 16) − 16 + 5 = (x + 4)² − 11.")
            )
        ),
        "HSA-REI" to StandardCheckTriplet(
            regular = listOf(
                reg("For x + y = 9 and x − y = 3, what is x?", listOf("6", "3", "12"), 0, "Add equations: 2x = 12 ⇒ x = 6."),
                reg("Solve (x − 5)(x + 2) = 0.", listOf("x = 5 or x = −2", "x = −5 or x = 2", "x = 5 or x = 2"), 0, "Zero-product property gives x = 5, −2.")
            ),
            increased = listOf(
                inc("How many real solutions does 3x² − 6x + 3 = 0 have?", listOf("1 repeated real root", "2 distinct real roots", "0 real roots"), 0, "Discriminant Δ = (−6)² − 4(3)(3) = 36 − 36 = 0 ⇒ 1 repeated root."),
                inc("Solve the system: 2x + 3y = 12 and x − y = 1.", listOf("(3, 2)", "(2, 3)", "(4, 3)"), 0, "x = y + 1 ⇒ 2(y + 1) + 3y = 12 ⇒ 5y = 10 ⇒ y = 2, x = 3.")
            ),
            maximum = listOf(
                maxQ("For what values of k does x² + kx + 9 = 0 have NO real roots?", listOf("−6 < k < 6", "k > 6 or k < −6", "k = ±6"), 0, "Δ = k² − 36 < 0 ⇒ k² < 36 ⇒ −6 < k < 6."),
                maxQ("Where do y = x² − 2x and y = 2x − 3 intersect?", listOf("(1, −1) and (3, 3)", "(1, 1) and (3, 3)", "(−1, −5) and (3, 3)"), 0, "x² − 4x + 3 = 0 ⇒ (x − 1)(x − 3) = 0 ⇒ (1, −1) and (3, 3).")
            )
        ),
        "HSF-LE" to StandardCheckTriplet(
            regular = listOf(
                reg("In y = 120·(1.08)^t, what is the growth rate?", listOf("8%", "108%", "1.08%"), 0, "b = 1 + r = 1.08 ⇒ r = 0.08 = 8%."),
                reg("Which function models constant +5 per step starting at 12?", listOf("f(x) = 5x + 12", "f(x) = 12·5^x", "f(x) = 5x² + 12"), 0, "Constant additive change is linear: 5x + 12.")
            ),
            increased = listOf(
                inc("A quantity halves every 4 hours starting from 320 g. How much remains after 12 hours?", listOf("40 g", "80 g", "20 g"), 0, "12 / 4 = 3 half-lives: 320 × (1/2)³ = 40 g."),
                inc("Table: x = 0,1,2 gives y = 6, 18, 54. Write the model.", listOf("y = 6 · 3^x", "y = 12x + 6", "y = 3 · 6^x"), 0, "y multiplies by 3 each step from y(0) = 6.")
            ),
            maximum = listOf(
                maxQ("For large x, which eventually exceeds all others: f(x) = 500x², g(x) = 2x³ + 1000, or h(x) = 0.01·(1.5)^x?", listOf("h(x) = 0.01·(1.5)^x", "g(x) = 2x³ + 1000", "f(x) = 500x²"), 0, "Any increasing exponential (b > 1) eventually outgrows every polynomial."),
                maxQ("An investment grows 12% per year. Which expression gives its approximate MONTHLY growth factor?", listOf("(1.12)^(1/12)", "1.01", "1 + 0.12×12"), 0, "Monthly compounding factor r_m satisfies (1 + r_m)¹² = 1.12 ⇒ (1.12)^(1/12).")
            )
        ),
        "HSS-ID" to StandardCheckTriplet(
            regular = listOf(
                reg("Mean = 50 and standard deviation = 0. What must be true?", listOf("Every value equals 50", "Half are 0, half are 100", "Data is skewed"), 0, "Zero spread means all observations equal the mean 50."),
                reg("Observed y = 19, predicted ŷ = 16. Residual?", listOf("+3", "−3", "35"), 0, "Residual = y − ŷ = 19 − 16 = +3.")
            ),
            increased = listOf(
                inc("If residuals plot as a clear parabola above-below-above zero, what does that tell you?", listOf("A linear fit is inappropriate; relation is curved", "The linear model has r = 1", "No correlation exists"), 0, "Curved residual pattern signals nonlinearity."),
                inc("Adding 10 to every data value changes the mean and standard deviation how?", listOf("Mean +10, SD unchanged", "Both +10", "Mean unchanged, SD +10"), 0, "Shifting all points translates the mean by +10 without changing spread.")
            ),
            maximum = listOf(
                maxQ("Doubling every value in a dataset transforms SD σ and variance σ² how?", listOf("SD becomes 2σ; variance becomes 4σ²", "Both double", "SD stays σ; variance becomes 2σ²"), 0, "Scaling by k scales SD by |k| = 2 and variance by k² = 4."),
                maxQ("Study hours vs test score has r = 0.88. Can we conclude extra study hours CAUSED the exact score gain?", listOf("No, correlation alone cannot prove causation", "Yes, because r > 0.8", "Yes, if residuals sum to 0"), 0, "Observational correlation may reflect confounding variables; randomized experiments test causation.")
            )
        ),

        // Grade 9 IB MYP
        "IB-NUM" to StandardCheckTriplet(
            regular = listOf(
                reg("Write 0.0042 in standard form.", listOf("4.2 × 10⁻³", "42 × 10⁻⁴", "4.2 × 10³"), 0, "Move decimal 3 places right: 4.2 × 10⁻³."),
                reg("Simplify √75.", listOf("5√3", "3√5", "25√3"), 0, "√(25·3) = 5√3.")
            ),
            increased = listOf(
                inc("Rationalize the denominator of 10 / √5.", listOf("2√5", "5√2", "10√5"), 0, "(10√5)/5 = 2√5."),
                inc("$1,000 earns 6% p.a. compounded annually for 3 years. Closest value?", listOf("$1,191.02", "$1,180.00", "$1,210.00"), 0, "1000 × 1.06³ = 1000 × 1.191016 ≈ $1,191.02.")
            ),
            maximum = listOf(
                maxQ("Simplify (3 + √2)(5 − √2).", listOf("13 + 2√2", "13 − 2√2", "17 + 2√2"), 0, "15 − 3√2 + 5√2 − 2 = 13 + 2√2."),
                maxQ("Calculate (4.0 × 10⁵) + (3.0 × 10⁴) in standard form.", listOf("4.3 × 10⁵", "7.0 × 10⁹", "7.0 × 10⁵"), 0, "4.0×10⁵ + 0.3×10⁵ = 4.3 × 10⁵.")
            )
        ),
        "IB-ALG" to StandardCheckTriplet(
            regular = listOf(
                reg("For y = x² − 4x + 7, what is the vertex x-coordinate?", listOf("2", "−2", "4"), 0, "x = −b/(2a) = 4/2 = 2."),
                reg("Arithmetic sequence 3, 7, 11, ... Find u₅.", listOf("19", "15", "23"), 0, "3 + 4(4) = 19.")
            ),
            increased = listOf(
                inc("Sum the first 8 terms of arithmetic sequence 2, 5, 8, ...", listOf("100", "92", "104"), 0, "u₈ = 2 + 7(3) = 23; S₈ = (8/2)(2 + 23) = 4(25) = 100."),
                inc("Geometric sequence has u₂ = 12 and u₄ = 108 (r > 0). Find r.", listOf("3", "9", "4"), 0, "r² = 108/12 = 9 ⇒ r = 3.")
            ),
            maximum = listOf(
                maxQ("For which k does kx² − 6x + 3 = 0 have two distinct real roots?", listOf("k < 3 (k ≠ 0)", "k > 3", "k < 9"), 0, "Δ = 36 − 12k > 0 ⇒ k < 3, with k ≠ 0 for a quadratic."),
                maxQ("Sum of first n terms of a sequence is S_n = 2n² + 3n. Find the 4th term u₄.", listOf("17", "44", "27"), 0, "u₄ = S₄ − S₃ = (32+12) − (18+9) = 44 − 27 = 17.")
            )
        ),
        "IB-GEO" to StandardCheckTriplet(
            regular = listOf(
                reg("Midpoint of (2, 8) and (6, 4)?", listOf("(4, 6)", "(4, 2)", "(8, 12)"), 0, "((2+6)/2, (8+4)/2) = (4, 6)."),
                reg("Distance between (0, 0) and (6, 8)?", listOf("10", "14", "√14"), 0, "√(6² + 8²) = 10.")
            ),
            increased = listOf(
                inc("Point M(5, 3) is the midpoint of A(2, −1) and B. Find B.", listOf("(8, 7)", "(3.5, 1)", "(7, 5)"), 0, "(2+x)/2 = 5 ⇒ x = 8; (−1+y)/2 = 3 ⇒ y = 7."),
                inc("A ladder 10 m long leans at 60° to the ground. How high up the wall does it reach?", listOf("5√3 m", "5 m", "10√3 m"), 0, "h = 10 sin(60°) = 5√3 m.")
            ),
            maximum = listOf(
                maxQ("Line L passes through (1, 4) and (5, 2). Find the equation of the perpendicular bisector.", listOf("y = 2x − 3", "y = −½x + 4.5", "y = 2x + 1"), 0, "Midpoint = (3, 3), slope of L = −½ ⇒ perp slope = 2 ⇒ y − 3 = 2(x − 3) ⇒ y = 2x − 3."),
                maxQ("From a 40 m cliff, depression angles to two boats are 45° and 30°. Exact distance between boats?", listOf("40(√3 − 1) m", "40(√3 + 1) m", "40/√3 m"), 0, "Distances are 40/tan45° = 40 m and 40/tan30° = 40√3 m; diff = 40(√3 − 1).")
            )
        ),
        "IB-STAT" to StandardCheckTriplet(
            regular = listOf(
                reg("For grouped class 10 ≤ x < 20, which value estimates the mean?", listOf("15 (midpoint)", "10 (lower)", "20 (upper)"), 0, "Midpoint = (10 + 20)/2 = 15."),
                reg("A box plot shows Q₁ = 22, median = 30, Q₃ = 41. What is IQR?", listOf("19", "11", "8"), 0, "IQR = 41 − 22 = 19.")
            ),
            increased = listOf(
                inc("Grouped data: midpoint 5 (freq 4) and midpoint 15 (freq 6). Estimated mean?", listOf("11", "10", "12"), 0, "(5×4 + 15×6)/(4+6) = 110/10 = 11."),
                inc("Using the 1.5×IQR rule with Q₁ = 20 and Q₃ = 36, above what value is an upper outlier?", listOf("60", "52", "44"), 0, "IQR = 16; Q₃ + 1.5(16) = 36 + 24 = 60.")
            ),
            maximum = listOf(
                maxQ("Two groups of 10 students have means 72 and 84. If combined, what is the overall mean?", listOf("78", "76", "80"), 0, "Equal sizes: (72 + 84)/2 = 78 (or (720 + 840)/20 = 78)."),
                maxQ("In 200 trials, event E occurs 46 times. If repeated 500 times under identical conditions, expected occurrences?", listOf("115", "92", "138"), 0, "(46/200) × 500 = 0.23 × 500 = 115.")
            )
        ),

        // Grade 10 CCSSM Geometry
        "HSG-CO" to StandardCheckTriplet(
            regular = listOf(
                reg("Which transformation does NOT preserve length?", listOf("Dilation scale 2", "90° rotation", "Reflection"), 0, "Dilation changes size."),
                reg("Two parallel lines cut by a transversal form alternate interior angles of (3x)° and 72°. Find x.", listOf("24", "36", "108"), 0, "3x = 72 ⇒ x = 24.")
            ),
            increased = listOf(
                inc("Rotate P(4, −1) by 90° clockwise about the origin.", listOf("(−1, −4)", "(1, 4)", "(−4, 1)"), 0, "90° CW maps (x, y) → (y, −x), giving (−1, −4)."),
                inc("Given AB ≅ DE, ∠B ≅ ∠E, and BC ≅ EF, which theorem proves △ABC ≅ △DEF?", listOf("SAS", "ASA", "SSA"), 0, "Two sides and the included angle match: SAS.")
            ),
            maximum = listOf(
                maxQ("Reflecting a figure across y = 1 and then across y = 5 is equivalent to what single transformation?", listOf("Translation up by 8 units", "Translation up by 4 units", "180° rotation"), 0, "Two parallel reflections translate perpendicular by 2d = 2(5 − 1) = 8 units."),
                maxQ("In isosceles △ABC (AB = AC), vertex angle A = 44°. Exterior angle at C equals?", listOf("112°", "68°", "136°"), 0, "Base angles = (180 − 44)/2 = 68°; exterior at C = 180 − 68 = 112°.")
            )
        ),
        "HSG-SRT" to StandardCheckTriplet(
            regular = listOf(
                reg("If sin(30°) = 0.5, what is cos(60°)?", listOf("0.5", "0.866", "1.0"), 0, "Cofunction identity: cos(90° − θ) = sin θ."),
                reg("△ABC ~ △DEF with scale factor 3. If AB = 4, find DE.", listOf("12", "7", "4/3"), 0, "4 × 3 = 12.")
            ),
            increased = listOf(
                inc("In right △ABC, tan A = 3/4. Find sin A.", listOf("3/5", "4/5", "3/4"), 0, "3-4-5 right triangle gives hypotenuse 5, so sin A = 3/5."),
                inc("A 1.8 m person casts a 2.4 m shadow while a flagpole casts a 12 m shadow. Pole height?", listOf("9 m", "16 m", "7.2 m"), 0, "1.8 / 2.4 = h / 12 ⇒ h = 0.75 × 12 = 9 m.")
            ),
            maximum = listOf(
                maxQ("An altitude to the hypotenuse of a right triangle splits it into segments 4 and 9. Find the altitude length.", listOf("6", "6.5", "√13"), 0, "Geometric mean theorem: h = √(4 × 9) = 6."),
                maxQ("Two similar cones have radii 2 cm and 6 cm. If the smaller volume is 10 cm³, what is the larger volume?", listOf("270 cm³", "90 cm³", "30 cm³"), 0, "Volume scales by k³ = 3³ = 27 ⇒ 10 × 27 = 270 cm³.")
            )
        ),
        "HSG-C" to StandardCheckTriplet(
            regular = listOf(
                reg("An angle inscribed in a semicircle measures?", listOf("90°", "180°", "45°"), 0, "Half of 180° = 90°."),
                reg("A central angle of 72° intercepts an arc of what degree measure?", listOf("72°", "36°", "144°"), 0, "Central angle equals intercepted arc.")
            ),
            increased = listOf(
                inc("Find the arc length of a 120° sector in a circle of radius 9 cm.", listOf("6π cm", "18π cm", "27π cm"), 0, "(120/360) × 2π(9) = ⅓(18π) = 6π cm."),
                inc("A tangent and a radius meet at point T on a circle. What angle do they form?", listOf("90°", "45°", "60°"), 0, "A tangent is always perpendicular to the radius at tangency.")
            ),
            maximum = listOf(
                maxQ("Quadrilateral ABCD is inscribed in a circle. If ∠A = 82° and ∠B = 95°, find ∠C.", listOf("98°", "85°", "82°"), 0, "Opposite angles of a cyclic quadrilateral are supplementary: 180° − 82° = 98°."),
                maxQ("Two secant chords intersect inside a circle with segments 4, 9 on chord 1 and 6, x on chord 2. Find x.", listOf("6", "12", "8"), 0, "4 × 9 = 6 × x ⇒ 36 = 6x ⇒ x = 6.")
            )
        ),
        "HSG-GPE" to StandardCheckTriplet(
            regular = listOf(
                reg("Line L has slope 2/3. Slope of a perpendicular line?", listOf("−3/2", "3/2", "−2/3"), 0, "Negative reciprocal of 2/3 is −3/2."),
                reg("Center of (x − 4)² + (y + 1)² = 25?", listOf("(4, −1)", "(−4, 1)", "(4, 1)"), 0, "Match (x − h)² + (y − k)² = r².")
            ),
            increased = listOf(
                inc("Write the equation of the line through (3, −2) parallel to y = 4x + 1.", listOf("y = 4x − 14", "y = 4x − 2", "y = −¼x − 1.25"), 0, "Slope 4: y + 2 = 4(x − 3) ⇒ y = 4x − 14."),
                inc("Does point (5, 3) lie inside, on, or outside x² + y² = 30?", listOf("Outside (5² + 3² = 34 > 30)", "Inside", "On the circle"), 0, "34 > 30 so distance > radius.")
            ),
            maximum = listOf(
                maxQ("Find center and radius of x² + y² − 6x + 4y = 12 by completing the square.", listOf("Center (3, −2), r = 5", "Center (−3, 2), r = 5", "Center (3, −2), r = √12"), 0, "(x−3)² + (y+2)² = 12 + 9 + 4 = 25 ⇒ r = 5."),
                maxQ("Point P partitions segment A(1, 2) to B(9, 6) in ratio 1:3 from A. Find P.", listOf("(3, 3)", "(5, 4)", "(7, 5)"), 0, "P = A + ¼(B − A) = (1, 2) + ¼(8, 4) = (3, 3).")
            )
        ),
        "HSG-GMD" to StandardCheckTriplet(
            regular = listOf(
                reg("Slice a right cone parallel to its circular base. Shape?", listOf("A circle", "A parabola", "A rectangle"), 0, "Cross-section parallel to circular base is a circle."),
                reg("Volume of a cone with radius 3 and height 7?", listOf("21π", "63π", "7π"), 0, "⅓π(9)(7) = 21π.")
            ),
            increased = listOf(
                inc("A steel block (density 7.8 g/cm³) has volume 50 cm³. What is its mass?", listOf("390 g", "156 g", "6.4 g"), 0, "Mass = ρ × V = 7.8 × 50 = 390 g."),
                inc("Rotating a right triangle of legs 3 and 4 around the leg of length 4 sweeps out what solid and volume?", listOf("Cone, V = 12π", "Cylinder, V = 36π", "Cone, V = 16π"), 0, "Radius r = 3, height h = 4 ⇒ V = ⅓π(9)(4) = 12π.")
            ),
            maximum = listOf(
                maxQ("Cavalieri's principle compares an oblique cylinder and right cylinder with equal base area and equal height. How do their volumes compare?", listOf("Volumes are equal", "Oblique cylinder has larger volume", "Right cylinder has larger volume"), 0, "Equal cross-sectional areas at every height guarantee equal volumes."),
                maxQ("A cylindrical tank (r = 2 m, h = 5 m) holds fluid of density 800 kg/m³. Total fluid mass (in π)?", listOf("16,000π kg", "8,000π kg", "4,000π kg"), 0, "V = π(2²)(5) = 20π m³; Mass = 800 × 20π = 16,000π kg.")
            )
        ),

        // Grade 10 IB Core
        "IB-FUNC" to StandardCheckTriplet(
            regular = listOf(
                reg("Domain of h(x) = 1 / (x − 4)?", listOf("All real x ≠ 4", "x > 4", "x ≠ 0"), 0, "Denominator cannot be zero."),
                reg("If f(x) = 2x + 1 and g(x) = x², find f(g(3)).", listOf("19", "49", "13"), 0, "g(3) = 9, f(9) = 19.")
            ),
            increased = listOf(
                inc("Find the domain of k(x) = √(2x − 6).", listOf("x ≥ 3", "x > 3", "x ≥ 6"), 0, "2x − 6 ≥ 0 ⇒ x ≥ 3."),
                inc("If f(x) = (x + 3) / 4, find f⁻¹(5).", listOf("17", "2", "23"), 0, "f⁻¹(x) = 4x − 3 ⇒ f⁻¹(5) = 17.")
            ),
            maximum = listOf(
                maxQ("Find the inverse of f(x) = (2x + 1)/(x − 3) (x ≠ 3).", listOf("f⁻¹(x) = (3x + 1)/(x − 2)", "f⁻¹(x) = (x − 3)/(2x + 1)", "f⁻¹(x) = (2x − 3)/(x + 1)"), 0, "Swap x, y: x(y − 3) = 2y + 1 ⇒ y(x − 2) = 3x + 1 ⇒ y = (3x + 1)/(x − 2)."),
                maxQ("If f(x) = 2x − 1 and (f ∘ g)(x) = 6x + 5, find g(x).", listOf("3x + 3", "3x + 6", "12x + 9"), 0, "2g(x) − 1 = 6x + 5 ⇒ 2g(x) = 6x + 6 ⇒ g(x) = 3x + 3.")
            )
        ),
        "IB-TRIG" to StandardCheckTriplet(
            regular = listOf(
                reg("Circle radius 4 m, sector angle 1.5 rad. Arc length?", listOf("6 m", "3 m", "12 m"), 0, "s = rθ = 4 × 1.5 = 6 m."),
                reg("Convert 180° to radians.", listOf("π", "2π", "π/2"), 0, "180° = π radians.")
            ),
            increased = listOf(
                inc("In △ABC, a = 8, b = 10, angle C = 60°. Use Cosine Rule to find c².", listOf("84", "164", "244"), 0, "c² = 64 + 100 − 2(8)(10)cos60° = 164 − 80 = 84."),
                inc("Sector of radius 6 cm has area 18 cm². Find central angle θ in radians.", listOf("1.0 rad", "0.5 rad", "3.0 rad"), 0, "½(6²)θ = 18θ = 18 ⇒ θ = 1.0 rad.")
            ),
            maximum = listOf(
                maxQ("Solve 2 cos²θ + cos θ − 1 = 0 for θ ∈ [0, π].", listOf("π/3 and π", "π/6 and π", "2π/3 and 0"), 0, "(2cosθ − 1)(cosθ + 1) = 0 ⇒ cosθ = ½ (π/3) or cosθ = −1 (π)."),
                maxQ("If sin θ = 5/13 and θ is obtuse (π/2 < θ < π), find exact cos(2θ).", listOf("119/169", "−119/169", "120/169"), 0, "cos(2θ) = 1 − 2sin²θ = 1 − 2(25/169) = 119/169.")
            )
        ),
        "IB-VEC" to StandardCheckTriplet(
            regular = listOf(
                reg("If non-zero vectors u·v = 0, what angle is between them?", listOf("90° (orthogonal)", "0°", "180°"), 0, "cos θ = 0 ⇒ θ = 90°."),
                reg("Compute ⟨1, 4⟩ + ⟨−3, 2⟩.", listOf("⟨−2, 6⟩", "⟨4, 2⟩", "⟨−2, 2⟩"), 0, "Add components: (1−3, 4+2) = (−2, 6).")
            ),
            increased = listOf(
                inc("Find k so u = ⟨2, k, −1⟩ and v = ⟨3, 2, 4⟩ are perpendicular.", listOf("k = −1", "k = 1", "k = −5"), 0, "2(3) + 2k − 4 = 0 ⇒ 2k + 2 = 0 ⇒ k = −1."),
                inc("Find the unit vector in the direction of ⟨6, −8⟩.", listOf("⟨0.6, −0.8⟩", "⟨3, −4⟩", "⟨0.8, −0.6⟩"), 0, "|v| = √(36 + 64) = 10 ⇒ ⟨6/10, −8/10⟩.")
            ),
            maximum = listOf(
                maxQ("Find cos θ between a = ⟨1, 2, 2⟩ and b = ⟨4, 0, 3⟩.", listOf("2/3", "1/3", "5/9"), 0, "a·b = 4+0+6 = 10; |a|=3, |b|=5 ⇒ cosθ = 10/(3·5) = 2/3."),
                maxQ("In a Voronoi diagram, site A is at (0, 0) and site B is at (6, 4). What line forms the cell boundary between A and B?", listOf("3x + 2y = 13", "2x − 3y = 0", "3x + 2y = 6"), 0, "Midpoint (3, 2), AB vector ⟨6, 4⟩ ⇒ 6x + 4y = 6(3) + 4(2) = 26 ⇒ 3x + 2y = 13.")
            )
        ),
        "IB-BIV" to StandardCheckTriplet(
            regular = listOf(
                reg("Which Pearson r shows the strongest linear relationship?", listOf("r = −0.94", "r = 0.72", "r = −0.15"), 0, "|−0.94| is closest to 1."),
                reg("On a probability tree, two branches leaving the same node must sum to?", listOf("1", "0.5", "0"), 0, "Mutually exclusive exhaustive outcomes sum to 1.")
            ),
            increased = listOf(
                inc("Regression line y = 2.4x + 10 was fitted for x ∈ [5, 20]. Why is predicting at x = 80 unreliable?", listOf("Extrapolation far outside [5, 20]", "Slope 2.4 is too large", "Intercept must be 0"), 0, "Linear trends rarely hold far outside observed x-bounds."),
                inc("Two draws without replacement from 4 white, 6 black balls. Find P(different colors).", listOf("8/15", "4/15", "7/15"), 0, "P(WB) + P(BW) = (4/10)(6/9) + (6/10)(4/9) = 48/90 = 8/15.")
            ),
            maximum = listOf(
                maxQ("Regression line y on x passes through the mean point (x̄, ȳ). If x̄ = 10, ȳ = 28, and slope m = 1.8, find the y-intercept c.", listOf("10", "18", "28"), 0, "28 = 1.8(10) + c ⇒ c = 28 − 18 = 10."),
                maxQ("P(Rain) = 0.3. If rain, P(Delay) = 0.6; if dry, P(Delay) = 0.1. Overall P(Delay)?", listOf("0.25", "0.70", "0.18"), 0, "0.3(0.6) + 0.7(0.1) = 0.18 + 0.07 = 0.25.")
            )
        ),

        // Grade 11 CCSSM Algebra II
        "HSN-CN" to StandardCheckTriplet(
            regular = listOf(
                reg("If 2 − 5i is a root of a real quadratic, what is the other root?", listOf("2 + 5i", "−2 + 5i", "−2 − 5i"), 0, "Complex conjugate pairs a ± bi."),
                reg("Simplify i⁴.", listOf("1", "−1", "−i"), 0, "i⁴ = (i²)² = (−1)² = 1.")
            ),
            increased = listOf(
                inc("Compute (4 − 3i) + (−1 + 7i) − (2 − i).", listOf("1 + 5i", "1 + 3i", "5 + 5i"), 0, "(4 − 1 − 2) + (−3 + 7 + 1)i = 1 + 5i."),
                inc("Simplify i²³.", listOf("−i", "i", "−1"), 0, "23 = 4(5) + 3 ⇒ i³ = −i.")
            ),
            maximum = listOf(
                maxQ("Divide (5 + 5i) / (1 − 2i) in a + bi form.", listOf("−1 + 3i", "1 + 3i", "−1 − 3i"), 0, "Multiply by (1 + 2i)/(1 + 2i): (5 + 15i − 10)/5 = (−5 + 15i)/5 = −1 + 3i."),
                maxQ("Solve x² + 4x + 13 = 0 over the complex numbers.", listOf("−2 ± 3i", "−2 ± 6i", "2 ± 3i"), 0, "(x + 2)² = −9 ⇒ x = −2 ± 3i.")
            )
        ),
        "HSA-APR" to StandardCheckTriplet(
            regular = listOf(
                reg("Solve √(x + 5) = 3.", listOf("x = 4", "x = −2", "x = 14"), 0, "x + 5 = 9 ⇒ x = 4."),
                reg("If P(2) = 0 for polynomial P(x), what is a guaranteed factor?", listOf("(x − 2)", "(x + 2)", "(2x − 1)"), 0, "Factor Theorem: P(c) = 0 iff (x − c) divides P(x).")
            ),
            increased = listOf(
                inc("Find the remainder when P(x) = x³ − 4x + 7 is divided by (x + 2).", listOf("7", "−9", "15"), 0, "P(−2) = −8 + 8 + 7 = 7."),
                inc("Solve 3/(x − 1) + 2 = 5/(x − 1).", listOf("x = 2", "x = 1", "x = 3"), 0, "2 = 2/(x − 1) ⇒ x − 1 = 1 ⇒ x = 2.")
            ),
            maximum = listOf(
                maxQ("Solve √(x + 7) = x + 1 and reject any extraneous solution.", listOf("x = 2 only", "x = −3 only", "x = 2 and x = −3"), 0, "x + 7 = x² + 2x + 1 ⇒ x² + x − 6 = 0 ⇒ x = 2, −3; x = −3 gives √4 = 2 ≠ −2 (extraneous)."),
                maxQ("When P(x) = x³ + kx² − 5x + 6 is divided by (x − 2), the remainder is 12. Find k.", listOf("k = 2", "k = 4", "k = −1"), 0, "P(2) = 8 + 4k − 10 + 6 = 4 + 4k = 12 ⇒ 4k = 8 ⇒ k = 2.")
            )
        ),
        "HSF-TF" to StandardCheckTriplet(
            regular = listOf(
                reg("Exact value of sin(π/6)?", listOf("1/2", "√3/2", "√2/2"), 0, "sin(30°) = 1/2."),
                reg("Evaluate log₁₀(1,000).", listOf("3", "10", "100"), 0, "10³ = 1,000.")
            ),
            increased = listOf(
                inc("Solve log₂(x) + log₂(x − 2) = 3.", listOf("x = 4", "x = −2 and 4", "x = 5"), 0, "x(x − 2) = 8 ⇒ x² − 2x − 8 = 0 ⇒ x = 4 (x = −2 outside log domain)."),
                inc("What is the period of y = 5 sin(4x)?", listOf("π / 2", "2π", "4π"), 0, "Period = 2π / ω = 2π / 4 = π/2.")
            ),
            maximum = listOf(
                maxQ("If cos θ = −3/5 and θ is in Quadrant III, what is tan θ?", listOf("4/3", "−4/3", "3/4"), 0, "In QIII both sin and cos are negative: sin θ = −4/5 ⇒ tan θ = (−4/5)/(−3/5) = 4/3."),
                maxQ("Solve 3^(2x−1) = 27^(x−2).", listOf("x = 5", "x = 1", "x = 3"), 0, "3^(2x−1) = 3^(3x−6) ⇒ 2x − 1 = 3x − 6 ⇒ x = 5.")
            )
        ),
        "HSS-CP" to StandardCheckTriplet(
            regular = listOf(
                reg("If P(A ∩ B) = 0.18 and P(B) = 0.60, find P(A | B).", listOf("0.30", "0.108", "0.78"), 0, "0.18 / 0.60 = 0.30."),
                reg("Mean = 70, SD = 5. Z-score of x = 80?", listOf("+2.0", "+10", "−2.0"), 0, "(80 − 70)/5 = 2.0.")
            ),
            increased = listOf(
                inc("P(A) = 0.5, P(B) = 0.4. If A and B are independent, what is P(A ∩ B)?", listOf("0.20", "0.90", "0.10"), 0, "For independent events, P(A ∩ B) = P(A)P(B) = 0.20."),
                inc("In a normal distribution, a value has z = −1.5 when μ = 60 and σ = 4. Find x.", listOf("54", "66", "58.5"), 0, "x = 60 + (−1.5)(4) = 54.")
            ),
            maximum = listOf(
                maxQ("P(A) = 0.4, P(B) = 0.5, P(A ∪ B) = 0.7. Are A and B independent?", listOf("Yes, since P(A ∩ B) = 0.2 = P(A)P(B)", "No, since P(A ∩ B) = 0", "No, because 0.4 + 0.5 ≠ 0.7"), 0, "P(A ∩ B) = 0.4 + 0.5 − 0.7 = 0.20 = 0.4 × 0.5."),
                maxQ("Which margin of error is smaller for estimating a population proportion at 95% confidence?", listOf("Random sample of n = 1,600", "Random sample of n = 400", "Both are identical"), 0, "Margin of error scales as 1/√n; quadrupling n halves the margin of error.")
            )
        ),

        // Grade 11 IB DP AA
        "IB-AA1" to StandardCheckTriplet(
            regular = listOf(
                reg("Coefficient of x² in (1 + 2x)³?", listOf("12", "6", "4"), 0, "C(3,2)·1·(2x)² = 12x²."),
                reg("Infinite sum of 8 + 4 + 2 + ...?", listOf("16", "14", "Diverges"), 0, "8 / (1 − ½) = 16.")
            ),
            increased = listOf(
                inc("Solve ln(x + 1) − ln(x − 1) = ln 3.", listOf("x = 2", "x = 3", "x = 1"), 0, "(x + 1)/(x − 1) = 3 ⇒ x + 1 = 3x − 3 ⇒ 2x = 4 ⇒ x = 2."),
                inc("Find the constant (x⁰) term in (x + 2/x)⁴.", listOf("24", "16", "8"), 0, "C(4,2)·x²·(2/x)² = 6 × 4 = 24.")
            ),
            maximum = listOf(
                maxQ("A geometric series has u₁ = 12 and S_∞ = 18. Find the common ratio r.", listOf("1/3", "2/3", "1/2"), 0, "12 / (1 − r) = 18 ⇒ 1 − r = 2/3 ⇒ r = 1/3."),
                maxQ("Use change of base to evaluate log₄(8) + log₈(4).", listOf("13/6", "2", "5/2"), 0, "log₄(8) = 3/2 and log₈(4) = 2/3; 3/2 + 2/3 = 13/6.")
            )
        ),
        "IB-AA2" to StandardCheckTriplet(
            regular = listOf(
                reg("Vertical asymptote of f(x) = (x + 1)/(x − 5)?", listOf("x = 5", "y = 1", "x = −1"), 0, "Denominator vanishes at x = 5."),
                reg("Modulus of z = 6 − 8i?", listOf("10", "14", "2"), 0, "√(6² + (−8)²) = 10.")
            ),
            increased = listOf(
                inc("Find the horizontal asymptote of y = (3x − 7)/(2x + 5).", listOf("y = 3/2", "y = −7/5", "x = −5/2"), 0, "Ratio of leading coefficients = 3/2."),
                inc("Write z = −2 + 2i in polar modulus-argument form (θ ∈ (−π, π]).", listOf("2√2 · e^(i·3π/4)", "2√2 · e^(i·π/4)", "4 · e^(i·3π/4)"), 0, "|z| = √8 = 2√2; in QII with |x|=|y|, arg(z) = 3π/4.")
            ),
            maximum = listOf(
                maxQ("Given z₁ = 2e^(iπ/3) and z₂ = 3e^(iπ/6), evaluate z₁ · z₂.", listOf("6i", "6", "−6i"), 0, "Multiply moduli 2×3 = 6 and add angles π/3 + π/6 = π/2 ⇒ 6e^(iπ/2) = 6i."),
                maxQ("If f(x) = (2x + a)/(x − 3) passes through (4, 10) and has vertical asymptote x = 3, find f⁻¹(4).", listOf("7", "5", "6"), 0, "At (4,10): (8+a)/1 = 10 ⇒ a = 2; solve (2x+2)/(x−3) = 4 ⇒ 2x+2 = 4x−12 ⇒ x = 7.")
            )
        ),
        "IB-AA4" to StandardCheckTriplet(
            regular = listOf(
                reg("In N(50, 10²), ~what % fall in [40, 60]?", listOf("68%", "95%", "99.7%"), 0, "Empirical rule: ~68% within μ ± 1σ."),
                reg("If X ~ B(10, 0.4), what is E[X]?", listOf("4", "2.4", "6"), 0, "np = 10 × 0.4 = 4.")
            ),
            increased = listOf(
                inc("X ~ B(n, p) has mean 6 and variance 4.2. Find p.", listOf("0.3", "0.7", "0.2"), 0, "Var(X)/E[X] = 1 − p = 4.2/6 = 0.7 ⇒ p = 0.3."),
                inc("Two fair dice are rolled. Given the sum is 6, what is P(at least one die shows 2)?", listOf("2/5", "1/5", "1/3"), 0, "Sum=6 outcomes: (1,5),(2,4),(3,3),(4,2),(5,1) (5 total); two have a 2 ⇒ 2/5.")
            ),
            maximum = listOf(
                maxQ("1% of parts fail. Test detects failure with 90% sensitivity and 5% false positive. Given a positive test, find P(failed).", listOf("90/585 ≈ 0.154", "0.90", "0.50"), 0, "0.01(0.90) / [0.01(0.90) + 0.99(0.05)] = 0.009 / 0.0585 ≈ 0.154."),
                maxQ("X ~ N(μ, σ²). If P(X > 20) = 0.1587 (z ≈ 1.0) and P(X < 12) = 0.1587 (z ≈ −1.0), find μ and σ.", listOf("μ = 16, σ = 4", "μ = 16, σ = 8", "μ = 14, σ = 4"), 0, "μ = (20+12)/2 = 16, and μ + σ = 20 ⇒ σ = 4.")
            )
        ),
        "IB-AA5" to StandardCheckTriplet(
            regular = listOf(
                reg("Derivative of f(x) = e^(5x)?", listOf("5e^(5x)", "e^(5x)", "5x·e^(5x−1)"), 0, "Chain rule multiplies by derivative of 5x."),
                reg("Evaluate ∫₀² 3x² dx.", listOf("8", "12", "6"), 0, "[x³]₀² = 8.")
            ),
            increased = listOf(
                inc("Find the stationary point x-values of f(x) = x³ − 3x² − 9x + 2.", listOf("x = −1 and x = 3", "x = 1 and x = −3", "x = 0 and x = 2"), 0, "f'(x) = 3x² − 6x − 9 = 3(x − 3)(x + 1) = 0 ⇒ x = −1, 3."),
                inc("Evaluate ∫₁⁴ (2/√x) dx.", listOf("4", "2", "6"), 0, "Antiderivative is 4√x; 4(2 − 1) = 4.")
            ),
            maximum = listOf(
                maxQ("Find the area enclosed between y = x² and y = 2x.", listOf("4/3", "8/3", "2/3"), 0, "Intersections x = 0, 2; ∫₀² (2x − x²) dx = [x² − x³/3]₀² = 4 − 8/3 = 4/3."),
                maxQ("Differentiate y = x² · ln(x) at x = e.", listOf("3e", "2e", "e"), 0, "Product rule: y' = 2x ln x + x; at x = e: 2e(1) + e = 3e.")
            )
        )
    )
}
