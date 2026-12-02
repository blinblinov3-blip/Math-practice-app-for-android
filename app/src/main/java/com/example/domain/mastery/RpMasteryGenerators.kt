package com.example.domain.mastery

import com.example.domain.math.PreSubmitCopy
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
        // Standards from an installed (non-built-in) grade pack use that pack's own generators.
        com.example.domain.packs.GradePacks.registry.packForStandard(standard.code)?.takeIf { !it.builtIn }
            ?.let { return it.generate(standard, subSkill, difficulty, kind, rng, id) }
        // A standard's mixed check on its anchor sub-skill is an understanding (conceptual) item,
        // so MASTERED always requires at least one "why / is this allowed" question.
        if (kind == MasteryItemKind.MIXED_CHECK && ConceptualGenerators.isAnchor(standard, subSkill)) {
            ConceptualGenerators.generate(standard, difficulty, kind, rng, id)?.let { return GeneratorGuards.sanitize(it) }
        }
        return GeneratorGuards.sanitize(generateProcedural(standard, subSkill, difficulty, kind, rng, id))
    }

    /** A procedural ("can you do it") item for any sub-skill in any grade's catalog. */
    fun generateProcedural(
        standard: MasteryStandard,
        subSkill: MasterySubSkill,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String
    ): MathProblem {
        com.example.domain.packs.GradePacks.registry.packForStandard(standard.code)?.takeIf { !it.builtIn }
            ?.let { return it.generateRaw(standard, subSkill, difficulty, kind, rng, id) }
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
        val scaleRange = when (difficulty) {
            MasteryDifficulty.BASIC -> 2..4
            MasteryDifficulty.MEDIUM -> 3..6
            MasteryDifficulty.HARD -> 5..9
        }
        // Keep the three distractors (b + k, a·k, b·k − 1) distinct from each other and from b·k.
        val scale = scaleRange.filter { k -> setOf(b * k, b + k, a * k, b * k - 1).size == 4 }
            .ifEmpty { listOf(scaleRange.last) }.random(rng)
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
        val factor = when (difficulty) {
            MasteryDifficulty.BASIC -> 3
            MasteryDifficulty.MEDIUM -> 5
            MasteryDifficulty.HARD -> 7
        }
        // Every distractor (lawns + factor, laterHours ÷ lawns, lawns) must differ from the answer and each other.
        val hours = listOf(3, 4, 6, 7).filter { h ->
            setOf((lawns * factor).toString(), (lawns + factor).toString(), exact(h * factor, lawns), lawns.toString()).size == 4
        }.random(rng)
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
                val ans = w * percent / 100.0
                w != percent && (w - percent).toDouble() != ans
            }.random(rng)
            val part = MasteryNumberFormat.exact(whole * percent, 100) // exact: 25% of 50 is 12.5, not 12
            val prompt = "$percent% of $whole is what number? (Remember that $percent% means $percent/100.)"
            return numericProblem(
                id, standard, subSkill, difficulty, kind, prompt, "$percent/100 × $whole", part,
                hint = "$percent% means $percent/100 times the quantity.",
                steps = listOf("$percent% = $percent/100.", "($percent/100) × $whole = $part."),
                tagged = listOf(
                    TaggedChoice((whole - percent).toString(), "raw_percent_as_amount", "A percent is a rate per 100, not a number you subtract from the whole."),
                    TaggedChoice(((percent / 100.0) * percent).roundToInt().toString(), "percent_of_wrong_base", "Take $percent% of $whole, not of $percent.")
                )
            )
        } else {
            // Choose wholes for which the part is a whole number, so "what whole number" is exactly right.
            val whole = listOf(20, 30, 40, 50, 80, 120).filter { w -> (w * percent) % 100 == 0 }.random(rng)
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
        val den1 = listOf(2, 3, 4, 5, 6).filter { it != num1 && gcd(num1, it) == 1 }.random(rng)
        val num2 = 1
        val den2 = when (difficulty) {
            MasteryDifficulty.BASIC -> listOf(2, 3, 4).filter { num1 * it != den1 }.random(rng)
            MasteryDifficulty.MEDIUM -> listOf(3, 4, 5).filter { num1 * it != den1 }.random(rng)
            MasteryDifficulty.HARD -> listOf(4, 5, 6, 8).filter { num1 * it != den1 }.random(rng)
        }
        val actor = listOf("walker", "runner", "cyclist", "hiker", "courier").random(rng)
        val prompt = "A $actor covers $num1/$den1 mile in $num2/$den2 hour. What is the unit rate in miles per hour?"
        val correct = exact(num1 * den2, den1 * num2)
        return numericProblem(
            id, standard, subSkill, difficulty, kind, prompt, "($num1/$den1) ÷ ($num2/$den2)", correct,
            aliases = listOf(fractionString(num1 * den2, den1 * num2)),
            hint = "Divide the distance fraction by the time fraction: multiply by the reciprocal.",
            steps = listOf(
                "($num1/$den1) ÷ ($num2/$den2) = ($num1/$den1) × ($den2/$num2).",
                "That product is $correct miles per hour."
            ),
            tagged = listOf(
                TaggedChoice(exact(num2 * den1, den2 * num1), "unit_rate_inverted", "That is hours per mile, the reciprocal of miles per hour."),
                TaggedChoice(exact(num1 * num2, den1 * den2), "forgot_to_scale", "Multiply by the reciprocal of the time; do not multiply the two fractions as if they were a product of amounts.")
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
        val galDen = listOf(2, 3, 4, 5, 6).filter { it != galNum && gcd(galNum, it) == 1 }.random(rng)
        val minDen = when (difficulty) {
            MasteryDifficulty.BASIC -> listOf(2, 3, 4).filter { galNum * it != galDen }.random(rng)
            MasteryDifficulty.MEDIUM -> listOf(3, 4, 5).filter { galNum * it != galDen }.random(rng)
            MasteryDifficulty.HARD -> listOf(4, 5, 6).filter { galNum * it != galDen }.random(rng)
        }
        val tool = listOf("hose", "pump", "tap", "spigot").random(rng)
        val prompt = "A $tool fills $galNum/$galDen gallon in 1/$minDen minute. How many gallons per minute is that?"
        val correct = exact(galNum * minDen, galDen)
        return numericProblem(
            id, standard, subSkill, difficulty, kind, prompt, "($galNum/$galDen) ÷ (1/$minDen)", correct,
            aliases = listOf(fractionString(galNum * minDen, galDen)),
            hint = "Divide the gallons by the time, keeping the unlike units in the rate.",
            steps = listOf("($galNum/$galDen) × $minDen = $correct gallons per minute."),
            tagged = listOf(
                TaggedChoice(exact(galDen, galNum * minDen), "unit_rate_inverted", "That is minutes per gallon, not gallons per minute."),
                TaggedChoice(exact(galNum, galDen * minDen), "forgot_to_scale", "You need to divide by 1/$minDen, which is the same as multiplying by $minDen.")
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
        val roomDen = listOf(2, 3, 4, 5, 6).filter { it != roomNum && gcd(roomNum, it) == 1 }.random(rng)
        val drawDen = when (difficulty) {
            MasteryDifficulty.BASIC -> listOf(2, 3, 4).filter { roomNum * it != roomDen && roomDen * roomDen != it * roomNum * roomNum }.random(rng)
            MasteryDifficulty.MEDIUM -> listOf(3, 4, 5).filter { roomNum * it != roomDen && roomDen * roomDen != it * roomNum * roomNum }.random(rng)
            MasteryDifficulty.HARD -> listOf(5, 6, 8).filter { roomNum * it != roomDen && roomDen * roomDen != it * roomNum * roomNum }.random(rng)
        }
        val place = listOf("room", "hallway", "patio", "stage").random(rng)
        val prompt = "On a scale drawing, 1/$drawDen inch represents $roomNum/$roomDen foot in a $place. How many feet in the $place does 1 inch on the drawing represent?"
        val correct = exact(roomNum * drawDen, roomDen)
        return numericProblem(
            id, standard, subSkill, difficulty, kind, prompt, "($roomNum/$roomDen) ÷ (1/$drawDen)", correct,
            aliases = listOf(fractionString(roomNum * drawDen, roomDen)),
            hint = "The unit rate is room feet per 1 drawing inch.",
            steps = listOf("Divide $roomNum/$roomDen foot by 1/$drawDen inch.", "The scale is $correct feet per inch."),
            tagged = listOf(
                TaggedChoice(exact(roomDen, drawDen * roomNum), "unit_rate_inverted", "That is drawing inches per room foot, the reciprocal scale."),
                TaggedChoice(exact(roomNum, roomDen), "forgot_to_scale", "That is the room length shown by 1/$drawDen inch, not by a full inch.")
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
            MasteryDifficulty.BASIC -> rng.int(3, 8) // r = 2 with x = 2 would make y − x equal r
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
                TaggedChoice(exact(x, y), "unit_rate_inverted", "x/y is the reciprocal of the constant of proportionality."),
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
        val x = if (difficulty == MasteryDifficulty.BASIC) 1 else (2..5).filter { it != r }.random(rng)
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
                if (x == 1) {
                    TaggedChoice("0", "used_origin", "(0, 0) only shows the line starts at zero; the unit rate is the y-value at x = 1.")
                } else {
                    TaggedChoice(y.toString(), "forgot_to_scale", "($x, $y) is a later point; divide y by x to find r.")
                },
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
        // No $100 base: there p% is exactly $p, so the "percent as dollars" distractor would equal the answer.
        val base = listOf(40, 50, 80, 120).random(rng)
        return when (difficulty) {
            MasteryDifficulty.BASIC -> {
                val tax = listOf(5, 6, 8, 10).random(rng)
                val amount = base * tax / 100.0
                val prompt = "A \$$base item has a $tax% sales tax. How many dollars is the tax?"
                numericProblem(
                    id, standard, subSkill, difficulty, kind, prompt, "$tax% of $base", money(amount),
                    aliases = moneyAliases(amount),
                    hint = "Take the tax percent of the pre-tax price.",
                    steps = listOf("($tax/100) × $base = ${money(amount)}."),
                    tagged = listOf(
                        TaggedChoice(tax.toString(), "raw_percent_as_amount", "The number $tax is the percent, not the tax in dollars."),
                        TaggedChoice(money(base - amount), "percent_of_wrong_base", "That is a markdown-style remainder, not the tax amount.")
                    )
                )
            }
            MasteryDifficulty.MEDIUM -> {
                val markdown = listOf(10, 20, 25).random(rng)
                val discount = base * markdown / 100.0
                val sale = base - discount
                val prompt = "A jacket priced at \$$base is marked down $markdown%. What is the sale price in dollars?"
                numericProblem(
                    id, standard, subSkill, difficulty, kind, prompt, "$base × (1 − $markdown/100)", money(sale),
                    aliases = moneyAliases(sale),
                    hint = "A markdown is a percent of the original price, then subtracted from that original price.",
                    steps = listOf("Discount = ($markdown/100) × $base = ${money(discount)}.", "Sale price = $base − ${money(discount)} = ${money(sale)}."),
                    tagged = listOf(
                        TaggedChoice(money(discount), "forgot_to_scale", "That is only the discount, not the resulting sale price."),
                        TaggedChoice((base - markdown).toString(), "raw_percent_as_amount", "Subtracting $markdown dollars treats the percent as a raw amount.")
                    )
                )
            }
            MasteryDifficulty.HARD -> {
                val markup = listOf(20, 25, 50).random(rng)
                val tax = listOf(5, 8, 10).random(rng)
                val marked = base * (100 + markup) / 100.0
                val total = marked * (100 + tax) / 100.0
                val prompt = "A shop marks up a \$$base cost by $markup%, then adds $tax% tax on the marked-up price. What is the final price in dollars? Round to the nearest cent if needed."
                numericProblem(
                    id, standard, subSkill, difficulty, kind, prompt, "markup, then tax on the new price", money(total),
                    aliases = moneyAliases(total),
                    hint = "Apply the markup first; then take the tax percent of the new price, not of the original cost.",
                    steps = listOf(
                        "Marked-up price = $base × ${trimNumber(1 + markup / 100.0)} = ${money(marked)}.",
                        "Tax = ${trimNumber(tax / 100.0)} × ${money(marked)} = ${money(marked * tax / 100.0)}.",
                        "Final price = ${money(total)}."
                    ),
                    tagged = listOf(
                        TaggedChoice(money(base * (100 + tax) / 100.0), "percent_of_wrong_base", "That takes the tax of the original cost and skips the markup."),
                        TaggedChoice(money(marked), "forgot_to_scale", "That is the marked-up price before tax."),
                        TaggedChoice(money(base * (100 + markup + tax) / 100.0), "added_percents", "Adding the two percents ignores that the tax is taken of the larger, marked-up price.")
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
        val original = listOf(20, 40, 60, 80, 120, 160).random(rng)
        val p = when (difficulty) {
            MasteryDifficulty.BASIC -> listOf(10, 25, 50).random(rng)
            MasteryDifficulty.MEDIUM -> listOf(15, 20, 30).random(rng)
            MasteryDifficulty.HARD -> listOf(5, 15, 35).random(rng)
        }
        val increase = difficulty == MasteryDifficulty.BASIC || rng.nextBoolean()
        val change = original * p / 100.0
        val newAmt = if (increase) original + change else original - change
        val word = if (increase) "increase" else "decrease"
        if (difficulty == MasteryDifficulty.HARD && rng.nextBoolean()) {
            val factor = if (increase) 1 + p / 100.0 else 1 - p / 100.0
            val wrongFactor = if (increase) 1 - p / 100.0 else 1 + p / 100.0
            val prompt = "A quantity is now ${trimNumber(newAmt)} after a $p% $word. What was the original amount?"
            return numericProblem(
                id, standard, subSkill, difficulty, kind, prompt, "${trimNumber(newAmt)} ÷ ${trimNumber(factor)}", original.toString(),
                hint = "Divide the new amount by (1 ± p/100), using the original as the base of the percent.",
                steps = listOf("Let the original be x.", "x × ${trimNumber(factor)} = ${trimNumber(newAmt)}.", "x = $original."),
                tagged = listOf(
                    TaggedChoice(trimNumber(newAmt / wrongFactor, 2), "percent_of_wrong_base", "Use 1 + p/100 for an increase and 1 − p/100 for a decrease, and divide the new amount by that factor."),
                    TaggedChoice(trimNumber(if (increase) newAmt - newAmt * p / 100.0 else newAmt + newAmt * p / 100.0, 2), "percent_of_new_amount", "The percent was taken of the original, not of the new amount, so undoing it is not the same percent of the new amount.")
                )
            )
        }
        val prompt = "A quantity of $original ${if (increase) "increases" else "decreases"} by $p%. What is the new amount?"
        return numericProblem(
            id, standard, subSkill, difficulty, kind, prompt, "$original × ${trimNumber(if (increase) 1 + p / 100.0 else 1 - p / 100.0)}", trimNumber(newAmt),
            hint = "Multiply by (1 + p/100) for an increase or (1 − p/100) for a decrease.",
            steps = listOf("Change = ($p/100) × $original = ${trimNumber(change)}.", "New amount = ${trimNumber(newAmt)}."),
            tagged = listOf(
                TaggedChoice(trimNumber(change), "forgot_to_scale", "That is only the change, not the new amount."),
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
                val prompt = "A \$$bill bill receives a $tip% tip. How many dollars is the tip?"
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
                val trueVal = listOf(20, 25, 40, 50, 80).random(rng)
                val error = when (difficulty) {
                    MasteryDifficulty.BASIC -> listOf(2, 4, 5).random(rng)
                    else -> listOf(3, 6, 8).random(rng)
                }.let { if (it * 100 == it * trueVal) it + 1 else it } // avoid percent == raw error (true value 100)
                val percentError = error * 100.0 / trueVal
                val measured = trueVal + if (rng.nextBoolean()) error else -error
                val prompt = "The accepted value is $trueVal and a measurement is $measured. What is the percent error?"
                numericProblem(
                    id, standard, subSkill, difficulty, kind, prompt, "|error| / accepted × 100", trimNumber(percentError, 2),
                    aliases = listOf("${trimNumber(percentError, 2)}%"),
                    hint = "Percent error is the absolute error divided by the accepted value, times 100.",
                    steps = listOf("Absolute error = |$measured − $trueVal| = $error.", "Percent error = ($error / $trueVal) × 100 = ${trimNumber(percentError, 2)}%."),
                    tagged = listOf(
                        TaggedChoice(trimNumber(error * 100.0 / measured, 2), "percent_of_wrong_base", "Divide by the accepted value $trueVal, not by the measurement $measured."),
                        TaggedChoice(error.toString(), "raw_percent_as_amount", "That is the raw error, not the percent error.")
                    )
                )
            }
            MasteryDifficulty.HARD -> {
                val ticket = listOf(16, 20, 24, 40, 48, 50, 60, 80).random(rng)
                val rate = listOf(4, 5, 8, 10).random(rng)
                val fee = listOf(1, 2, 3).random(rng)
                val service = ticket * rate / 100.0
                val totalFees = service + fee
                val total = ticket + totalFees
                val venue = listOf("concert", "game", "play", "festival").random(rng)
                val prompt = "A \$$ticket $venue ticket has a $rate% service fee plus a \$$fee handling fee. What is the total charged, in dollars?"
                numericProblem(
                    id, standard, subSkill, difficulty, kind, prompt, "ticket + $rate% + $fee", money(total),
                    aliases = moneyAliases(total),
                    hint = "Compute the percent of the ticket, add the fixed fee, then add both to the ticket.",
                    steps = listOf("Service fee = ${trimNumber(rate / 100.0)} × $ticket = ${money(service)}.", "Fees = ${money(service)} + $fee = ${money(totalFees)}.", "Total = $ticket + ${money(totalFees)} = ${money(total)}."),
                    tagged = listOf(
                        TaggedChoice(money(ticket + service), "forgot_to_scale", "That omits the \$$fee handling fee."),
                        TaggedChoice(money(totalFees), "percent_of_wrong_base", "That is only the fees, not the total charged.")
                    )
                )
            }
        }
    }

    /** Dollar amount rounded to cents, without trailing zeros ("2.4", "54"). */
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
    ): MathProblem = PreSubmitCopy.sanitized(MathProblem(
        id = id,
        tier = standard.tier,
        topicTag = "[${standard.code}] ${subSkill.title}",
        prompt = GeneratorGuards.promptWithAnswerFormat(prompt, correct),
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
    ))

    private fun Random.int(min: Int, max: Int): Int = nextInt(min, max + 1)

    private fun Random.distinctInt(min: Int, max: Int, banned: Int): Int {
        require(max > min)
        var value: Int
        do {
            value = int(min, max)
        } while (value == banned)
        return value
    }

    private fun gcd(a: Int, b: Int): Int = MasteryNumberFormat.gcd(a, b)

    /** Exact value: a terminating decimal when possible, otherwise a reduced fraction (never 2.6667). */
    private fun exact(num: Int, den: Int): String = MasteryNumberFormat.exact(num, den)

    private fun fractionString(num: Int, den: Int): String = MasteryNumberFormat.fraction(num, den)

    private fun trimNumber(value: Double, decimals: Int = 4): String = MasteryNumberFormat.trimNumber(value, decimals)

    /** Dollar amount rounded to cents, without trailing zeros ("2.4", "54"). */
    private fun money(value: Double): String =
        java.math.BigDecimal(java.lang.Double.toString(value)).setScale(2, java.math.RoundingMode.HALF_UP)
            .stripTrailingZeros().toPlainString()

    private fun moneyAliases(value: Double): List<String> =
        listOf(String.format(java.util.Locale.US, "%.2f", value), "\$" + money(value), "\$" + String.format(java.util.Locale.US, "%.2f", value))
}
