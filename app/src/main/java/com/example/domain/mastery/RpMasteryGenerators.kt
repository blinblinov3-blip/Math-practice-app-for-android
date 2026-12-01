package com.example.domain.mastery

import com.example.domain.model.MathProblem
import com.example.domain.model.ProblemComplexity
import com.example.domain.model.ProblemInputType
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

object RpMasteryGenerators {

    fun generate(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val builder = when (subSkill.id) {
            "6.RP.A.1.ratio-language" -> ::ratioLanguage
            "6.RP.A.1.part-to-part-whole" -> ::partToPartWhole
            "6.RP.A.1.describe-relationship" -> ::describeRelationship
            "6.RP.A.2.unit-rate-from-ratio" -> ::unitRateFromRatio
            "6.RP.A.2.rate-language" -> ::rateLanguage
            "6.RP.A.2.identify-associated-rate" -> ::identifyAssociatedRate
            "6.RP.A.3a.equivalent-tables" -> ::equivalentTables
            "6.RP.A.3b.unit-pricing-speed" -> ::unitPricingSpeed
            "6.RP.A.3c.percent-rate-per-100" -> ::percentRatePer100
            "6.RP.A.3d.convert-units" -> ::convertUnits
            "7.RP.A.1.fraction-ratio-unit-rate" -> ::fractionRatioUnitRate
            "7.RP.A.1.unlike-units" -> ::unlikeUnits
            "7.RP.A.1.like-units-lengths-areas" -> ::likeUnitsLengthsAreas
            "7.RP.A.2a.test-proportional" -> ::testProportional
            "7.RP.A.2b.constant-of-proportionality" -> ::constantOfProportionality
            "7.RP.A.2c.equation-representation" -> ::equationRepresentation
            "7.RP.A.2d.interpret-graph-points" -> ::interpretGraphPoints
            "7.RP.A.3.tax-markup-markdown" -> ::taxMarkupMarkdown
            "7.RP.A.3.percent-increase-decrease" -> ::percentIncreaseDecrease
            "7.RP.A.3.interest-tips-commission" -> ::interestTipsCommission
            "7.RP.A.3.percent-error-fees" -> ::percentErrorFees
            else -> null
        }
        return if (builder != null) {
            builder(standard, subSkill, difficulty, kind, rng, id)
        } else {
            Grade6MasteryGenerators.generate(standard, subSkill, difficulty, kind, rng, id)
        }
    }

    /**
     * Builds an ungraded lesson practice set of 3–5 problems at one difficulty.
     * Callers must not persist these through [com.example.data.repository.MasteryRepository.recordAnswer].
     */
    fun generatePracticeSet(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        rng: Random,
        size: Int = 4,
        idPrefix: String = "lesson-practice"
    ): List<MathProblem> {
        val count = size.coerceIn(3, 5)
        val seen = mutableSetOf<String>()
        val out = mutableListOf<MathProblem>()
        var index = 0
        var attempts = 0
        while (out.size < count && attempts < count * 16) {
            attempts++
            val problem = generate(
                standard = standard,
                subSkill = subSkill,
                difficulty = difficulty,
                kind = MasteryItemKind.PRACTICE,
                rng = Random(rng.nextLong()),
                id = "$idPrefix-${difficulty.name.lowercase()}-$index"
            )
            index++
            if (seen.add(problem.prompt)) {
                out += problem
            }
        }
        while (out.size < 3) {
            val problem = generate(
                standard = standard,
                subSkill = subSkill,
                difficulty = difficulty,
                kind = MasteryItemKind.PRACTICE,
                rng = Random(rng.nextLong()),
                id = "$idPrefix-${difficulty.name.lowercase()}-$index"
            )
            index++
            out += problem
        }
        return out
    }

    private fun ratioLanguage(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val a = rng.int(2, if (difficulty == MasteryDifficulty.BASIC) 6 else 12)
        val b = rng.distinctInt(1, if (difficulty == MasteryDifficulty.HARD) 15 else 9, a)
        val prompt = when (difficulty) {
            MasteryDifficulty.BASIC ->
                "A shelf has $a green folders and $b yellow folders. What is the ratio of green folders to yellow folders? Write it as a:b."
            MasteryDifficulty.MEDIUM ->
                "For every $a votes candidate A received, candidate B received $b votes. Write the ratio of A's votes to B's votes as a:b."
            MasteryDifficulty.HARD ->
                "A display has $a wings for every $b beaks. Which ratio names wings to beaks?"
        }
        val correct = "$a:$b"
        val choices = listOf(
            TaggedChoice(correct),
            TaggedChoice("$b:$a", "ratio_reversed", "The order of a ratio matters. Green-to-yellow (or first-to-second) is $a:$b, not $b:$a."),
            TaggedChoice("${a + b}:$b", "part_whole_confused", "That compares a part plus the other part to one part, which is not the requested part-to-part ratio $a:$b."),
            TaggedChoice("$a:${a + b}", "part_whole_confused", "That is a part-to-whole ratio, but the question asked for a part-to-part comparison $a:$b.")
        )
        return choiceProblem(id, standard, subSkill, difficulty, kind, prompt, "a:b", correct, "Keep the named order: first quantity to second quantity.", listOf("Write the two counts in the order asked.", "Use a colon between them.", "Do not switch the order and do not add the parts unless a whole is requested."), choices, rng)
    }

    private fun partToPartWhole(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val part = rng.int(2, 9)
        val other = rng.distinctInt(2, 10, part)
        val whole = part + other
        val askWhole = difficulty != MasteryDifficulty.BASIC || rng.nextBoolean()
        val prompt = if (askWhole) {
            "A kit has $part red beads and $other blue beads. What is the part-to-whole ratio of red beads to all beads? Write a:b."
        } else {
            "A kit has $part red beads and $other blue beads. What is the part-to-part ratio of red beads to blue beads? Write a:b."
        }
        val correct = if (askWhole) "$part:$whole" else "$part:$other"
        val choices = listOf(
            TaggedChoice(correct),
            TaggedChoice(if (askWhole) "$part:$other" else "$part:$whole", "part_whole_confused", "Part-to-part compares the two parts ($part:$other). Part-to-whole compares a part to the total $whole."),
            TaggedChoice("$other:$part", "ratio_reversed", "That reverses the named order of the quantities."),
            TaggedChoice("$whole:$part", "ratio_reversed", "That flips the whole and the part, which is not the ratio requested.")
        )
        return choiceProblem(id, standard, subSkill, difficulty, kind, prompt, "red:blue or red:all", correct, "Decide whether you need a part-to-part or a part-to-whole comparison.", listOf("Red beads = $part, blue beads = $other, all beads = $whole.", "Part-to-part is $part:$other.", "Part-to-whole for red is $part:$whole."), choices, rng)
    }

    private fun describeRelationship(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val k = if (difficulty == MasteryDifficulty.BASIC) 1 else rng.int(2, 5)
        val a = (if (difficulty == MasteryDifficulty.HARD) rng.int(3, 8) else rng.int(2, 5)) * k
        val b = rng.distinctInt(1, 6, a / k) * k
        val prompt = "A park has $a oak trees and $b maple trees. Which statement describes the same relationship as the ratio $a:$b of oaks to maples?"
        val simplified = "${a / gcd(a, b)}:${b / gcd(a, b)}"
        val correct = "For every ${a / gcd(a, b)} oaks there are ${b / gcd(a, b)} maples."
        val choices = listOf(
            TaggedChoice(correct),
            TaggedChoice("For every ${b / gcd(a, b)} oaks there are ${a / gcd(a, b)} maples.", "ratio_reversed", "That statement swaps the order, so it describes maples-to-oaks rather than oaks-to-maples."),
            TaggedChoice("There are ${a + b} oaks for every $b maples.", "additive_not_multiplicative", "Adding the two counts does not describe the same ratio relationship."),
            TaggedChoice("The ratio of oaks to maples is $b:$a.", "ratio_reversed", "$b:$a is the reverse order of $a:$b.")
        )
        return choiceProblem(id, standard, subSkill, difficulty, kind, prompt, simplified, correct, "Equivalent wordings keep the same order and a common scale factor.", listOf("The ratio of oaks to maples is $a:$b.", "Dividing both parts by ${gcd(a, b)} gives $simplified.", "That is 'for every ${a / gcd(a, b)} oaks there are ${b / gcd(a, b)} maples'."), choices, rng)
    }

    private fun unitRateFromRatio(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val b = when (difficulty) {
            MasteryDifficulty.BASIC -> listOf(2, 3, 4, 5).random(rng)
            MasteryDifficulty.MEDIUM -> listOf(3, 4, 5, 6, 8).random(rng)
            MasteryDifficulty.HARD -> listOf(4, 5, 6, 8, 12).random(rng)
        }
        val unit = when (difficulty) {
            MasteryDifficulty.BASIC -> rng.int(2, 9)
            MasteryDifficulty.MEDIUM -> rng.int(3, 12)
            MasteryDifficulty.HARD -> rng.int(5, 15)
        }
        val a = unit * b
        val prompt = "A ratio is $a:$b. What is the unit rate a/b (the amount of the first quantity for each 1 of the second)?"
        val correct = unit.toString()
        val inverted = trimNumber(a.toDouble() / 1.0) // not used
        return numericProblem(
            id, standard, subSkill, difficulty, kind, prompt, "$a/$b", correct,
            aliases = listOf("$unit.0", "$unit/1"),
            hint = "Divide the first number by the second number.",
            steps = listOf("The associated unit rate is $a/$b.", "$a ÷ $b = $unit.", "So there are $unit of the first quantity for each 1 of the second."),
            tagged = listOf(
                TaggedChoice((b.toDouble() / a).let { if (it == it.toInt().toDouble()) it.toInt().toString() else trimNumber(it) }, "unit_rate_inverted", "That is b/a, the inverted unit rate. The associated unit rate a/b is $unit."),
                TaggedChoice((a + b).toString(), "additive_not_multiplicative", "Adding the terms does not produce a unit rate. Divide $a by $b.")
            )
        )
    }

    private fun rateLanguage(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val items = rng.int(2, 6) * (if (difficulty == MasteryDifficulty.HARD) 5 else 3)
        val groups = if (difficulty == MasteryDifficulty.BASIC) listOf(2, 3, 5).random(rng) else listOf(3, 4, 5, 6).random(rng)
        val total = items * groups
        val prompt = "A shop sold $total muffins in $groups boxes, with the same number in each box. Which sentence states the unit rate in muffins per box?"
        val correct = "${items} muffins per box"
        val choices = listOf(
            TaggedChoice(correct),
            TaggedChoice("${groups} boxes per muffin", "unit_rate_inverted", "That names boxes per muffin, which is the reciprocal rate, not muffins per box."),
            TaggedChoice("${total} muffins per box", "forgot_to_scale", "That uses the total without dividing by the $groups boxes."),
            TaggedChoice("${total + groups} muffins per box", "additive_not_multiplicative", "Adding the muffins and boxes does not produce a unit rate.")
        )
        return choiceProblem(id, standard, subSkill, difficulty, kind, prompt, "$total ÷ $groups", correct, "The word after 'per' is the unit that has been scaled to 1.", listOf("$total muffins in $groups boxes.", "$total ÷ $groups = $items muffins for each box.", "Say '$items muffins per box'."), choices, rng)
    }

    private fun identifyAssociatedRate(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val ounces = listOf(6, 8, 10, 12, 15).random(rng)
        val dollars = listOf(2, 3, 4, 5).random(rng)
        val wantPerDollar = difficulty != MasteryDifficulty.HARD || rng.nextBoolean()
        val prompt = if (wantPerDollar) {
            "$ounces ounces of juice cost \$$dollars. How many ounces do you get per dollar?"
        } else {
            "$ounces ounces of juice cost \$$dollars. What is the cost in dollars per ounce?"
        }
        val correct = if (wantPerDollar) exact(ounces, dollars) else exact(dollars, ounces)
        val other = if (wantPerDollar) exact(dollars, ounces) else exact(ounces, dollars)
        return numericProblem(
            id, standard, subSkill, difficulty, kind, prompt, if (wantPerDollar) "$ounces/$dollars" else "$dollars/$ounces", correct,
            aliases = listOf(if (wantPerDollar) fractionString(ounces, dollars) else fractionString(dollars, ounces)),
            hint = "Match the dividend to the quantity named first in the requested rate.",
            steps = listOf(
                if (wantPerDollar) "Ounces per dollar is $ounces ÷ $dollars." else "Dollars per ounce is $dollars ÷ $ounces.",
                "The value is $correct."
            ),
            tagged = listOf(
                TaggedChoice(other, "unit_rate_inverted", "That is the reciprocal unit rate. The requested order gives $correct."),
                TaggedChoice((ounces + dollars).toString(), "additive_not_multiplicative", "Adding the measurements does not produce a unit rate.")
            )
        )
    }

    private fun equivalentTables(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val a = rng.int(2, 6)
        val b = rng.distinctInt(3, 9, a)
        val scale = when (difficulty) {
            MasteryDifficulty.BASIC -> rng.int(2, 4)
            MasteryDifficulty.MEDIUM -> rng.int(3, 6)
            MasteryDifficulty.HARD -> rng.int(5, 9)
        }
        val prompt = "A table of equivalent ratios starts with $a cups of oats to $b cups of yogurt. If a later row has ${a * scale} cups of oats, how many cups of yogurt belong in that row?"
        val correct = (b * scale).toString()
        return numericProblem(
            id, standard, subSkill, difficulty, kind, prompt, "$a:$b = ${a * scale}:?", correct,
            hint = "Multiply or divide both quantities by the same scale factor.",
            steps = listOf("The oats were multiplied by $scale because ${a * scale} ÷ $a = $scale.", "Yogurt must be multiplied by the same factor: $b × $scale = ${b * scale}."),
            tagged = listOf(
                TaggedChoice((b + scale).toString(), "additive_not_multiplicative", "Adding $scale to $b does not keep the ratio equivalent. Multiply $b by $scale."),
                TaggedChoice((a * scale).toString(), "forgot_to_scale", "That repeats the oats amount instead of scaling the yogurt."),
                TaggedChoice((b * scale - 1).toString(), "ratio_reversed", "Check the scale factor from the first quantity and apply it to the second.")
            )
        )
    }

    private fun unitPricingSpeed(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val lawns = listOf(2, 3, 4, 5).random(rng)
        // lawns × lawns == hours would make the "inverted rate" distractor equal the answer.
        val hours = listOf(3, 4, 6, 7).filter { it != lawns * lawns }.random(rng)
        val factor = when (difficulty) {
            MasteryDifficulty.BASIC -> 3
            MasteryDifficulty.MEDIUM -> 5
            MasteryDifficulty.HARD -> 7
        }
        val laterHours = hours * factor
        val prompt = "It took $hours hours to mow $lawns lawns at a constant rate. How many lawns could be mowed in $laterHours hours at that rate?"
        val correct = (lawns * factor).toString()
        return numericProblem(
            id, standard, subSkill, difficulty, kind, prompt, "$lawns lawns / $hours h", correct,
            hint = "Find a scale factor between the given time and the new time, or use lawns per hour.",
            steps = listOf("$laterHours ÷ $hours = $factor, so the time is $factor times as long.", "Multiply $lawns lawns by $factor to get ${lawns * factor} lawns."),
            tagged = listOf(
                TaggedChoice((lawns + factor).toString(), "additive_not_multiplicative", "The times are in a multiplicative relationship, not an additive one."),
                TaggedChoice(exact(laterHours, lawns), "unit_rate_inverted", "That mixes the later time with the original lawn count instead of scaling the rate."),
                TaggedChoice(lawns.toString(), "forgot_to_scale", "That is the original number of lawns, not the scaled amount.")
            )
        )
    }

    private fun percentRatePer100(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val percent = listOf(10, 20, 25, 30, 40, 50, 70).random(rng)
        val findWhole = difficulty != MasteryDifficulty.BASIC
        if (!findWhole) {
            // Skip wholes where a distractor would coincide with the answer (e.g. 40% of 40, 50% of 100).
            val whole = listOf(20, 40, 50, 80, 100, 200).filter { w ->
                val ans = w * percent / 100
                w != percent && w - percent != ans
            }.random(rng)
            val part = whole * percent / 100
            val prompt = "$percent% of $whole is what number? (Remember that $percent% means $percent/100.)"
            return numericProblem(
                id, standard, subSkill, difficulty, kind, prompt, "$percent/100 × $whole", part.toString(),
                hint = "$percent% means $percent/100 times the quantity.",
                steps = listOf("$percent% = $percent/100.", "($percent/100) × $whole = $part."),
                tagged = listOf(
                    TaggedChoice((whole - percent).toString(), "raw_percent_as_amount", "A percent is a rate per 100, not a number you subtract from the whole."),
                    TaggedChoice(((percent / 100.0) * percent).roundToInt().toString(), "percent_of_wrong_base", "Take $percent% of $whole, not of $percent.")
                )
            )
        } else {
            val whole = listOf(20, 30, 40, 50, 80, 120).random(rng)
            val part = whole * percent / 100
            val prompt = "$part is $percent% of what whole number?"
            return numericProblem(
                id, standard, subSkill, difficulty, kind, prompt, "$part ÷ ($percent/100)", whole.toString(),
                hint = "If a part is p% of a whole, divide the part by p/100.",
                steps = listOf("$part = ($percent/100) × whole.", "whole = $part × (100/$percent) = $whole."),
                tagged = listOf(
                    TaggedChoice(((percent / 100.0) * part).let { trimNumber(it) }, "percent_of_wrong_base", "Taking $percent% of $part finds a different quantity. Here $part is already the percent of the unknown whole."),
                    TaggedChoice((part + percent).toString(), "raw_percent_as_amount", "Do not add the percent as a raw amount. Divide $part by $percent/100.")
                )
            )
        }
    }

    private fun convertUnits(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        return when (difficulty) {
            MasteryDifficulty.BASIC -> {
                val feet = rng.int(2, 9)
                val prompt = "There are 12 inches in every 1 foot. How many inches are in $feet feet?"
                numericProblem(
                    id, standard, subSkill, difficulty, kind, prompt, "12 in / 1 ft", (feet * 12).toString(),
                    hint = "Multiply by the conversion ratio 12 inches / 1 foot.",
                    steps = listOf("Multiply $feet ft by 12 in / 1 ft.", "The feet cancel, leaving ${feet * 12} inches."),
                    tagged = listOf(
                        TaggedChoice(trimNumber(feet / 12.0), "unit_rate_inverted", "Dividing by 12 converts inches to feet, not feet to inches."),
                        TaggedChoice((feet + 12).toString(), "additive_not_multiplicative", "Unit conversions scale by a ratio; they do not add 12.")
                    )
                )
            }
            MasteryDifficulty.MEDIUM -> {
                val cups = rng.int(2, 8)
                val prompt = "There are 8 fluid ounces in every 1 cup. How many fluid ounces are in $cups cups?"
                numericProblem(
                    id, standard, subSkill, difficulty, kind, prompt, "8 fl oz / 1 cup", (cups * 8).toString(),
                    hint = "Multiply by 8 fluid ounces for each cup.",
                    steps = listOf("$cups cups × 8 fl oz / 1 cup = ${cups * 8} fl oz."),
                    tagged = listOf(
                        TaggedChoice(trimNumber(cups / 8.0), "unit_rate_inverted", "Dividing by 8 would convert fluid ounces into cups."),
                        TaggedChoice((cups + 8).toString(), "additive_not_multiplicative", "Do not add 8; multiply by the 8-to-1 ratio.")
                    )
                )
            }
            MasteryDifficulty.HARD -> {
                val inches = listOf(24, 36, 48, 60, 72).random(rng)
                val prompt = "There are 12 inches in every 1 foot. How many feet are in $inches inches?"
                numericProblem(
                    id, standard, subSkill, difficulty, kind, prompt, "1 ft / 12 in", (inches / 12).toString(),
                    hint = "Multiply by the conversion ratio 1 foot / 12 inches.",
                    steps = listOf("$inches in × 1 ft / 12 in = ${inches / 12} ft."),
                    tagged = listOf(
                        TaggedChoice((inches * 12).toString(), "unit_rate_inverted", "Multiplying by 12 converts feet to inches, not inches to feet."),
                        TaggedChoice((inches - 12).toString(), "additive_not_multiplicative", "Subtracting 12 does not convert the unit.")
                    )
                )
            }
        }
    }

    private fun fractionRatioUnitRate(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val num1 = listOf(1, 2, 3, 5).random(rng)
        val den1 = listOf(2, 3, 4, 5, 6).filter { it != num1 }.random(rng)
        val num2 = 1
        val den2 = when (difficulty) {
            MasteryDifficulty.BASIC -> listOf(2, 3, 4).random(rng)
            MasteryDifficulty.MEDIUM -> listOf(3, 4, 5).random(rng)
            MasteryDifficulty.HARD -> listOf(4, 5, 6, 8).random(rng)
        }
        val actor = listOf("walker", "runner", "cyclist", "hiker", "courier").random(rng)
        val value = (num1.toDouble() / den1) / (num2.toDouble() / den2)
        val prompt = "A $actor covers $num1/$den1 mile in $num2/$den2 hour. What is the unit rate in miles per hour?"
        val correct = trimNumber(value)
        return numericProblem(
            id, standard, subSkill, difficulty, kind, prompt, "($num1/$den1) ÷ ($num2/$den2)", correct,
            aliases = listOf(fractionString(num1 * den2, den1 * num2), trimNumber(value, 4)),
            hint = "Divide the distance fraction by the time fraction: multiply by the reciprocal.",
            steps = listOf(
                "($num1/$den1) ÷ ($num2/$den2) = ($num1/$den1) × ($den2/$num2).",
                "That product is $correct miles per hour."
            ),
            tagged = listOf(
                TaggedChoice(trimNumber((num2.toDouble() / den2) / (num1.toDouble() / den1)), "unit_rate_inverted", "That is hours per mile, the reciprocal of miles per hour."),
                TaggedChoice(trimNumber((num1.toDouble() / den1) * (num2.toDouble() / den2)), "forgot_to_scale", "Multiply by the reciprocal of the time; do not multiply the two fractions as if they were a product of amounts.")
            )
        )
    }

    private fun unlikeUnits(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val galNum = listOf(1, 2, 3, 5).random(rng)
        val galDen = listOf(2, 3, 4, 5, 6).filter { it != galNum }.random(rng)
        val minDen = when (difficulty) {
            MasteryDifficulty.BASIC -> listOf(2, 3, 4).random(rng)
            MasteryDifficulty.MEDIUM -> listOf(3, 4, 5).random(rng)
            MasteryDifficulty.HARD -> listOf(4, 5, 6).random(rng)
        }
        val tool = listOf("hose", "pump", "tap", "spigot").random(rng)
        val value = (galNum.toDouble() / galDen) / (1.0 / minDen)
        val prompt = "A $tool fills $galNum/$galDen gallon in 1/$minDen minute. How many gallons per minute is that?"
        val correct = trimNumber(value)
        return numericProblem(
            id, standard, subSkill, difficulty, kind, prompt, "($galNum/$galDen) ÷ (1/$minDen)", correct,
            aliases = listOf(fractionString(galNum * minDen, galDen), trimNumber(value, 4)),
            hint = "Divide the gallons by the time, keeping the unlike units in the rate.",
            steps = listOf("($galNum/$galDen) × $minDen = $correct gallons per minute."),
            tagged = listOf(
                TaggedChoice(trimNumber((1.0 / minDen) / (galNum.toDouble() / galDen)), "unit_rate_inverted", "That is minutes per gallon, not gallons per minute."),
                TaggedChoice(trimNumber(galNum.toDouble() / galDen / minDen), "forgot_to_scale", "You need to divide by 1/$minDen, which is the same as multiplying by $minDen.")
            )
        )
    }

    private fun likeUnitsLengthsAreas(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val roomNum = listOf(1, 2, 3, 5).random(rng)
        val roomDen = listOf(2, 3, 4, 5, 6).filter { it != roomNum }.random(rng)
        val drawDen = when (difficulty) {
            MasteryDifficulty.BASIC -> listOf(2, 3, 4).random(rng)
            MasteryDifficulty.MEDIUM -> listOf(3, 4, 5).random(rng)
            MasteryDifficulty.HARD -> listOf(5, 6, 8).random(rng)
        }
        val place = listOf("room", "hallway", "patio", "stage").random(rng)
        val value = (roomNum.toDouble() / roomDen) / (1.0 / drawDen)
        val prompt = "On a scale drawing, 1/$drawDen inch represents $roomNum/$roomDen foot in a $place. How many feet in the $place does 1 inch on the drawing represent?"
        val correct = trimNumber(value)
        return numericProblem(
            id, standard, subSkill, difficulty, kind, prompt, "($roomNum/$roomDen) ÷ (1/$drawDen)", correct,
            aliases = listOf(fractionString(roomNum * drawDen, roomDen), trimNumber(value, 4)),
            hint = "The unit rate is room feet per 1 drawing inch.",
            steps = listOf("Divide $roomNum/$roomDen foot by 1/$drawDen inch.", "The scale is $correct feet per inch."),
            tagged = listOf(
                TaggedChoice(trimNumber((1.0 / drawDen) / (roomNum.toDouble() / roomDen)), "unit_rate_inverted", "That is drawing inches per room foot, the reciprocal scale."),
                TaggedChoice(trimNumber(roomNum.toDouble() / roomDen), "forgot_to_scale", "That is the room length shown by 1/$drawDen inch, not by a full inch.")
            )
        )
    }

    private fun testProportional(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val r = rng.int(3, 9)
        val proportional = difficulty == MasteryDifficulty.BASIC || rng.nextBoolean()
        val xs = listOf(1, 2, 3)
        val ys = if (proportional) {
            xs.map { it * r }
        } else if (difficulty == MasteryDifficulty.HARD) {
            xs.map { it * r + 2 }
        } else {
            listOf(r, 2 * r, 3 * r + r)
        }
        val table = xs.indices.joinToString("; ") { "x=${xs[it]}, y=${ys[it]}" }
        val prompt = "A table lists $table. Are x and y in a proportional relationship?"
        val correct = if (proportional) "yes" else "no"
        val choices = listOf(
            TaggedChoice("yes", if (proportional) null else "additive_not_multiplicative", "The ratios y/x are not all the same, so the relationship is not proportional."),
            TaggedChoice("no", if (!proportional) null else "forgot_to_scale", "Each pair has the same ratio $r, and (0, 0) would fit, so the relationship is proportional.")
        )
        return choiceProblem(id, standard, subSkill, difficulty, kind, prompt, "y/x constant?", correct, "Check whether all y/x ratios are equal (and would pass through the origin).", listOf("Compute y/x for each pair.", if (proportional) "All ratios equal $r, so yes." else "The ratios are not equivalent, so no."), choices, rng)
    }

    private fun constantOfProportionality(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val r = when (difficulty) {
            MasteryDifficulty.BASIC -> rng.int(2, 8)
            MasteryDifficulty.MEDIUM -> listOf(3, 4, 5, 6, 8).random(rng)
            MasteryDifficulty.HARD -> listOf(2, 3, 5, 7).random(rng)
        }
        val x = when (difficulty) {
            MasteryDifficulty.BASIC -> 2
            MasteryDifficulty.MEDIUM -> listOf(3, 4, 5).random(rng)
            MasteryDifficulty.HARD -> listOf(6, 8, 10).random(rng)
        }
        val y = r * x
        val prompt = "In a proportional relationship, a table shows x = $x when y = $y. What is the constant of proportionality r in y = r x?"
        return numericProblem(
            id, standard, subSkill, difficulty, kind, prompt, "r = y/x", r.toString(),
            hint = "The constant of proportionality is the unit rate y/x.",
            steps = listOf("r = $y ÷ $x = $r.", "The equation is y = ${r}x."),
            tagged = listOf(
                TaggedChoice(trimNumber(x.toDouble() / y), "unit_rate_inverted", "x/y is the reciprocal of the constant of proportionality."),
                TaggedChoice((y - x).toString(), "additive_not_multiplicative", "A proportional relationship uses a constant multiplier, not a constant difference.")
            )
        )
    }

    private fun equationRepresentation(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val priceCents = when (difficulty) {
            MasteryDifficulty.BASIC -> 50
            MasteryDifficulty.MEDIUM -> listOf(25, 40, 75).random(rng)
            MasteryDifficulty.HARD -> listOf(15, 35, 80).random(rng)
        }
        val n = rng.int(3, 9)
        val totalCents = priceCents * n
        val price = trimNumber(priceCents / 100.0)
        val total = trimNumber(totalCents / 100.0)
        val prompt = "The total cost t (in dollars) is proportional to the number n of items purchased at a constant price of \$$price each, so t = ${price}n. What is t when n = $n?"
        return numericProblem(
            id, standard, subSkill, difficulty, kind, prompt, "t = ${price}n", total,
            aliases = listOf(trimNumber(totalCents / 100.0, 2), String.format("%.2f", totalCents / 100.0)),
            hint = "Substitute n into t = p n.",
            steps = listOf("t = $price × $n = $total."),
            tagged = listOf(
                TaggedChoice(price, "forgot_to_scale", "That is the unit price, not the total for $n items."),
                TaggedChoice(trimNumber(priceCents / 100.0 + n), "additive_not_multiplicative", "A proportional cost is a product p n, not a sum of the price and the count.")
            )
        )
    }

    private fun interpretGraphPoints(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val r = rng.int(3, 12)
        val x = if (difficulty == MasteryDifficulty.BASIC) 1 else rng.int(2, 6)
        val y = r * x
        val prompt = when (difficulty) {
            MasteryDifficulty.BASIC ->
                "The graph of a proportional relationship passes through (0, 0) and (1, $r). What is the unit rate r?"
            else ->
                "The graph of a proportional relationship passes through (0, 0) and ($x, $y). What is the unit rate, which is the y-value of the point (1, r)?"
        }
        return numericProblem(
            id, standard, subSkill, difficulty, kind, prompt, "(1, r)", r.toString(),
            hint = "The point (1, r) shows the unit rate. (0, 0) means there is no starting amount.",
            steps = listOf("r = y/x = $y/$x = $r.", "So the graph also contains (1, $r)."),
            tagged = listOf(
                TaggedChoice(y.toString(), "forgot_to_scale", if (x == 1) "Here (1, $y) already is the unit-rate point." else "($x, $y) is a later point; divide y by x to find r."),
                TaggedChoice(x.toString(), "unit_rate_inverted", "The unit rate is y for each 1 of x, not the x-coordinate itself.")
            )
        )
    }

    private fun taxMarkupMarkdown(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val base = listOf(40, 50, 80, 100).random(rng)
        return when (difficulty) {
            MasteryDifficulty.BASIC -> {
                val tax = listOf(5, 6, 8, 10).random(rng)
                val amount = base * tax / 100
                val prompt = "A \$$base item has a $tax% sales tax. How many dollars is the tax? "
                numericProblem(
                    id, standard, subSkill, difficulty, kind, prompt, "$tax% of $base", trimNumber(amount.toDouble()),
                    hint = "Take the tax percent of the pre-tax price.",
                    steps = listOf("($tax/100) × $base = $amount."),
                    tagged = listOf(
                        TaggedChoice(tax.toString(), "raw_percent_as_amount", "The number $tax is the percent, not the tax in dollars."),
                        TaggedChoice((base - amount).toString(), "percent_of_wrong_base", "That is a markdown-style remainder, not the tax amount.")
                    )
                )
            }
            MasteryDifficulty.MEDIUM -> {
                val markdown = listOf(10, 20, 25).random(rng)
                val sale = base * (100 - markdown) / 100
                val prompt = "A jacket priced at \$$base is marked down $markdown%. What is the sale price in dollars?"
                numericProblem(
                    id, standard, subSkill, difficulty, kind, prompt, "$base × (1 - $markdown/100)", sale.toString(),
                    hint = "A markdown is a percent of the original price, then subtracted from that original price.",
                    steps = listOf("Discount = ($markdown/100) × $base = ${base * markdown / 100}.", "Sale price = $base − ${base * markdown / 100} = $sale."),
                    tagged = listOf(
                        TaggedChoice((base * markdown / 100).toString(), "forgot_to_scale", "That is only the discount, not the resulting sale price."),
                        TaggedChoice((base - markdown).toString(), "raw_percent_as_amount", "Subtracting $markdown dollars treats the percent as a raw amount.")
                    )
                )
            }
            MasteryDifficulty.HARD -> {
                val markup = 25
                val tax = 8
                val tagged = base * (100 + markup) / 100
                val total = tagged * (100 + tax) / 100
                val prompt = "A shop marks up a \$$base cost by $markup%, then adds $tax% tax on the marked-up price. What is the final price in dollars?"
                numericProblem(
                    id, standard, subSkill, difficulty, kind, prompt, "markup then tax on new base", trimNumber(total.toDouble()),
                    aliases = listOf(total.toString(), String.format("%.2f", total.toDouble())),
                    hint = "Apply the markup first; then take the tax percent of the new price, not of the original cost.",
                    steps = listOf("Marked-up price = $base × 1.25 = $tagged.", "Tax = 0.08 × $tagged = ${tagged * tax / 100}.", "Final price = $total."),
                    tagged = listOf(
                        TaggedChoice(trimNumber(base * (100 + tax) / 100.0), "percent_of_wrong_base", "That takes the tax of the original cost and skips the markup."),
                        TaggedChoice(tagged.toString(), "forgot_to_scale", "That is the marked-up price before tax.")
                    )
                )
            }
        }
    }

    private fun percentIncreaseDecrease(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        val original = listOf(20, 25, 40, 50, 80, 150).random(rng)
        val p = listOf(10, 20, 25, 50).random(rng)
        val increase = difficulty != MasteryDifficulty.MEDIUM || rng.nextBoolean()
        if (difficulty == MasteryDifficulty.HARD && rng.nextBoolean()) {
            val factor = if (increase) 1 + p / 100.0 else 1 - p / 100.0
            val newAmt = (original * factor).roundToInt()
            val prompt = "A quantity is now $newAmt after a $p% ${if (increase) "increase" else "decrease"}. What was the original amount?"
            return numericProblem(
                id, standard, subSkill, difficulty, kind, prompt, "$newAmt ÷ ${trimNumber(factor)}", original.toString(),
                hint = "Divide the new amount by (1 ± p/100), using the original as the base of the percent.",
                steps = listOf("Let the original be x.", "x × ${trimNumber(factor)} = $newAmt.", "x = $original."),
                tagged = listOf(
                    TaggedChoice(
                        trimNumber(if (increase) newAmt / (1 - p / 100.0) else newAmt / (1 + p / 100.0)),
                        "percent_of_wrong_base",
                        "Use 1 + p/100 for an increase and 1 − p/100 for a decrease, and divide the new amount by that factor."
                    ),
                    TaggedChoice((if (increase) newAmt - p else newAmt + p).toString(), "raw_percent_as_amount", "The percent is a rate per 100, not a number of units to add or subtract.")
                )
            )
        }
        val factor = if (increase) 1 + p / 100.0 else 1 - p / 100.0
        val newAmt = (original * factor).roundToInt()
        val prompt = "A quantity of $original ${if (increase) "increases" else "decreases"} by $p%. What is the new amount?"
        return numericProblem(
            id, standard, subSkill, difficulty, kind, prompt, "$original × ${trimNumber(factor)}", newAmt.toString(),
            hint = "Multiply by (1 + p/100) for an increase or (1 − p/100) for a decrease.",
            steps = listOf("Change = ($p/100) × $original = ${original * p / 100}.", "New amount = $newAmt."),
            tagged = listOf(
                TaggedChoice((original * p / 100).toString(), "forgot_to_scale", "That is only the change, not the new amount."),
                TaggedChoice((if (increase) original + p else original - p).toString(), "raw_percent_as_amount", "Do not add or subtract the percent as if it were a raw count.")
            )
        )
    }

    private fun interestTipsCommission(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        return when (difficulty) {
            MasteryDifficulty.BASIC -> {
                val bill = listOf(20, 40, 50, 80).random(rng)
                val tip = listOf(10, 15, 18, 20).random(rng)
                val amount = (bill * tip / 100.0)
                val prompt = "A \$$bill bill receives an $tip% tip. How many dollars is the tip?"
                numericProblem(
                    id, standard, subSkill, difficulty, kind, prompt, "$tip% of $bill", trimNumber(amount),
                    aliases = listOf(String.format("%.2f", amount), trimNumber(amount, 2)),
                    hint = "A tip is a percent of the bill, before the tip is added.",
                    steps = listOf("($tip/100) × $bill = ${trimNumber(amount)}."),
                    tagged = listOf(
                        TaggedChoice(tip.toString(), "raw_percent_as_amount", "The tip rate is $tip%, not \$$tip."),
                        TaggedChoice(trimNumber(bill + amount), "forgot_to_scale", "That is the total with the tip, not the tip itself.")
                    )
                )
            }
            MasteryDifficulty.MEDIUM -> {
                val sales = listOf(800, 1200, 2500, 4000).random(rng)
                val rate = listOf(8, 10, 12).random(rng)
                val commission = sales * rate / 100
                val prompt = "A salesperson earns a $rate% commission on \$$sales of sales. How many dollars is the commission?"
                numericProblem(
                    id, standard, subSkill, difficulty, kind, prompt, "$rate% of $sales", commission.toString(),
                    hint = "A commission is a percent of the sales total.",
                    steps = listOf("($rate/100) × $sales = $commission."),
                    tagged = listOf(
                        TaggedChoice((sales + commission).toString(), "forgot_to_scale", "That adds the commission to the sales total, which is not the commission itself."),
                        TaggedChoice(rate.toString(), "raw_percent_as_amount", "The rate $rate% is not the dollar commission.")
                    )
                )
            }
            MasteryDifficulty.HARD -> {
                val principal = listOf(200, 400, 500, 600).random(rng)
                val rate = listOf(4, 5, 6).random(rng)
                val years = listOf(2, 3, 4).random(rng)
                val interest = principal * rate * years / 100
                val prompt = "A principal of \$$principal earns $rate% simple interest per year for $years years. How many dollars of interest are earned?"
                numericProblem(
                    id, standard, subSkill, difficulty, kind, prompt, "I = P r t", interest.toString(),
                    hint = "Simple interest is I = P × r × t, with r as a decimal.",
                    steps = listOf("I = $principal × ${trimNumber(rate / 100.0)} × $years = $interest."),
                    tagged = listOf(
                        TaggedChoice((principal * rate / 100).toString(), "forgot_to_scale", "That is the interest for only one year, not for $years years."),
                        TaggedChoice((principal + interest).toString(), "percent_of_wrong_base", "That is the final balance, not the interest alone.")
                    )
                )
            }
        }
    }

    private fun percentErrorFees(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        return when (difficulty) {
            MasteryDifficulty.BASIC, MasteryDifficulty.MEDIUM -> {
                val trueVal = listOf(25, 40, 50, 80, 100).random(rng)
                val error = when (difficulty) {
                    MasteryDifficulty.BASIC -> listOf(2, 4, 5).random(rng)
                    else -> listOf(3, 6, 8).random(rng)
                }
                val percentError = (error.toDouble() / trueVal) * 100
                val measured = trueVal + if (rng.nextBoolean()) error else -error
                val prompt = "The accepted value is $trueVal and a measurement is $measured. What is the percent error?"
                numericProblem(
                    id, standard, subSkill, difficulty, kind, prompt, "|error| / true × 100", trimNumber(percentError),
                    aliases = listOf(trimNumber(percentError, 2), String.format("%.1f", percentError)),
                    hint = "Percent error is the absolute error divided by the accepted value, times 100.",
                    steps = listOf("Absolute error = |$measured − $trueVal| = $error.", "Percent error = ($error / $trueVal) × 100 = ${trimNumber(percentError)}."),
                    tagged = listOf(
                        TaggedChoice(trimNumber((error.toDouble() / measured) * 100), "percent_of_wrong_base", "Divide by the accepted value $trueVal, not by the measurement $measured."),
                        TaggedChoice(error.toString(), "raw_percent_as_amount", "That is the raw error, not the percent error.")
                    )
                )
            }
            MasteryDifficulty.HARD -> {
                val ticket = listOf(16, 20, 24, 40, 48, 50, 60, 80).random(rng)
                val rate = listOf(4, 5, 8, 10).random(rng)
                val fee = listOf(1, 2, 3).random(rng)
                val totalFees = ticket * rate / 100 + fee
                val total = ticket + totalFees
                val venue = listOf("concert", "game", "play", "festival").random(rng)
                val prompt = "A \$$ticket $venue ticket has a $rate% service fee plus a \$$fee handling fee. What is the total charged, in dollars?"
                numericProblem(
                    id, standard, subSkill, difficulty, kind, prompt, "ticket + 5% + $fee", total.toString(),
                    hint = "Compute the percent of the ticket, add the fixed fee, then add both to the ticket.",
                    steps = listOf("Service fee = 0.05 × $ticket = ${ticket * rate / 100}.", "Fees = ${ticket * rate / 100} + $fee = $totalFees.", "Total = $ticket + $totalFees = $total."),
                    tagged = listOf(
                        TaggedChoice((ticket + ticket * rate / 100).toString(), "forgot_to_scale", "That omits the \$$fee handling fee."),
                        TaggedChoice((ticket * rate / 100 + fee).toString(), "percent_of_wrong_base", "That is only the fees, not the total charged.")
                    )
                )
            }
        }
    }

    private fun choiceProblem(
        id: String,
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        prompt: String,
        formula: String,
        correct: String,
        hint: String,
        steps: List<String>,
        choices: List<TaggedChoice>,
        rng: Random
    ): MathProblem {
        val shuffled = choices.shuffled(rng)
        return MathProblem(
            id = id,
            tier = standard.tier,
            topicTag = "[${standard.code}] ${subSkill.title}",
            prompt = prompt,
            formulaDisplay = formula,
            inputType = ProblemInputType.CHOICE,
            options = shuffled.map { it.answer },
            correctAnswer = correct,
            acceptedAliases = emptyList(),
            hint = if (kind.hintsAllowed) hint else "",
            solutionSteps = steps,
            complexity = difficulty.complexity,
            masteryMeta = MasteryProblemMeta(
                standardCode = standard.code,
                subSkillId = subSkill.id,
                difficulty = difficulty,
                itemKind = kind,
                hintsAllowed = kind.hintsAllowed,
                taggedChoices = shuffled,
                skillTitle = subSkill.title,
                stepLabel = MasteryTargetedProblems.defaultStepLabel(kind, difficulty)
            )
        )
    }

    private fun numericProblem(
        id: String,
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        prompt: String,
        formula: String,
        correct: String,
        hint: String,
        steps: List<String>,
        aliases: List<String> = emptyList(),
        tagged: List<TaggedChoice> = emptyList()
    ): MathProblem = MathProblem(
        id = id,
        tier = standard.tier,
        topicTag = "[${standard.code}] ${subSkill.title}",
        prompt = prompt,
        formulaDisplay = formula,
        inputType = ProblemInputType.NUMERIC,
        options = emptyList(),
        correctAnswer = correct,
        acceptedAliases = aliases,
        hint = if (kind.hintsAllowed) hint else "",
        solutionSteps = steps,
        complexity = difficulty.complexity,
        masteryMeta = MasteryProblemMeta(
            standardCode = standard.code,
            subSkillId = subSkill.id,
            difficulty = difficulty,
            itemKind = kind,
            hintsAllowed = kind.hintsAllowed,
            taggedChoices = tagged,
            skillTitle = subSkill.title,
            stepLabel = MasteryTargetedProblems.defaultStepLabel(kind, difficulty)
        )
    )

    private val MasteryItemKind.hintsAllowed: Boolean
        get() = this == MasteryItemKind.GUIDED || this == MasteryItemKind.PRACTICE

    private val MasteryDifficulty.complexity: ProblemComplexity
        get() = when (this) {
            MasteryDifficulty.BASIC -> ProblemComplexity.STANDARD
            MasteryDifficulty.MEDIUM -> ProblemComplexity.MULTI_STEP
            MasteryDifficulty.HARD -> ProblemComplexity.SYNTHESIS
        }

    private fun Random.int(min: Int, max: Int): Int = nextInt(min, max + 1)

    private fun Random.distinctInt(min: Int, max: Int, banned: Int): Int {
        require(max > min)
        var value: Int
        do {
            value = int(min, max)
        } while (value == banned)
        return value
    }

    private fun gcd(a: Int, b: Int): Int {
        var x = abs(a)
        var y = abs(b)
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return x.coerceAtLeast(1)
    }

    /** Exact value: a terminating decimal when possible, otherwise a reduced fraction (never 2.6667). */
    private fun exact(num: Int, den: Int): String {
        val g = gcd(num, den)
        var d = den / g
        val n = num / g
        var r = d
        while (r % 2 == 0) r /= 2
        while (r % 5 == 0) r /= 5
        return if (r == 1) trimNumber(n.toDouble() / d) else "$n/$d"
    }

    private fun fractionString(num: Int, den: Int): String {
        val g = gcd(num, den)
        val n = num / g
        val d = den / g
        return if (d == 1) n.toString() else "$n/$d"
    }

    private fun trimNumber(value: Double, decimals: Int = 4): String {
        val factor = Math.pow(10.0, decimals.toDouble())
        val rounded = (value * factor).roundToInt() / factor
        return if (abs(rounded - rounded.roundToInt()) < 1e-9) {
            rounded.roundToInt().toString()
        } else {
            rounded.toString().trimEnd('0').trimEnd('.')
        }
    }
}
