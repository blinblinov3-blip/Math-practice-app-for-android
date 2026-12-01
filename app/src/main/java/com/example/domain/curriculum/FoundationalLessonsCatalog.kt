package com.example.domain.curriculum

import com.example.domain.model.FoundationalLesson
import com.example.domain.model.MisconceptionNote
import com.example.domain.model.WorkedExample

object FoundationalLessonsCatalog {

    val modules: List<FoundationalLesson> = listOf(
        FoundationalLesson(
            id = "foundation_number_axioms",
            orderIndex = 0,
            title = "Number Systems, Field Axioms & Arithmetic Laws",
            subtitle = "Essential Pillar 1: Why algebraic manipulation works across N ⊂ Z ⊂ Q ⊂ R ⊂ C",
            standardTag = "NCTM Number & Operations · AMTE C.1.1",
            coreFormulaBanner = "a(b + c) = ab + ac   |   a + (−a) = 0   |   a · a⁻¹ = 1 (a ≠ 0)",
            intuition = "Every symbolic rule in algebra—combining like terms, factoring, clearing denominators, and expanding polynomials—is not an arbitrary trick. Each step is guaranteed because real and complex numbers form an ordered or algebraic field governed by closure, commutativity, associativity, identities, inverses, and the distributive law.",
            axiomsAndTheorems = listOf(
                "Closure & Hierarchy: ℕ ⊂ ℤ ⊂ ℚ ⊂ ℝ ⊂ ℂ — each extension repairs an operation (subtraction in ℤ, division in ℚ, limits/roots in ℝ, polynomial completeness in ℂ).",
                "Commutative & Associative Laws: a + b = b + a and (a + b) + c = a + (b + c); likewise for multiplication, letting us regroup sums and products freely.",
                "Identities & Inverses: 0 is the additive identity (a + 0 = a) with inverse −a; 1 is the multiplicative identity (a · 1 = a) with inverse a⁻¹ for a ≠ 0.",
                "Distributive Axiom: a(b + c) = ab + ac is the sole bridge coupling addition and multiplication—every factoring and expansion identity derives from it.",
                "Zero-Product Property: In any field without zero divisors, ab = 0 implies a = 0 or b = 0, making factored roots exact."
            ),
            nctmConceptBridge = "NCTM Procedural Fluency from Conceptual Understanding: Instead of memorizing 'FOIL' or 'cross-multiply' as disconnected mnemonics, derive every expansion via area rectangles and distributive decomposition.",
            nctmRepresentations = listOf(
                "Area-Model Rectangles: Partition (x + 3)(x + 5) into four sub-rectangles x², 5x, 3x, 15 to visualize distributivity.",
                "Nested Number Line & Complex Plane: See integers as discrete ticks, rationals as dense subdivisions, reals as complete continuum, and complex numbers as 2D rotations.",
                "Symbolic Proof Tree: Trace each equation step to a named field axiom (e.g., Associativity + Additive Inverse)."
            ),
            nctmInquiryPrompts = listOf(
                "Why is division by 0 undefined rather than equal to 0 or ∞ under the multiplicative inverse axiom?",
                "How does the area of a (a + b) by (c + d) rectangle prove double-distributivity for any positive or signed lengths?",
                "Which field axiom fails if we restrict numbers solely to the integers ℤ?"
            ),
            amteProgressionLink = "AMTE C.1.4 Cross-Grade Progression: Grade 6 rational arithmetic and Grade 7 signed-number properties directly generalize into Algebra I polynomial factoring (Grade 9), Algebra II complex roots (Grade 11), and matrix/vector-space axioms in University Linear Algebra (Tier 12).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Freshman's Dream: (a + b)² = a² + b².",
                    whyItHappens = "Learners falsely assume exponents distribute over addition just as multiplication distributes over addition.",
                    correctionStrategy = "Test with a = 3, b = 4 (49 ≠ 25) and draw the (a + b)² square showing the two missing a·b cross-rectangles."
                ),
                MisconceptionNote(
                    misconception = "Treating minus signs as attached only to the first term: −(x − 4) = −x − 4.",
                    whyItHappens = "Incomplete application of the distributive law by −1 across every additive term inside grouping symbols.",
                    correctionStrategy = "Rewrite −(x − 4) explicitly as (−1)·(x + (−4)) = (−1)x + (−1)(−4) = −x + 4."
                )
            ),
            workedExample = WorkedExample(
                problem = "Prove why 3(2x + 5) − 2(x − 4) simplifies to 4x + 23 using explicit field axioms.",
                steps = listOf(
                    "Distribute 3 and −2 across each sum: 3(2x) + 3(5) + (−2)x + (−2)(−4) = 6x + 15 − 2x + 8.",
                    "Apply Commutative and Associative addition to group like terms: (6x − 2x) + (15 + 8).",
                    "Factor x using Distributivity in reverse: (6 − 2)x + 23 = 4x + 23."
                ),
                conclusion = "4x + 23 (verified by Distributivity, Commutativity & Associativity)"
            ),
            realWorldConnection = "Compiler algebraic optimizers, cryptographic finite fields (GF(p)), floating-point error analysis, and financial ledger invariants rely strictly on field axioms."
        ),
        FoundationalLesson(
            id = "foundation_equality_proportion",
            orderIndex = 1,
            title = "Equality, Equivalence & Proportional Invariance",
            subtitle = "Essential Pillar 2: The '=' relation, invariant transformations & multiplicative scaling",
            standardTag = "NCTM Algebra · AMTE C.1.4",
            coreFormulaBanner = "A = B ⇒ f(A) = f(B)   |   y = k·x ⇔ y₁/x₁ = y₂/x₂ = k",
            intuition = "The equals sign '=' is not a 'compute the answer' command; it is a symmetric, transitive equivalence relation stating both sides name the exact same mathematical object. Preserving that truth value under balanced operations—and distinguishing additive shifts from multiplicative scaling—forms the backbone of all equation solving.",
            axiomsAndTheorems = listOf(
                "Equivalence Relation Axioms: Reflexive (a = a), Symmetric (a = b ⇒ b = a), and Transitive (a = b and b = c ⇒ a = c).",
                "Properties of Equality: Adding/subtracting any expression or multiplying/dividing by a nonzero value preserves the solution set.",
                "Extraneous Root Caution: Non-injective steps (squaring both sides, multiplying by a variable expression that could vanish) widen the implication to one-way (⇒) and require substitution verification.",
                "Proportional Invariance Theorem: A relation is directly proportional iff y/x = k is constant and graph passes through (0, 0); adding a nonzero intercept b breaks proportionality into an affine linear model."
            ),
            nctmConceptBridge = "NCTM Discourse & Reasoning: Ask students to explain why 'doing the same thing to both sides' preserves truth value, rather than 'moving terms across the bridge and flipping signs.'",
            nctmRepresentations = listOf(
                "Double Number Lines & Ratio Tables: Contrast multiplicative column/row scaling against erroneous constant-addition steps.",
                "Balance Scale & Solution-Set Diagrams: Show reversible operations (⇔) keeping the exact same solution set S.",
                "Coordinate Ray vs. Shifted Line: Plot y = kx through (0,0) next to y = kx + b to isolate proportional vs. affine behavior."
            ),
            nctmInquiryPrompts = listOf(
                "Why does multiplying both sides of x = 3 by (x − 2) create a new solution x = 2 that didn't satisfy the original equation?",
                "If a recipe doubles from 2 cups flour + 3 tbsp sugar to 4 cups flour, why would adding +2 to both (4 cups, 5 tbsp) ruin the taste?",
                "When can dividing both sides of an equation by x lose a valid root?"
            ),
            amteProgressionLink = "AMTE C.1.4 Cross-Grade Progression: Grade 6–7 ratio equivalence (6.RP, 7.RP) grows into Grade 8 linear systems (8.EE), Grade 10 geometric similarity (G-SRT), and Engineering Linear Algebra matrix row-equivalence (Tier 12).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Operational '=' Misconception: Interpreting 3 + 5 = □ + 2 as □ = 8 (ignoring '+ 2').",
                    whyItHappens = "Early arithmetic drills train learners to read '=' as 'put the total immediately after the symbol.'",
                    correctionStrategy = "Practice true/false relational equations like 8 = 3 + 5 and 4 + 3 = 5 + 2 before introducing variables."
                ),
                MisconceptionNote(
                    misconception = "Additive Scaling Error in Ratios: Scaling 2:5 up to 4:7 by adding 2 to both terms.",
                    whyItHappens = "Confusing constant difference (+2) with constant multiplicative factor (×2).",
                    correctionStrategy = "Compute unit ratios (2/5 = 0.40 vs. 4/7 ≈ 0.57) and verify equivalence via double number lines."
                )
            ),
            workedExample = WorkedExample(
                problem = "Solve (x / (x − 2)) = 3 / 1 and verify equivalence.",
                steps = listOf(
                    "Note domain restriction: denominator x − 2 ≠ 0, so x ≠ 2.",
                    "Multiply both sides by (x − 2) (valid on domain): x = 3(x − 2) = 3x − 6.",
                    "Subtract 3x from both sides: −2x = −6 ⇒ x = 3. Since 3 ≠ 2, check: 3/(3−2) = 3."
                ),
                conclusion = "Unique valid solution x = 3"
            ),
            realWorldConnection = "Chemical stoichiometry ratios, bridge load scale factors, currency arbitrage invariants, and conservation laws in physics equations all depend on equivalence and proportionality."
        ),
        FoundationalLesson(
            id = "foundation_functions_covary",
            orderIndex = 2,
            title = "Functions, Covariation & Multiple Representations",
            subtitle = "Essential Pillar 3: Mapping inputs to unique outputs across tables, graphs & symbols",
            standardTag = "NCTM Representation · AMTE C.1.6",
            coreFormulaBanner = "f: D → C,  x ↦ f(x)   |   Average Rate = [f(b) − f(a)] / (b − a)",
            intuition = "A function is a deterministic rule pairing every allowable input x in domain D with exactly one output f(x). Covariational thinking focuses on how outputs change together as inputs sweep continuously—linking rates of change, intercepts, inverses, and transformations across equations, tables, and curves.",
            axiomsAndTheorems = listOf(
                "Function Definition: ∀x ∈ D, ∃! y ∈ C such that (x, y) ∈ f (Vertical Line Test on ℝ × ℝ).",
                "Injectivity & Inverse Existence: f has an inverse function f⁻¹ iff f is one-to-one (Horizontal Line Test), satisfying f⁻¹(f(x)) = x.",
                "Composition Associativity: (f ∘ g)(x) = f(g(x)) pipelines transformations; note f ∘ g ≠ g ∘ f in general.",
                "Covariation & Rate Signature: Linear functions have constant first differences; quadratics have constant second differences; exponentials have constant consecutive ratios."
            ),
            nctmConceptBridge = "NCTM Connect Mathematical Representations: Require fluent translation among all four representations—verbal context, numerical difference table, Cartesian graph, and closed-form formula.",
            nctmRepresentations = listOf(
                "Arrow & Machine Diagrams: Visualize domain restrictions (e.g., x ≥ 0 for √x) and composition order g then f.",
                "Difference & Ratio Tables: Inspect Δy and y_{n+1}/y_n side-by-side to classify linear, quadratic, and exponential growth.",
                "Transformation Overlay: Compare f(x), f(x − h) + k, and a·f(bx) to see horizontal shifts act opposite to sign."
            ),
            nctmInquiryPrompts = listOf(
                "Why is y = x² a function, yet its inverse relation requires restricting the domain to x ≥ 0?",
                "Why does f(x − 3) shift the graph RIGHT by 3 units instead of left?",
                "How can you tell purely from an evenly spaced table whether data follows linear, quadratic, or exponential growth?"
            ),
            amteProgressionLink = "AMTE C.1.4 Cross-Grade Progression: Grade 8 linear functions (8.F) evolve into Algebra I/II quadratic, exponential, log, and trig families (F-IF, F-BF), IB DP composite/inverse pipelines, and University multivariable vector fields (Tier 13) & Laplace operators (Tier 14).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Reading f(x + h) as shifting right by h and f(x) notation as multiplication f · (x).",
                    whyItHappens = "Parentheses in arithmetic denote multiplication, and '+ h' intuitively suggests positive rightward motion.",
                    correctionStrategy = "Test what x makes the input inside f(...) equal 0: x + 3 = 0 occurs at x = −3, proving a leftward shift."
                ),
                MisconceptionNote(
                    misconception = "Assuming every curve with a smooth formula is invertible globally without domain cuts.",
                    whyItHappens = "Focusing only on reversing algebraic steps without checking one-to-one uniqueness.",
                    correctionStrategy = "Pair every inverse problem with a Horizontal Line Test check and explicit range/domain swap."
                )
            ),
            workedExample = WorkedExample(
                problem = "Given f(x) = 2x + 3 and g(x) = x² − 1, compare f(g(2)) and g(f(2)), and find f⁻¹(x).",
                steps = listOf(
                    "f(g(2)): g(2) = 2² − 1 = 3, then f(3) = 2(3) + 3 = 9.",
                    "g(f(2)): f(2) = 2(2) + 3 = 7, then g(7) = 7² − 1 = 48 (showing f ∘ g ≠ g ∘ f).",
                    "Inverse of f: solve y = 2x + 3 for x ⇒ x = (y − 3)/2, so f⁻¹(x) = (x − 3)/2."
                ),
                conclusion = "f(g(2)) = 9 ≠ g(f(2)) = 48; f⁻¹(x) = (x − 3)/2"
            ),
            realWorldConnection = "Sensor calibration curves, neural-network activation compositions, thermodynamic state functions, and feedback control transfer functions are built on function covariation."
        ),
        FoundationalLesson(
            id = "foundation_geometry_space",
            orderIndex = 3,
            title = "Geometric Postulates, Congruence & Spatial Scaling",
            subtitle = "Essential Pillar 4: Euclidean axioms, rigid motions, similarity ratios & 2D/3D measure",
            standardTag = "NCTM Geometry · AMTE C.3.1",
            coreFormulaBanner = "d = √[(Δx)² + (Δy)²]   |   Scale k ⇒ Length ×k, Area ×k², Vol ×k³",
            intuition = "Modern geometry unifies classical Euclidean congruence with rigid transformations (translations, rotations, reflections) and dilations. Rigid motions preserve lengths and angles (congruence), whereas dilations by factor k preserve angles and scale lengths by k, areas by k², and volumes by k³.",
            axiomsAndTheorems = listOf(
                "Rigid Motion Congruence: Two figures are congruent iff one maps onto the other via a composition of translations, rotations, and reflections (SSS, SAS, ASA, AAS, HL).",
                "Similarity & Dilation Principle: Dilation by scale k > 0 preserves angle measure and multiplies every segment length by k, defining trigonometric ratios sin θ, cos θ, tan θ.",
                "Parallel Postulate & Angle Sum: Alternate interior angles are equal iff lines are parallel, yielding triangle interior sum = 180° (π rad).",
                "Pythagorean & Coordinate Distance: On a right triangle with legs a, b and hypotenuse c, a² + b² = c²; in coordinates this defines circles (x − h)² + (y − k)² = r²."
            ),
            nctmConceptBridge = "NCTM Tasks Promoting Reasoning: Instead of memorizing area and volume formulas separately, show how slicing/rearranging parallelograms, cones (1/3 prism), and spheres builds geometric invariance.",
            nctmRepresentations = listOf(
                "Coordinate Plane Transformations: Track vertex coordinates (x, y) → (x + a, y + b) or (−y, x) during rigid motions.",
                "Right-Triangle Similarity Nesting: Overlay triangles of scale 1, 2, 3 sharing angle θ to see side ratios stay invariant.",
                "Dimensional Scaling Cubes: Compare a 1×1×1 unit cube with a k×k×k cube to make k, k², k³ growth concrete."
            ),
            nctmInquiryPrompts = listOf(
                "If you double the radius of a cylindrical fuel tank while keeping height proportional, why does fuel capacity increase 8× rather than 2×?",
                "How do rigid transformations prove the Base Angles Theorem for an isosceles triangle in one reflection step?",
                "Why is SSA not a valid congruence criterion in general, yet HL works for right triangles?"
            ),
            amteProgressionLink = "AMTE C.1.4 Cross-Grade Progression: Grade 7 circles & scale drawings (7.G) and Grade 8 Pythagoras/transformations (8.G) lead to Grade 10 Euclidean & Trig Geometry (G-CO, G-SRT), IB 3D vectors (Tier 5), and University Jacobians/surface integrals (Tier 13).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Linear Scaling Fallacy: Doubling dimensions doubles area and volume.",
                    whyItHappens = "Applying 1D proportional intuition indiscriminately to 2D and 3D measures.",
                    correctionStrategy = "Count unit tiles and unit cubes inside scaled 2× and 3× figures explicitly: 2² = 4 tiles, 2³ = 8 cubes."
                ),
                MisconceptionNote(
                    misconception = "Confusing perimeter with area or thinking larger area forces larger perimeter.",
                    whyItHappens = "Co-varying rectangles of fixed width distort learners' separation of boundary vs. interior measure.",
                    correctionStrategy = "Compare a 1×12 rectangle (P = 26, A = 12) against a 4×4 square (P = 16, A = 16)."
                )
            ),
            workedExample = WorkedExample(
                problem = "A model bridge beam scales a real beam by factor 1:20. If the model's cross-sectional area is 3 cm² and volume is 45 cm³, find the full-scale area and volume.",
                steps = listOf(
                    "Identify linear scale factor k = 20.",
                    "Scale 2D area by k² = 20² = 400: A_real = 3 × 400 = 1,200 cm².",
                    "Scale 3D volume by k³ = 20³ = 8,000: V_real = 45 × 8,000 = 360,000 cm³ (0.36 m³)."
                ),
                conclusion = "Real area = 1,200 cm²; real volume = 360,000 cm³"
            ),
            realWorldConnection = "CAD tolerance engineering, robotics forward kinematics, structural aerodynamics wind-tunnel scaling, and GPS triangulation depend on Euclidean/similarity geometry."
        ),
        FoundationalLesson(
            id = "foundation_proof_probability",
            orderIndex = 4,
            title = "Deductive Proof, Quantifiers & Statistical Reasoning",
            subtitle = "Essential Pillar 5: Logic, counterexamples, Kolmogorov probability & sample variability",
            standardTag = "NCTM Reasoning & Proof · AMTE C.1.2",
            coreFormulaBanner = "∀x P(x) False ⇔ ∃x ¬P(x)   |   P(A|B) = P(A ∩ B) / P(B)",
            intuition = "Mathematics separates empirical patterns from universal truth through deductive proof: checking ten cases cannot prove a ∀x statement, yet one counterexample disproves it instantly. Conversely, statistics and probability quantify uncertainty over sample spaces using Kolmogorov axioms, conditional updating, and sampling distributions.",
            axiomsAndTheorems = listOf(
                "Logic & Contrapositive Equivalence: Statement 'P ⇒ Q' is logically equivalent to its contrapositive '¬Q ⇒ ¬P', NOT its converse 'Q ⇒ P'.",
                "Quantifier Negation: Disproving 'for all x, P(x)' requires only finding one counterexample where ¬P(x) holds.",
                "Proof Architecture: Direct deduction, Proof by Contradiction (assume ¬Q and derive R ∧ ¬R), and Mathematical Induction (base case P(1) + inductive step P(k) ⇒ P(k+1)).",
                "Kolmogorov Probability Axioms: 0 ≤ P(E) ≤ 1, P(Ω) = 1, and P(A ∪ B) = P(A) + P(B) − P(A ∩ B), with Bayes' Theorem updating beliefs upon evidence."
            ),
            nctmConceptBridge = "NCTM Elicit Evidence & Critique Reasoning: Train learners to test conjectures by hunting for boundary counterexamples (0, 1, negatives, fractions) before attempting a general proof.",
            nctmRepresentations = listOf(
                "Truth Tables & Euler Venn Diagrams: Distinguish 'If P then Q' from its converse and visualize conditional restriction to event B.",
                "2×2 Contingency & Probability Trees: Turn confusing conditional statements P(Disease | Positive Test) into natural frequency counts.",
                "Dotplots & Sampling Distributions: Contrast single-sample variation against narrow √n-scaled mean distributions."
            ),
            nctmInquiryPrompts = listOf(
                "Give a counterexample showing why the converse of 'If n is divisible by 4, then n is even' is false.",
                "Why is P(A | B) generally NOT equal to P(B | A), even in medical or sensor diagnostics?",
                "Why does a finite table of prime outputs from n² + n + 41 fail to prove it always produces primes?"
            ),
            amteProgressionLink = "AMTE C.1.2 & C.1.5 Progression: Middle-school random sampling (6.SP, 7.SP) and Algebra geometric/trig proofs grow into IB Bayes/binomial theorems (Tier 6), CAIE Further Stats χ²/PGFs (Tier 10), and University Engineering Inference & ANOVA (Tier 15).",
            amteMisconceptions = listOf(
                MisconceptionNote(
                    misconception = "Proof by Example & Converse Fallacy: Treating 3 passing test cases as proof, or assuming P ⇒ Q means Q ⇒ P.",
                    whyItHappens = "Inductive pattern matching feels persuasive in small arithmetic exercises.",
                    correctionStrategy = "Test extreme values (x = 0, −1, 1/2) and draw Venn regions where circle P sits strictly inside circle Q."
                ),
                MisconceptionNote(
                    misconception = "Inverse Probability Fallacy: Equating P(Failure | Alarm) with P(Alarm | Failure).",
                    whyItHappens = "Ignoring base-rate prevalence when evaluating conditional test accuracy.",
                    correctionStrategy = "Build a 1,000-unit frequency tree separating true positives from false alarms on healthy units."
                )
            ),
            workedExample = WorkedExample(
                problem = "Prove directly that the sum of any two consecutive odd integers is always divisible by 4, and check a Bayes base-rate case.",
                steps = listOf(
                    "Let two consecutive odd integers be 2k + 1 and 2k + 3 for any integer k ∈ ℤ.",
                    "Sum them: (2k + 1) + (2k + 3) = 4k + 4 = 4(k + 1).",
                    "Since k + 1 ∈ ℤ by integer closure, 4(k + 1) is an exact multiple of 4 for all k."
                ),
                conclusion = "Proved universally ∀k ∈ ℤ (not just tested cases)"
            ),
            realWorldConnection = "Formal software verification, A/B statistical hypothesis testing, clinical diagnostic specificity, and Six-Sigma quality control rest on deductive proof and Kolmogorov probability."
        )
    )
}
