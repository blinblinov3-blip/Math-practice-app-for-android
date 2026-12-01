package com.example.domain.curriculum

internal object StandardChecksFurtherMath {

    val byCode: Map<String, StandardCheckTriplet> = mapOf(
        // CAIE 9231 Paper 1
        "9231.1.1" to StandardCheckTriplet(
            regular = listOf(
                reg("For x³ + 6x² − 5x + 2 = 0 with roots α, β, γ, what is αβγ?", listOf("−2", "2", "−6"), 0, "αβγ = −d/a = −2."),
                reg("For 2x² − 7x + 5 = 0, what is α + β?", listOf("7/2", "−7/2", "5/2"), 0, "α + β = −b/a = 7/2.")
            ),
            increased = listOf(
                inc("If α, β, γ solve x³ − 3x² + 4x − 1 = 0, compute α² + β² + γ².", listOf("1", "9", "17"), 0, "(∑α)² − 2∑αβ = 3² − 2(4) = 9 − 8 = 1."),
                inc("Cubic x³ + 2x − 5 = 0 has roots α, β, γ. Find α³ + β³ + γ³.", listOf("15", "−6", "5"), 0, "Since ∑α = 0, each root satisfies x³ = 5 − 2x ⇒ ∑x³ = 15 − 2∑x = 15.")
            ),
            maximum = listOf(
                maxQ("x³ − 2x² + 3x − 4 = 0 has roots α, β, γ. Form a cubic in y with roots α+1, β+1, γ+1; what is its y² coefficient?", listOf("−5", "−2", "1"), 0, "Sum of new roots = (α+β+γ) + 3 = 2 + 3 = 5, so y² coefficient is −5."),
                maxQ("For x⁴ − 3x³ + 5x² − 2x + 7 = 0, find ∑(1/α) across all four roots.", listOf("2/7", "−2/7", "3/7"), 0, "∑(1/α) = ∑αβγ / αβγδ = (−(−2)) / 7 = 2/7.")
            )
        ),
        "9231.1.2" to StandardCheckTriplet(
            regular = listOf(
                reg("Horizontal asymptote of y = (4x² − 1)/(2x² + 5x)?", listOf("y = 2", "y = 0", "y = 4"), 0, "Ratio of leading terms: 4/2 = 2."),
                reg("Vertical asymptote of y = (x + 2)/(x − 3)?", listOf("x = 3", "x = −2", "y = 1"), 0, "Denominator vanishes at x = 3.")
            ),
            increased = listOf(
                inc("Find the oblique asymptote of y = (2x² + 5x + 1)/(x + 1).", listOf("y = 2x + 3", "y = 2x + 5", "y = 2x − 1"), 0, "(x+1)(2x+3) − 2 = 2x² + 5x + 1, so quotient is 2x + 3."),
                inc("Where does y = (x² − 1)/(x² + 1) cross the x-axis?", listOf("x = ±1", "x = 0", "Never"), 0, "x² − 1 = 0 at x = ±1.")
            ),
            maximum = listOf(
                maxQ("For real x, which y-values CANNOT be attained by y = (x² + 4) / x?", listOf("−4 < y < 4", "y > 4", "y < −4"), 0, "x² − yx + 4 = 0 needs Δ = y² − 16 ≥ 0 ⇒ |y| ≥ 4, so (−4, 4) is unattainable."),
                maxQ("Find the stationary point x-coordinates of y = x + 9/(x − 2).", listOf("x = −1 and x = 5", "x = 2 and x = 3", "x = −3 and x = 3"), 0, "dy/dx = 1 − 9/(x−2)² = 0 ⇒ (x−2)² = 9 ⇒ x = 5, −1.")
            )
        ),
        "9231.1.3" to StandardCheckTriplet(
            regular = listOf(
                reg("What is ∑_{r=1}^4 r²?", listOf("30", "10", "100"), 0, "1 + 4 + 9 + 16 = 30."),
                reg("What is ∑_{r=1}^5 r?", listOf("15", "25", "10"), 0, "5×6/2 = 15.")
            ),
            increased = listOf(
                inc("Use ∑r² and ∑r to evaluate ∑_{r=1}^5 (r² + 2r).", listOf("85", "55", "70"), 0, "∑r² = 55 and 2∑r = 2(15) = 30 ⇒ 55 + 30 = 85."),
                inc("Express 1 / [r(r + 2)] in partial fractions for telescoping.", listOf("½[1/r − 1/(r+2)]", "1/r − 1/(r+2)", "2[1/r − 1/(r+2)]"), 0, "½[(r+2 − r) / r(r+2)] = 1 / [r(r+2)].")
            ),
            maximum = listOf(
                maxQ("Find ∑_{r=1}^∞ 1 / [r(r + 2)] by method of differences.", listOf("3/4", "1/2", "1"), 0, "½[(1 + 1/2) − lim(1/(n+1) + 1/(n+2))] = ½(3/2) = 3/4."),
                maxQ("Evaluate ∑_{r=1}^n (r³ − r).", listOf("¼ n(n−1)(n+1)(n+2)", "¼ n²(n+1)²", "½ n(n+1)(n+2)"), 0, "¼n²(n+1)² − ½n(n+1) = ¼n(n+1)[n² + n − 2] = ¼n(n+1)(n−1)(n+2).")
            )
        ),
        "9231.1.4" to StandardCheckTriplet(
            regular = listOf(
                reg("When is a 3×3 matrix M singular?", listOf("det(M) = 0", "trace(M) = 0", "M is symmetric"), 0, "Singular means det(M) = 0."),
                reg("Determinant of [[2, 5], [1, 4]]?", listOf("3", "13", "−3"), 0, "2(4) − 5(1) = 3.")
            ),
            increased = listOf(
                inc("Find det(M) for upper-triangular 3×3 matrix [[2, 7, 9], [0, −3, 4], [0, 0, 5]].", listOf("−30", "30", "4"), 0, "Triangular determinant is product of diagonal: 2(−3)(5) = −30."),
                inc("For A = [[4, 0], [3, 2]], which line through the origin y = mx is invariant?", listOf("y = (3/2)x", "y = x", "y = −x"), 0, "A[1, m]ᵀ = [4, 3+2m]ᵀ = λ[1, m]ᵀ ⇒ λ=4, 3+2m = 4m ⇒ m = 3/2.")
            ),
            maximum = listOf(
                maxQ("A 3D cube of volume 6 is transformed by M with det(M) = −4. New volume?", listOf("24", "−24", "1.5"), 0, "Volume scales by |det(M)| = 4: 6 × 4 = 24."),
                maxQ("Solve M x = b where det(M) = 0 and b lies outside the column space of M. Number of solutions?", listOf("Zero solutions (inconsistent)", "Unique solution", "Infinitely many"), 0, "When det = 0 and b is not in column space, planes do not share a common intersection.")
            )
        ),
        "9231.1.5" to StandardCheckTriplet(
            regular = listOf(
                reg("Convert polar (r = 4, θ = π/3) to Cartesian.", listOf("(2, 2√3)", "(2√3, 2)", "(4, √3)"), 0, "x = 4cos(π/3)=2, y = 4sin(π/3)=2√3."),
                reg("Cartesian equation of polar circle r = 5?", listOf("x² + y² = 25", "x + y = 5", "x² + y² = 5"), 0, "r² = x² + y² = 25.")
            ),
            increased = listOf(
                inc("Convert polar r = 6 cos θ to Cartesian form.", listOf("(x − 3)² + y² = 9", "x² + (y − 3)² = 9", "x² + y² = 36"), 0, "r² = 6r cos θ ⇒ x² + y² = 6x ⇒ (x − 3)² + y² = 9."),
                inc("Find area enclosed by one petal of r = 2 cos(2θ) from −π/4 to π/4.", listOf("π / 2", "π", "2π"), 0, "½ ∫_{-π/4}^{π/4} 4 cos²(2θ) dθ = ∫_{-π/4}^{π/4} (1 + cos 4θ) dθ = π/2.")
            ),
            maximum = listOf(
                maxQ("Find total area enclosed by the cardioid r = 1 + cos θ (0 ≤ θ ≤ 2π).", listOf("3π / 2", "π", "2π"), 0, "½ ∫₀^{2π} (1 + 2cosθ + cos²θ) dθ = ½(2π + 0 + π) = 3π/2."),
                maxQ("Find the area swept by the Archimedean spiral r = 3θ from θ = 0 to θ = 2.", listOf("12", "6", "24"), 0, "½ ∫₀² 9θ² dθ = (9/2)[θ³/3]₀² = (3/2)(8) = 12.")
            )
        ),
        "9231.1.6" to StandardCheckTriplet(
            regular = listOf(
                reg("Cross product i × j?", listOf("k", "−k", "0"), 0, "Right-hand rule gives i × j = k."),
                reg("Normal vector to plane 2x − y + 4z = 7?", listOf("⟨2, −1, 4⟩", "⟨2, 1, 4⟩", "⟨7, 2, −1⟩"), 0, "Read coefficients of x, y, z.")
            ),
            increased = listOf(
                inc("Compute ⟨1, 2, 0⟩ × ⟨0, 3, 4⟩.", listOf("⟨8, −4, 3⟩", "⟨8, 4, 3⟩", "⟨−8, 4, 3⟩"), 0, "i(8−0) − j(4−0) + k(3−0) = ⟨8, −4, 3⟩."),
                inc("Find shortest distance from origin (0, 0, 0) to plane 2x + y − 2z = 9.", listOf("3", "9", "4.5"), 0, "|0 − 9| / √(2² + 1² + (−2)²) = 9 / 3 = 3.")
            ),
            maximum = listOf(
                maxQ("Find the acute angle θ between planes x + y = 5 and y + z = 7.", listOf("60°", "45°", "30°"), 0, "Normals ⟨1,1,0⟩ and ⟨0,1,1⟩: cos θ = 1/(√2·√2) = 1/2 ⇒ θ = 60°."),
                maxQ("Volume of parallelepiped spanned by a=⟨2,0,0⟩, b=⟨1,3,0⟩, c=⟨0,2,5⟩?", listOf("30", "15", "10"), 0, "|a · (b × c)| = det = 2(3×5) = 30.")
            )
        ),
        "9231.1.7" to StandardCheckTriplet(
            regular = listOf(
                reg("Base case check for proving 3^(2n) − 1 divisible by 8 (n ≥ 1)?", listOf("Verify 3² − 1 = 8 is divisible by 8", "Assume n = k", "Divide by 9"), 0, "Evaluate at n = 1."),
                reg("After assuming P(k) holds in induction, what must you prove?", listOf("P(k + 1) follows from P(k)", "P(0) = 0", "P(k − 1) is false"), 0, "Inductive step deduces P(k + 1).")
            ),
            increased = listOf(
                inc("In proving dⁿ/dxⁿ(x·e^x) = (x + n)e^x by induction, differentiating P(k) gives?", listOf("(x + k)e^x + e^x = (x + k + 1)e^x", "(x + k)e^x", "k·e^x"), 0, "Product rule yields 1·e^x + (x+k)e^x = (x + k + 1)e^x."),
                inc("To prove u_{k+1} = 2u_k + 1 matches u_n = 2ⁿ − 1, assuming u_k = 2^k − 1 gives u_{k+1} = ?", listOf("2(2^k − 1) + 1 = 2^(k+1) − 1", "2^k + 1", "2^(k+1) + 1"), 0, "2(2^k − 1) + 1 = 2^(k+1) − 2 + 1 = 2^(k+1) − 1.")
            ),
            maximum = listOf(
                maxQ("Matrix M = [[1, 2], [0, 1]]. Assume M^k = [[1, 2k], [0, 1]]. Multiplying by M gives top-right entry?", listOf("2(k + 1)", "2k", "k²"), 0, "1·2 + 2k·1 = 2k + 2 = 2(k + 1)."),
                maxQ("Strong induction proving every integer n ≥ 2 is a product of primes assumes what before proving P(k+1)?", listOf("P(m) holds for ALL 2 ≤ m ≤ k", "Only P(k) holds", "k + 1 is prime"), 0, "When k+1 factors as a·b (2 ≤ a, b ≤ k), strong induction invokes P(a) and P(b).")
            )
        ),

        // CAIE 9231 Paper 2
        "9231.2.1" to StandardCheckTriplet(
            regular = listOf(
                reg("Derivative of sinh(3x)?", listOf("3 cosh(3x)", "−3 cosh(3x)", "cosh(3x)"), 0, "d/dx[sinh u] = u' cosh u."),
                reg("Exact value of cosh(0)?", listOf("1", "0", "e"), 0, "(e⁰ + e⁰)/2 = 1.")
            ),
            increased = listOf(
                inc("Given cosh(x) = 5/3 with x > 0, find sinh(x).", listOf("4/3", "3/4", "16/9"), 0, "sinh²x = cosh²x − 1 = 25/9 − 1 = 16/9 ⇒ sinh x = 4/3."),
                inc("Express arsinh(1) in exact logarithmic form.", listOf("ln(1 + √2)", "ln(2)", "ln(1 + √3)"), 0, "arsinh(x) = ln(x + √(x² + 1)) ⇒ ln(1 + √2).")
            ),
            maximum = listOf(
                maxQ("Using Osborn's rule on sin(2x) = 2 sin x cos x and cos(2x) = cos²x − sin²x, what is cosh(2x)?", listOf("cosh²x + sinh²x", "cosh²x − sinh²x", "2 sinh x cosh x"), 0, "Negate sin² → −sinh², turning −sin²x into +sinh²x."),
                maxQ("Evaluate ∫₀^{3/4} 1 / √(x² + 1) dx.", listOf("ln 2", "ln 3", "π/4"), 0, "[arsinh x]₀^{3/4} = ln(3/4 + √(25/16)) = ln(3/4 + 5/4) = ln 2.")
            )
        ),
        "9231.2.2" to StandardCheckTriplet(
            regular = listOf(
                reg("If D = diag(2, 5), what is D³ in A³ = P D³ P⁻¹?", listOf("diag(8, 125)", "diag(6, 15)", "diag(2, 5)"), 0, "Cube each diagonal eigenvalue."),
                reg("Trace of [[4, 1], [2, 7]]?", listOf("11", "26", "3"), 0, "4 + 7 = 11.")
            ),
            increased = listOf(
                inc("Find an eigenvector corresponding to λ = 5 for A = [[3, 2], [1, 4]].", listOf("⟨1, 1⟩", "⟨2, −1⟩", "⟨1, −1⟩"), 0, "(A − 5I)v = [[−2, 2], [1, −1]]v = 0 ⇒ v₁ = v₂ ⇒ ⟨1, 1⟩."),
                inc("If v is an eigenvector of A with eigenvalue λ = 3, what is the eigenvalue of A² + 2A for v?", listOf("15", "9", "11"), 0, "(A² + 2A)v = (3² + 2·3)v = 15v.")
            ),
            maximum = listOf(
                maxQ("By Cayley-Hamilton, A = [[2, 1], [3, 4]] satisfies A² − 6A + 5I = 0. Express A⁻¹ in terms of A and I.", listOf("(6I − A) / 5", "(A − 6I) / 5", "(A + 6I) / 5"), 0, "Multiply by A⁻¹: A − 6I + 5A⁻¹ = 0 ⇒ A⁻¹ = (6I − A)/5."),
                maxQ("For symmetric 2×2 matrix S with distinct eigenvalues λ₁ ≠ λ₂, eigenvectors v₁ and v₂ satisfy?", listOf("v₁ · v₂ = 0 (orthogonal)", "v₁ × v₂ = 0 (parallel)", "v₁ + v₂ = 0"), 0, "Distinct-eigenvalue eigenvectors of a real symmetric matrix are always orthogonal.")
            )
        ),
        "9231.2.3" to StandardCheckTriplet(
            regular = listOf(
                reg("What is ∫ 1 / (1 + x²) dx?", listOf("arctan(x) + C", "arcsin(x) + C", "ln(1 + x²) + C"), 0, "Antiderivative of 1/(1+x²) is arctan(x)."),
                reg("Derivative of arcsin(x)?", listOf("1 / √(1 − x²)", "1 / (1 + x²)", "−1 / √(1 − x²)"), 0, "Standard inverse sine derivative.")
            ),
            increased = listOf(
                inc("Evaluate ∫₀^{1/2} 1 / √(1 − x²) dx.", listOf("π / 6", "π / 3", "π / 4"), 0, "[arcsin x]₀^{1/2} = arcsin(1/2) = π/6."),
                inc("Find the coefficient of x³ in the Maclaurin series of sin(2x).", listOf("−4 / 3", "4 / 3", "−8 / 3"), 0, "sin u = u − u³/6 + ... ⇒ −(2x)³/6 = −8x³/6 = −4/3 x³.")
            ),
            maximum = listOf(
                maxQ("Use Leibniz's theorem to find d²/dx²[x² · e^(3x)] at x = 0.", listOf("2", "6", "9"), 0, "Leibniz: C(2,0)(x²)(9e^{3x}) + C(2,1)(2x)(3e^{3x}) + C(2,2)(2)(e^{3x}); at x = 0 only 2·e⁰ = 2 survives."),
                maxQ("Maclaurin expansion of ln(1 + 2x) up to x²?", listOf("2x − 2x²", "2x + 2x²", "2x − 4x²"), 0, "ln(1 + u) = u − u²/2 ⇒ 2x − (2x)²/2 = 2x − 2x².")
            )
        ),
        "9231.2.4" to StandardCheckTriplet(
            regular = listOf(
                reg("Does ∫₀¹ x⁻¹ dx converge or diverge?", listOf("Diverges", "Converges to 1", "Converges to 0"), 0, "ln(ε) → −∞ as ε → 0⁺."),
                reg("Evaluate ∫₁^∞ x⁻³ dx.", listOf("1 / 2", "1", "Diverges"), 0, "[−x⁻²/2]₁^∞ = 0 − (−1/2) = 1/2.")
            ),
            increased = listOf(
                inc("Evaluate improper integral ∫₀^∞ e^(−4x) dx.", listOf("1 / 4", "4", "Diverges"), 0, "[−¼e^(−4x)]₀^∞ = 0 − (−1/4) = 1/4."),
                inc("For I_n = ∫₀^1 xⁿ e^x dx, integration by parts gives I_n = e − n·I_{n−1}. Given I₀ = e − 1, find I₁.", listOf("1", "e − 1", "2e − 1"), 0, "I₁ = e − 1·(e − 1) = 1.")
            ),
            maximum = listOf(
                maxQ("Given I_n = ∫₀^{π/2} sinⁿx dx satisfies I_n = ((n − 1)/n) I_{n−2} with I₀ = π/2, find I₄.", listOf("3π / 16", "3π / 8", "π / 8"), 0, "I₂ = (1/2)(π/2) = π/4; I₄ = (3/4)(π/4) = 3π/16."),
                maxQ("Evaluate ∫₀⁴ 1 / √x dx.", listOf("4", "2", "Diverges"), 0, "lim_{ε→0⁺}[2√x]_ε^4 = 4 − 0 = 4 (convergent!).")
            )
        ),
        "9231.2.5" to StandardCheckTriplet(
            regular = listOf(
                reg("What is (e^(iπ/4))⁴?", listOf("−1", "1", "i"), 0, "e^(iπ) = −1."),
                reg("Express (cos θ + i sin θ)⁵ by De Moivre's theorem.", listOf("cos(5θ) + i sin(5θ)", "5 cos θ + 5i sin θ", "cos⁵θ + i sin⁵θ"), 0, "Multiply argument by 5.")
            ),
            increased = listOf(
                inc("Express cos(3θ) in powers of cos θ using De Moivre.", listOf("4 cos³θ − 3 cos θ", "3 cos³θ − 4 cos θ", "cos³θ − 3 cos θ"), 0, "Re[(c + is)³] = c³ − 3cs² = c³ − 3c(1 − c²) = 4c³ − 3c."),
                inc("Find all solutions to z³ = 8.", listOf("2, 2e^(±i·2π/3)", "2, −2, 2i", "2, 2i, −2i"), 0, "Cube roots have modulus 2 and arguments 0, ±2π/3.")
            ),
            maximum = listOf(
                maxQ("Describe the Argand locus of |z − 3| = |z + 1 − 2i|.", listOf("Perpendicular bisector of (3,0) and (−1,2)", "Circle of radius 3", "Half-line from (3,0)"), 0, "Equal distances to two fixed points define their perpendicular bisector."),
                maxQ("Given z + 1/z = 2 cos θ, find z⁴ + 1/z⁴.", listOf("2 cos(4θ)", "2 sin(4θ)", "4 cos θ"), 0, "z = e^(iθ) ⇒ z⁴ + z⁻⁴ = e^(i4θ) + e^(−i4θ) = 2 cos(4θ).")
            )
        ),
        "9231.2.6" to StandardCheckTriplet(
            regular = listOf(
                reg("Integrating factor μ(x) for y' + (2/x)y = x³ (x > 0)?", listOf("x²", "e^(2x)", "2 ln x"), 0, "e^(∫ 2/x dx) = e^(2 ln x) = x²."),
                reg("Auxiliary roots of y'' − 9y = 0?", listOf("r = ±3", "r = ±3i", "r = 9"), 0, "r² − 9 = 0 ⇒ r = ±3.")
            ),
            increased = listOf(
                inc("Find a particular integral form for y'' + 4y = 5e^(2x).", listOf("y_PI = k · e^(2x)", "y_PI = k · x · e^(2x)", "y_PI = A cos 2x + B sin 2x"), 0, "2 is not a root of r² + 4 = 0, so try k·e^(2x) (gives k = 5/8)."),
                inc("Solve dy/dx + 2y = 6e^(−2x) with y(0) = 3.", listOf("y = (6x + 3)e^(−2x)", "y = 3e^(−2x)", "y = 6x e^(−2x)"), 0, "μ = e^(2x) ⇒ (y e^(2x))' = 6 ⇒ y e^(2x) = 6x + 3.")
            ),
            maximum = listOf(
                maxQ("For y'' + 4y = 6 cos(2x), why must the particular integral include an extra factor of x?", listOf("±2i already solves the homogeneous equation", "cos(2x) is unbounded", "Because 6 is even"), 0, "Resonance: ±2i is a root of r² + 4 = 0, so trial is x(A cos 2x + B sin 2x)."),
                maxQ("Reduce x² y'' − x y' + y = 0 via substitution x = e^t to an ODE with constant coefficients.", listOf("d²y/dt² − 2 dy/dt + y = 0", "d²y/dt² − dy/dt + y = 0", "d²y/dt² + y = 0"), 0, "x²y'' = y_tt − y_t and xy' = y_t ⇒ (y_tt − y_t) − y_t + y = y_tt − 2y_t + y = 0.")
            )
        ),

        // CAIE 9231 Paper 3 Further Mechanics
        "9231.3.1" to StandardCheckTriplet(
            regular = listOf(
                reg("At projectile apex, which velocity component is zero?", listOf("v_y = 0", "v_x = 0", "Both zero"), 0, "Vertical velocity pauses at max height."),
                reg("Time to reach apex for launch speed u at angle α?", listOf("(u sin α)/g", "(u cos α)/g", "(2u sin α)/g"), 0, "0 = u sin α − gt.")
            ),
            increased = listOf(
                inc("Launched from origin at 20 m/s at 30° (g = 10). Find time of flight on level ground.", listOf("2 s", "4 s", "1 s"), 0, "T = 2u sin 30° / g = 2(20)(0.5)/10 = 2 s."),
                inc("A projectile is launched at u = 25 m/s with tan α = 3/4. Find its speed at maximum height.", listOf("20 m/s", "15 m/s", "0 m/s"), 0, "cos α = 4/5; at apex v = v_x = 25(4/5) = 20 m/s.")
            ),
            maximum = listOf(
                maxQ("Bounding parabola envelope for launches of speed u from (0,0) is y = u²/(2g) − gx²/(2u²). Max horizontal reach at height y = 0?", listOf("u² / g", "u² / (2g)", "2u² / g"), 0, "Set y = 0: gx²/(2u²) = u²/(2g) ⇒ x² = u⁴/g² ⇒ x = u²/g."),
                maxQ("To just clear a 15 m wall 20 m away, what minimum speed u (g = 10) is needed? (use envelope y = u²/2g − gx²/2u²)", listOf("u = 20 m/s", "u = 15 m/s", "u = 25 m/s"), 0, "15 = u²/20 − 2000/u² ⇒ u⁴ − 300u² − 40000 = 0 ⇒ (u²−400)(u²+100)=0 ⇒ u = 20 m/s.")
            )
        ),
        "9231.3.2" to StandardCheckTriplet(
            regular = listOf(
                reg("Centroid of triangle (0,0), (6,0), (0,9)?", listOf("(2, 3)", "(3, 4.5)", "(2, 4.5)"), 0, "Average vertices: (2, 3)."),
                reg("Two conditions for static equilibrium of a rigid body?", listOf("∑F = 0 and ∑τ = 0", "∑F > 0 and v = 0", "∑τ = 0 only"), 0, "Net force and net moment both vanish.")
            ),
            increased = listOf(
                inc("A uniform rod 4 m long of mass 6 kg is pivoted at x = 0 and held horizontal by a vertical cord at x = 3 m. Cord tension (in g)?", listOf("4g", "3g", "6g"), 0, "Moments about x=0: 6g(2) = T(3) ⇒ T = 4g."),
                inc("A uniform disk of radius 2 centered at (0, 0) has a circular hole of radius 1 cut with center at (1, 0). Find COM x̄.", listOf("−1/3", "−1/4", "−1/2"), 0, "Areas: 4π at x=0 minus π at x=1 ⇒ x̄ = (0 − π)/(4π − π) = −1/3.")
            ),
            maximum = listOf(
                maxQ("A uniform solid cone of height h rests on its flat circular base of radius r on a slope of angle θ. At what tan θ does it topple? (COM is h/4 above base)", listOf("tan θ = 4r / h", "tan θ = r / h", "tan θ = 2r / h"), 0, "Topples when vertical from COM hits base edge: tan θ = r / (h/4) = 4r/h."),
                maxQ("A uniform ladder of weight W rests on a smooth wall and rough floor (μ) at 45° to the floor. Minimum μ before slipping?", listOf("μ = 0.5", "μ = 1.0", "μ = 0.25"), 0, "R_wall·L sin45 = W·(L/2)cos45 ⇒ R_wall = W/2; F_fric = R_wall = W/2 ≤ μW ⇒ μ ≥ 0.5.")
            )
        ),
        "9231.3.3" to StandardCheckTriplet(
            regular = listOf(
                reg("Minimum speed at TOP of vertical loop of radius r to stay on track?", listOf("√(gr)", "√(2gr)", "0"), 0, "mg = mv²/r ⇒ v = √(gr)."),
                reg("Centripetal acceleration for v = 6 m/s, r = 3 m?", listOf("12 m/s²", "2 m/s²", "18 m/s²"), 0, "v²/r = 36/3 = 12 m/s².")
            ),
            increased = listOf(
                inc("Conical pendulum: string length L makes angle θ with vertical. Horizontal radius is r = L sin θ. Angular speed ω?", listOf("√(g / (L cos θ))", "√(g / L)", "√(g tan θ / L)"), 0, "T cosθ = mg, T sinθ = mω²L sinθ ⇒ ω² = g/(L cosθ)."),
                inc("A particle slides from rest at the top of a smooth sphere of radius R. At what cos θ below top vertical does it leave the sphere?", listOf("cos θ = 2/3", "cos θ = 1/2", "cos θ = 1/3"), 0, "v² = 2gR(1 − cosθ) and mg cosθ = mv²/R ⇒ cosθ = 2 − 2cosθ ⇒ cosθ = 2/3.")
            ),
            maximum = listOf(
                maxQ("A bead on a smooth vertical wire circle of radius r starts at the bottom with speed u. Minimum u to complete full loop (light rigid wire)?", listOf("√(4gr)", "√(5gr)", "√(2gr)"), 0, "Unlike a string, a bead on a rigid wire only needs v_top ≥ 0 ⇒ ½u² = mg(2r) ⇒ u = √(4gr)."),
                maxQ("For a ball on a light string of length r, minimum launch speed at the bottom to complete full vertical circle?", listOf("√(5gr)", "√(4gr)", "√(3gr)"), 0, "Needs v_top² = gr ⇒ ½u² = ½(gr) + 2gr = 5gr/2 ⇒ u = √(5gr).")
            )
        ),
        "9231.3.4" to StandardCheckTriplet(
            regular = listOf(
                reg("If spring extension x doubles, stored EPE changes by?", listOf("4× (quadruples)", "2×", "½×"), 0, "EPE = ½kx² scales as x²."),
                reg("Hooke's law force for k = 150 N/m, x = 0.2 m?", listOf("30 N", "750 N", "3 N"), 0, "T = 150 × 0.2 = 30 N.")
            ),
            increased = listOf(
                inc("An elastic string of natural length 2 m and modulus λ = 40 N is stretched to 2.5 m. Find EPE.", listOf("2.5 J", "5.0 J", "10.0 J"), 0, "x = 0.5 m; EPE = λx²/(2l₀) = 40(0.25)/(4) = 2.5 J."),
                inc("A 2 kg mass hangs in equilibrium from a spring of k = 100 N/m (g = 10). Extension?", listOf("0.2 m", "0.5 m", "2.0 m"), 0, "kx = mg ⇒ 100x = 20 ⇒ x = 0.2 m.")
            ),
            maximum = listOf(
                maxQ("A 1 kg block slides at 4 m/s into a horizontal spring k = 100 N/m on a smooth floor. Max compression?", listOf("0.4 m", "0.2 m", "0.8 m"), 0, "½(1)(4²) = ½(100)x² ⇒ 8 = 50x² ⇒ x² = 0.16 ⇒ x = 0.4 m."),
                maxQ("A 1 kg mass drops from rest at a fixed ceiling point on an elastic string (l₀ = 1 m, λ = 40 N, g = 10). Max extension x below natural length satisfies?", listOf("20x² − 10x − 10 = 0 (x = 1 m)", "20x² − 10x = 0", "40x = 10"), 0, "mgh = mg(1 + x) = EPE = 40x²/2 = 20x² ⇒ 20x² − 10x − 10 = 0 ⇒ (2x+1)(x−1)=0 ⇒ x = 1 m.")
            )
        ),
        "9231.3.5" to StandardCheckTriplet(
            regular = listOf(
                reg("Identity replacing acceleration a when integrating F(x) wrt x?", listOf("v · dv/dx", "dx/dt", "v²/x"), 0, "dv/dt = (dv/dx)(dx/dt) = v dv/dx."),
                reg("If v dv/dx = 4 and v(0) = 0, what is v² at x = 2?", listOf("16", "8", "4"), 0, "½v² = 4x ⇒ v² = 8(2) = 16.")
            ),
            increased = listOf(
                inc("A 2 kg body has force F = 6x² starting from rest at x = 0. Find v at x = 2 m.", listOf("4 m/s", "8 m/s", "2√2 m/s"), 0, "2 v dv/dx = 6x² ⇒ ∫v dv = ∫3x² dx ⇒ ½v² = x³ ⇒ v² = 16 ⇒ v = 4 m/s."),
                inc("Particle moves with a = −4x from v = 6 m/s at x = 0. Where does it first stop (v = 0)?", listOf("x = 3 m", "x = 1.5 m", "x = 9 m"), 0, "½v² = −2x² + 18 ⇒ x² = 9 ⇒ x = 3 m.")
            ),
            maximum = listOf(
                maxQ("A rocket escapes with a = −k/x² from x = R at speed u. Minimum u so v → 0 as x → ∞?", listOf("√(2k / R)", "√(k / R)", "2√(k / R)"), 0, "½v² − ½u² = k/x − k/R; as x→∞, v→0 gives ½u² = k/R ⇒ u = √(2k/R)."),
                maxQ("If deceleration is kv² from initial speed u at x = 0, find v(x).", listOf("u · e^(−kx)", "u − kx", "u / (1 + kx)"), 0, "v dv/dx = −kv² ⇒ ∫(1/v)dv = −k∫dx ⇒ ln(v/u) = −kx ⇒ v = u e^(−kx).")
            )
        ),
        "9231.3.6" to StandardCheckTriplet(
            regular = listOf(
                reg("In perfectly inelastic impact (e = 0), what happens?", listOf("Bodies stick together (v₁ = v₂)", "KE is 100% conserved", "Bodies swap speeds"), 0, "Separation speed is zero."),
                reg("Ball hits fixed wall at 8 m/s with e = 0.5. Rebound speed?", listOf("4 m/s", "8 m/s", "2 m/s"), 0, "0.5 × 8 = 4 m/s.")
            ),
            increased = listOf(
                inc("2 kg at 5 m/s hits stationary 3 kg, coalescing (e = 0). Common speed?", listOf("2 m/s", "2.5 m/s", "3 m/s"), 0, "Momentum: 2(5) = 5v ⇒ v = 2 m/s."),
                inc("Oblique impact against a smooth wall at approach angle α (to the wall) with restitution e: rebound angle β satisfies?", listOf("tan β = e tan α", "sin β = e sin α", "β = α always"), 0, "Parallel velocity is unchanged; perpendicular scales by e, so tan β = e tan α.")
            ),
            maximum = listOf(
                maxQ("Equal spheres collide directly with speeds u and 0 and restitution e. Fraction of initial KE lost?", listOf("(1 − e²) / 2", "1 − e²", "(1 − e)² / 2"), 0, "v₁ = u(1−e)/2, v₂ = u(1+e)/2; KE_after/KE_before = [(1−e)²+(1+e)²]/4 = (1+e²)/2 ⇒ loss = (1−e²)/2."),
                maxQ("A 1 kg sphere moving at ⟨4, 3⟩ m/s hits a smooth wall parallel to y-axis (normal = x) with e = 0.5. Velocity after impact?", listOf("⟨−2, 3⟩ m/s", "⟨−2, 1.5⟩ m/s", "⟨−4, 3⟩ m/s"), 0, "x-component rebounds to −0.5(4) = −2; y-component parallel to wall stays 3.")
            )
        ),

        // CAIE 9231 Paper 4 Further Stats
        "9231.4.1" to StandardCheckTriplet(
            regular = listOf(
                reg("Given CDF F(x), how do you recover PDF f(x)?", listOf("f(x) = F'(x)", "f(x) = [F(x)]²", "Integrate F(x)"), 0, "PDF is the derivative of CDF."),
                reg("Valid PDF on [0, 1]: f(x) = k·x². Find k.", listOf("3", "1", "2"), 0, "∫₀¹ kx² dx = k/3 = 1 ⇒ k = 3.")
            ),
            increased = listOf(
                inc("For uniform X ~ U(2, 8), find E[X] and Var(X).", listOf("E[X] = 5, Var(X) = 3", "E[X] = 5, Var(X) = 6", "E[X] = 4, Var(X) = 3"), 0, "E = (2+8)/2 = 5; Var = (8−2)²/12 = 36/12 = 3."),
                inc("PDF f(x) = 2x on [0, 1]. Find the median m.", listOf("1 / √2", "1 / 2", "3 / 4"), 0, "∫₀^m 2x dx = m² = 0.5 ⇒ m = 1/√2.")
            ),
            maximum = listOf(
                maxQ("X has PDF f(x) = 3x² on [0, 1]. Compute Var(X).", listOf("3 / 80", "3 / 5", "9 / 16"), 0, "E[X] = ∫₀¹ 3x³ dx = 3/4; E[X²] = ∫₀¹ 3x⁴ dx = 3/5; Var = 3/5 − 9/16 = 3/80."),
                maxQ("If Y = 4X − 3 and Var(X) = 5, find Var(Y).", listOf("80", "20", "77"), 0, "Var(aX + b) = a² Var(X) = 16 × 5 = 80.")
            )
        ),
        "9231.4.2" to StandardCheckTriplet(
            regular = listOf(
                reg("How do t-distribution tails compare to Normal Z?", listOf("Heavier tails for small ν", "Zero tails", "Skewed right"), 0, "Estimating σ from sample s widens tails."),
                reg("Sample size n = 15 for one-sample t-test. Degrees of freedom ν?", listOf("14", "15", "13"), 0, "ν = n − 1 = 14.")
            ),
            increased = listOf(
                inc("n = 9 observations give x̄ = 24, s = 6. Compute t-statistic against H₀: μ = 20.", listOf("2.0", "4.0", "0.67"), 0, "SE = 6/√9 = 2; t = (24 − 20)/2 = 2.0."),
                inc("For two independent samples of sizes n₁ = 8, n₂ = 10 with pooled variance, what is ν?", listOf("16", "18", "17"), 0, "ν = n₁ + n₂ − 2 = 8 + 10 − 2 = 16.")
            ),
            maximum = listOf(
                maxQ("For a 95% confidence interval for μ with unknown σ and n = 16, why do we use t_{0.025, 15} rather than z_{0.025}?", listOf("Unknown σ replaced by random s increases margin width", "Sample mean is biased", "t is always smaller than z"), 0, "Accounting for sampling variability in s requires larger critical t_{0.025, 15} > 1.96."),
                maxQ("Two independent normals X ~ N(10, 4) and Y ~ N(6, 5). Variance of X − Y?", listOf("9", "1", "−1"), 0, "Variances ADD for independent differences: Var(X − Y) = 4 + 5 = 9.")
            )
        ),
        "9231.4.3" to StandardCheckTriplet(
            regular = listOf(
                reg("Goodness-of-fit over 5 categories with 1 estimated parameter: ν = ?", listOf("3", "4", "5"), 0, "ν = 5 − 1 − 1 = 3."),
                reg("Contingency table 2×5 degrees of freedom ν?", listOf("4", "10", "5"), 0, "(2−1)(5−1) = 4.")
            ),
            increased = listOf(
                inc("In a χ² goodness-of-fit test, why must categories with expected count E < 5 be pooled?", listOf("Discrete counts fail the continuous χ² approximation when E < 5", "To increase ν", "To make ∑O > ∑E"), 0, "Small expected denominators blow up (O−E)²/E and distort the χ² distribution."),
                inc("Observed {18, 12, 30} vs expected {20, 20, 20}. Compute χ².", listOf("8.4", "6.0", "10.2"), 0, "(4/20) + (64/20) + (100/20) = 168/20 = 8.4.")
            ),
            maximum = listOf(
                maxQ("Testing Poisson(λ) fit over 6 classes after estimating λ̂ from sample data (with no pooling needed), ν = ?", listOf("4", "5", "6"), 0, "1 parameter estimated + 1 sum constraint: ν = 6 − 1 − 1 = 4."),
                maxQ("In a 2×2 table, calculated χ² = 5.20 exceeds critical χ²_{0.05, 1} = 3.841. Conclusion?", listOf("Reject H₀ of independence at 5% level", "Accept H₀ of independence", "Pool rows and columns"), 0, "5.20 > 3.841 lies in the upper rejection tail.")
            )
        ),
        "9231.4.4" to StandardCheckTriplet(
            regular = listOf(
                reg("Key advantage of Wilcoxon / Mann-Whitney over t-tests?", listOf("No Normal distribution assumption required", "Smaller p-values always", "Requires n > 100"), 0, "Rank tests are distribution-free."),
                reg("Wilcoxon signed-rank test evaluates hypotheses about what parameter?", listOf("Population median", "Population variance", "Pearson correlation"), 0, "Signed-rank tests symmetry/median.")
            ),
            increased = listOf(
                inc("Sample A (n₁=3) ranks {1, 2, 4}; Sample B (n₂=3) ranks {3, 5, 6}. Compute U₁ = R₁ − ½n₁(n₁+1).", listOf("1", "7", "3"), 0, "R₁ = 1+2+4 = 7; U₁ = 7 − ½(3)(4) = 7 − 6 = 1."),
                inc("In Wilcoxon signed-rank test on differences from median m₀, what is done with an observation equal to m₀ (diff = 0)?", listOf("Discard it and reduce n by 1", "Assign rank 1", "Assign negative rank"), 0, "Zero differences provide no directional evidence and are omitted.")
            ),
            maximum = listOf(
                maxQ("For large sample sizes n > 20 in Wilcoxon signed-rank, E[T] and Var(T) under H₀ equal?", listOf("E[T]=n(n+1)/4, Var(T)=n(n+1)(2n+1)/24", "E[T]=n/2, Var(T)=n/4", "E[T]=n(n+1)/2, Var=n²"), 0, "Sum of ranks 1..n has mean half total n(n+1)/4 and variance ∑r²/4 = n(n+1)(2n+1)/24."),
                maxQ("Two groups sizes n₁ = 4, n₂ = 5 have U₁ = 3. What is U₂?", listOf("17", "12", "20"), 0, "U₁ + U₂ = n₁ n₂ = 20 ⇒ U₂ = 20 − 3 = 17.")
            )
        ),
        "9231.4.5" to StandardCheckTriplet(
            regular = listOf(
                reg("If X and Y are independent, PGF of Z = X + Y?", listOf("G_X(t) · G_Y(t)", "G_X(t) + G_Y(t)", "G_X(G_Y(t))"), 0, "Independent sums multiply PGFs."),
                reg("For any valid PGF G_X(t), G_X(1) = ?", listOf("1", "0", "E[X]"), 0, "Sum of all probabilities equals 1.")
            ),
            increased = listOf(
                inc("G_X(t) = 0.2 + 0.5t + 0.3t². Find E[X].", listOf("1.1", "0.8", "1.0"), 0, "G'_X(1) = 0.5 + 0.6(1) = 1.1."),
                inc("Find the PGF of a single Bernoulli trial X ~ B(1, p).", listOf("(1 − p) + p·t", "p + (1 − p)t", "e^(p(t−1))"), 0, "P(X=0)·t⁰ + P(X=1)·t¹ = (1 − p) + pt.")
            ),
            maximum = listOf(
                maxQ("Using G''_X(1) + G'_X(1) − [G'_X(1)]², find Var(X) for G_X(t) = e^(3(t−1)).", listOf("3", "9", "6"), 0, "G'(1) = 3, G''(1) = 9 ⇒ Var(X) = 9 + 3 − 3² = 3 (Poisson(3))."),
                maxQ("G_X(t) = (0.5 + 0.5t)⁴. What is P(X = 2)?", listOf("3 / 8", "1 / 4", "1 / 16"), 0, "Coefficient of t² is C(4,2)(0.5)⁴ = 6 / 16 = 3/8.")
            )
        )
    )
}
