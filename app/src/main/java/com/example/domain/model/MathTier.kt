package com.example.domain.model

enum class MathStage(
    val label: String,
    val shortLabel: String,
    val standardTag: String
) {
    MIDDLE_SCHOOL("Grades 6–8 · CCSSM", "CCSSM 6–8", "CCSSM"),
    HIGH_SCHOOL("Grades 9–11 · Traditional / IB", "Grades 9–11", "CCSSM / IB"),
    A_LEVEL_FURTHER("Grade 12 · Cambridge A-Level Further Math", "A-Level 9231", "CAIE 9231"),
    UNIVERSITY("University · ABET & NCEES FE", "ABET / NCEES", "ABET · NCEES")
}

enum class HighSchoolTrack(
    val label: String,
    val shortLabel: String,
    val badgeCode: String
) {
    CCSSM_TRADITIONAL(
        label = "CCSSM Traditional (Alg I → Geo → Alg II)",
        shortLabel = "CCSSM Traditional",
        badgeCode = "CCSSM HS"
    ),
    IB_MATHEMATICS(
        label = "IB Mathematics (MYP → DP AA)",
        shortLabel = "IB Mathematics",
        badgeCode = "IB MYP/DP"
    )
}

data class StandardTopic(
    val code: String,
    val title: String
)

enum class MathTier(
    val level: Int,
    val stage: MathStage,
    val gradeBand: String,
    val standardBadge: String,
    val title: String,
    val subtitle: String,
    val symbol: String,
    val masteryTarget: Int,
    val topics: List<StandardTopic>,
    val ibGradeBand: String? = null,
    val ibStandardBadge: String? = null,
    val ibTitle: String? = null,
    val ibSubtitle: String? = null,
    val ibSymbol: String? = null,
    val ibTopics: List<StandardTopic>? = null
) {
    GRADE_6_CCSSM(
        level = 1,
        stage = MathStage.MIDDLE_SCHOOL,
        gradeBand = "Grade 6",
        standardBadge = "CCSSM 6.RP–SP",
        title = "Grade 6: Ratios, Rationals & Data",
        subtitle = "Ratios & unit rates, fraction division, negative integers, expressions, area/volume & distribution spread",
        symbol = "a : b = c : d",
        masteryTarget = 6,
        topics = listOf(
            StandardTopic("6.RP", "Ratios, Unit Rates & Percent Reasoning"),
            StandardTopic("6.NS", "Fraction Division, GCF/LCM & Signed Numbers"),
            StandardTopic("6.EE", "Equivalent Expressions & One-Step Equations"),
            StandardTopic("6.G", "Polygon Area, Nets, Surface Area & Volume"),
            StandardTopic("6.SP", "Mean, Median, IQR & Statistical Variability")
        )
    ),
    GRADE_7_CCSSM(
        level = 2,
        stage = MathStage.MIDDLE_SCHOOL,
        gradeBand = "Grade 7",
        standardBadge = "CCSSM 7.RP–SP",
        title = "Grade 7: Proportions, Equations & Chance",
        subtitle = "Constant of proportionality, rational arithmetic, 2-step linear equations, circles/angles & probability",
        symbol = "y = kx",
        masteryTarget = 6,
        topics = listOf(
            StandardTopic("7.RP", "Proportional Constants, Markups & Scale Factors"),
            StandardTopic("7.NS", "Signed Rational Fractions & Decimal Operations"),
            StandardTopic("7.EE", "Two-Step Equations & Linear Inequalities"),
            StandardTopic("7.G", "Angle Relationships, Circle Area & Prism Volume"),
            StandardTopic("7.SP", "Random Sampling & Compound Probability")
        )
    ),
    GRADE_8_CCSSM(
        level = 3,
        stage = MathStage.MIDDLE_SCHOOL,
        gradeBand = "Grade 8",
        standardBadge = "CCSSM 8.NS–SP",
        title = "Grade 8: Linear Systems, Functions & Geometry",
        subtitle = "Irrational approximations, integer exponents, slope-intercept, 2×2 systems, Pythagorean theorem & scatter plots",
        symbol = "y = mx + b",
        masteryTarget = 6,
        topics = listOf(
            StandardTopic("8.NS", "Irrational Numbers & Radical Approximations"),
            StandardTopic("8.EE", "Exponents, Slope & 2×2 Linear Systems"),
            StandardTopic("8.F", "Linear vs. Nonlinear Functions & Rate Modeling"),
            StandardTopic("8.G", "Congruence, Pythagorean Theorem & Cylinders/Cones/Spheres"),
            StandardTopic("8.SP", "Bivariate Scatter Plots, Trend Lines & Two-Way Tables")
        )
    ),
    GRADE_9_HS(
        level = 4,
        stage = MathStage.HIGH_SCHOOL,
        gradeBand = "Grade 9 · Alg I",
        standardBadge = "CCSSM Alg I",
        title = "Algebra I: Quadratics & Exponential Models",
        subtitle = "Polynomial arithmetic, inequalities & systems, quadratic factoring/vertex form, exponentials & S-ID data",
        symbol = "ax² + bx + c",
        masteryTarget = 6,
        topics = listOf(
            StandardTopic("HSA-SSE", "Expression Structure & Polynomial Factoring"),
            StandardTopic("HSA-REI", "Systems of Equations & Quadratic Roots"),
            StandardTopic("HSF-LE", "Linear, Quadratic & Exponential Growth Models"),
            StandardTopic("HSS-ID", "Residuals, Standard Deviation & Data Distributions")
        ),
        ibGradeBand = "Grade 9 · IB MYP",
        ibStandardBadge = "IB MYP 4–5",
        ibTitle = "IB Foundations: Number, Algebra & Trig",
        ibSubtitle = "Standard form & surds, financial compounding, simultaneous equations, quadratics & right-triangle trig",
        ibSymbol = "a×10ⁿ, Δ=b²−4ac",
        ibTopics = listOf(
            StandardTopic("IB-NUM", "Scientific Notation, Surds & Compound Interest"),
            StandardTopic("IB-ALG", "Simultaneous Equations, Quadratics & Sequences"),
            StandardTopic("IB-GEO", "Coordinate Distance, Midpoint & Right-Triangle Trig"),
            StandardTopic("IB-STAT", "Grouped Mean, Box Plots & Experimental Probability")
        )
    ),
    GRADE_10_HS(
        level = 5,
        stage = MathStage.HIGH_SCHOOL,
        gradeBand = "Grade 10 · Geo",
        standardBadge = "CCSSM Geometry",
        title = "Geometry: Proof, Congruence, Trig & Circles",
        subtitle = "Rigid transformations, congruence & similarity, right-triangle trig, circle arcs/sectors, coordinate proofs & 3D modeling",
        symbol = "x² + y² = r²",
        masteryTarget = 6,
        topics = listOf(
            StandardTopic("HSG-CO", "Rigid Transformations, Parallel Lines & Congruence"),
            StandardTopic("HSG-SRT", "Similarity & Right-Triangle Trigonometry"),
            StandardTopic("HSG-C", "Inscribed Angles, Arc Length & Sector Area"),
            StandardTopic("HSG-GPE", "Coordinate Distance, Slopes & Circle Equations"),
            StandardTopic("HSG-GMD", "3D Cross-Sections, Cones, Spheres & Density Modeling")
        ),
        ibGradeBand = "Grade 10 · IB Core",
        ibStandardBadge = "IB DP Core",
        ibTitle = "IB Functions, Trig Rules & Vectors",
        ibSubtitle = "Inverse & composite functions, Laws of Sines & Cosines, radian sectors, 2D/3D vectors & linear regression",
        ibSymbol = "a/sinA = b/sinB",
        ibTopics = listOf(
            StandardTopic("IB-FUNC", "Domain, Range, Inverse & Composite Functions"),
            StandardTopic("IB-TRIG", "Sine & Cosine Rules, Radian Arcs & Identities"),
            StandardTopic("IB-VEC", "2D/3D Vectors, Dot Products & Voronoi Distances"),
            StandardTopic("IB-BIV", "Pearson Correlation, Regression & Tree Diagrams")
        )
    ),
    GRADE_11_HS(
        level = 6,
        stage = MathStage.HIGH_SCHOOL,
        gradeBand = "Grade 11 · Alg II",
        standardBadge = "CCSSM Alg II",
        title = "Algebra II: Complex, Logs, Trig & Inference",
        subtitle = "Complex arithmetic, polynomial division, rational/radical equations, logarithms, unit-circle trig & conditional probability",
        symbol = "log_b(x), a+bi",
        masteryTarget = 6,
        topics = listOf(
            StandardTopic("HSN-CN", "Complex Number Arithmetic & Conjugate Roots"),
            StandardTopic("HSA-APR", "Polynomial Remainder Theorem, Rational & Radical Eqs"),
            StandardTopic("HSF-TF", "Logarithmic Laws & Unit-Circle Trigonometry"),
            StandardTopic("HSS-CP", "Conditional Probability, Normal Z-Scores & Sampling")
        ),
        ibGradeBand = "Grade 11 · IB AA",
        ibStandardBadge = "IB DP AA",
        ibTitle = "IB Analysis: Series, Complex & Intro Calculus",
        ibSubtitle = "Binomial expansion & series, logs & Euler complex form, Bayes & Normal/Binomial models, derivatives & integrals",
        ibSymbol = "lim, ∫ f(x)dx",
        ibTopics = listOf(
            StandardTopic("IB-AA1", "Arithmetic/Geometric Series, Binomial & Logs"),
            StandardTopic("IB-AA2", "Rational Asymptotes & Complex Argand Form"),
            StandardTopic("IB-AA4", "Bayes' Theorem, Binomial & Normal Distributions"),
            StandardTopic("IB-AA5", "Limits, Chain-Rule Derivatives & Definite Integrals")
        )
    ),
    FURTHER_PURE_1(
        level = 7,
        stage = MathStage.A_LEVEL_FURTHER,
        gradeBand = "Grade 12 · P1",
        standardBadge = "CAIE 9231 P1",
        title = "Further Pure Mathematics I",
        subtitle = "Polynomial roots (Vieta), rational asymptotes, method of differences, 3×3 matrices, polar areas, 3D planes & induction",
        symbol = "∑α, αβγ",
        masteryTarget = 6,
        topics = listOf(
            StandardTopic("9231.1.1", "Roots of Quadratic, Cubic & Quartic Equations"),
            StandardTopic("9231.1.2", "Rational Functions & Asymptotic Bounds"),
            StandardTopic("9231.1.3", "Series Summation & Method of Differences"),
            StandardTopic("9231.1.4", "2×2 & 3×3 Matrix Inverses & Invariant Lines"),
            StandardTopic("9231.1.5", "Polar Coordinates & Polar Sector Area"),
            StandardTopic("9231.1.6", "3D Vector Cross Product, Planes & Skew Distance"),
            StandardTopic("9231.1.7", "Proof by Mathematical Induction")
        )
    ),
    FURTHER_PURE_2(
        level = 8,
        stage = MathStage.A_LEVEL_FURTHER,
        gradeBand = "Grade 12 · P2",
        standardBadge = "CAIE 9231 P2",
        title = "Further Pure Mathematics II",
        subtitle = "Hyperbolic functions, matrix diagonalisation, Leibniz/Maclaurin series, reduction formulae, De Moivre & 1st/2nd ODEs",
        symbol = "e^(iθ), cosh x",
        masteryTarget = 6,
        topics = listOf(
            StandardTopic("9231.2.1", "Hyperbolic Identities & Inverse Derivatives"),
            StandardTopic("9231.2.2", "Eigenvalues, Eigenvectors & Diagonalisation"),
            StandardTopic("9231.2.3", "Inverse Trig Derivatives, Leibniz & Maclaurin"),
            StandardTopic("9231.2.4", "Reduction Formulae & Improper Integrals"),
            StandardTopic("9231.2.5", "De Moivre's Theorem, Roots of Unity & Argand Loci"),
            StandardTopic("9231.2.6", "Integrating Factor 1st-Order & 2nd-Order ODEs")
        )
    ),
    FURTHER_MECHANICS(
        level = 9,
        stage = MathStage.A_LEVEL_FURTHER,
        gradeBand = "Grade 12 · P3",
        standardBadge = "CAIE 9231 P3",
        title = "Further Mechanics",
        subtitle = "Projectiles, rigid body equilibrium & center of mass, circular motion, Hooke's law, variable force & collisions",
        symbol = "v dv/dx, e = Δv",
        masteryTarget = 6,
        topics = listOf(
            StandardTopic("9231.3.1", "Motion of a Projectile & Trajectory Envelope"),
            StandardTopic("9231.3.2", "Rigid Body Equilibrium & Center of Mass"),
            StandardTopic("9231.3.3", "Horizontal & Vertical Circular Motion"),
            StandardTopic("9231.3.4", "Hooke's Law & Elastic Potential Energy"),
            StandardTopic("9231.3.5", "Variable-Force Linear Motion (v dv/dx)"),
            StandardTopic("9231.3.6", "Direct & Oblique Impacts, Restitution & KE Loss")
        )
    ),
    FURTHER_STATS(
        level = 10,
        stage = MathStage.A_LEVEL_FURTHER,
        gradeBand = "Grade 12 · P4",
        standardBadge = "CAIE 9231 P4",
        title = "Further Probability & Statistics",
        subtitle = "Continuous PDF/CDF & moments, Normal/t-inference, χ² tests, Wilcoxon/Mann-Whitney & probability generating functions",
        symbol = "G_X(t), χ²",
        masteryTarget = 6,
        topics = listOf(
            StandardTopic("9231.4.1", "Continuous Random Variables (PDF, CDF, E[X], Var)"),
            StandardTopic("9231.4.2", "Inference Using Normal & Student's t-Distributions"),
            StandardTopic("9231.4.3", "Chi-Squared (χ²) Goodness-of-Fit & Contingency"),
            StandardTopic("9231.4.4", "Non-Parametric Wilcoxon & Mann-Whitney U Tests"),
            StandardTopic("9231.4.5", "Probability Generating Functions (PGFs)")
        )
    ),
    UNI_CALCULUS(
        level = 11,
        stage = MathStage.UNIVERSITY,
        gradeBand = "University · Calc",
        standardBadge = "ABET · NCEES Math",
        title = "Analytic Geometry, Calculus I & II",
        subtitle = "Conic sections, L'Hôpital's rule, derivatives & optimization, definite integrals, arc length, volumes & centroids",
        symbol = "∫ f(x) dx",
        masteryTarget = 6,
        topics = listOf(
            StandardTopic("FE-CAL1", "Analytic Geometry, Conics & L'Hôpital's Rule"),
            StandardTopic("FE-CAL2", "Derivatives, Optimization & Related Rates"),
            StandardTopic("FE-CAL3", "Definite Integrals, U-Sub & Integration by Parts"),
            StandardTopic("FE-CAL4", "Volumes of Revolution, Arc Length & Centroids")
        )
    ),
    UNI_LINEAR_ALGEBRA(
        level = 12,
        stage = MathStage.UNIVERSITY,
        gradeBand = "University · LinAlg",
        standardBadge = "ABET · NCEES Math",
        title = "Engineering Linear Algebra & Vectors",
        subtitle = "Matrix multiplication, 2×2 & 3×3 determinants/inverses, eigenvalues/eigenvectors & 3D vector projections",
        symbol = "Av = λv",
        masteryTarget = 6,
        topics = listOf(
            StandardTopic("FE-LA1", "Matrix Operations, Determinants & Inverses"),
            StandardTopic("FE-LA2", "Eigenvalues, Eigenvectors & Trace Identities"),
            StandardTopic("FE-VEC", "3D Vector Dot/Cross Products & Projections")
        )
    ),
    UNI_MULTIVARIABLE(
        level = 13,
        stage = MathStage.UNIVERSITY,
        gradeBand = "University · Multi",
        standardBadge = "ABET · NCEES Math",
        title = "Multivariable & Vector Calculus",
        subtitle = "Partial derivatives, directional gradients, divergence, curl, multiple integrals & conservative line integrals",
        symbol = "∇f, ∇×F",
        masteryTarget = 6,
        topics = listOf(
            StandardTopic("FE-MVC1", "Partial Derivatives & Directional Gradients"),
            StandardTopic("FE-MVC2", "Divergence, Curl & Conservative Vector Fields"),
            StandardTopic("FE-MVC3", "Double Integrals & Path Line Integrals")
        )
    ),
    UNI_ODES_NUMERICAL(
        level = 14,
        stage = MathStage.UNIVERSITY,
        gradeBand = "University · ODE/Num",
        standardBadge = "ABET · NCEES Math",
        title = "Differential Equations & Numerical Methods",
        subtitle = "1st/2nd-order linear ODEs, Laplace & inverse transforms, Newton-Raphson root finding, Trapezoidal & Simpson's rule",
        symbol = "L{y}, x_{n+1}",
        masteryTarget = 6,
        topics = listOf(
            StandardTopic("FE-ODE1", "1st & 2nd-Order Constant-Coefficient Linear ODEs"),
            StandardTopic("FE-ODE2", "Laplace & Inverse Laplace Transforms"),
            StandardTopic("FE-NUM1", "Newton-Raphson Root Finding & Fixed-Point Error"),
            StandardTopic("FE-NUM2", "Trapezoidal Rule & Simpson's 1/3 Quadrature")
        )
    ),
    UNI_PROB_STATS(
        level = 15,
        stage = MathStage.UNIVERSITY,
        gradeBand = "University · Stats",
        standardBadge = "ABET · NCEES P&S",
        title = "Engineering Probability & Statistics",
        subtitle = "Dispersion & CV, Bayes' theorem, Binomial/Poisson/Normal/t, CLT confidence intervals, hypothesis tests, regression & ANOVA",
        symbol = "P(A|B), R², F",
        masteryTarget = 6,
        topics = listOf(
            StandardTopic("FE-PS1", "Descriptive Stats, Sample Variance & CV"),
            StandardTopic("FE-PS2", "Conditional Probability & Bayes' Theorem"),
            StandardTopic("FE-PS3", "Binomial, Poisson, Normal & t-Distributions"),
            StandardTopic("FE-PS4", "CLT, Confidence Intervals & z/t Hypothesis Tests"),
            StandardTopic("FE-PS5", "Least-Squares Regression (R²) & One-Way ANOVA")
        )
    ),
    UNI_FOURIER_PDES(
        level = 16,
        stage = MathStage.UNIVERSITY,
        gradeBand = "University · PDEs",
        standardBadge = "ABET Advanced",
        title = "Fourier Boundary Problems & PDEs",
        subtitle = "Sturm-Liouville eigenvalues, Fourier sine/cosine harmonics, elliptic/parabolic/hyperbolic PDEs, Heat & Wave separation",
        symbol = "∂u/∂t = α∇²u",
        masteryTarget = 6,
        topics = listOf(
            StandardTopic("ABET-BVP", "Sturm-Liouville Eigenmodes & Fourier Series"),
            StandardTopic("ABET-PDE1", "Elliptic, Parabolic & Hyperbolic PDE Classification"),
            StandardTopic("ABET-PDE2", "Heat, Wave & Laplace Separation of Variables")
        )
    );

    fun displayGradeBand(track: HighSchoolTrack): String =
        if (track == HighSchoolTrack.IB_MATHEMATICS && ibGradeBand != null) ibGradeBand else gradeBand

    fun displayStandardBadge(track: HighSchoolTrack): String =
        if (track == HighSchoolTrack.IB_MATHEMATICS && ibStandardBadge != null) ibStandardBadge else standardBadge

    fun displayTitle(track: HighSchoolTrack): String =
        if (track == HighSchoolTrack.IB_MATHEMATICS && ibTitle != null) ibTitle else title

    fun displaySubtitle(track: HighSchoolTrack): String =
        if (track == HighSchoolTrack.IB_MATHEMATICS && ibSubtitle != null) ibSubtitle else subtitle

    fun displaySymbol(track: HighSchoolTrack): String =
        if (track == HighSchoolTrack.IB_MATHEMATICS && ibSymbol != null) ibSymbol else symbol

    fun standardTopics(track: HighSchoolTrack): List<StandardTopic> =
        if (track == HighSchoolTrack.IB_MATHEMATICS && ibTopics != null) ibTopics else topics

    fun nextTier(): MathTier? = entries.getOrNull(ordinal + 1)

    fun prevTier(): MathTier? = entries.getOrNull(ordinal - 1)

    companion object {
        fun fromLevel(level: Int): MathTier =
            entries.firstOrNull { it.level == level } ?: GRADE_6_CCSSM
    }
}
