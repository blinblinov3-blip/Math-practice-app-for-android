package com.example.domain.curriculum

import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemComplexity
import com.example.domain.model.ProblemInputType
import kotlin.random.Random

internal object ScenarioMiddleHighGenerators {

    fun generate(
        tier: MathTier,
        highSchoolTrack: HighSchoolTrack,
        slot: Int,
        level: Int,
        rng: Random,
        id: String
    ): MathProblem = when (tier) {
        MathTier.GRADE_6_CCSSM -> grade6(slot, level, rng, id)
        MathTier.GRADE_7_CCSSM -> grade7(slot, level, rng, id)
        MathTier.GRADE_8_CCSSM -> grade8(slot, level, rng, id)
        MathTier.GRADE_9_HS -> if (highSchoolTrack == HighSchoolTrack.IB_MATHEMATICS) grade9Ib(slot, level, rng, id) else grade9Ccssm(slot, level, rng, id)
        MathTier.GRADE_10_HS -> if (highSchoolTrack == HighSchoolTrack.IB_MATHEMATICS) grade10Ib(slot, level, rng, id) else grade10Ccssm(slot, level, rng, id)
        MathTier.GRADE_11_HS -> if (highSchoolTrack == HighSchoolTrack.IB_MATHEMATICS) grade11Ib(slot, level, rng, id) else grade11Ccssm(slot, level, rng, id)
        else -> grade6(slot, level, rng, id)
    }

    // Tier 1: Grade 6 CCSSM (6.RP, 6.NS, 6.EE, 6.G, 6.SP)
    private fun grade6(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    val rate = rng.nextInt(12, 22)
                    val hours = rng.nextInt(4, 9)
                    val bonus = rng.nextInt(15, 35)
                    val total = rate * hours + bonus
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_6_CCSSM,
                        topicTag = "[6.EE] Scenario · Weekly Pay",
                        prompt = "Maya earns $rate dollars per hour tutoring math plus a $bonus-dollar travel stipend for the week. If her total weekly payout is $total dollars, how many hours did she tutor?",
                        formulaDisplay = "${rate}h + $bonus = $total",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$hours",
                        hint = "Subtract the fixed $bonus-dollar stipend from $total first, then divide by the hourly rate $rate.",
                        solutionSteps = listOf(
                            "Define h as tutoring hours and translate prose into ${rate}h + $bonus = $total.",
                            "Subtract the fixed stipend: ${rate}h = $total − $bonus = ${total - bonus}.",
                            "Divide by $rate dollars/hour: h = $hours hours."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
                1 -> {
                    val rate = rng.nextInt(15, 25)
                    val hours = rng.nextInt(5, 10)
                    val setupFee = rng.nextInt(20, 45)
                    val tax = rng.nextInt(8, 18)
                    val invoice = rate * hours + setupFee + tax
                    val invoiceId = rng.nextInt(204, 599)
                    val staffCount = rng.nextInt(3, 8)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_6_CCSSM,
                        topicTag = "[6.EE] Scenario · Clinic Invoice",
                        prompt = "Billing record #$invoiceId for a $staffCount-person clinic shows a hardware rental of $rate dollars per hour, a one-time delivery fee of $setupFee dollars, and a flat $tax-dollar service surcharge. If the final invoice is $invoice dollars, for how many hours was the equipment rented?",
                        formulaDisplay = "${rate}h + $setupFee + $tax = $invoice",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$hours",
                        hint = "Ignore record #$invoiceId and clinic size ($staffCount). Combine flat fees ($setupFee and $tax), subtract from $invoice, then divide by $rate.",
                        solutionSteps = listOf(
                            "Filter distractors: record #$invoiceId and $staffCount staff do not affect billing cost.",
                            "Sum the fixed charges: $setupFee + $tax = ${setupFee + tax} dollars.",
                            "Set up the linear balance: ${rate}h + ${setupFee + tax} = $invoice.",
                            "Subtract ${setupFee + tax} from $invoice: ${rate}h = ${rate * hours}.",
                            "Divide by $rate: h = $hours hours."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
                else -> {
                    val unitCost = rng.nextInt(14, 24)
                    val ratioA = rng.nextInt(2, 5)
                    val scale = rng.nextInt(2, 5)
                    val units = ratioA * scale
                    val shipping = rng.nextInt(18, 40)
                    val discount = rng.nextInt(10, 20)
                    val warehouseBin = rng.nextInt(11, 49)
                    val totalSpent = unitCost * units + shipping - discount
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_6_CCSSM,
                        topicTag = "[6.RP] Scenario · Lab Procurement",
                        prompt = "From storage aisle $warehouseBin, a lab orders calibration sensors at $unitCost dollars each, pays a $shipping-dollar courier fee, and receives a $discount-dollar loyalty rebate for a net invoice of $totalSpent dollars. Every $ratioA sensors come bundled with 3 backup probes. How many backup probes did the lab receive?",
                        formulaDisplay = "${unitCost}x + ($shipping − $discount) = $totalSpent;  p = (3 / $ratioA)·x",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "${3 * scale}",
                        hint = "Ignore aisle $warehouseBin. Solve ${unitCost}x + ${shipping - discount} = $totalSpent for sensor count x, then multiply by 3/$ratioA.",
                        solutionSteps = listOf(
                            "Filter irrelevant details: aisle $warehouseBin does not affect invoice math.",
                            "Compute net fixed fee: $shipping − $discount = ${shipping - discount} dollars.",
                            "Solve for sensors x: ${unitCost}x + ${shipping - discount} = $totalSpent ⇒ x = $units sensors.",
                            "Apply the 3-to-$ratioA ratio: backup probes = ($units / $ratioA) × 3 = ${3 * scale}."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("One-Step Expressions (6.EE)", "Proportional Ratios (6.RP)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
            }
        } else {
            when (level) {
                0 -> {
                    val baseMb = rng.nextInt(20, 50)
                    val rateMb = rng.nextInt(6, 12)
                    val mins = rng.nextInt(5, 11)
                    val total = baseMb + rateMb * mins
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_6_CCSSM,
                        topicTag = "[6.RP] Scenario · Sensor Logging",
                        prompt = "A weather sensor starts with $baseMb megabytes of stored log data and writes $rateMb megabytes every minute during a field test. After how many minutes will the sensor hold $total megabytes?",
                        formulaDisplay = "$baseMb + ${rateMb}t = $total",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$mins",
                        hint = "Subtract the initial $baseMb megabytes from $total, then divide by the unit rate $rateMb MB/min.",
                        solutionSteps = listOf(
                            "Extract initial value $baseMb and unit rate $rateMb: $baseMb + ${rateMb}t = $total.",
                            "Subtract $baseMb: ${rateMb}t = ${total - baseMb}.",
                            "Divide by $rateMb: t = $mins minutes."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
                1 -> {
                    val speed = rng.nextInt(40, 65)
                    val t1 = rng.nextInt(2, 5)
                    val rest = rng.nextInt(15, 35)
                    val speed2 = rng.nextInt(30, 50)
                    val t2 = rng.nextInt(2, 4)
                    val startKm = rng.nextInt(10, 25)
                    val totalDist = startKm + speed * t1 + speed2 * t2
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_6_CCSSM,
                        topicTag = "[6.RP] Scenario · Freight Route",
                        prompt = "Cargo Train #7 leaves milepost $startKm, travels at $speed kilometers per hour for $t1 hours, pauses $rest minutes for inspection, and then runs at $speed2 kilometers per hour for another $t2 hours. What final milepost marker does the train reach?",
                        formulaDisplay = "d = $startKm + $speed($t1) + $speed2($t2)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$totalDist",
                        hint = "Train #7 and the $rest-minute inspection pause add zero distance. Sum the starting milepost plus both moving segments.",
                        solutionSteps = listOf(
                            "Filter distractors: Train #7 is an ID and the $rest-minute pause produces 0 km of travel.",
                            "Segment 1 distance: $speed × $t1 = ${speed * t1} km.",
                            "Segment 2 distance: $speed2 × $t2 = ${speed2 * t2} km.",
                            "Add starting milepost: $startKm + ${speed * t1} + ${speed2 * t2} = $totalDist."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
                else -> {
                    val l = rng.nextInt(4, 8)
                    val w = rng.nextInt(3, 6)
                    val h = rng.nextInt(2, 5)
                    val vol = l * w * h
                    val unitMass = rng.nextInt(2, 5)
                    val totalMass = vol * unitMass
                    val crateTag = rng.nextInt(10, 45)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_6_CCSSM,
                        topicTag = "[6.G] Scenario · Prism Mass",
                        prompt = "Container #$crateTag is a rectangular prism $l meters long, $w meters wide, and $h meters tall. Each cubic meter of stored coolant weighs $unitMass kilograms. What is the total coolant mass in kilograms when completely full?",
                        formulaDisplay = "V = $l · $w · $h;   M = $unitMass · V",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$totalMass",
                        hint = "Ignore container #$crateTag. Multiply length × width × height for volume in m³, then multiply by $unitMass kg/m³.",
                        solutionSteps = listOf(
                            "Filter distractor: container #$crateTag is an identifier.",
                            "Compute rectangular prism volume: V = $l × $w × $h = $vol m³.",
                            "Scale by unit mass: M = $vol × $unitMass = $totalMass kg.",
                            "Confirm units: m³ × kg/m³ = kg."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Prism Volume (6.G)", "Unit Rate Scaling (6.RP)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
            }
        }
    }

    // Tier 2: Grade 7 CCSSM (7.RP, 7.NS, 7.EE, 7.G, 7.SP)
    private fun grade7(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    val k = rng.nextInt(4, 12)
                    val x = rng.nextInt(6, 15)
                    val y = k * x
                    val extraFee = rng.nextInt(15, 35)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_7_CCSSM,
                        topicTag = "[7.RP] Scenario · Proportional Yield",
                        prompt = "A packaging line produces $y ceramic insulators in $x hours at a constant proportional rate. Ignoring the $extraFee-minute morning warm-up before production began, how many insulators does it produce per hour?",
                        formulaDisplay = "k = y / x = $y / $x",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$k",
                        hint = "Compute the constant of proportionality k = y / x.",
                        solutionSteps = listOf(
                            "Identify proportional relationship y = kx.",
                            "Substitute y = $y insulators and x = $x hours.",
                            "Constant of proportionality k = $y / $x = $k insulators/hour."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                1 -> {
                    val base = rng.nextInt(5, 10) * 20 // multiple of 20 so 10%, 20% and 25% are whole dollars
                    val markupPct = listOf(10, 20, 25)[rng.nextInt(3)]
                    val afterMarkup = base + (base * markupPct) / 100
                    val coupon = rng.nextInt(8, 22)
                    val finalPrice = afterMarkup - coupon
                    val sku = rng.nextInt(400, 900)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_7_CCSSM,
                        topicTag = "[7.RP] Scenario · Retail Markup",
                        prompt = "Item SKU-$sku has a wholesale cost of $base dollars. A distributor marks up the price by $markupPct percent and then applies a flat $coupon-dollar rebate. What is the final net price in dollars?",
                        formulaDisplay = "P = $base(1 + $markupPct/100) − $coupon",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$finalPrice",
                        hint = "Ignore SKU-$sku. Add $markupPct% of $base to $base first, then subtract the $coupon-dollar rebate.",
                        solutionSteps = listOf(
                            "Filter distractor: SKU-$sku is a catalog code.",
                            "Compute markup amount: $base × $markupPct% = ${(base * markupPct) / 100} dollars.",
                            "Marked-up price: $base + ${(base * markupPct) / 100} = $afterMarkup dollars.",
                            "Apply flat rebate: $afterMarkup − $coupon = $finalPrice dollars."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
                else -> {
                    val r = rng.nextInt(3, 8)
                    val h = rng.nextInt(4, 9)
                    val costPerPi = rng.nextInt(2, 6)
                    val volCoeff = r * r * h
                    val totalBudgetCoeff = volCoeff * costPerPi
                    val pipeId = rng.nextInt(12, 39)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_7_CCSSM,
                        topicTag = "[7.G] Scenario · Cylindrical Tank",
                        prompt = "Tank #$pipeId is a right circular cylinder with radius $r meters and height $h meters. If specialized lining costs $costPerPi dollars per cubic meter of capacity, how many multiples of π dollars does the full lining cost (enter only the integer coefficient of π)?",
                        formulaDisplay = "V = π·r²·h = ${volCoeff}π;   Cost = $costPerPi·V",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$totalBudgetCoeff",
                        hint = "Ignore Tank #$pipeId. Compute cylinder volume coefficient r²h = $r² × $h, then multiply by $costPerPi.",
                        solutionSteps = listOf(
                            "Filter distractor: Tank #$pipeId does not enter the geometry formula.",
                            "Compute base area coefficient: r² = $r² = ${r * r}.",
                            "Multiply by height $h to get cylinder volume = ${r * r} × $h π = ${volCoeff}π m³.",
                            "Multiply by unit lining cost $costPerPi: $volCoeff × $costPerPi = $totalBudgetCoeff (times π)."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Circle Area & Cylinder Volume (7.G)", "Proportional Costing (7.RP)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
            }
        } else {
            when (level) {
                0 -> {
                    val drops = rng.nextInt(3, 7)
                    val perDrop = rng.nextInt(4, 9)
                    val initial = rng.nextInt(10, 28)
                    val finalTemp = initial - drops * perDrop
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_7_CCSSM,
                        topicTag = "[7.NS] Scenario · Thermal Drop",
                        prompt = "A cryo chamber starts at $initial degrees Celsius and cools by $perDrop degrees per stage across $drops consecutive stages. What is the chamber temperature in degrees Celsius at the end?",
                        formulaDisplay = "T = $initial + $drops·(−$perDrop)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$finalTemp",
                        hint = "Multiply −$perDrop by $drops and add to $initial.",
                        solutionSteps = listOf(
                            "Represent each stage change as −$perDrop.",
                            "Total change over $drops stages: $drops × (−$perDrop) = −${drops * perDrop}°C.",
                            "Final temperature: $initial − ${drops * perDrop} = $finalTemp°C."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
                1 -> {
                    val m = rng.nextInt(4, 10)
                    val x = rng.nextInt(3, 8)
                    val shift = rng.nextInt(5, 14)
                    val target = m * (x - shift) + m * shift // cleaner: 2-step m*x - shift = target
                    val rhs = m * x - shift
                    val nodeTag = rng.nextInt(20, 60)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_7_CCSSM,
                        topicTag = "[7.EE] Scenario · Sensor Threshold",
                        prompt = "Cluster node $nodeTag flags an alert whenever $m times the sample count minus $shift reaches $rhs. How many samples trigger the exact threshold?",
                        formulaDisplay = "${m}x − $shift = $rhs",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$x",
                        hint = "Ignore cluster node $nodeTag. Add $shift to $rhs first, then divide by $m.",
                        solutionSteps = listOf(
                            "Filter distractor: node $nodeTag is an identifier.",
                            "Form two-step equation: ${m}x − $shift = $rhs.",
                            "Add $shift to both sides: ${m}x = ${rhs + shift}.",
                            "Divide by $m: x = $x samples."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
                else -> {
                    val dieA = 6
                    val favA = 2 // e.g., multiple of 3 -> 2/6 = 1/3
                    val coinFlips = 2 // 1/4 for HH -> total 1/12
                    val batchTrials = 24 * rng.nextInt(2, 5)
                    val expectedHits = batchTrials / 12
                    val runId = rng.nextInt(10, 40)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_7_CCSSM,
                        topicTag = "[7.SP] Scenario · Compound Sampling",
                        prompt = "Quality bench #$runId tests $batchTrials independent pairs where each trial rolls a fair 6-sided die and flips two fair coins. A trial passes inspection only if the die shows a multiple of 3 AND both coins land heads. What is the expected number of passing trials?",
                        formulaDisplay = "P = (2/6)·(1/4) = 1/12;   E = $batchTrials · (1/12)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$expectedHits",
                        hint = "Ignore bench #$runId. Multiply P(multiple of 3) = 2/6 by P(HH) = 1/4, then multiply by $batchTrials trials.",
                        solutionSteps = listOf(
                            "Filter distractor: bench #$runId is a label.",
                            "Probability of die showing 3 or 6: $favA/$dieA = 1/3.",
                            "Probability of two heads in $coinFlips flips: 1/2 × 1/2 = 1/4.",
                            "Compound probability: 1/3 × 1/4 = 1/12.",
                            "Expected passing trials: $batchTrials × (1/12) = $expectedHits."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Compound Probability (7.SP)", "Proportional Expectation (7.RP)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
            }
        }
    }

    // Tier 3: Grade 8 CCSSM (8.NS, 8.EE, 8.F, 8.G, 8.SP)
    private fun grade8(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    val pA = rng.nextInt(8, 16)
                    val pB = rng.nextInt(4, 10)
                    val qtyA = rng.nextInt(3, 8)
                    val qtyB = rng.nextInt(3, 8)
                    val totalItems = qtyA + qtyB
                    val totalCost = pA * qtyA + pB * qtyB
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_8_CCSSM,
                        topicTag = "[8.EE] Scenario · License Mix",
                        prompt = "An analyst buys $totalItems software licenses split between Tier A seats at $pA dollars each and Tier B seats at $pB dollars each. If the total purchase is $totalCost dollars, how many Tier A seats were purchased?",
                        formulaDisplay = "a + b = $totalItems,   ${pA}a + ${pB}b = $totalCost",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$qtyA",
                        hint = "Express b = $totalItems − a and substitute into ${pA}a + ${pB}b = $totalCost.",
                        solutionSteps = listOf(
                            "Let a = Tier A seats and b = Tier B seats: a + b = $totalItems and ${pA}a + ${pB}b = $totalCost.",
                            "Substitute b = $totalItems − a: ${pA}a + $pB($totalItems − a) = $totalCost.",
                            "Simplify: ${pA - pB}a = ${totalCost - pB * totalItems} ⇒ a = $qtyA."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
                1 -> {
                    val fastRate = rng.nextInt(6, 12)
                    val slowRate = rng.nextInt(2, 5)
                    val hoursFast = rng.nextInt(3, 7)
                    val hoursSlow = rng.nextInt(2, 6)
                    val totalHours = hoursFast + hoursSlow
                    val totalOutput = fastRate * hoursFast + slowRate * hoursSlow
                    val crewSize = rng.nextInt(4, 9)
                    val shiftCode = rng.nextInt(10, 30)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_8_CCSSM,
                        topicTag = "[8.EE] Scenario · Pump Schedule",
                        prompt = "During shift #$shiftCode with $crewSize technicians on duty, a hybrid pump operates for $totalHours continuous hours. In high-flow mode it delivers $fastRate cubic meters per hour, and in eco mode it delivers $slowRate cubic meters per hour. If total fluid pumped was $totalOutput cubic meters, for how many hours did it run in high-flow mode?",
                        formulaDisplay = "x + y = $totalHours,   ${fastRate}x + ${slowRate}y = $totalOutput",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$hoursFast",
                        hint = "Ignore shift #$shiftCode and the $crewSize technicians. Eliminate y = $totalHours − x from the two-equation system.",
                        solutionSteps = listOf(
                            "Filter distractors: shift #$shiftCode and $crewSize technicians do not enter the flow model.",
                            "Extract equations: x + y = $totalHours and ${fastRate}x + ${slowRate}y = $totalOutput.",
                            "Multiply first equation by $slowRate: ${slowRate}x + ${slowRate}y = ${slowRate * totalHours}.",
                            "Subtract from flow equation: ${fastRate - slowRate}x = ${totalOutput - slowRate * totalHours} ⇒ x = $hoursFast hours."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                else -> {
                    val slope = rng.nextInt(3, 8)
                    val x1 = rng.nextInt(2, 5)
                    val intercept = rng.nextInt(10, 25)
                    val y1 = slope * x1 + intercept
                    val dx = rng.nextInt(3, 6)
                    val x2 = x1 + dx
                    val y2 = slope * x2 + intercept
                    val targetX = x2 + rng.nextInt(2, 5)
                    val predicted = slope * targetX + intercept
                    val noise = rng.nextInt(40, 80)
                    val tempC = rng.nextInt(21, 28)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_8_CCSSM,
                        topicTag = "[8.F] Scenario · Throughput Forecast",
                        prompt = "At an ambient lab reading of $tempC degrees and baseline noise index $noise, server throughput climbed linearly from $y1 requests per second with $x1 worker threads to $y2 requests per second with $x2 worker threads. Assuming the linear rate continues, what throughput in requests per second is expected with $targetX worker threads?",
                        formulaDisplay = "m = ($y2 − $y1) / ($x2 − $x1);   y = m·x + b at x = $targetX",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$predicted",
                        hint = "Ignore $tempC degrees and noise ($noise). Compute slope m from ($x1, $y1) and ($x2, $y2), find intercept b, and evaluate at $targetX threads.",
                        solutionSteps = listOf(
                            "Filter distractors: $tempC degrees and noise index $noise are ambient context only.",
                            "Compute slope m = ($y2 − $y1) / ($x2 − $x1) = ${y2 - y1} / $dx = $slope req/s per thread.",
                            "Find y-intercept: b = $y1 − $slope($x1) = $intercept.",
                            "Evaluate y = ${slope}x + $intercept at x = $targetX: $predicted requests per second."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Linear Functions (8.F)", "Bivariate Trend Line (8.SP)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
            }
        } else {
            when (level) {
                0 -> {
                    val m = rng.nextInt(4, 11)
                    val t1 = 2
                    val t2 = 5
                    val base = rng.nextInt(15, 35)
                    val p1 = m * t1 + base
                    val p2 = m * t2 + base
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_8_CCSSM,
                        topicTag = "[8.F] Scenario · Wind-Tunnel Slope",
                        prompt = "During a wind-tunnel run, a sensor records $p1 kilopascals at $t1 seconds and $p2 kilopascals at $t2 seconds. Assuming pressure rises linearly, what is the constant rate of pressure increase in kilopascals per second?",
                        formulaDisplay = "m = ($p2 − $p1) / ($t2 − $t1)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$m",
                        hint = "Compute the change in pressure divided by the change in time between $t1 s and $t2 s.",
                        solutionSteps = listOf(
                            "Identify points ($t1, $p1) and ($t2, $p2).",
                            "Compute ΔP = $p2 − $p1 = ${p2 - p1} kPa and Δt = $t2 − $t1 = ${t2 - t1} s.",
                            "Rate m = ${p2 - p1} / ${t2 - t1} = $m kPa/s."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
                1 -> {
                    val triples = listOf(Triple(3, 4, 5), Triple(5, 12, 13), Triple(8, 15, 17))
                    val (a, b, c) = triples[rng.nextInt(triples.size)]
                    val k = rng.nextInt(2, 5)
                    val east = a * k
                    val north = b * k
                    val cableLen = c * k
                    val voltage = rng.nextInt(12, 48)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_8_CCSSM,
                        topicTag = "[8.G] Scenario · Guy-Wire Span",
                        prompt = "A $voltage-volt radio mast stands $north meters vertically above flat ground and is anchored $east meters horizontally from its base. Ignoring cable sag, how many meters long is the straight diagonal guy wire?",
                        formulaDisplay = "d = √($east² + $north²)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$cableLen",
                        hint = "Ignore the $voltage-volt rating. Apply the Pythagorean theorem to legs $east m and $north m.",
                        solutionSteps = listOf(
                            "Filter distractor: $voltage V is an electrical specification.",
                            "Set right-triangle legs a = $east m and b = $north m.",
                            "Sum squares: $east² + $north² = ${east * east} + ${north * north} = ${cableLen * cableLen}.",
                            "Take square root: d = $cableLen meters."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                else -> {
                    val m1 = rng.nextInt(4, 9)
                    val b1 = rng.nextInt(12, 24)
                    val m2 = m1 + rng.nextInt(2, 5)
                    val xMatch = rng.nextInt(3, 7)
                    val b2 = b1 - (m2 - m1) * xMatch
                    val matchCost = m1 * xMatch + b1
                    val discountRate = rng.nextInt(5, 15)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_8_CCSSM,
                        topicTag = "[8.EE] Scenario · Cloud Break-Even",
                        prompt = "Even with an annual $discountRate-percent audit review, Cloud Vendor Alpha charges a $b1-dollar setup fee plus $m1 dollars per terabyte, while Vendor Beta charges a $b2-dollar setup fee plus $m2 dollars per terabyte. What is the exact total dollar cost at the break-even volume where both vendors cost the same?",
                        formulaDisplay = "${m1}x + $b1 = ${m2}x + $b2;   Cost = ${m1}x + $b1",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$matchCost",
                        hint = "Ignore the $discountRate% review note. Equate both linear costs to find x, then plug x back in for the dollar cost.",
                        solutionSteps = listOf(
                            "Filter distractor: the $discountRate% audit review does not change either vendor quote.",
                            "Form Vendor Alpha cost C₁ = ${m1}x + $b1 and Beta cost C₂ = ${m2}x + $b2.",
                            "Set C₁ = C₂: ${m2 - m1}x = ${b1 - b2} ⇒ x = $xMatch TB.",
                            "Evaluate cost at break-even: C = $m1($xMatch) + $b1 = $matchCost dollars."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("2×2 Linear Systems (8.EE)", "Linear Function Evaluation (8.F)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
            }
        }
    }

    // Tier 4: Grade 9 CCSSM Algebra I
    private fun grade9Ccssm(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    val tPeak = rng.nextInt(3, 7)
                    val a = rng.nextInt(2, 5)
                    val v0 = 2 * a * tPeak
                    val h0 = rng.nextInt(5, 15)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_9_HS,
                        topicTag = "[HSA-SSE] Scenario · Drone Apogee",
                        prompt = "A test drone launches vertically from a $h0-meter platform. Its upward velocity starts at $v0 meters per second, while downward acceleration reduces its height by $a times the square of elapsed seconds. After how many seconds does the drone reach its maximum height?",
                        formulaDisplay = "h(t) = −${a}t² + ${v0}t + $h0",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$tPeak",
                        hint = "Translate into h(t) = −${a}t² + ${v0}t + $h0 and find the vertex time t = −b / (2a).",
                        solutionSteps = listOf(
                            "Form the quadratic height model: h(t) = −${a}t² + ${v0}t + $h0.",
                            "Identify coefficients a = −$a and b = $v0.",
                            "Vertex time t = −$v0 / (2·(−$a)) = $tPeak seconds."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
                1 -> {
                    val width = rng.nextInt(4, 9)
                    val diff = rng.nextInt(3, 7)
                    val length = width + diff
                    val area = width * length
                    val thickness = rng.nextInt(12, 24)
                    val frameRate = rng.nextInt(60, 120)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_9_HS,
                        topicTag = "[HSA-REI] Scenario · Solar Panel Sizing",
                        prompt = "A $thickness-millimeter solar panel rated at $frameRate watts has a rectangular glass face whose length is $diff meters longer than its width. If the total glass area must be $area square meters, what is the panel's length in meters?",
                        formulaDisplay = "w(w + $diff) = $area  ⇒  w² + ${diff}w − $area = 0",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$length",
                        hint = "Ignore $thickness mm and $frameRate W. Solve w(w + $diff) = $area for positive width w, then add $diff.",
                        solutionSteps = listOf(
                            "Filter distractors: $thickness mm thickness and $frameRate W rating do not change face dimensions.",
                            "Set width = w so length = w + $diff and area w(w + $diff) = $area.",
                            "Factor w² + ${diff}w − $area = (w + $length)(w − $width) = 0 ⇒ w = $width m.",
                            "Compute length = $width + $diff = $length meters."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                else -> {
                    val a = rng.nextInt(2, 5)
                    val tMax = rng.nextInt(3, 6)
                    val b = 2 * a * tMax
                    val h0 = rng.nextInt(10, 25)
                    val maxHeight = a * tMax * tMax + h0
                    val windSpeed = rng.nextInt(14, 29)
                    val telemetryHz = rng.nextInt(50, 100)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_9_HS,
                        topicTag = "[HSF-LE] Scenario · Sounding Rocket",
                        prompt = "Sampling at $telemetryHz hertz in a $windSpeed-knot crosswind, a sounding rocket starts at $h0 meters elevation with height falling off quadratically at $a meters per second squared and rising linearly at $b meters per second. Combining vertex symmetry with polynomial evaluation, what peak altitude in meters does the rocket achieve?",
                        formulaDisplay = "h(t) = −${a}t² + ${b}t + $h0;   h_max = h(−b / 2a)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$maxHeight",
                        hint = "Ignore $telemetryHz Hz and $windSpeed knots. Find t_peak = $b / (2·$a), then evaluate h(t_peak).",
                        solutionSteps = listOf(
                            "Filter distractors: $telemetryHz Hz sampling and $windSpeed-knot wind are extraneous.",
                            "Extract quadratic h(t) = −${a}t² + ${b}t + $h0.",
                            "Find time of peak via vertex formula: t = $b / (2·$a) = $tMax seconds.",
                            "Evaluate h($tMax) = −$a(${tMax * tMax}) + $b($tMax) + $h0 = $maxHeight meters."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Vertex Symmetry (HSA-SSE)", "Quadratic Modeling (HSF-LE)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
            }
        } else {
            when (level) {
                0 -> {
                    val xOpt = rng.nextInt(4, 9)
                    val a = rng.nextInt(2, 5)
                    val b = 2 * a * xOpt
                    val fixed = rng.nextInt(15, 40)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_9_HS,
                        topicTag = "[HSA-SSE] Scenario · Ad Spend Peak",
                        prompt = "Monthly profit in hundreds of dollars drops by $a times the square of ad spend, increases linearly by $b times ad spend, and incurs $fixed hundred dollars in fixed fees. What level of ad spend maximizes profit?",
                        formulaDisplay = "P(x) = −${a}x² + ${b}x − $fixed",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$xOpt",
                        hint = "Form P(x) = −${a}x² + ${b}x − $fixed and locate the vertex x = −b / (2a).",
                        solutionSteps = listOf(
                            "Write quadratic profit model P(x) = −${a}x² + ${b}x − $fixed.",
                            "Compute parabola vertex x = −$b / (2·(−$a)) = $xOpt.",
                            "Because a = −$a < 0, x = $xOpt is the maximum."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
                1 -> {
                    val r1 = rng.nextInt(2, 5)
                    val r2 = r1 + rng.nextInt(2, 5)
                    val sum = r1 + r2
                    val prod = r1 * r2
                    val batchTag = rng.nextInt(700, 999)
                    val latencyMs = rng.nextInt(12, 35)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_9_HS,
                        topicTag = "[HSS-ID] Scenario · Loss Curve Roots",
                        prompt = "During model training run #$batchTag with $latencyMs-ms ping, validation error equals the square of the batch index minus $sum times the batch index plus $prod. What is the POSITIVE DIFFERENCE between the two zero-error batch indices?",
                        formulaDisplay = "x² − ${sum}x + $prod = 0;   |r₂ − r₁|",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "${r2 - r1}",
                        hint = "Ignore run #$batchTag and $latencyMs ms. Factor x² − ${sum}x + $prod = 0 and subtract the roots.",
                        solutionSteps = listOf(
                            "Filter distractors: run #$batchTag and $latencyMs ms are telemetry labels.",
                            "Extract quadratic: x² − ${sum}x + $prod = 0.",
                            "Factor: (x − $r1)(x − $r2) = 0 ⇒ roots x = $r1 and x = $r2.",
                            "Positive difference: $r2 − $r1 = ${r2 - r1}."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
                else -> {
                    val xOpt = rng.nextInt(4, 7)
                    val qB = 2 * xOpt
                    val qC = -(xOpt * xOpt - 9)
                    val rSmall = xOpt - 3
                    val rLarge = xOpt + 3
                    val comboSum = xOpt + (rLarge - rSmall)
                    val sensorId = rng.nextInt(18, 44)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_9_HS,
                        topicTag = "[HSA-REI] Scenario · Revenue Synthesis",
                        prompt = "Sensor array #$sensorId tracks net yield in thousands of dollars: daily yield starts at a fixed drag of ${-qC} thousand dollars, grows by $qB thousand per pricing tier, and falls by the square of the pricing tier index. Combining break-even factoring with parabola symmetry, what is the SUM of the optimal pricing tier and the span between the two break-even tiers?",
                        formulaDisplay = "Y(x) = −x² + ${qB}x − ${-qC};   x_vertex + (r₂ − r₁)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$comboSum",
                        hint = "Ignore array #$sensorId. Solve x² − ${qB}x + ${xOpt * xOpt - 9} = 0 for break-even tiers, find vertex x = $qB / 2, and add vertex + span.",
                        solutionSteps = listOf(
                            "Filter distractor: sensor array #$sensorId does not enter the equation.",
                            "Factor yield model: Y(x) = −(x − $rSmall)(x − $rLarge).",
                            "Break-even roots x = $rSmall and x = $rLarge give span = $rLarge − $rSmall = 6.",
                            "Optimal vertex tier x_vertex = $qB / 2 = $xOpt.",
                            "Sum: $xOpt + 6 = $comboSum."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Quadratic Factoring (HSA-REI)", "Vertex Symmetry (HSA-SSE)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
            }
        }
    }

    // Tier 4 IB: Grade 9 IB MYP 4-5
    private fun grade9Ib(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    val principal = rng.nextInt(2, 6) * 100
                    val years = 2
                    val ratePct = 10
                    val finalAmt = (principal * 121) / 100
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_9_HS,
                        topicTag = "[IB-NUM] Scenario · Compound Reserve",
                        prompt = "An IB lab places $principal dollars into a reserve fund compounding at $ratePct percent annually for $years years. What is the exact balance in dollars after $years years?",
                        formulaDisplay = "A = $principal · (1 + 0.$ratePct)^$years",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$finalAmt",
                        hint = "Multiply $principal by (1.10)² = 1.21.",
                        solutionSteps = listOf(
                            "Identify principal P = $principal, rate r = 0.10, years n = 2.",
                            "Compute growth factor (1.10)² = 1.21.",
                            "Balance = $principal × 1.21 = $finalAmt dollars."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
                1 -> {
                    val triples = listOf(Triple(3, 4, 5), Triple(5, 12, 13))
                    val (a, b, c) = triples[rng.nextInt(triples.size)]
                    val scale = rng.nextInt(2, 5)
                    val dx = a * scale
                    val dy = b * scale
                    val dist = c * scale
                    val x0 = rng.nextInt(1, 5)
                    val y0 = rng.nextInt(1, 5)
                    val beaconId = rng.nextInt(20, 70)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_9_HS,
                        topicTag = "[IB-GEO] Scenario · Drone Coordinate Link",
                        prompt = "Telemetry drone #$beaconId flies straight from grid pad ($x0, $y0) to relay tower (${x0 + dx}, ${y0 + dy}) where each grid unit equals 1 meter. What is the straight-line flight distance in meters?",
                        formulaDisplay = "d = √(($dx)² + ($dy)²)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$dist",
                        hint = "Ignore drone #$beaconId. Find Δx = $dx and Δy = $dy, then compute √(Δx² + Δy²).",
                        solutionSteps = listOf(
                            "Filter distractor: drone #$beaconId is an identifier.",
                            "Compute coordinate differences: Δx = $dx, Δy = $dy.",
                            "Apply Euclidean distance: d² = $dx² + $dy² = ${dist * dist}.",
                            "Take square root: d = $dist meters."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                else -> {
                    val a1 = rng.nextInt(10, 20)
                    val d = rng.nextInt(3, 7)
                    val n = 4
                    val totalSum = n * (2 * a1 + (n - 1) * d) / 2
                    val meanVal = com.example.domain.mastery.MasteryNumberFormat.exact(totalSum, n) // exact: the mean can be x.5
                    val sensorId = rng.nextInt(30, 80)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_9_HS,
                        topicTag = "[IB-ALG] Scenario · Stepped Sampling",
                        prompt = "Across $n consecutive test bursts on channel #$sensorId, packet counts form an arithmetic sequence starting at $a1 packets and rising by $d packets each burst. Combining sequence summation with descriptive statistics, what is the arithmetic mean number of packets per burst?",
                        formulaDisplay = "S_$n = ($n/2)[2·$a1 + ($n−1)·$d];   Mean = S_$n / $n",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$meanVal",
                        hint = "Ignore channel #$sensorId. Sum the $n arithmetic terms or average the first ($a1) and fourth (${a1 + 3 * d}) terms.",
                        solutionSteps = listOf(
                            "Filter distractor: channel #$sensorId is a label.",
                            "List sequence terms: $a1, ${a1 + d}, ${a1 + 2 * d}, ${a1 + 3 * d}.",
                            "Compute sum S_4 = ($n/2)($a1 + ${a1 + 3 * d}) = $totalSum packets.",
                            "Compute mean = $totalSum / $n = $meanVal packets."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Arithmetic Sequences (IB-ALG)", "Mean Statistics (IB-STAT)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
            }
        } else {
            grade9Ccssm(slot, level, rng, id).copy(
                topicTag = "[IB-ALG] " + grade9Ccssm(slot, level, rng, id).topicTag.substringAfter("] ")
            )
        }
    }

    // Tier 5: Grade 10 CCSSM Geometry
    private fun grade10Ccssm(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    val triples = listOf(Triple(3, 4, 5), Triple(5, 12, 13))
                    val (opp, adj, hyp) = triples[rng.nextInt(triples.size)]
                    val mult = rng.nextInt(2, 5)
                    val rise = opp * mult
                    val slant = hyp * mult
                    val run = adj * mult
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_10_HS,
                        topicTag = "[HSG-SRT] Scenario · Crane Boom Span",
                        prompt = "A straight crane boom of length $slant meters lifts a beam $rise meters vertically above its pivot height. What is the horizontal reach of the boom in meters?",
                        formulaDisplay = "x = √($slant² − $rise²)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$run",
                        hint = "Apply right-triangle geometry with hypotenuse $slant m and vertical leg $rise m.",
                        solutionSteps = listOf(
                            "Identify right triangle with hypotenuse $slant m and vertical leg $rise m.",
                            "Compute x² = $slant² − $rise² = ${slant * slant - rise * rise}.",
                            "Take square root: horizontal reach x = $run meters."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                1 -> {
                    val r = rng.nextInt(4, 10)
                    val deg = listOf(60, 90, 120)[rng.nextInt(3)]
                    val sectorCoeff = com.example.domain.mastery.MasteryNumberFormat.exact(r * r * deg, 360) // exact: 16 × 60 / 360 = 8/3
                    val rpm = rng.nextInt(30, 80)
                    val bay = rng.nextInt(2, 9)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_10_HS,
                        topicTag = "[HSG-C] Scenario · Radar Sweep Area",
                        prompt = "At radar bay $bay spinning at $rpm rpm, a circular scan disc of radius $r meters illuminates a sector spanning $deg degrees. Express the illuminated sector area as a multiple of π square meters (enter the exact coefficient of π as a whole number, a terminating decimal, or a fraction in simplest form such as 8/3).",
                        formulaDisplay = "Area = ($deg / 360) · π · $r²",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$sectorCoeff",
                        hint = "Ignore bay $bay and $rpm rpm. Multiply the circle area coefficient $r² by ($deg/360).",
                        solutionSteps = listOf(
                            "Filter distractors: bay $bay and $rpm rpm do not enter sector area.",
                            "Compute full circle area coefficient: r² = ${r * r}.",
                            "Fraction of circle: $deg / 360.",
                            "Sector coefficient: ${r * r} × $deg / 360 = $sectorCoeff (so area = $sectorCoeff × π m²)."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
                else -> {
                    val r = 3 * rng.nextInt(1, 3) // multiple of 3 for clean cone volume (1/3)pi r^2 h
                    val h = rng.nextInt(4, 9)
                    val density = rng.nextInt(2, 5)
                    val volCoeff = (r * r * h) / 3
                    val massCoeff = volCoeff * density
                    val batchNo = rng.nextInt(15, 50)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_10_HS,
                        topicTag = "[HSG-GMD] Scenario · Conical Hopper Mass",
                        prompt = "Hopper #$batchNo is a right circular cone with base radius $r meters and height $h meters, filled completely with alloy powder of density $density kilograms per cubic meter. What is the integer coefficient of π in the total powder mass in kilograms?",
                        formulaDisplay = "V = (1/3)πr²h = ${volCoeff}π;   M = $density · V",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$massCoeff",
                        hint = "Ignore hopper #$batchNo. Compute V = (1/3)π($r)²($h), then multiply by density $density.",
                        solutionSteps = listOf(
                            "Filter distractor: hopper #$batchNo is a label.",
                            "Compute cone volume coefficient: (1/3) × ${r * r} × $h = $volCoeff.",
                            "Multiply volume coefficient by density $density: $volCoeff × $density = $massCoeff.",
                            "Total mass = ${massCoeff}π kg."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Cone Volume (HSG-GMD)", "Density Modeling (HSG-MG)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
            }
        } else {
            when (level) {
                0 -> {
                    val h = rng.nextInt(2, 6)
                    val k = rng.nextInt(1, 5)
                    val r = rng.nextInt(4, 10)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_10_HS,
                        topicTag = "[HSG-GPE] Scenario · Signal Coverage Radius",
                        prompt = "A broadcast antenna sits at coordinates ($h, $k) and reaches every point whose squared horizontal-plus-vertical offset from ($h, $k) equals ${r * r}. What is the circular broadcast radius in kilometers?",
                        formulaDisplay = "(x − $h)² + (y − $k)² = ${r * r}  ⇒  r = √(${r * r})",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$r",
                        hint = "Compare with (x − h)² + (y − k)² = r² and take the square root of ${r * r}.",
                        solutionSteps = listOf(
                            "Translate locus into circle equation (x − $h)² + (y − $k)² = ${r * r}.",
                            "Match right side to r² = ${r * r}.",
                            "Radius r = √${r * r} = $r km."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
                1 -> {
                    val scale = rng.nextInt(2, 5)
                    val smallArea = rng.nextInt(10, 25)
                    val largeArea = smallArea * scale * scale
                    val unitPrice = rng.nextInt(3, 8)
                    val cost = largeArea * unitPrice
                    val floorCode = rng.nextInt(2, 8)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_10_HS,
                        topicTag = "[HSG-SRT] Scenario · Scaled Blueprint Cost",
                        prompt = "On floor $floorCode, a prototype wafer template has area $smallArea square centimeters. Every linear dimension is scaled up by a similarity factor of $scale, and gold plating costs $unitPrice dollars per square centimeter. How many dollars does plating the enlarged wafer cost?",
                        formulaDisplay = "A_new = $scale² · $smallArea;   Cost = $unitPrice · A_new",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$cost",
                        hint = "Ignore floor $floorCode. Remember area scales by the SQUARE of the linear similarity factor ($scale²), then multiply by $unitPrice.",
                        solutionSteps = listOf(
                            "Filter distractor: floor $floorCode is unrelated.",
                            "Square the linear scale factor: $scale² = ${scale * scale}.",
                            "Compute enlarged area: $smallArea × ${scale * scale} = $largeArea cm².",
                            "Multiply by plating rate: $largeArea × $unitPrice = $cost dollars."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
                else -> {
                    val m = rng.nextInt(2, 5)
                    val x1 = rng.nextInt(1, 4)
                    val y1 = rng.nextInt(2, 6)
                    val dx = 3
                    val x2 = x1 + dx
                    val y2 = y1 + m * dx
                    val perpNum = -1
                    val runPerp = m * 2
                    val x3 = x2 + runPerp
                    val y3 = y2 + perpNum * 2
                    val bayCode = rng.nextInt(40, 90)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_10_HS,
                        topicTag = "[HSG-GPE] Scenario · Orthogonal Corridor",
                        prompt = "In warehouse grid #$bayCode, conveyor segment AB runs straight from ($x1, $y1) to ($x2, $y2). An orthogonal robotic arm turns 90 degrees at B and moves $runPerp units in positive x. What is the new y-coordinate at the arm's endpoint?",
                        formulaDisplay = "m_AB = $m ⇒ m_⊥ = −1/$m;   y₃ = $y2 + (−1/$m)·$runPerp",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$y3",
                        hint = "Ignore grid #$bayCode. Find slope m_AB from A to B, take the negative reciprocal −1/m_AB, and multiply by Δx = $runPerp.",
                        solutionSteps = listOf(
                            "Filter distractor: grid #$bayCode is an identifier.",
                            "Compute slope of AB: ($y2 − $y1) / ($x2 − $x1) = ${y2 - y1} / $dx = $m.",
                            "Perpendicular slope: m_⊥ = −1 / $m.",
                            "Compute Δy = (−1/$m) × $runPerp = -2 ⇒ y₃ = $y2 − 2 = $y3."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Coordinate Slopes (HSG-GPE)", "Perpendicular Congruence (HSG-CO)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
            }
        }
    }

    // Tier 5 IB: Grade 10 IB DP Core
    private fun grade10Ib(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    val a1 = rng.nextInt(2, 6)
                    val a2 = rng.nextInt(1, 5)
                    val b1 = rng.nextInt(3, 7)
                    val b2 = rng.nextInt(2, 6)
                    val dot = a1 * b1 + a2 * b2
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_10_HS,
                        topicTag = "[IB-VEC] Scenario · Force Work Dot Product",
                        prompt = "A constant winch force vector F = ⟨$a1, $a2⟩ newtons pulls a sled across a planar displacement vector d = ⟨$b1, $b2⟩ meters. What mechanical work in joules does the force perform?",
                        formulaDisplay = "W = F · d = ($a1)($b1) + ($a2)($b2)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$dot",
                        hint = "Compute the 2D dot product F · d = F_x d_x + F_y d_y.",
                        solutionSteps = listOf(
                            "Multiply x-components: $a1 × $b1 = ${a1 * b1}.",
                            "Multiply y-components: $a2 × $b2 = ${a2 * b2}.",
                            "Sum to obtain dot product work: ${a1 * b1} + ${a2 * b2} = $dot J."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
                1 -> {
                    val m = rng.nextInt(2, 5)
                    val b = rng.nextInt(3, 10)
                    val x = rng.nextInt(3, 7)
                    val gVal = 2 * x + 1
                    val compVal = m * gVal + b
                    val portNum = rng.nextInt(10, 40)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_10_HS,
                        topicTag = "[IB-FUNC] Scenario · Pipeline Composition",
                        prompt = "On telemetry port $portNum, raw sensor count x = $x passes first through pre-filter g(x) = 2x + 1 and then through amplifier f(u) = ${m}u + $b. What is the composite output f(g($x))?",
                        formulaDisplay = "u = 2($x) + 1;   f(u) = ${m}u + $b",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$compVal",
                        hint = "Ignore port $portNum. Evaluate inner function g($x) first, then plug that result into f.",
                        solutionSteps = listOf(
                            "Filter distractor: port $portNum is an identifier.",
                            "Evaluate inner pre-filter: g($x) = 2($x) + 1 = $gVal.",
                            "Feed into outer amplifier: f($gVal) = $m($gVal) + $b = $compVal.",
                            "Composite output = $compVal."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
                else -> {
                    val r = rng.nextInt(4, 8)
                    val thetaNum = 3 // 3 radians
                    val arc = r * thetaNum
                    val speed = rng.nextInt(2, 5)
                    val travelTime = arc / 1 // let's make arc divisible by speed, or compute speed*arc
                    val totalCost = arc * speed
                    val buoyId = rng.nextInt(5, 25)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_10_HS,
                        topicTag = "[IB-TRIG] Scenario · Radian Track Maintenance",
                        prompt = "Autonomous boat #$buoyId patrols a circular harbour arc of radius $r kilometers sweeping $thetaNum radians. Maintenance coating costs $speed thousand dollars per kilometer of arc length. In thousands of dollars, how much does coating this arc cost?",
                        formulaDisplay = "s = r·θ = $r · $thetaNum;   Cost = $speed · s",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$totalCost",
                        hint = "Ignore boat #$buoyId. Compute radian arc length s = rθ, then multiply by $speed.",
                        solutionSteps = listOf(
                            "Filter distractor: boat #$buoyId is an ID.",
                            "Apply radian arc length formula: s = rθ = $r × $thetaNum = $arc km.",
                            "Multiply arc length by unit cost $speed: $arc × $speed = $totalCost.",
                            "Total cost = $totalCost thousand dollars."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Radian Arc Length (IB-TRIG)", "Linear Rate Costing (IB-FUNC)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
            }
        } else {
            grade10Ccssm(slot, level, rng, id).copy(
                topicTag = "[IB-TRIG] " + grade10Ccssm(slot, level, rng, id).topicTag.substringAfter("] ")
            )
        }
    }

    // Tier 6: Grade 11 CCSSM Algebra II
    private fun grade11Ccssm(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    val base = listOf(2, 3)[rng.nextInt(2)]
                    val tDouble = rng.nextInt(2, 5)
                    val factor = List(tDouble) { base }.fold(1) { acc, v -> acc * v }
                    val n0 = rng.nextInt(10, 40)
                    val target = n0 * factor
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_11_HS,
                        topicTag = "[HSF-TF] Scenario · Cluster Growth",
                        prompt = "A viral analytics repository starts with $n0 active nodes and multiplies by $base every hour. After how many hours will the network reach $target active nodes?",
                        formulaDisplay = "$n0 · $base^t = $target",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$tDouble",
                        hint = "Divide $target by initial nodes $n0 first, then compute the base-$base logarithm.",
                        solutionSteps = listOf(
                            "Set up exponential growth: $n0 · $base^t = $target.",
                            "Divide by $n0: $base^t = $factor.",
                            "Take log base $base: t = log_$base($factor) = $tDouble hours."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
                1 -> {
                    val r = rng.nextInt(3, 8)
                    val x = rng.nextInt(2, 6)
                    val rem = rng.nextInt(5, 19)
                    val c = rem - (x * x + r * x)
                    val evalVal = r * r + r * r + c // Wait: P(r) = r^2 + r*r + c? Let's make P(x) = x^2 + ax + b, remainder at r is r^2 + ar + b
                    val a = rng.nextInt(2, 6)
                    val pAtR = rng.nextInt(10, 30)
                    val b = pAtR - (r * r + a * r)
                    val extraDeg = rng.nextInt(4, 9)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_11_HS,
                        topicTag = "[HSA-APR] Scenario · Checksum Remainder",
                        prompt = "Error-correcting chip #$extraDeg encodes packets using the polynomial P(x) = x² + ${a}x + ($b). By the Polynomial Remainder Theorem, what remainder occurs when P(x) is divided by (x − $r)?",
                        formulaDisplay = "Remainder = P($r) = $r² + $a($r) + ($b)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$pAtR",
                        hint = "Ignore chip #$extraDeg. By the Remainder Theorem, dividing P(x) by (x − $r) leaves remainder P($r).",
                        solutionSteps = listOf(
                            "Filter distractor: chip #$extraDeg is a serial tag.",
                            "Apply Remainder Theorem: remainder of P(x) ÷ (x − $r) equals P($r).",
                            "Compute $r² + $a($r) = ${r * r + a * r}.",
                            "Add ($b): ${r * r + a * r} + ($b) = $pAtR."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
                else -> {
                    val re = rng.nextInt(3, 6)
                    val im = rng.nextInt(2, 5)
                    val magSq = re * re + im * im
                    val base = 2
                    val kExp = rng.nextInt(2, 5)
                    val mult = 1 shl kExp
                    val amp0 = rng.nextInt(4, 10)
                    val ampTarget = amp0 * mult
                    val totalScore = magSq + kExp
                    val lineId = rng.nextInt(100, 199)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_11_HS,
                        topicTag = "[HSN-CN] Scenario · Impedance & Gain",
                        prompt = "AC circuit #$lineId has complex impedance Z = $re + ${im}i ohms (whose squared magnitude is |Z|² = Z·Z̄), while a log amplifier boosts signal from $amp0 mV to $ampTarget mV by doubling each stage. What is the sum of |Z|² and the number of doubling stages?",
                        formulaDisplay = "|Z|² = $re² + $im²;   2^n = $ampTarget / $amp0",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$totalScore",
                        hint = "Ignore circuit #$lineId. Compute |Z|² = $re² + $im², solve 2^n = $mult for n, and add them.",
                        solutionSteps = listOf(
                            "Filter distractor: circuit #$lineId is a label.",
                            "Compute conjugate product: |Z|² = $re² + $im² = $magSq.",
                            "Solve gain ratio: $ampTarget / $amp0 = $mult = 2^$kExp ⇒ n = $kExp stages.",
                            "Sum results: $magSq + $kExp = $totalScore."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Complex Conjugates (HSN-CN)", "Logarithmic Scaling (HSF-TF)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
            }
        } else {
            when (level) {
                0 -> {
                    val z = rng.nextInt(1, 4)
                    val mean = rng.nextInt(70, 90)
                    val sd = rng.nextInt(4, 9)
                    val x = mean + z * sd
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_11_HS,
                        topicTag = "[HSS-CP] Scenario · Quality Z-Score",
                        prompt = "Battery pack voltages are normally distributed with mean $mean volts and standard deviation $sd volts. How many standard deviations (z-score) above the mean is a pack measuring $x volts?",
                        formulaDisplay = "z = ($x − $mean) / $sd",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$z",
                        hint = "Subtract the mean $mean from $x, then divide by standard deviation $sd.",
                        solutionSteps = listOf(
                            "Compute deviation from mean: $x − $mean = ${x - mean} V.",
                            "Divide by standard deviation $sd V: z = ${x - mean} / $sd.",
                            "Result: z = $z."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_DATA
                    )
                }
                1 -> {
                    val denom = 100
                    val aAndB = rng.nextInt(18, 36)
                    val bOnly = aAndB * 2 // wait: need clean division P(A|B) in percent? Let's make P(B) = 50% and P(A∩B) = 15% -> 30%
                    val pB = 50
                    val pAB = rng.nextInt(10, 25) * 2 / 2 // wait: (pAB * 100) / 50 = 2 * pAB !
                    val condPct = 2 * pAB
                    val totalSamples = rng.nextInt(400, 900)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_11_HS,
                        topicTag = "[HSS-CP] Scenario · Conditional Risk",
                        prompt = "Across $totalSamples audited loans, $pB percent come from Sector B and $pAB percent are Sector B loans that defaulted. Given that a loan is in Sector B, what is the conditional percentage probability that it defaulted?",
                        formulaDisplay = "P(Default | B) = P(Default ∩ B) / P(B) = ($pAB% / $pB%) × 100%",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$condPct",
                        hint = "Ignore the $totalSamples total count (already normalized as percentages). Divide $pAB by $pB and express as a percent.",
                        solutionSteps = listOf(
                            "Filter distractor: total sample count $totalSamples is unnecessary since percentages are given.",
                            "Identify joint probability P(D ∩ B) = $pAB% and condition P(B) = $pB%.",
                            "Compute conditional probability: $pAB / $pB = 0.$condPct.",
                            "Convert to percentage: $condPct%."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
                else -> {
                    val base = 2
                    val k = rng.nextInt(2, 5)
                    val mult = 1 shl k
                    val p0 = rng.nextInt(10, 25)
                    val pNow = p0 * mult
                    val re = rng.nextInt(2, 5)
                    val im = rng.nextInt(3, 6)
                    val magSq = re * re + im * im
                    val ans = k + magSq
                    val port = rng.nextInt(50, 99)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_11_HS,
                        topicTag = "[HSF-TF] Scenario · RF Gain Synthesis",
                        prompt = "On RF test channel #$port, carrier amplitude doubles every millisecond from $p0 mV to $pNow mV, while complex load phasor is $re − ${im}i. Combining logarithmic time extraction with complex modulus squared, what is the sum of elapsed milliseconds and |Z|²?",
                        formulaDisplay = "$p0 · 2^t = $pNow;   |Z|² = $re² + (−$im)²",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$ans",
                        hint = "Ignore channel #$port. Solve $p0·2^t = $pNow for t, compute $re² + $im² for |Z|², and sum them.",
                        solutionSteps = listOf(
                            "Filter distractor: channel #$port is a label.",
                            "Compute growth factor: $pNow / $p0 = $mult = 2^$k ⇒ t = $k ms.",
                            "Compute complex magnitude squared: $re² + (−$im)² = $magSq.",
                            "Add elapsed ms and |Z|²: $k + $magSq = $ans."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Exponential & Log Laws (HSF-TF)", "Complex Modulus (HSN-CN)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
            }
        }
    }

    // Tier 6 IB: Grade 11 IB DP AA
    private fun grade11Ib(slot: Int, level: Int, rng: Random, id: String): MathProblem {
        return if (slot == 0) {
            when (level) {
                0 -> {
                    val n = 4
                    val a = rng.nextInt(2, 5)
                    // (1 + ax)^4 -> x^2 coeff is C(4,2) * a^2 = 6 * a^2
                    val coeff = 6 * a * a
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_11_HS,
                        topicTag = "[IB-AA1] Scenario · Binomial Sensitivity",
                        prompt = "A compound portfolio multiplier is modeled as (1 + ${a}x)^$n for small perturbation x. In the binomial expansion, what is the exact coefficient of x²?",
                        formulaDisplay = "Coeff(x²) = C($n, 2) · ($a)²",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$coeff",
                        hint = "Use C(4, 2) = 6 multiplied by (${a})².",
                        solutionSteps = listOf(
                            "Apply binomial term C($n, 2) · 1² · (${a}x)².",
                            "Evaluate binomial coefficient C(4, 2) = 6.",
                            "Multiply: 6 × ${a * a} = $coeff."
                        ),
                        complexity = ProblemComplexity.STANDARD,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_FINANCE
                    )
                }
                1 -> {
                    val a = rng.nextInt(2, 5)
                    val b = rng.nextInt(1, 5)
                    val t = rng.nextInt(2, 4)
                    val vel = 2 * a * t + b
                    val sensorId = rng.nextInt(12, 49)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_11_HS,
                        topicTag = "[IB-AA5] Scenario · Telemetry Velocity",
                        prompt = "Telemetry probe #$sensorId measures position s(t) = ${a}t² + ${b}t meters at t seconds. What is its instantaneous velocity s'($t) in meters per second at t = $t seconds?",
                        formulaDisplay = "v(t) = s'(t) = ${2 * a}t + $b",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$vel",
                        hint = "Ignore probe #$sensorId. Differentiate s(t) using power rule, then plug in t = $t.",
                        solutionSteps = listOf(
                            "Filter distractor: probe #$sensorId is an identifier.",
                            "Differentiate position: s'(t) = ${2 * a}t + $b.",
                            "Substitute t = $t: v($t) = ${2 * a}($t) + $b = ${2 * a * t} + $b.",
                            "Instantaneous velocity = $vel m/s."
                        ),
                        complexity = ProblemComplexity.MULTI_STEP,
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_PHYSICS
                    )
                }
                else -> {
                    val k = rng.nextInt(2, 5)
                    val bUpper = 3
                    // int_0^3 (2k x) dx = k * 9 = 9k, plus argand |3 + 4i| = 5
                    val integralVal = 9 * k
                    val modVal = 5
                    val sumVal = integralVal + modVal
                    val labId = rng.nextInt(200, 400)
                    MathProblem(
                        id = id,
                        tier = MathTier.GRADE_11_HS,
                        topicTag = "[IB-AA5] Scenario · Flux & Argand Total",
                        prompt = "In IB Analysis Lab #$labId, power flux grows linearly as f(t) = ${2 * k}t kilowatts from t = 0 to t = $bUpper seconds, while a coupled complex signal sits at 3 + 4i in the Argand plane. What is the sum of the total integrated energy (in kJ) and the complex modulus |3 + 4i|?",
                        formulaDisplay = "E = ∫₀^$bUpper ${2 * k}t dt;   |3 + 4i| = √(3² + 4²)",
                        inputType = ProblemInputType.NUMERIC,
                        correctAnswer = "$sumVal",
                        hint = "Ignore Lab #$labId. Compute the definite integral of ${2 * k}t from 0 to 3, find √(3² + 4²) = 5, and sum them.",
                        solutionSteps = listOf(
                            "Filter distractor: Lab #$labId is a room number.",
                            "Integrate power: ∫₀^$bUpper ${2 * k}t dt = [${k}t²]₀^$bUpper = $k(9) = $integralVal kJ.",
                            "Compute Argand modulus: |3 + 4i| = √(9 + 16) = 5.",
                            "Total sum: $integralVal + $modVal = $sumVal."
                        ),
                        complexity = ProblemComplexity.SYNTHESIS,
                        combinedConcepts = listOf("Definite Integrals (IB-AA5)", "Argand Modulus (IB-AA2)"),
                        isScenarioExtraction = true,
                        scenarioDomain = ScenarioProblemGenerators.DOMAIN_ENGINEERING
                    )
                }
            }
        } else {
            grade11Ccssm(slot, level, rng, id).copy(
                topicTag = "[IB-AA4] " + grade11Ccssm(slot, level, rng, id).topicTag.substringAfter("] ")
            )
        }
    }
}
