package com.example.domain.curriculum

import com.example.domain.model.StandardCheckDifficulty
import com.example.domain.model.StandardQuickCheck

internal data class StandardCheckTriplet(
    val regular: List<StandardQuickCheck>,
    val increased: List<StandardQuickCheck>,
    val maximum: List<StandardQuickCheck>
)

internal fun reg(q: String, opts: List<String>, ans: Int, exp: String) =
    StandardQuickCheck(q, opts, ans, exp, StandardCheckDifficulty.REGULAR)

internal fun inc(q: String, opts: List<String>, ans: Int, exp: String) =
    StandardQuickCheck(q, opts, ans, exp, StandardCheckDifficulty.INCREASED)

internal fun maxQ(q: String, opts: List<String>, ans: Int, exp: String) =
    StandardQuickCheck(q, opts, ans, exp, StandardCheckDifficulty.MAXIMUM)

internal object StandardChecksMiddle {

    val byCode: Map<String, StandardCheckTriplet> = mapOf(
        // Grade 6 CCSSM
        "6.RP" to StandardCheckTriplet(
            regular = listOf(
                reg("What is 25% of 80?", listOf("20", "16", "25"), 0, "25% equals 1/4, and (25 / 100) × 80 = 20."),
                reg("If 5 notebooks cost $15, what is the unit price per notebook?", listOf("$3", "$5", "$10"), 0, "Divide total cost by count: $15 / 5 = $3 per notebook.")
            ),
            increased = listOf(
                inc("A pump fills 45 liters in 3 minutes. At that rate, how many liters does it pump in 7 minutes?", listOf("105 L", "95 L", "135 L"), 0, "Unit rate is 45 / 3 = 15 L/min, so in 7 minutes it pumps 15 × 7 = 105 L."),
                inc("18 is 30% of what number?", listOf("60", "54", "5.4"), 0, "Whole = Part / 0.30 = 18 / 0.30 = 60.")
            ),
            maximum = listOf(
                maxQ("Store A sells 4 packs for $14.00. Store B sells 6 packs for $20.40. Which is cheaper per pack and by how much?", listOf("Store B by $0.10/pack", "Store A by $0.10/pack", "Store B by $0.40/pack"), 0, "Store A = $14/4 = $3.50/pack; Store B = $20.40/6 = $3.40/pack ($0.10 cheaper)."),
                maxQ("A bike originally $240 is discounted 25%, then taxed 10% on the sale price. What is the final total?", listOf("$198", "$204", "$180"), 0, "Sale price = 240 × 0.75 = $180; with 10% tax: 180 × 1.10 = $198.")
            )
        ),
        "6.NS" to StandardCheckTriplet(
            regular = listOf(
                reg("What is the GCF of 24 and 36?", listOf("12", "6", "72"), 0, "12 is the largest integer dividing both 24 and 36."),
                reg("Which value is farthest left on the number line?", listOf("−12", "−3", "0"), 0, "−12 is smaller (more negative) than −3 and 0.")
            ),
            increased = listOf(
                inc("Evaluate (5/6) ÷ (5/12).", listOf("2", "1/2", "25/72"), 0, "(5/6) × (12/5) = 12/6 = 2."),
                inc("Two buses leave at 8:00 AM. Bus A returns every 12 min and Bus B every 18 min. When do they next meet at the stop?", listOf("8:36 AM", "8:24 AM", "9:06 AM"), 0, "LCM(12, 18) = 36 minutes after 8:00 AM ⇒ 8:36 AM.")
            ),
            maximum = listOf(
                maxQ("How many 3/8-cup servings can be poured from a pitcher holding 3¾ cups?", listOf("10 servings", "9 servings", "12 servings"), 0, "3¾ = 15/4; (15/4) ÷ (3/8) = (15/4) × (8/3) = 10 servings."),
                maxQ("A diver at −18 m rises 7 m, then descends twice as far as she rose. What is her final depth?", listOf("−25 m", "−11 m", "−32 m"), 0, "−18 + 7 − 14 = −25 m.")
            )
        ),
        "6.EE" to StandardCheckTriplet(
            regular = listOf(
                reg("Which expression is equivalent to 4(2x + 3)?", listOf("8x + 12", "8x + 3", "6x + 7"), 0, "Distribute 4: 4(2x) + 4(3) = 8x + 12."),
                reg("Solve x + 11 = 29.", listOf("x = 18", "x = 40", "x = 19"), 0, "Subtract 11 from both sides: 29 − 11 = 18.")
            ),
            increased = listOf(
                inc("Evaluate 3a² − 2b when a = 4 and b = 5.", listOf("38", "134", "14"), 0, "3(4²) − 2(5) = 3(16) − 10 = 48 − 10 = 38."),
                inc("Simplify 5(x + 2) + 3(x − 1) by combining like terms.", listOf("8x + 7", "8x + 1", "8x + 9"), 0, "5x + 10 + 3x − 3 = 8x + 7.")
            ),
            maximum = listOf(
                maxQ("A rectangle has width w and length (2w + 3). Which expression represents its PERIMETER?", listOf("6w + 6", "3w + 3", "2w² + 3w"), 0, "P = 2(w + 2w + 3) = 2(3w + 3) = 6w + 6."),
                maxQ("If 6x = 42 and y = 2x − 5, what is the value of y²?", listOf("81", "9", "49"), 0, "x = 7, so y = 2(7) − 5 = 9, and y² = 81.")
            )
        ),
        "6.G" to StandardCheckTriplet(
            regular = listOf(
                reg("A triangle has base 10 m and height 6 m. What is its area?", listOf("30 m²", "60 m²", "16 m²"), 0, "A = ½ × 10 × 6 = 30 m²."),
                reg("What is the volume of a 2 cm × 3 cm × 5 cm prism?", listOf("30 cm³", "10 cm³", "62 cm³"), 0, "V = 2 × 3 × 5 = 30 cm³.")
            ),
            increased = listOf(
                inc("Find the surface area of a cube whose edge length is 4 cm.", listOf("96 cm²", "64 cm²", "48 cm²"), 0, "A cube has 6 faces of area 4² = 16 cm², so SA = 6 × 16 = 96 cm²."),
                inc("A trapezoid has parallel bases 6 m and 10 m, and height 5 m. Find its area.", listOf("40 m²", "80 m²", "30 m²"), 0, "A = ½(b₁ + b₂)h = ½(6 + 10)(5) = 40 m².")
            ),
            maximum = listOf(
                maxQ("A rectangular prism has base 4.5 m by 2 m and volume 54 m³. What is its height?", listOf("6 m", "9 m", "4.5 m"), 0, "Base area = 4.5 × 2 = 9 m², so height = 54 / 9 = 6 m."),
                maxQ("An L-shaped patio combines a 6×4 m rectangle and a 4×3 m triangle. What is the total area?", listOf("30 m²", "36 m²", "24 m²"), 0, "Rectangle = 24 m²; triangle = ½(4)(3) = 6 m²; total = 30 m².")
            )
        ),
        "6.SP" to StandardCheckTriplet(
            regular = listOf(
                reg("For Q₁ = 14 and Q₃ = 29, what is the IQR?", listOf("15", "43", "21.5"), 0, "IQR = Q₃ − Q₁ = 29 − 14 = 15."),
                reg("What is the median of {3, 7, 9, 14, 20}?", listOf("9", "10.6", "7"), 0, "The middle ordered value is 9.")
            ),
            increased = listOf(
                inc("What is the mean absolute deviation (MAD) of {2, 4, 6, 8}?", listOf("2", "5", "4"), 0, "Mean = 5; deviations |2−5|=3, |4−5|=1, |6−5|=1, |8−5|=3; average = 8/4 = 2."),
                inc("Four quiz scores have mean 80. If a fifth score of 95 is added, what is the new mean?", listOf("83", "87.5", "85"), 0, "Sum = 4(80) + 95 = 415; new mean = 415 / 5 = 83.")
            ),
            maximum = listOf(
                maxQ("In {10, 12, 12, 14, 15, 65}, why is the median (13) better than the mean (21.3) for typical center?", listOf("Outlier 65 pulls the mean far right", "Median ignores half the data", "Mean cannot be used with even counts"), 0, "Extreme outlier 65 inflates the mean, whereas median resists outliers."),
                maxQ("A dataset {5, 8, 10, 12, x} has median 10 and mean 11. What is x?", listOf("20", "15", "11"), 0, "Total sum must be 5 × 11 = 55; 5 + 8 + 10 + 12 = 35, so x = 20 (median stays 10).")
            )
        ),

        // Grade 7 CCSSM
        "7.RP" to StandardCheckTriplet(
            regular = listOf(
                reg("If y is proportional to x and y = 18 when x = 6, what is k?", listOf("3", "12", "108"), 0, "k = y / x = 18 / 6 = 3."),
                reg("A $50 item gets a 10% markup. What is the new price?", listOf("$55", "$60", "$45"), 0, "50 × 1.10 = $55.")
            ),
            increased = listOf(
                inc("A map scale is 1.5 cm : 12 km. Two towns are 5 cm apart on the map. How far apart are they really?", listOf("40 km", "36 km", "60 km"), 0, "1 cm represents 12 / 1.5 = 8 km; 5 × 8 = 40 km."),
                inc("A store marks up a $40 coat by 50%, then discounts the marked price by 20%. Find the final price.", listOf("$48", "$52", "$42"), 0, "After markup: 40 × 1.5 = $60; after 20% off: 60 × 0.8 = $48.")
            ),
            maximum = listOf(
                maxQ("After a 15% tax, a bill totals $92. What was the pre-tax subtotal?", listOf("$80", "$78.20", "$77"), 0, "Subtotal × 1.15 = 92 ⇒ Subtotal = 92 / 1.15 = $80."),
                maxQ("An estimate of 75 units turns out to have an actual value of 60 units. What is the percent error?", listOf("25%", "20%", "15%"), 0, "Percent error = |75 − 60| / 60 = 15 / 60 = 25%.")
            )
        ),
        "7.NS" to StandardCheckTriplet(
            regular = listOf(
                reg("What is (−3/4) × (−8/9)?", listOf("2/3", "−2/3", "−24/36"), 0, "Negative × negative = positive: 24/36 = 2/3."),
                reg("Evaluate −7 − (−12).", listOf("5", "−19", "−5"), 0, "Subtracting −12 adds 12: −7 + 12 = 5.")
            ),
            increased = listOf(
                inc("Evaluate (−2.4) ÷ (0.6) + (−1.5).", listOf("−5.5", "2.5", "−2.5"), 0, "−2.4 / 0.6 = −4.0; −4.0 + (−1.5) = −5.5."),
                inc("Simplify (1/2 − 5/6) × (−3/2).", listOf("1/2", "−1/2", "2"), 0, "1/2 − 5/6 = −1/3; (−1/3)(−3/2) = +1/2.")
            ),
            maximum = listOf(
                maxQ("Temperature drops 3.5°C per hour for 4 hours from 6°C, then rises 2.2°C. What is the final temperature?", listOf("−5.8°C", "−8.0°C", "−10.2°C"), 0, "6 − 4(3.5) + 2.2 = 6 − 14 + 2.2 = −5.8°C."),
                maxQ("Evaluate (−3/5) ÷ (9/10) − (−1/3).", listOf("−1/3", "−1", "1/3"), 0, "(−3/5)(10/9) = −2/3; −2/3 + 1/3 = −1/3.")
            )
        ),
        "7.EE" to StandardCheckTriplet(
            regular = listOf(
                reg("What is the solution to 5x − 8 = 27?", listOf("x = 7", "x = 3.8", "x = 19"), 0, "5x = 35 ⇒ x = 7."),
                reg("Solve 2(x + 3) = 14.", listOf("x = 4", "x = 5.5", "x = 10"), 0, "x + 3 = 7 ⇒ x = 4.")
            ),
            increased = listOf(
                inc("Solve −4x + 9 ≤ 29.", listOf("x ≥ −5", "x ≤ −5", "x ≥ 5"), 0, "−4x ≤ 20; dividing by −4 flips sign: x ≥ −5."),
                inc("Solve ⅔x − 5 = 7.", listOf("x = 18", "x = 8", "x = 3"), 0, "⅔x = 12 ⇒ x = 12 × (3/2) = 18.")
            ),
            maximum = listOf(
                maxQ("A taxi charges $4.50 base plus $2.25/km. With at most $27, what is the maximum distance d?", listOf("d ≤ 10 km", "d ≤ 12 km", "d ≤ 14 km"), 0, "4.50 + 2.25d ≤ 27 ⇒ 2.25d ≤ 22.50 ⇒ d ≤ 10 km."),
                maxQ("Solve 3(2x − 4) + 5 = 4x + 7.", listOf("x = 7", "x = 3", "x = 9"), 0, "6x − 7 = 4x + 7 ⇒ 2x = 14 ⇒ x = 7.")
            )
        ),
        "7.G" to StandardCheckTriplet(
            regular = listOf(
                reg("Two angles are supplementary and one is 65°. What is the other?", listOf("115°", "25°", "125°"), 0, "180° − 65° = 115°."),
                reg("A circle has radius 4 cm. What is its circumference?", listOf("8π cm", "16π cm", "4π cm"), 0, "C = 2πr = 8π cm.")
            ),
            increased = listOf(
                inc("A circular garden has circumference 18π m. What is its area?", listOf("81π m²", "18π m²", "324π m²"), 0, "2πr = 18π ⇒ r = 9 m; A = π(9²) = 81π m²."),
                inc("Two vertical angles measure (3x + 10)° and (5x − 24)°. Find x.", listOf("17", "14", "24"), 0, "Vertical angles are equal: 3x + 10 = 5x − 24 ⇒ 2x = 34 ⇒ x = 17.")
            ),
            maximum = listOf(
                maxQ("A triangular prism has right-triangle base legs 5 cm and 12 cm, and prism length 10 cm. Find its total surface area.", listOf("360 cm²", "300 cm²", "330 cm²"), 0, "Hypotenuse = 13; 2 bases = 2(30)=60; 3 side faces = (5+12+13)×10 = 300; total = 360 cm²."),
                maxQ("A scale model uses ratio 1:20. If a scaled window has area 3 cm², what is the real window's area?", listOf("1,200 cm²", "60 cm²", "400 cm²"), 0, "Area scales by k² = 20² = 400: 3 × 400 = 1,200 cm².")
            )
        ),
        "7.SP" to StandardCheckTriplet(
            regular = listOf(
                reg("3 of 50 sampled bolts are defective. Expected defects in 1,000 bolts?", listOf("60 bolts", "30 bolts", "150 bolts"), 0, "(3/50) × 1,000 = 60 bolts."),
                reg("Two fair coins are tossed. What is P(both Heads)?", listOf("1/4", "1/2", "3/4"), 0, "(1/2) × (1/2) = 1/4.")
            ),
            increased = listOf(
                inc("A spinner has 4 equal sectors (Red, Blue, Green, Yellow) and a 6-sided die is rolled. Find P(Blue and even number).", listOf("1/8", "1/4", "3/10"), 0, "P(Blue) = 1/4, P(even) = 3/6 = 1/2 ⇒ (1/4)(1/2) = 1/8."),
                inc("Which survey sample is LEAST biased for predicting whole-school lunch preferences?", listOf("Randomly picking 60 students from the school roster", "Surveying the first 60 athletes at practice", "Asking 60 honors math students"), 0, "Simple random sampling from the full roster avoids selection bias.")
            ),
            maximum = listOf(
                maxQ("A bag has 4 red and 2 green chips. Two are drawn WITH replacement. What is P(at least one green)?", listOf("5/9", "4/9", "1/3"), 0, "1 − P(both red) = 1 − (4/6)² = 1 − 4/9 = 5/9."),
                maxQ("Two fair 6-sided dice are rolled. What is the probability their sum is 9?", listOf("1/9", "1/12", "5/36"), 0, "Pairs summing to 9: (3,6),(4,5),(5,4),(6,3) = 4 of 36 outcomes = 1/9.")
            )
        ),

        // Grade 8 CCSSM
        "8.NS" to StandardCheckTriplet(
            regular = listOf(
                reg("Which number is irrational?", listOf("√11", "0.333...", "−7/4"), 0, "11 is not a perfect square, so √11 is non-terminating and non-repeating."),
                reg("Between which two consecutive integers does √30 lie?", listOf("5 and 6", "4 and 5", "6 and 7"), 0, "25 < 30 < 36 ⇒ 5 < √30 < 6.")
            ),
            increased = listOf(
                inc("Convert repeating decimal 0.454545... to a simplified fraction.", listOf("5/11", "45/100", "9/20"), 0, "100x − x = 45 ⇒ 99x = 45 ⇒ x = 45/99 = 5/11."),
                inc("Order from least to greatest: √10, π, 3.2.", listOf("π, √10, 3.2", "√10, π, 3.2", "3.2, π, √10"), 0, "π ≈ 3.14, √10 ≈ 3.162, and 3.2 = 3.20.")
            ),
            maximum = listOf(
                maxQ("To the nearest tenth, what is the best approximation of √75?", listOf("8.7", "8.2", "9.1"), 0, "8.6² = 73.96 and 8.7² = 75.69; 75 is closer to 75.69 than 73.96 ⇒ 8.7."),
                maxQ("A square tile has area 50 cm². Between what two tenths does its side length fall?", listOf("7.0 cm and 7.1 cm", "7.1 cm and 7.2 cm", "6.9 cm and 7.0 cm"), 0, "7.0² = 49 < 50 < 50.41 = 7.1².")
            )
        ),
        "8.EE" to StandardCheckTriplet(
            regular = listOf(
                reg("Slope of the line through (1, 2) and (4, 11)?", listOf("3", "1/3", "9"), 0, "(11 − 2) / (4 − 1) = 9 / 3 = 3."),
                reg("Simplify 5⁻² as a fraction.", listOf("1/25", "−25", "−10"), 0, "5⁻² = 1 / 5² = 1/25.")
            ),
            increased = listOf(
                inc("Simplify (3x²)³ / (9x⁴).", listOf("3x²", "x²", "3x"), 0, "(3x²)³ = 27x⁶; 27x⁶ / 9x⁴ = 3x²."),
                inc("Solve the system: y = 2x − 1 and 3x + y = 14.", listOf("(3, 5)", "(5, 9)", "(2, 3)"), 0, "3x + (2x − 1) = 14 ⇒ 5x = 15 ⇒ x = 3, y = 5.")
            ),
            maximum = listOf(
                maxQ("How many solutions does 4(x − 2) + 6 = 2(2x − 1) have?", listOf("Infinitely many solutions", "Zero solutions", "Exactly one solution"), 0, "Both sides simplify to 4x − 2 = 4x − 2 (identity)."),
                maxQ("Compute (4.2 × 10⁷) ÷ (6.0 × 10²) in scientific notation.", listOf("7.0 × 10⁴", "7.0 × 10⁵", "0.7 × 10⁵"), 0, "4.2/6.0 = 0.7; 0.7 × 10⁵ = 7.0 × 10⁴.")
            )
        ),
        "8.F" to StandardCheckTriplet(
            regular = listOf(
                reg("Which equation defines a NONLINEAR function?", listOf("y = 3x² + 1", "y = −4x + 7", "y = ½x"), 0, "y = 3x² + 1 has an x² term, so rate of change is not constant."),
                reg("In y = −3x + 8, what is the initial value (y-intercept)?", listOf("8", "−3", "−8"), 0, "At x = 0, y = 8.")
            ),
            increased = listOf(
                inc("Line A has equation y = 4x − 2. Line B passes through (0, 5) and (2, 11). Which has a greater rate of change?", listOf("Line A (4 vs 3)", "Line B (6 vs 4)", "Both equal 4"), 0, "Line B slope = (11 − 5)/(2 − 0) = 3 < 4."),
                inc("Which table cannot represent a function of x?", listOf("{(1, 4), (2, 5), (1, 7)}", "{(1, 4), (2, 4), (3, 4)}", "{(0, 1), (1, 2), (2, 5)}"), 0, "Input x = 1 maps to two different outputs (4 and 7).")
            ),
            maximum = listOf(
                maxQ("A drone descends steadily from 120 m at 6 m/s for 10 s, hovers for 5 s, then climbs at 4 m/s. Height at t = 20 s?", listOf("80 m", "60 m", "100 m"), 0, "At t=10: 120 − 60 = 60 m; at t=15: still 60 m; at t=20: 60 + 4(5) = 80 m."),
                maxQ("A linear tank drains from 500 L at t = 2 min to 380 L at t = 6 min. When will it hit 0 L?", listOf("t = 18⅔ min", "t = 16 min", "t = 12⅔ min"), 0, "Rate = (380 − 500)/4 = −30 L/min; from 380 L takes 380/30 = 12⅔ more min ⇒ 6 + 12⅔ = 18⅔ min.")
            )
        ),
        "8.G" to StandardCheckTriplet(
            regular = listOf(
                reg("A cylinder and cone share radius and height. Cylinder volume is 90π cm³. Cone volume?", listOf("30π cm³", "45π cm³", "270π cm³"), 0, "V_cone = ⅓ V_cylinder = 30π cm³."),
                reg("A right triangle has legs 5 and 12. Hypotenuse?", listOf("13", "17", "√119"), 0, "√(5² + 12²) = √169 = 13.")
            ),
            increased = listOf(
                inc("Find the distance between (−2, 1) and (4, 9) using Pythagoras.", listOf("10", "14", "√28"), 0, "Δx = 6, Δy = 8 ⇒ d = √(6² + 8²) = 10."),
                inc("What sequence of rigid motions maps (2, 3) to (−3, 2)?", listOf("90° counterclockwise rotation about origin", "Reflection across x-axis", "180° rotation about origin"), 0, "(x, y) → (−y, x) maps (2, 3) to (−3, 2).")
            ),
            maximum = listOf(
                maxQ("Find the space diagonal of a 3 cm × 4 cm × 12 cm rectangular box.", listOf("13 cm", "15 cm", "19 cm"), 0, "Base diagonal = √(3² + 4²) = 5; space diagonal = √(5² + 12²) = 13 cm."),
                maxQ("A sphere of radius 3 cm is melted into a cylinder of radius 3 cm. What height h will the cylinder have?", listOf("4 cm", "3 cm", "6 cm"), 0, "⁴⁄₃π(27) = 36π = π(3²)h = 9πh ⇒ h = 4 cm.")
            )
        ),
        "8.SP" to StandardCheckTriplet(
            regular = listOf(
                reg("If a scatter plot slopes downward left-to-right, what association is shown?", listOf("Negative association", "Positive association", "No association"), 0, "As x increases, y decreases."),
                reg("In ŷ = 5x + 10, what does 10 represent?", listOf("Predicted y when x = 0", "Rate of change per unit x", "Number of data points"), 0, "10 is the y-intercept.")
            ),
            increased = listOf(
                inc("In a two-way table, 36 of 60 athletes play soccer and 12 of 40 non-athletes play soccer. Which group has a higher soccer rate?", listOf("Athletes (60% vs 30%)", "Non-athletes (40% vs 36%)", "Both equal"), 0, "36/60 = 60% vs 12/40 = 30%."),
                inc("Trend line ŷ = −2.5x + 80 models absences x vs score y. By how much does score drop per extra absence?", listOf("2.5 points", "80 points", "77.5 points"), 0, "Slope −2.5 means −2.5 points per absence.")
            ),
            maximum = listOf(
                maxQ("Data follows a U-shaped curve: high at x = 1, low at x = 5, high at x = 9. Why is a straight trend line unsuitable?", listOf("The association is strong but nonlinear", "There is zero pattern at all", "Scatter plots cannot have U shapes"), 0, "Linear trend lines miss systematic curvature (nonlinearity)."),
                maxQ("In a 2-way survey of 200 students, 80 take coding, 110 take robotics, and 30 take both. How many take NEITHER?", listOf("40", "10", "70"), 0, "At least one = 80 + 110 − 30 = 160; neither = 200 − 160 = 40.")
            )
        )
    )
}
