package com.example.domain.curriculum

import com.example.domain.model.MisconceptionNote
import com.example.domain.model.PedagogicalTheorySpec

internal object GradePedagogyAdvanced {

    private val specs: Map<String, PedagogicalTheorySpec> = mapOf(
        "lesson_tier_7" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "Vieta Symmetric Root Theorem (9231 P1): For degree-n polynomial ∑ a_k x^k = 0, elementary symmetric polynomials of roots equal (−1)^j a_{n−j}/a_n; Newton sums generate ∑α^k.",
                "Rational Curve Analysis & Method of Differences: Vertical/oblique asymptotes via polynomial division and telescoping partial fractions ∑[f(r) − f(r+1)].",
                "3×3 Linear Transformations & Polar Calculus: Volume scale factor |det(M)|, vector/Cartesian 3D planes r·n = d, and polar sector area A = (1/2)∫r² dθ."
            ),
            nctmConceptBridge = "NCTM Practice 3: Link algebraic Vieta identities to geometric root scaling/shifts and 3×3 determinant volume distortion.",
            nctmRepresentations = listOf(
                "2D/3D Matrix Basis Grid Transform visualizing shear, stretch, and det(M) area/volume scaling.",
                "Polar Rose/Cardioid Sweeps shading radial sector wedges (1/2)r²Δθ.",
                "Telescoping Partial-Fraction Cancellation Diagrams."
            ),
            nctmInquiryPrompts = listOf(
                "If det(M) = 0 for a 3×3 matrix M, what happens geometrically to a 3D unit cube?",
                "How can you compute α³ + β³ + γ³ for a cubic without ever solving for α, β, γ?"
            ),
            amteProgressionLink = "AMTE C.1.4 Progression: Extends IB/Algebra II polynomials and 3D vectors into Further Pure II eigen-diagonalisation (Tier 8) and Engineering Linear Algebra (Tier 12).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Forgetting the factor (1/2) or using ∫r dθ for polar area.",
                    whyItHappens = "Confusing Cartesian strip height y dx with circular sector wedge (1/2)r² dθ.",
                    correctionStrategy = "Derive sector area directly from circle fraction (dθ / 2π) · πr² = (1/2)r² dθ."
                )
            )
        ),
        "lesson_tier_8" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "Euler & De Moivre Theorems (9231 P2): e^(iθ) = cos θ + i sin θ implies (cos θ + i sin θ)^n = cos(nθ) + i sin(nθ) and n-th roots of unity.",
                "Hyperbolic & Maclaurin Analysis: cosh x = (e^x + e^(−x))/2, sinh x = (e^x − e^(−x))/2 with Osborn's rule; Maclaurin series f(x) = ∑ f^(k)(0)x^k/k!.",
                "Matrix Diagonalisation & Linear ODEs: A = PDP⁻¹ decouples systems; second-order characteristic roots r² + ar + b = 0 govern damped/undamped oscillation."
            ),
            nctmConceptBridge = "NCTM Practice 3 & 6: Connect complex rotation on the unit circle, hyperbolic exponential symmetry, and diagonal eigen-stretching as unified linear exponential phenomena.",
            nctmRepresentations = listOf(
                "Eigenvector Invariant-Direction Canvas showing Av = λv vs. non-invariant vectors.",
                "Unit-Circle vs. Hyperbola Parameterization (cos t, sin t) vs. (cosh t, sinh t).",
                "Damped vs. Overdamped Phase Curves."
            ),
            nctmInquiryPrompts = listOf(
                "Why do trigonometric identities flip sign on sin² terms when converted to hyperbolic sinh² via Osborn's rule?",
                "Why do eigenvectors remain on their span line under A while all other vectors rotate?"
            ),
            amteProgressionLink = "AMTE C.1.4 Progression: Prepares learners for University Linear Algebra (Tier 12), Engineering ODEs & Laplace (Tier 14), and Fourier PDEs (Tier 16).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Applying cosh²x + sinh²x = 1 by false analogy to cos²x + sin²x = 1.",
                    whyItHappens = "Ignoring the factor i in cos(ix) = cosh(x) and sin(ix) = i sinh(x).",
                    correctionStrategy = "Substitute exponential definitions explicitly: cosh²x − sinh²x = 1."
                )
            )
        ),
        "lesson_tier_9" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "2D Ballistic Trajectory & Bounding Envelope (9231 P3): y = x tan α − gx²/(2u² cos²α) and maximum-reach parabolic envelope.",
                "Rigid-Body Equilibrium & Circular Dynamics: ∑F = 0, ∑τ = 0 with friction f ≤ μN, and centripetal acceleration a_c = v²/r = rω².",
                "Variable Force & Newton's Impact Law: Acceleration identity a = v(dv/dx), Hooke elastic energy (1/2)kx², and restitution e = (v₂ − v₁)/(u₁ − u₂) with momentum conservation."
            ),
            nctmConceptBridge = "NCTM Practice 2: Derive trajectory equations and impulse-momentum integrals from Newton's 2nd Law vector components rather than memorizing isolated physics formulas.",
            nctmRepresentations = listOf(
                "Interactive Projectile Trajectory Canvas varying speed v₀ and launch angle α.",
                "Free-Body Force & Torque Diagrams separating normal, friction, and weight moments.",
                "Pre- vs. Post-Collision Velocity-Vector Diagrams."
            ),
            nctmInquiryPrompts = listOf(
                "Why does 45° maximize horizontal range on level ground, yet differ on sloped terrain?",
                "Why is kinetic energy lost in a collision with restitution e < 1 even though linear momentum is conserved?"
            ),
            amteProgressionLink = "AMTE C.1.4 Progression: Integrates IB/Further Calculus into physical modeling, leading to University Calculus integrals/centroids (Tier 11) and ODE dynamics (Tier 14).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Reversing the numerator sign order in Newton's restitution law e = (v₂ − v₁)/(u₁ − u₂).",
                    whyItHappens = "Forgetting that approach speed (u₁ − u₂) reverses into separation speed (v₂ − v₁).",
                    correctionStrategy = "Ensure separation speed is positive when particle 2 leaves faster than particle 1."
                )
            )
        ),
        "lesson_tier_10" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "Continuous PDF Moments & Transformations (9231 P4): ∫f(x)dx = 1, E[X] = ∫xf(x)dx, Var(X) = E[X²] − (E[X])², and CDF inversion F_Y(y) = P(g(X) ≤ y).",
                "Exact t-Inference & χ² Goodness-of-Fit: Small-sample Student-t intervals and χ² = ∑(O − E)²/E with pooled bins when E < 5.",
                "Non-Parametric & PGF Theory: Wilcoxon/Mann-Whitney rank sums and probability generating function G_X(t) = E[t^X] giving E[X] = G'_X(1)."
            ),
            nctmConceptBridge = "NCTM Practice 3 & 8: Connect probability mass/density area directly to expectation balancing points and generating-function power series.",
            nctmRepresentations = listOf(
                "Interactive PDF & Standard-Deviation Distribution Canvas.",
                "Observed vs. Expected Contingency Cell Tables highlighting bin pooling for E_i < 5.",
                "Signed-Rank Order Diagrams for non-parametric median tests."
            ),
            nctmInquiryPrompts = listOf(
                "Why must bins with expected count E < 5 be merged before running a χ² test?",
                "How does differentiating G_X(t) = ∑ p_k t^k at t = 1 automatically yield E[X]?"
            ),
            amteProgressionLink = "AMTE C.1.4 Progression: Advances IB/Algebra II probability into University Engineering Probability, Regression & ANOVA (Tier 15).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Computing Var(X) via G''_X(1) alone instead of G''_X(1) + G'_X(1) − [G'_X(1)]².",
                    whyItHappens = "Forgetting that d²/dt²(t^k)|₁ produces factorial moment E[X(X−1)], not E[X²].",
                    correctionStrategy = "Expand E[X(X−1)] = E[X²] − E[X] explicitly before forming Var(X)."
                )
            )
        ),
        "lesson_tier_11" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "Limits, Continuity & L'Hôpital's Rule (FE Calc I): ε-δ continuity and indeterminate 0/0, ∞/∞ evaluation via derivative ratios.",
                "Differential Optimization & Conics: Fermat's theorem f'(c) = 0, second-derivative concavity, related rates, and conic eccentricity.",
                "Riemann Integration & Engineering Applications (FE Calc II): Integration by parts, partial fractions, disk/shell volumes, arc length, and centroids x̄ = ∫x dA / ∫dA."
            ),
            nctmConceptBridge = "NCTM Practice 6: Unify tangent linearization f(x₀) + f'(x₀)dx with Riemann slice accumulation so calculus rules read as local-to-global theorems.",
            nctmRepresentations = listOf(
                "Interactive Tangent-Line & Cubic Curvature Plotter.",
                "Disk/Washer & Shell Cross-Section Sketches for volumes of revolution.",
                "Center-of-Mass Moment Balancing diagrams."
            ),
            nctmInquiryPrompts = listOf(
                "Why must you verify an expression is truly 0/0 or ∞/∞ before applying L'Hôpital's rule?",
                "When calculating volume of revolution around the y-axis, how do you choose between shells and washers?"
            ),
            amteProgressionLink = "AMTE C.1.4 Progression: Forms the core prerequisite for Multivariable Vector Calculus (Tier 13), ODEs & Numerical Methods (Tier 14), and Fourier PDEs (Tier 16).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Applying L'Hôpital's rule via the Quotient Rule [f'g − fg']/g² or on non-indeterminate limits.",
                    whyItHappens = "Confusing derivative of f/g with the ratio f'/g' of derivatives.",
                    correctionStrategy = "Always check substitution first (e.g., 1/0 is NOT indeterminate) and differentiate top and bottom independently."
                )
            )
        ),
        "lesson_tier_12" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "Vector Space, Rank & Invertibility Equivalence (FE Linear Algebra): For n×n matrix A, det(A) ≠ 0 ⇔ rank(A) = n ⇔ Ax = b has unique solution ⇔ λ = 0 is not an eigenvalue.",
                "Spectral Decomposition: Characteristic equation det(A − λI) = 0 yields eigenvalues and invariant eigenspaces Av = λv.",
                "3D Inner & Cross Product Geometry: Orthogonal projection proj_v(u) = [(u·v)/(v·v)]v and torque/area cross product u × v."
            ),
            nctmConceptBridge = "NCTM Practice 3: Treat matrices simultaneously as row-reduced systems, geometric space maps, and spectral mode stretchers.",
            nctmRepresentations = listOf(
                "Interactive Eigen-Stretch Ellipse & Basis Vectors Canvas.",
                "3D Right-Hand Rule Cross-Product & Projection Orthogonal-Drop Sketches.",
                "Augmented Row-Echelon Reduction Pivots showing rank and nullity."
            ),
            nctmInquiryPrompts = listOf(
                "Why is an eigenvector of A associated with eigenvalue λ = 0 equivalent to a nontrivial nullspace?",
                "Why does rank(A) + nullity(A) always equal the column count n?"
            ),
            amteProgressionLink = "AMTE C.1.4 Progression: Powers structural FEM stiffness solvers, multivariable Jacobians (Tier 13), and Sturm-Liouville orthogonal eigenfunctions (Tier 16).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Assuming matrix multiplication is commutative (AB = BA) or det(A + B) = det(A) + det(B).",
                    whyItHappens = "Carrying scalar field laws carelessly into matrix algebra.",
                    correctionStrategy = "Test 2×2 rotation + shear matrices to witness order dependence AB ≠ BA."
                )
            )
        ),
        "lesson_tier_13" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "Directional Derivative & Gradient Theorem (FE Multivariable): D_u f = ∇f · u attains maximum magnitude |∇f| perpendicular to level sets f = c.",
                "Divergence & Curl Operators: ∇·F measures net outward flux per unit volume; ∇×F measures local vorticity (curl F = 0 ⇒ conservative potential F = ∇φ).",
                "Fundamental Integral Theorems: Multiple Jacobians, Green's/Stokes' circulation-flux duality, and Gauss Divergence ∬_S F·n dS = ∭_V (∇·F) dV."
            ),
            nctmConceptBridge = "NCTM Practice 3: Visualize partial derivatives as axis slices and the gradient vector field as steepest uphill arrows orthogonal to contour rings.",
            nctmRepresentations = listOf(
                "Interactive Contour Elevation & Gradient Arrow Canvas.",
                "Flux-vs-Circulation Differential Loop Sketches for ∇·F and ∇×F.",
                "Cylindrical/Spherical Volume Jacobian Element Diagrams."
            ),
            nctmInquiryPrompts = listOf(
                "Why must ∇f(x₀, y₀) always be orthogonal to the level curve f(x, y) = c passing through (x₀, y₀)?",
                "If a vector field F has ∇×F = 0 everywhere on a simply connected domain, why is its closed-loop line integral zero?"
            ),
            amteProgressionLink = "AMTE C.1.4 Progression: Underpins electromagnetism, continuum heat/fluid PDEs (Tier 16), and multivariable gradient-descent optimization.",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Dropping the unit-vector normalization when computing directional derivative D_u f = ∇f · u.",
                    whyItHappens = "Using an unnormalized direction vector v directly instead of u = v/|v|.",
                    correctionStrategy = "Always normalize direction vector to |u| = 1 before taking dot product with ∇f."
                )
            )
        ),
        "lesson_tier_14" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "1st & 2nd Order Linear ODE Structure (FE ODEs): Integrating factors for y' + p(x)y = q(x); characteristic roots r² + 2ζω_n r + ω_n² = 0 governing underdamped/critical/overdamped response.",
                "Laplace Operational Calculus: L{f'(t)} = sF(s) − f(0) maps linear constant-coefficient ODEs into algebraic rational functions in s.",
                "Iterative & Quadrature Numerical Error: Newton-Raphson quadratic convergence x_{n+1} = x_n − f(x_n)/f'(x_n), Trapezoidal O(h²), and Simpson 1/3 O(h⁴)."
            ),
            nctmConceptBridge = "NCTM Practice 6: Contrast exact exponential ODE dynamics with geometric tangent-root chasing and parabolic Simpson panels in numerical approximation.",
            nctmRepresentations = listOf(
                "Interactive Newton-Raphson Tangent Steps & Quadrature Panels Canvas.",
                "s-Plane Pole Location Plots linking Re(s) < 0 to exponential stability.",
                "Step-Size Error Scaling Curves comparing Trapezoidal h² vs. Simpson h⁴."
            ),
            nctmInquiryPrompts = listOf(
                "When can Newton-Raphson fail to converge or diverge completely?",
                "Why does Simpson's rule give zero error on every cubic polynomial even though it fits parabolas?"
            ),
            amteProgressionLink = "AMTE C.1.4 Progression: Bridges single-variable ODEs and numerical solvers into multi-variable boundary-value PDEs (Tier 16).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Using odd panel count N in Simpson's 1/3 rule or forgetting initial conditions in L{y''}.",
                    whyItHappens = "Simpson's quadratic rule pairs two subintervals per parabola; Laplace derivative rule requires y(0) and y'(0).",
                    correctionStrategy = "Check N is even for Simpson and apply s²Y(s) − s·y(0) − y'(0) systematically."
                )
            )
        ),
        "lesson_tier_15" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "Axiomatic Probability & Bayes Diagnostics (FE Prob & Stats): Partition conditioning P(A_i|B) = P(B|A_i)P(A_i) / ∑ P(B|A_j)P(A_j) and discrete/continuous distributions (Binomial, Poisson, Normal, Exponential, t).",
                "Central Limit Theorem & Confidence Inference: Sampling mean X̄ ~ N(μ, σ²/n) for large n; z/t confidence intervals and Type I (α) vs. Type II (β) error tradeoff.",
                "Linear Regression & One-Way ANOVA: Least-squares slope β₁ = S_{xy}/S_{xx}, coefficient of determination R², and variance decomposition SST = SSB + SSW with F = MS_B / MS_W."
            ),
            nctmConceptBridge = "NCTM Practice 3 & 8: Connect sample variance decomposition (between-group vs. within-group spread) directly to geometric sum-of-squares orthogonality.",
            nctmRepresentations = listOf(
                "Interactive Normal/t Density & Standard-Error Band Canvas.",
                "ANOVA Variance-Partition Table (SSB, SSW, df, MS, F-ratio).",
                "Regression Scatter + Residual Diagnostics."
            ),
            nctmInquiryPrompts = listOf(
                "Why does quadrupling sample size n only halve the width of a confidence interval?",
                "Why does ANOVA test equality of multiple group means using an F-ratio of variances instead of repeated t-tests?"
            ),
            amteProgressionLink = "AMTE C.1.4 Progression: Synthesizes high-school and Further Stats inference into rigorous ABET engineering experimentation and Six-Sigma statistical modeling.",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Interpreting a 95% confidence interval as '95% probability that μ lies in this fixed interval' or p-value as P(H₀ is true).",
                    whyItHappens = "Treating a fixed unknown parameter μ as random after sampling.",
                    correctionStrategy = "Interpret confidence as the long-run capture rate of the sampling procedure and p-value as P(data ≥ observed | H₀)."
                )
            )
        ),
        "lesson_tier_16" to PedagogicalTheorySpec(
            formalTheory = listOf(
                "2nd-Order Linear PDE Classification: Discriminant Δ = B² − 4AC classifies Elliptic (Δ < 0, Laplace), Parabolic (Δ = 0, Heat), and Hyperbolic (Δ > 0, Wave).",
                "Sturm-Liouville Orthogonal Eigenproblems: Self-adjoint operators −(py')' + qy = λwy guarantee real eigenvalues and L²-orthogonal Fourier eigenbasis.",
                "Separation of Variables & Modal Decay: Splitting u(x,t) = X(x)T(t) transforms boundary-value PDEs into spatial Fourier series ∑ B_n sin(nπx/L) e^(−(nπ/L)²αt)."
            ),
            nctmConceptBridge = "NCTM Practice 3: Unify orthogonal vectors in Linear Algebra (Tier 12) with orthogonal Fourier sine/cosine eigenfunctions in infinite-dimensional function spaces.",
            nctmRepresentations = listOf(
                "Interactive 1D Heat Diffusion Canvas tracking high-frequency modal decay proportional to n².",
                "PDE Discriminant Conic Analog Table (Ellipse/Parabola/Hyperbola ↔ Laplace/Heat/Wave).",
                "Fourier Harmonic Partial-Sum Overlay."
            ),
            nctmInquiryPrompts = listOf(
                "Why do sharp temperature discontinuities smooth out almost instantaneously under the parabolic Heat Equation, yet persist as traveling fronts in the hyperbolic Wave Equation?",
                "How is computing Fourier coefficient B_n = (2/L)∫f(x)sin(nπx/L)dx analogous to a vector dot-product projection?"
            ),
            amteProgressionLink = "AMTE C.1.4 Capstone: Brings together field axioms, functions, calculus, linear eigenmodes, ODEs, and vector calculus into continuum PDE engineering.",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Applying separation of variables blindly to inhomogeneous boundary conditions before subtracting steady-state equilibrium u_ss(x).",
                    whyItHappens = "Nonzero boundary values u(0,t) = T₁ ≠ 0 prevent linear superposition of homogeneous sine modes.",
                    correctionStrategy = "Decompose u(x,t) = u_ss(x) + v(x,t) so transient v(x,t) satisfies homogeneous zero boundaries."
                )
            )
        )
    )

    fun forLessonId(lessonId: String): PedagogicalTheorySpec = specs[lessonId] ?: PedagogicalTheorySpec()
}
