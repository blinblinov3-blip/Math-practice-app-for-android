package com.example.domain.curriculum

internal object StandardChecksUniversity {

    val byCode: Map<String, StandardCheckTriplet> = mapOf(
        // Tier 11: ABET/FE Calculus
        "FE-CAL1" to StandardCheckTriplet(
            regular = listOf(
                reg("Conic section x²/9 − y²/4 = 1?", listOf("Hyperbola", "Ellipse", "Parabola"), 0, "Opposite signs on x² and y² yield a hyperbola."),
                reg("Evaluate lim_{x→0} sin(3x)/x.", listOf("3", "1", "0"), 0, "L'Hôpital gives 3 cos(0)/1 = 3.")
            ),
            increased = listOf(
                inc("Evaluate lim_{x→0} (1 − cos x) / x².", listOf("1 / 2", "1", "0"), 0, "Apply L'Hôpital twice: sin x / (2x) → cos x / 2 → 1/2."),
                inc("Find the eccentricity of ellipse x²/25 + y²/9 = 1.", listOf("0.8", "0.6", "0.36"), 0, "c = √(25 − 9) = 4; e = c/a = 4/5 = 0.8.")
            ),
            maximum = listOf(
                maxQ("Evaluate lim_{x→∞} (1 + 3/x)^x.", listOf("e³", "1", "3"), 0, "Take ln: lim x ln(1 + 3/x) = lim ln(1 + 3/x)/(1/x) = 3 ⇒ limit = e³."),
                maxQ("Classify 4x² − 4xy + y² + 6x − 8 = 0 via discriminant B² − 4AC.", listOf("Parabola (B² − 4AC = 0)", "Ellipse (B² − 4AC < 0)", "Hyperbola (B² − 4AC > 0)"), 0, "B² − 4AC = (−4)² − 4(4)(1) = 16 − 16 = 0 ⇒ Parabola.")
            )
        ),
        "FE-CAL2" to StandardCheckTriplet(
            regular = listOf(
                reg("Square side grows at 2 cm/s when s = 5. Rate of area A = s²?", listOf("20 cm²/s", "10 cm²/s", "25 cm²/s"), 0, "dA/dt = 2s(ds/dt) = 2(5)(2) = 20."),
                reg("Where does f(x) = x² − 8x + 3 have a horizontal tangent?", listOf("x = 4", "x = 8", "x = −4"), 0, "2x − 8 = 0 ⇒ x = 4.")
            ),
            increased = listOf(
                inc("Maximize area A = x·y of a rectangle with perimeter 2x + y = 100 (bounded by a river).", listOf("1,250", "625", "2,500"), 0, "A = x(100 − 2x); A' = 100 − 4x = 0 ⇒ x = 25, y = 50 ⇒ 1,250."),
                inc("Find dy/dx at (1, 2) on implicit curve x² + xy + y² = 7.", listOf("−4 / 5", "−2 / 5", "4 / 5"), 0, "2x + y + xy' + 2yy' = 0 ⇒ 4 + 5y' = 0 ⇒ y' = −4/5.")
            ),
            maximum = listOf(
                maxQ("A 10 m ladder slides down a wall; base moves right at 1.2 m/s when base is 6 m out. Top speed downward?", listOf("0.9 m/s", "1.6 m/s", "1.2 m/s"), 0, "y = √(100−36) = 8; x x' + y y' = 0 ⇒ 6(1.2) + 8 y' = 0 ⇒ |y'| = 7.2/8 = 0.9 m/s."),
                maxQ("Find the inflection point x-coordinate of f(x) = x·e^(−x).", listOf("x = 2", "x = 1", "x = 0"), 0, "f'(x) = (1−x)e^(−x), f''(x) = (x−2)e^(−x) = 0 ⇒ x = 2.")
            )
        ),
        "FE-CAL3" to StandardCheckTriplet(
            regular = listOf(
                reg("Best choice for u in ∫ x·e^x dx by integration by parts?", listOf("u = x", "u = e^x", "u = x·e^x"), 0, "Differentiating x reduces degree to 0."),
                reg("Evaluate ∫₀¹ 4x³ dx.", listOf("1", "4", "1/4"), 0, "[x⁴]₀¹ = 1.")
            ),
            increased = listOf(
                inc("Evaluate ∫₁^e (ln x / x) dx.", listOf("1 / 2", "1", "e − 1"), 0, "u = ln x, du = dx/x ⇒ ∫₀¹ u du = 1/2."),
                inc("Evaluate ∫₀^{π/2} sin(x) cos³(x) dx.", listOf("1 / 4", "1 / 2", "1 / 3"), 0, "u = cos x, du = −sin x dx ⇒ [−u⁴/4]₁⁰ = 1/4.")
            ),
            maximum = listOf(
                maxQ("Evaluate ∫₀^1 x·e^(−x) dx using integration by parts.", listOf("1 − 2e⁻¹", "1 − e⁻¹", "2e⁻¹"), 0, "[−x e^(−x) − e^(−x)]₀¹ = (−2e⁻¹) − (−1) = 1 − 2e⁻¹."),
                maxQ("Use partial fractions to evaluate ∫₂³ 1 / (x² − 1) dx.", listOf("½ ln(3/2)", "ln(3/2)", "½ ln(2)"), 0, "½[ln|(x−1)/(x+1)|]₂³ = ½[ln(2/4) − ln(1/3)] = ½ ln(3/2).")
            )
        ),
        "FE-CAL4" to StandardCheckTriplet(
            regular = listOf(
                reg("Integrand for arc length of y = f(x)?", listOf("√(1 + [f'(x)]²)", "π[f(x)]²", "1 + f'(x)"), 0, "ds = √(1 + [y']²) dx."),
                reg("Disk volume rotating y = 3 on [0, 2] around x-axis?", listOf("18π", "9π", "6π"), 0, "π(3²)(2) = 18π.")
            ),
            increased = listOf(
                inc("Arc length of y = (2/3)x^(3/2) on [0, 3]?", listOf("14 / 3", "4", "8 / 3"), 0, "y' = √x ⇒ ∫₀³ √(1 + x) dx = (2/3)[(1+x)^(3/2)]₀³ = (2/3)(8 − 1) = 14/3."),
                inc("Find x-centroid x̄ of right triangle bounded by y = 0, x = 6, y = x/2.", listOf("4", "3", "2"), 0, "Triangle centroid is 2/3 from acute vertex (0,0) toward x=6: (2/3)(6) = 4.")
            ),
            maximum = listOf(
                maxQ("Find the volume rotating the region between y = x and y = x² (0 ≤ x ≤ 1) about the x-axis (washer method).", listOf("2π / 15", "π / 3", "π / 6"), 0, "π ∫₀¹ (x² − x⁴) dx = π(1/3 − 1/5) = 2π/15."),
                maxQ("By Pappus's Centroid Theorem, revolving a disk of radius 1 centered at (4, 0) around the y-axis yields torus volume?", listOf("8π²", "4π²", "16π²"), 0, "V = (2π R) · A = 2π(4) · π(1²) = 8π².")
            )
        ),

        // Tier 12: FE Linear Algebra
        "FE-LA1" to StandardCheckTriplet(
            regular = listOf(
                reg("If 3×3 matrix A has det(A) = 5, what is det(2A)?", listOf("40", "10", "25"), 0, "2³ × 5 = 40."),
                reg("Inverse of [[1, 0], [0, 4]]?", listOf("[[1, 0], [0, 0.25]]", "[[4, 0], [0, 1]]", "[[−1, 0], [0, −4]]"), 0, "Invert diagonal entries.")
            ),
            increased = listOf(
                inc("If det(A) = 3 and det(B) = −2 for 3×3 matrices, find det(Aᵀ B⁻¹).", listOf("−3 / 2", "−6", "3 / 2"), 0, "det(Aᵀ)/det(B) = 3 / (−2) = −3/2."),
                inc("What is the rank of [[1, 2, 3], [2, 4, 6], [0, 1, 1]]?", listOf("2", "3", "1"), 0, "Row 2 = 2×Row 1; Rows 1 & 3 are independent ⇒ rank = 2.")
            ),
            maximum = listOf(
                maxQ("Solve for c in [[2, c], [4, 10]] if the matrix is singular.", listOf("c = 5", "c = 20", "c = 2"), 0, "2(10) − 4c = 0 ⇒ 4c = 20 ⇒ c = 5."),
                maxQ("For orthogonal matrix Q (QᵀQ = I), what are the possible values of det(Q)?", listOf("±1", "0 only", "Any positive real"), 0, "det(QᵀQ) = (det Q)² = det(I) = 1 ⇒ det(Q) = ±1.")
            )
        ),
        "FE-LA2" to StandardCheckTriplet(
            regular = listOf(
                reg("2×2 matrix has trace 10 and det 21. Eigenvalues?", listOf("3 and 7", "4 and 6", "1 and 21"), 0, "3 + 7 = 10, 3 × 7 = 21."),
                reg("If Av = 4v for v ≠ 0, what is λ?", listOf("4", "1/4", "0"), 0, "By definition Av = λv.")
            ),
            increased = listOf(
                inc("3×3 matrix M has eigenvalues 2, −1, and 5. Find trace(M) and det(M).", listOf("trace = 6, det = −10", "trace = −10, det = 6", "trace = 8, det = 10"), 0, "Sum = 2−1+5 = 6; product = 2(−1)(5) = −10."),
                inc("If A is invertible and Av = 5v, what is the eigenvalue of A⁻¹ for v?", listOf("1 / 5", "−5", "5"), 0, "Apply A⁻¹ to Av = 5v ⇒ v = 5 A⁻¹v ⇒ A⁻¹v = (1/5)v.")
            ),
            maximum = listOf(
                maxQ("Find eigenvalues of [[1, 2, 0], [0, 4, 3], [0, 0, −2]].", listOf("1, 4, −2", "1, 2, 3", "0, 4, −2"), 0, "Eigenvalues of a triangular matrix are its diagonal entries."),
                maxQ("For skew-symmetric real 3×3 matrix K (Kᵀ = −K), what MUST one real eigenvalue equal?", listOf("0 (since det(K) = det(−K) = −det(K))", "1", "−1"), 0, "In odd dimension 3, det(K) = (−1)³ det(K) ⇒ det(K) = 0, forcing eigenvalue 0.")
            )
        ),
        "FE-VEC" to StandardCheckTriplet(
            regular = listOf(
                reg("Area of parallelogram spanned by ⟨3,0,0⟩ and ⟨0,4,0⟩?", listOf("12", "7", "6"), 0, "|u × v| = 12."),
                reg("Dot product ⟨2, −1, 3⟩ · ⟨4, 5, 1⟩?", listOf("6", "16", "0"), 0, "8 − 5 + 3 = 6.")
            ),
            increased = listOf(
                inc("Vector projection of u = ⟨4, 3, 0⟩ onto v = ⟨1, 1, 0⟩?", listOf("⟨3.5, 3.5, 0⟩", "⟨7, 7, 0⟩", "⟨2, 1.5, 0⟩"), 0, "[(u·v)/(v·v)]v = (7/2)⟨1,1,0⟩ = ⟨3.5, 3.5, 0⟩."),
                inc("Force F = ⟨0, 10, 0⟩ N acts at position r = ⟨3, 0, 0⟩ m. Moment M = r × F?", listOf("⟨0, 0, 30⟩ N·m", "⟨0, 0, −30⟩ N·m", "⟨30, 0, 0⟩ N·m"), 0, "3i × 10j = 30k.")
            ),
            maximum = listOf(
                maxQ("Area of TRIANGLE with vertices A(1,0,0), B(1,3,0), C(1,0,4)?", listOf("6", "12", "5"), 0, "AB = ⟨0,3,0⟩, AC = ⟨0,0,4⟩; ½|AB × AC| = ½|⟨12,0,0⟩| = 6."),
                maxQ("Find the scalar component of F = ⟨6, −2, 3⟩ parallel to unit vector n = ⟨2/3, 2/3, 1/3⟩.", listOf("11/3", "7/3", "5"), 0, "6(2/3) − 2(2/3) + 3(1/3) = (12 − 4 + 3)/3 = 11/3.")
            )
        ),

        // Tier 13: FE Multivariable
        "FE-MVC1" to StandardCheckTriplet(
            regular = listOf(
                reg("Direction of fastest increase of scalar field f(x, y)?", listOf("∇f", "−∇f", "Perpendicular to ∇f"), 0, "D_u f is maximized along ∇f."),
                reg("For f(x, y) = 3x²y, find ∂f/∂y.", listOf("3x²", "6xy", "3x² + y"), 0, "Treat x constant.")
            ),
            increased = listOf(
                inc("Directional derivative of f(x, y) = x² + xy at (1, 2) in direction ⟨3/5, 4/5⟩?", listOf("16 / 5", "4", "12 / 5"), 0, "∇f = ⟨2x+y, x⟩ = ⟨4, 1⟩; 4(3/5) + 1(4/5) = 16/5."),
                inc("Equation of tangent plane to z = x² + y² at (1, 2, 5)?", listOf("2x + 4y − z = 5", "x + 2y − z = 0", "2x + 4y + z = 15"), 0, "z − 5 = 2(x − 1) + 4(y − 2) ⇒ 2x + 4y − z = 5.")
            ),
            maximum = listOf(
                maxQ("Classify critical point (0, 0) of f(x, y) = x² − y² + 3 using Hessian D = f_xx f_yy − f_xy².", listOf("Saddle point (D = −4 < 0)", "Local minimum", "Local maximum"), 0, "f_xx = 2, f_yy = −2, f_xy = 0 ⇒ D = −4 < 0 ⇒ Saddle."),
                maxQ("If z = x²y and x = t², y = 3t, find dz/dt at t = 1 by multivariable chain rule.", listOf("15", "12", "9"), 0, "z = 3t⁵ ⇒ dz/dt = 15t⁴ = 15 (or 2xy(2t) + x²(3) = 12 + 3 = 15).")
            )
        ),
        "FE-MVC2" to StandardCheckTriplet(
            regular = listOf(
                reg("If F = ∇φ is conservative, what is ∇ × F?", listOf("0 (zero vector)", "∇²φ", "1"), 0, "Curl of any gradient is zero."),
                reg("Divergence of F = ⟨2x, 3y, 4z⟩?", listOf("9", "24", "0"), 0, "2 + 3 + 4 = 9.")
            ),
            increased = listOf(
                inc("Find k so the 2D vector field F = ⟨kxy, 3x²⟩ is conservative.", listOf("k = 6", "k = 3", "k = 1.5"), 0, "∂Q/∂x = 6x must equal ∂P/∂y = kx ⇒ k = 6."),
                inc("Compute z-component of curl(F) for F = ⟨−y, x, 0⟩.", listOf("2", "0", "−2"), 0, "∂F₂/∂x − ∂F₁/∂y = 1 − (−1) = 2.")
            ),
            maximum = listOf(
                maxQ("By Divergence Theorem, outward flux of F = ⟨x, y, z⟩ through closed unit sphere x²+y²+z² = 1?", listOf("4π", "4π / 3", "0"), 0, "div F = 3; flux = ∭ 3 dV = 3 × (⁴⁄₃π·1³) = 4π."),
                maxQ("By Green's Theorem, circulation ∮_C (−y dx + x dy) counterclockwise around radius R = 3 circle?", listOf("18π", "9π", "6π"), 0, "∬ (1 − (−1)) dA = 2 × Area = 2 × 9π = 18π.")
            )
        ),
        "FE-MVC3" to StandardCheckTriplet(
            regular = listOf(
                reg("Work ∮_C F·dr around a closed loop for conservative F?", listOf("0", "2π", "Depends on radius"), 0, "Closed loop potential difference φ(A) − φ(A) = 0."),
                reg("Jacobian area element in polar coordinates?", listOf("r dr dθ", "dr dθ", "r² dr dθ"), 0, "dA = r dr dθ.")
            ),
            increased = listOf(
                inc("Evaluate ∬_D (x² + y²) dA over the unit disk x² + y² ≤ 1.", listOf("π / 2", "π", "π / 4"), 0, "∫₀^{2π} ∫₀¹ r² · r dr dθ = 2π(1/4) = π/2."),
                inc("Given potential φ(x, y) = x²y + y³, find ∫_C ∇φ·dr from (1, 1) to (2, 2).", listOf("14", "12", "2"), 0, "φ(2,2) − φ(1,1) = (8+8) − (1+1) = 14.")
            ),
            maximum = listOf(
                maxQ("Reverse order of integration on ∫₀¹ ∫_y¹ f(x, y) dx dy. New limits?", listOf("∫₀¹ ∫₀^x f(x, y) dy dx", "∫₀¹ ∫_x¹ f(x, y) dy dx", "∫₀¹ ∫₀¹ f(x, y) dy dx"), 0, "Region 0 ≤ y ≤ x ≤ 1 becomes 0 ≤ x ≤ 1 and 0 ≤ y ≤ x."),
                maxQ("Evaluate line integral ∫_C (2x dx + 2y dy) along parabola y = x² from (0, 0) to (3, 4).", listOf("25", "12", "7"), 0, "Conservative with φ = x² + y²: φ(3,4) − φ(0,0) = 9 + 16 = 25.")
            )
        ),

        // Tier 14: FE ODEs & Numerical
        "FE-ODE1" to StandardCheckTriplet(
            regular = listOf(
                reg("General solution for repeated root r = −3?", listOf("(C₁ + C₂t)e^(−3t)", "C₁e^(−3t) + C₂e^(3t)", "C₁ cos 3t + C₂ sin 3t"), 0, "Repeated root adds factor t."),
                reg("Solve dy/dt = −5y with y(0) = 4.", listOf("4e^(−5t)", "4e^(5t)", "4 − 5t"), 0, "First-order exponential decay.")
            ),
            increased = listOf(
                inc("Solve y'' + 6y' + 9y = 0, y(0) = 2, y'(0) = 0.", listOf("(2 + 6t)e^(−3t)", "2e^(−3t)", "(2 − 6t)e^(−3t)"), 0, "C₁ = 2; y'(0) = C₂ − 3(2) = 0 ⇒ C₂ = 6."),
                inc("Find steady-state DC response (t → ∞) of y' + 4y = 20.", listOf("y = 5", "y = 20", "y = 0"), 0, "At steady state y' = 0 ⇒ 4y = 20 ⇒ y = 5.")
            ),
            maximum = listOf(
                maxQ("Damping ratio ζ for y'' + 2y' + 25y = 0? (compare to y'' + 2ζω_n y' + ω_n² y = 0)", listOf("ζ = 0.2 (underdamped)", "ζ = 1.0 (critically damped)", "ζ = 2.0 (overdamped)"), 0, "ω_n = 5, 2ζ(5) = 2 ⇒ ζ = 0.2 < 1."),
                maxQ("Find particular solution y_p of y' − 2y = 6e^(2t).", listOf("6t · e^(2t)", "3e^(2t)", "−3e^(2t)"), 0, "Since e^(2t) is homogeneous mode, try At e^(2t) ⇒ Ae^(2t) = 6e^(2t) ⇒ A = 6.")
            )
        ),
        "FE-ODE2" to StandardCheckTriplet(
            regular = listOf(
                reg("Laplace transform of constant f(t) = 5?", listOf("5 / s", "5s", "5 / (s + 1)"), 0, "L{c} = c/s."),
                reg("Inverse Laplace of 1 / (s + 7)?", listOf("e^(−7t)", "e^(7t)", "7t"), 0, "L{e^(−at)} = 1/(s+a).")
            ),
            increased = listOf(
                inc("Find L{t² · e^(−3t)}.", listOf("2 / (s + 3)³", "1 / (s + 3)²", "6 / (s + 3)³"), 0, "L{t²} = 2/s³, shifted by s → s + 3."),
                inc("Given y(0) = 3, express L{y'(t)} in terms of Y(s).", listOf("sY(s) − 3", "sY(s) + 3", "s²Y(s) − 3s"), 0, "L{y'} = sY(s) − y(0).")
            ),
            maximum = listOf(
                maxQ("Invert F(s) = 5 / [s(s + 5)] using partial fractions.", listOf("1 − e^(−5t)", "e^(−5t) − 1", "5(1 − e^(−5t))"), 0, "5/[s(s+5)] = 1/s − 1/(s+5) ⇒ 1 − e^(−5t)."),
                maxQ("By Final Value Theorem lim_{t→∞} y(t) = lim_{s→0} s Y(s), find steady state for Y(s) = 12 / [s(s² + 3s + 4)].", listOf("3", "12", "4"), 0, "lim_{s→0} s · 12 / [s(s²+3s+4)] = 12 / 4 = 3.")
            )
        ),
        "FE-NUM1" to StandardCheckTriplet(
            regular = listOf(
                reg("When can Newton-Raphson fail or diverge?", listOf("When f'(x_n) ≈ 0", "When f is linear", "When root > 0"), 0, "Horizontal tangent divides by ~0."),
                reg("What order of convergence does Newton-Raphson achieve near a simple root?", listOf("Quadratic (order 2)", "Linear (order 1)", "Cubic (order 3)"), 0, "Error squares each step near a simple root.")
            ),
            increased = listOf(
                inc("Perform 1 Newton step on f(x) = x² − 10 from x₀ = 3.", listOf("19 / 6 ≈ 3.167", "3.5", "3.1"), 0, "3 − (9−10)/6 = 3 + 1/6 = 19/6."),
                inc("Bisection method starts on bracket [2, 6] (width 4). After 3 iterations, bracket width is?", listOf("0.5", "1.0", "0.25"), 0, "4 / 2³ = 4 / 8 = 0.5.")
            ),
            maximum = listOf(
                maxQ("Fixed-point iteration x_{n+1} = g(x_n) converges locally when?", listOf("|g'(x*)| < 1", "|g'(x*)| > 1", "g(x*) = 0"), 0, "Contraction mapping requires |g'(x*)| < 1."),
                maxQ("In secant method with x₀ = 1 (f=−2) and x₁ = 2 (f=3), compute x₂.", listOf("1.4", "1.5", "1.6"), 0, "x₂ = 2 − 3(2 − 1)/(3 − (−2)) = 2 − 3/5 = 1.4.")
            )
        ),
        "FE-NUM2" to StandardCheckTriplet(
            regular = listOf(
                reg("Requirement on subinterval count n for Simpson's 1/3 rule?", listOf("n must be even", "n must be odd", "n must be prime"), 0, "Each quadratic panel spans 2 subintervals."),
                reg("Trapezoidal rule weights on 3 points y₀, y₁, y₂?", listOf("(h/2)[y₀ + 2y₁ + y₂]", "(h/3)[y₀ + 4y₁ + y₂]", "h[y₀ + y₁ + y₂]"), 0, "Interior points weight 2.")
            ),
            increased = listOf(
                inc("Apply Simpson's 1/3 rule to ∫₀² x³ dx with n = 2 (h = 1; y = 0, 1, 8).", listOf("4.0 (exact!)", "4.5", "3.0"), 0, "(1/3)[0 + 4(1) + 8] = 12/3 = 4.0."),
                inc("Why is Simpson's 1/3 rule exact for ALL cubic polynomials despite fitting parabolas?", listOf("Symmetric error cancels the x³ term", "Cubics have zero slope", "h³ vanishes"), 0, "Simpson's error depends on f⁽⁴⁾(ξ), which is 0 for any cubic.")
            ),
            maximum = listOf(
                maxQ("Approximate ∫₀⁴ f(x)dx via Trapezoidal rule with h = 1 and ordinates {2, 5, 6, 3, 2}.", listOf("16", "18", "14"), 0, "(1/2)[2 + 2(5 + 6 + 3) + 2] = ½(32) = 16."),
                maxQ("If Trapezoidal step h is halved (h → h/2), by what factor does global error O(h²) shrink?", listOf("4× smaller", "2× smaller", "16× smaller"), 0, "(h/2)² = h²/4.")
            )
        ),

        // Tier 15: FE Probability & Statistics
        "FE-PS1" to StandardCheckTriplet(
            regular = listOf(
                reg("Why divide sample variance s² by (n − 1)?", listOf("Unbiased estimator of σ²", "Make s² smaller", "Because n is even"), 0, "Corrects 1 DOF lost estimating x̄."),
                reg("Sample mean = 20, sample SD s = 5. Coefficient of variation CV?", listOf("25%", "400%", "5%"), 0, "5/20 = 25%.")
            ),
            increased = listOf(
                inc("Compute sample variance s² of {3, 5, 7, 9}.", listOf("20 / 3 ≈ 6.67", "5.0", "10.0"), 0, "x̄ = 6; ∑(x−6)² = 9+1+1+9 = 20; s² = 20/(4−1) = 20/3."),
                inc("What is the median and mode of {2, 4, 4, 7, 13}?", listOf("Median 4, Mode 4", "Median 6, Mode 4", "Median 4, Mode 7"), 0, "Middle value is 4 and most frequent is 4.")
            ),
            maximum = listOf(
                maxQ("Dataset {10, 10, 10, 10} has s = 0. If one more point 20 is added (n = 5), find new sample variance s².", listOf("20", "16", "25"), 0, "Mean = 12; ∑(x−12)² = 4(4) + 64 = 80; s² = 80/4 = 20."),
                maxQ("If a distribution is strongly right-skewed, how are mean and median typically ordered?", listOf("Mean > Median", "Mean < Median", "Mean = Median"), 0, "Right-tail outliers pull the mean higher than the median.")
            )
        ),
        "FE-PS2" to StandardCheckTriplet(
            regular = listOf(
                reg("Independent P(A)=0.4, P(B)=0.5. What is P(A ∪ B)?", listOf("0.70", "0.90", "0.20"), 0, "0.4 + 0.5 − 0.2 = 0.70."),
                reg("If A and B are mutually exclusive, P(A ∩ B) = ?", listOf("0", "P(A)P(B)", "1"), 0, "Cannot occur together.")
            ),
            increased = listOf(
                inc("Two sensors work independently with reliabilities 0.9 and 0.8 in parallel (system works if ≥ 1 works). System reliability?", listOf("0.98", "0.72", "0.90"), 0, "1 − (0.1)(0.2) = 1 − 0.02 = 0.98."),
                inc("10% of emails are spam. Word 'win' appears in 60% of spam and 5% of non-spam. Given 'win', P(spam)?", listOf("60 / 105 ≈ 0.571", "0.60", "0.10"), 0, "0.1(0.6) / [0.1(0.6) + 0.9(0.05)] = 0.06 / 0.105 ≈ 0.571.")
            ),
            maximum = listOf(
                maxQ("Two series blocks each have reliability R = 0.9. Two such chains run in parallel. Total system reliability?", listOf("0.9639", "0.81", "0.99"), 0, "Each chain = 0.9² = 0.81; parallel = 1 − (1 − 0.81)² = 1 − 0.0361 = 0.9639."),
                maxQ("A 5-bit parity packet passes if ≤ 1 bit flips (p = 0.1 per bit). Which formula gives P(pass)?", listOf("0.9⁵ + 5(0.1)(0.9)⁴", "0.9⁵", "5(0.1)(0.9)⁴"), 0, "Sum of P(0 flips) + P(1 flip).")
            )
        ),
        "FE-PS3" to StandardCheckTriplet(
            regular = listOf(
                reg("Model exact successes in 12 independent tests with p = 0.3?", listOf("Binomial B(12, 0.3)", "Poisson(0.3)", "t(11)"), 0, "Fixed n, independent Bernoulli."),
                reg("Poisson(λ = 4): what is Var(X)?", listOf("4", "2", "16"), 0, "Mean = Variance = λ.")
            ),
            increased = listOf(
                inc("Poisson arrivals average 3/min. Find P(at least 1 arrival in 1 min).", listOf("1 − e⁻³", "3e⁻³", "e⁻³"), 0, "1 − P(0) = 1 − e⁻³."),
                inc("Exponential lifetime T has mean 1/λ = 500 hours. Memoryless P(T > 700 | T > 200)?", listOf("e⁻¹ ≈ 0.368", "e^(−1.4)", "0.5"), 0, "By memoryless property, equals P(T > 500) = e^(−500/500) = e⁻¹.")
            ),
            maximum = listOf(
                maxQ("If X ~ N(100, 15²) and sample mean X̄ is taken for n = 25, what is P(X̄ > 106)? (P(Z > 2) ≈ 0.0228)", listOf("0.0228", "0.3446", "0.1587"), 0, "SE = 15/√25 = 3; z = (106−100)/3 = 2.0 ⇒ 0.0228."),
                maxQ("Sum of two independent Poisson variables X ~ Pois(2.5) and Y ~ Pois(3.5): P(X + Y = 0)?", listOf("e⁻⁶", "e^(−2.5) + e^(−3.5)", "6e⁻⁶"), 0, "X + Y ~ Pois(2.5 + 3.5 = 6) ⇒ P(0) = e⁻⁶.")
            )
        ),
        "FE-PS4" to StandardCheckTriplet(
            regular = listOf(
                reg("If n rises from 25 to 100, CI width changes how?", listOf("Halves (1/2 as wide)", "Quarters", "Doubles"), 0, "Width scales as 1/√n."),
                reg("What does a Type I error (α) represent?", listOf("Rejecting a true H₀", "Failing to reject a false H₀", "Increasing n"), 0, "False positive rejection of H₀.")
            ),
            increased = listOf(
                inc("Sample n = 36 gives x̄ = 82, σ = 12. Test H₀: μ = 80 (two-sided, α = 0.05, z_crit = 1.96). Decision?", listOf("Fail to reject H₀ (z = 1.0 < 1.96)", "Reject H₀ (z = 2.0 > 1.96)", "Reject H₀ (z = 6.0)"), 0, "SE = 12/6 = 2; z = (82−80)/2 = 1.0 < 1.96."),
                inc("What minimum sample size n keeps 95% CI margin of error ≤ 2 when σ = 10 (z = 1.96)?", listOf("n = 97", "n = 25", "n = 49"), 0, "n ≥ (1.96 × 10 / 2)² = (9.8)² = 96.04 ⇒ 97.")
            ),
            maximum = listOf(
                maxQ("A 95% CI for difference in means (μ₁ − μ₂) is [−1.4, +5.2]. Can you reject H₀: μ₁ = μ₂ at α = 0.05?", listOf("No, because 0 lies inside [−1.4, 5.2]", "Yes, because 5.2 > 1.96", "Yes, because upper bound is positive"), 0, "Zero inside the 95% CI means p > 0.05; fail to reject."),
                maxQ("If significance level α tightens from 0.05 to 0.01 (same n and σ), what happens to Type II error β and statistical power?", listOf("β increases, power decreases", "β decreases, power increases", "Both stay unchanged"), 0, "Stricter rejection threshold lowers false positives but misses more true effects.")
            )
        ),
        "FE-PS5" to StandardCheckTriplet(
            regular = listOf(
                reg("If correlation r = 0.90, percent of variance explained (R²)?", listOf("81%", "90%", "45%"), 0, "0.90² = 0.81 = 81%."),
                reg("In one-way ANOVA, F-statistic equals?", listOf("MS_Between / MS_Within", "SS_Total / df", "MS_Within / MS_Between"), 0, "F = MS_B / MS_W.")
            ),
            increased = listOf(
                inc("ANOVA compares k = 4 treatments with N = 24 total runs. Degrees of freedom (df_between, df_within)?", listOf("(3, 20)", "(4, 24)", "(3, 23)"), 0, "df_B = k − 1 = 3; df_W = N − k = 24 − 4 = 20."),
                inc("Least-squares slope b₁ = S_xy / S_xx. Given S_xx = 50, S_xy = 120, x̄ = 4, ȳ = 15, find intercept b₀.", listOf("5.4", "2.4", "15"), 0, "b₁ = 120/50 = 2.4; b₀ = 15 − 2.4(4) = 5.4.")
            ),
            maximum = listOf(
                maxQ("ANOVA table has SS_Between = 90 (df = 3) and SS_Total = 190 across N = 24 observations. Compute F.", listOf("6.0", "4.5", "3.0"), 0, "SS_Within = 190 − 90 = 100 (df = 20); MS_B = 30, MS_W = 5 ⇒ F = 30/5 = 6.0."),
                maxQ("In simple regression, total sum of squares SST = 200 and error sum of squares SSE = 36. Find R².", listOf("0.82", "0.18", "0.90"), 0, "R² = 1 − SSE/SST = 1 − 36/200 = 0.82.")
            )
        ),

        // Tier 16: ABET Fourier & PDEs
        "ABET-BVP" to StandardCheckTriplet(
            regular = listOf(
                reg("On [−L, L], why do odd functions have all cosine coefficients a_n = 0?", listOf("Odd × even is odd, integrating to 0", "Cosine vanishes at 0", "Odd functions are 0"), 0, "Symmetric integral of odd function is 0."),
                reg("Eigenfunctions of X'' + λX = 0, X(0) = X(L) = 0?", listOf("sin(nπx / L)", "cos(nπx / L)", "e^(nπx / L)"), 0, "Dirichlet zero endpoints select sine modes.")
            ),
            increased = listOf(
                inc("Find the eigenvalues of X'' + λX = 0 with Neumann insulated ends X'(0) = X'(π) = 0.", listOf("λ_n = n² for n = 0, 1, 2, ...", "λ_n = n² for n ≥ 1 only", "λ_n = (n + ½)²"), 0, "Cosine modes cos(nx) satisfy X'(0) = X'(π) = 0 including constant mode n = 0 (λ₀ = 0)."),
                inc("Find mixed BVP X(0) = 0, X'(L) = 0 eigenfunctions.", listOf("sin((n − ½)πx / L)", "sin(nπx / L)", "cos(nπx / L)"), 0, "cos(√λ L) = 0 ⇒ √λ L = (n − ½)π.")
            ),
            maximum = listOf(
                maxQ("By Parseval's identity for odd square wave on [−π, π], ∑ B_n² relates to average energy (1/π)∫_{-π}^π f² dx. For f(x) = 1 on (0, π), ∑_{odd n} (4/nπ)² = ?", listOf("2", "1", "π² / 4"), 0, "(1/π)∫_{-π}^π 1 dx = 2 (equivalently 16/π² × π²/8 = 2)."),
                maxQ("By Sturm-Liouville orthogonality with weight w(x) = 1, ∫₀^L sin(mπx/L) sin(nπx/L) dx for m ≠ n equals?", listOf("0", "L / 2", "1"), 0, "Eigenfunctions of distinct eigenvalues are orthogonal on [0, L].")
            )
        ),
        "ABET-PDE1" to StandardCheckTriplet(
            regular = listOf(
                reg("How is 1D heat equation u_t − α u_xx = 0 classified?", listOf("Parabolic (B² − 4AC = 0)", "Hyperbolic", "Elliptic"), 0, "A=−α, B=0, C=0 ⇒ Δ = 0."),
                reg("Classify 2D Laplace equation u_xx + u_yy = 0.", listOf("Elliptic", "Parabolic", "Hyperbolic"), 0, "0 − 4(1)(1) = −4 < 0.")
            ),
            increased = listOf(
                inc("Classify Tricomi equation y·u_xx + u_yy = 0 in the half-plane y < 0.", listOf("Hyperbolic (Δ = −4y > 0)", "Elliptic (Δ < 0)", "Parabolic"), 0, "A = y, B = 0, C = 1 ⇒ Δ = −4y > 0 when y < 0."),
                inc("Classify 2u_xx + 6u_xy + 5u_yy − u_x = 0.", listOf("Elliptic (Δ = −4 < 0)", "Hyperbolic", "Parabolic"), 0, "Lower-order terms do not affect principal part: 36 − 4(2)(5) = −4 < 0.")
            ),
            maximum = listOf(
                maxQ("For hyperbolic wave equation u_tt − c² u_xx = 0, what are its two characteristic curve families?", listOf("x ± c·t = constant", "x² + c²t² = constant", "t = constant only"), 0, "dx/dt = ±c integrate to x − ct = const and x + ct = const."),
                maxQ("Why can steady-state Elliptic Laplace solutions u_xx + u_yy = 0 never have a strict interior local maximum?", listOf("Maximum Principle: u_xx + u_yy = 0 forbids both u_xx < 0 and u_yy < 0", "Boundary values must be 0", "Elliptic PDEs oscillate"), 0, "At a strict interior max, u_xx ≤ 0 and u_yy ≤ 0 cannot sum to 0 smoothly unless constant.")
            )
        ),
        "ABET-PDE2" to StandardCheckTriplet(
            regular = listOf(
                reg("Steady-state heat conduction (∂u/∂t = 0) in 2D reduces to?", listOf("Laplace's equation ∇²u = 0", "Wave equation", "Burgers' equation"), 0, "Setting u_t = 0 leaves ∇²u = 0."),
                reg("In 1D heat equation, which spatial mode decays fastest?", listOf("Highest n (decay ∝ n²)", "n = 1 fundamental", "All equal"), 0, "Decay factor e^(−(nπ/L)²αt) scales with n².")
            ),
            increased = listOf(
                inc("If u(x,0) = 5 sin(2x) on [0, π] for u_t = 3 u_xx with u(0,t)=u(π,t)=0, find u(x, t).", listOf("5 e^(−12t) sin(2x)", "5 e^(−6t) sin(2x)", "5 e^(−3t) sin(2x)"), 0, "Single mode n = 2: decay rate α n² = 3(2²) = 12."),
                inc("Wave equation u_tt = 9 u_xx on [0, π] with fixed ends: angular frequency ω₁ of fundamental mode n = 1?", listOf("3 rad/s", "9 rad/s", "1 rad/s"), 0, "c = √9 = 3, k₁ = 1 ⇒ ω₁ = c·k₁ = 3.")
            ),
            maximum = listOf(
                maxQ("D'Alembert solution for infinite string wave u_tt = c²u_xx with u(x,0) = f(x), u_t(x,0) = 0?", listOf("½[f(x − ct) + f(x + ct)]", "f(x − ct)", "f(x) cos(ct)"), 0, "Initial profile splits into half-amplitude left and right traveling waves."),
                maxQ("Rod [0, L] has fixed temperatures u(0,t) = 10 and u(L,t) = 50. Steady-state temperature u_ss(x) before subtracting transients?", listOf("10 + 40(x / L)", "30", "50 − 40(x / L)"), 0, "1D steady Laplace u'' = 0 gives linear ramp connecting 10 to 50.")
            )
        )
    )
}
