package com.example.domain.mastery

import com.example.domain.model.MathProblem
import com.example.domain.model.ProblemInputType
import kotlin.random.Random

/** The kinds of understanding question, so a unit tests more than "can you run the steps". */
enum class ConceptType(val label: String) {
    WHY("Why it works"),
    VALID_STEP("Which step is valid"),
    PROPERTY("Which property"),
    ALLOWED_MOVE("Is this move allowed?"),
    SPOT_ERROR("Spot the error"),
    TRANSFER("New situation"),
    ALWAYS_SOMETIMES_NEVER("Always, sometimes, never")
}

/**
 * Conceptual ("do you understand why?") items for each standard. Every item is multiple choice and
 * every wrong option carries a misconception tag explaining the faulty idea behind it.
 *
 * Conceptual items are attached to a standard's anchor sub-skill (its first sub-skill without
 * cross-standard requirements): the anchor's mixed check is a conceptual item, so a standard
 * cannot reach MASTERED without passing at least one understanding question.
 */
object ConceptualGenerators {

    private data class Wrong(val text: String, val tag: String, val why: String)

    private class Item(
        val type: ConceptType,
        val prompt: String,
        val correct: String,
        val why: String,
        val wrong: List<Wrong>
    )

    private class Ctx(val d: MasteryDifficulty, val rng: Random) {
        fun n(basic: IntRange, medium: IntRange, hard: IntRange): Int = when (d) {
            MasteryDifficulty.BASIC -> basic
            MasteryDifficulty.MEDIUM -> medium
            MasteryDifficulty.HARD -> hard
        }.let { it.first + rng.nextInt(it.last - it.first + 1) }

        fun <T> pick(vararg options: T): T = options[rng.nextInt(options.size)]
        fun <T> pick(options: List<T>): T = options[rng.nextInt(options.size)]
    }

    private enum class Asn(val text: String) {
        ALWAYS("Always true"), SOMETIMES("Sometimes true"), NEVER("Never true")
    }

    /** Always / sometimes / never item; [tempting] names the misconception behind a wrong pick. */
    private fun asn(statement: String, answer: Asn, why: String, tempting: String): Item {
        val wrong = Asn.entries.filter { it != answer }.map { option ->
            Wrong(option.text, tempting, "Not ${option.text.lowercase()}: $why")
        }
        return Item(ConceptType.ALWAYS_SOMETIMES_NEVER, "Always, sometimes, or never true? “$statement”", answer.text, why, wrong)
    }

    private fun gcd(a: Int, b: Int): Int = MasteryNumberFormat.gcd(a, b)

    private val templates: Map<String, List<(Ctx) -> Item>> = mapOf(
        "6.RP.A.1" to listOf(
            { c ->
                val a = c.n(2..4, 3..6, 4..9); val b = c.n(5..7, 7..10, 10..13); val k = c.n(2..3, 2..4, 3..6)
                Item(ConceptType.WHY, "Why is the ratio ${a * k}:${b * k} equivalent to $a:$b?",
                    "Both terms were divided by the same number, $k, so the multiplicative relationship stays the same",
                    "Equivalent ratios come from multiplying or dividing both terms by the same nonzero number.",
                    listOf(
                        Wrong("The same amount was subtracted from both terms", "additive_not_multiplicative", "Subtracting the same amount changes the comparison; ${a * k - 1}:${b * k - 1} is not equivalent."),
                        Wrong("Both ratios use whole numbers", "surface_feature", "Using whole numbers says nothing about whether two ratios compare quantities the same way.")
                    ))
            },
            { c ->
                val r = c.n(2..4, 3..7, 5..11); val b = c.n(3..5, 4..8, 6..12)
                Item(ConceptType.SPOT_ERROR, "A bag has $r red and $b blue marbles. Mia says the ratio of red marbles to all marbles is $r:$b. What is wrong?",
                    "Red to all marbles compares a part to the whole, so it is $r:${r + b}",
                    "$r:$b compares part to part; the whole is $r + $b = ${r + b}.",
                    listOf(
                        Wrong("Nothing is wrong", "part_whole_confusion", "$r:$b compares red to blue, a part to another part, not red to all marbles."),
                        Wrong("It should be $b:$r", "order_reversed", "Reversing the order still compares part to part.")
                    ))
            },
            { c ->
                val a = c.n(2..3, 2..5, 3..7); val b = a + c.n(1..3, 1..4, 2..6)
                asn("If the ratio of cats to dogs at a shelter is $a:$b, the shelter has exactly $a cats.", Asn.SOMETIMES,
                    "a ratio describes a relationship, not counts; $a:$b also fits ${2 * a} cats and ${2 * b} dogs.", "ratio_is_count")
            }
        ),
        "6.RP.A.2" to listOf(
            { c ->
                val p = c.n(2..4, 3..6, 4..9); val unit = c.n(2..4, 3..6, 4..8); val cups = p * unit
                Item(ConceptType.WHY, "A recipe uses $cups cups of flour for $p pizzas. Why is $cups ÷ $p = $unit the unit rate?",
                    "It is the amount of flour for exactly 1 pizza, found by dividing both quantities by $p",
                    "A unit rate tells how much of one quantity goes with 1 of the other.",
                    listOf(
                        Wrong("You always divide the bigger number by the smaller one", "bigger_by_smaller", "Which quantity you divide by depends on what you want per 1, not on size."),
                        Wrong("It is the total flour for all the pizzas", "rate_vs_total", "$cups cups is the total; the unit rate is per pizza.")
                    ))
            },
            { c ->
                val h = c.n(2..4, 3..5, 4..8); val mph = c.n(10..20, 20..40, 40..60); val miles = h * mph
                val inv = MasteryNumberFormat.fraction(h, miles)
                Item(ConceptType.TRANSFER, "Juan drives $miles miles in $h hours and computes $h ÷ $miles = $inv. What does $inv measure?",
                    "Hours per mile", "Dividing hours by miles gives hours for each 1 mile; miles per hour is $miles ÷ $h = $mph.",
                    listOf(
                        Wrong("Miles per hour", "unit_rate_inverted", "Miles per hour is $miles ÷ $h; $h ÷ $miles is the reciprocal rate."),
                        Wrong("The total distance", "rate_vs_total", "The total distance is $miles miles.")
                    ))
            },
            { c ->
                val a = c.n(2..5, 3..8, 6..12); val b = c.n(2..5, 3..8, 6..12) + 1
                asn("Two ratios that have the same unit rate (like $a:$b and ${2 * a}:${2 * b}) are equivalent.", Asn.ALWAYS,
                    "equal unit rates mean both ratios scale to the same amount per 1, which is what equivalent means.", "unit_rate_unrelated_to_ratio")
            }
        ),
        "6.RP.A.3" to listOf(
            { c ->
                val a = c.n(2..3, 2..4, 3..6); val k = c.n(2..3, 3..4, 3..5); val add = c.n(1..3, 2..4, 3..6)
                Item(ConceptType.ALLOWED_MOVE, "A ratio table starts with $a cups juice : ${a * k} cups water. Sam adds $add to both to get ${a + add} : ${a * k + add}. Is that move allowed?",
                    "No: equivalent ratios come from multiplying or dividing both values by the same number, not adding",
                    "${a + add} : ${a * k + add} has a different water-per-juice rate than 1 : $k.",
                    listOf(
                        Wrong("Yes: doing the same thing to both numbers always keeps the ratio", "additive_not_multiplicative", "Only multiplying or dividing both values keeps the ratio; adding changes it."),
                        Wrong("Yes, as long as the new numbers are whole numbers", "surface_feature", "Being whole numbers does not make ratios equivalent.")
                    ))
            },
            { c ->
                val p = c.pick(10, 20, 25, 40, 60, 75)
                Item(ConceptType.WHY, "Why is $p% of a number the same as $p/100 of it?",
                    "Percent means “per 100”, so $p% is a rate of $p for every 100",
                    "Percent is a rate per 100.",
                    listOf(
                        Wrong("Because percent means divide by $p", "percent_divide_by_p", "Dividing by $p is not what percent means; $p% is $p out of 100."),
                        Wrong("Because you add $p to the number", "raw_percent_as_amount", "A percent is a rate, not an amount to add.")
                    ))
            },
            { c ->
                val pair = c.pick(listOf("feet" to "inches", "meters" to "centimeters", "yards" to "feet", "hours" to "minutes"))
                val amount = c.n(2..5, 4..12, 9..30)
                asn("When $amount ${pair.first} is converted to ${pair.second}, the number gets larger.", Asn.ALWAYS,
                    "${pair.second} are smaller units, so it takes more of them to measure the same amount.", "unit_size_vs_count")
            }
        ),
        "6.NS.A.1" to listOf(
            { c ->
                val a = c.n(1..2, 2..4, 3..7); val b = c.n(3..4, 5..7, 8..11); val d = c.n(2..3, 3..5, 4..9)
                Item(ConceptType.WHY, "Why does $a/$b ÷ 1/$d give the same answer as $a/$b × $d?",
                    "Dividing asks how many 1/$d are in $a/$b, and each whole holds $d of them, so multiply by $d",
                    "Dividing by a fraction is the same as multiplying by its reciprocal because of how many fraction pieces fit.",
                    listOf(
                        Wrong("Division and multiplication are the same operation", "op_confusion", "They are inverse operations, not the same one."),
                        Wrong("Because you may flip either fraction", "flip_wrong_fraction", "Only the divisor is flipped; flipping $a/$b changes the answer.")
                    ))
            },
            { c ->
                val a = c.n(1..2, 2..4, 3..5); val b = a + c.n(1..3, 2..4, 3..6); val cc = c.n(1..2, 1..3, 2..4); val d = cc + c.n(1..3, 2..4, 3..5)
                Item(ConceptType.SPOT_ERROR, "Lee computes $a/$b ÷ $cc/$d as $b/$a × $cc/$d. What went wrong?",
                    "Lee flipped the first fraction instead of the divisor $cc/$d",
                    "To divide, multiply the first fraction by the reciprocal of the divisor: $a/$b × $d/$cc.",
                    listOf(
                        Wrong("Nothing: either fraction can be flipped", "flip_wrong_fraction", "Flipping the first fraction gives a different, wrong answer."),
                        Wrong("Lee should have flipped both fractions", "flip_both", "Flipping both does not undo dividing by $cc/$d.")
                    ))
            },
            { c ->
                val w = c.n(2..5, 4..9, 7..15); val d = c.n(2..4, 3..6, 5..9)
                asn("Dividing a whole number like $w by a fraction between 0 and 1 (like 1/$d) gives an answer bigger than $w.", Asn.ALWAYS,
                    "a piece smaller than 1 fits into each whole more than once, so the count of pieces grows.", "division_makes_smaller")
            }
        ),
        "6.NS.B.2" to listOf(
            { c ->
                val d = c.n(3..5, 6..9, 12..25); val q = c.n(11..30, 31..90, 91..300); val r = 1 + c.rng.nextInt(d - 1)
                val n = d * q + r
                Item(ConceptType.SPOT_ERROR, "A student writes $n ÷ $d = ${q - 1} R ${r + d}. What is wrong?",
                    "The remainder ${r + d} is not less than $d, so one more group of $d fits",
                    "A remainder must be smaller than the divisor; the answer is $q R $r.",
                    listOf(
                        Wrong("Nothing: ${q - 1} × $d + ${r + d} = $n", "remainder_any_size", "The check works, but a remainder of ${r + d} still contains another $d."),
                        Wrong("The quotient should be ${q - 1} with no remainder", "drop_remainder", "${(q - 1) * d} is not $n, so a remainder is needed.")
                    ))
            },
            { c ->
                val d = c.n(3..5, 6..9, 11..19)
                Item(ConceptType.WHY, "In long division by $d, why do you bring down the next digit after subtracting?",
                    "The leftover amount is regrouped with the next place value so it can still be shared into groups of $d",
                    "Each step trades leftover hundreds for tens, tens for ones, and so on.",
                    listOf(
                        Wrong("To make the number bigger so the answer is larger", "procedure_without_meaning", "Bringing down a digit does not change the dividend; it regroups what is left."),
                        Wrong("Because the remainder is thrown away", "drop_remainder", "The remainder is kept and combined with the next digit.")
                    ))
            },
            { c ->
                val d = c.n(3..6, 6..12, 12..25)
                asn("When dividing by $d, the remainder can be $d or more.", Asn.NEVER,
                    "if $d or more were left, another full group of $d would fit.", "remainder_any_size")
            }
        ),
        "6.NS.B.3" to listOf(
            { c ->
                val a = c.n(2..9, 11..40, 41..99); val t = c.n(1..9, 1..9, 1..9); val b = c.n(1..9, 1..9, 1..9); val h = c.n(11..99, 11..99, 11..99)
                Item(ConceptType.SPOT_ERROR, "To add $a.$t + $b.$h, a student lines up the last digits on the right. What is wrong?",
                    "Digits must be lined up by place value, which means lining up the decimal points",
                    "Tenths must be added to tenths and hundredths to hundredths.",
                    listOf(
                        Wrong("Nothing: always line up the right edge", "align_right_edge", "Lining up the right edge adds tenths to hundredths."),
                        Wrong("Decimals cannot be added", "decimal_fear", "Decimals add like whole numbers once places are lined up.")
                    ))
            },
            { c ->
                val a = c.n(2..4, 3..7, 6..9); val b = c.n(2..4, 3..7, 6..9)
                Item(ConceptType.WHY, "Why does 0.$a × 0.$b have two decimal places?",
                    "Tenths times tenths makes hundredths, because 1/10 × 1/10 = 1/100",
                    "Count decimal places because the place values multiply.",
                    listOf(
                        Wrong("Because you always keep one decimal place per number", "decimal_place_rule_only", "The rule is a shortcut for tenths × tenths = hundredths; it is not the reason."),
                        Wrong("It should only have one, like the numbers being multiplied", "decimal_place_shift", "0.$a × 0.$b is ${a * b}/100, which needs two places.")
                    ))
            },
            { c ->
                val x = c.n(2..9, 12..48, 51..96); val d = c.pick(2, 4, 5)
                Item(ConceptType.ALLOWED_MOVE, "To compute $x ÷ 0.$d, is it allowed to compute ${x * 10} ÷ $d instead?",
                    "Yes: multiplying the dividend and the divisor by 10 keeps the quotient the same",
                    "Scaling both numbers in a division by the same factor does not change how many times one fits in the other.",
                    listOf(
                        Wrong("No: that makes the answer 10 times too big", "decimal_place_shift", "Both numbers were multiplied by 10, so the effects cancel."),
                        Wrong("Yes, but you must divide the answer by 10 at the end", "undo_scaling", "No correction is needed because both numbers were scaled.")
                    ))
            }
        ),
        "6.NS.B.4" to listOf(
            { c ->
                val g = c.n(2..4, 3..6, 4..9); val p = c.n(2..4, 3..6, 5..9); var q = c.n(3..5, 4..8, 6..11)
                if (gcd(p, q) != 1 || p == q) q = p + 1
                Item(ConceptType.PROPERTY, "Which property justifies ${g * p} + ${g * q} = $g($p + $q)?",
                    "The distributive property", "Factoring out the common factor $g reverses distributing $g over the sum.",
                    listOf(
                        Wrong("The commutative property", "property_mixup", "Commutative only swaps order; it does not pull out a factor."),
                        Wrong("The associative property", "property_mixup", "Associative only regroups; it does not pull out a factor.")
                    ))
            },
            { c ->
                val a = c.n(6..20, 12..40, 30..99)
                asn("The greatest common factor of $a and another whole number is less than or equal to the smaller of the two numbers.", Asn.ALWAYS,
                    "a factor of a number can never be bigger than the number itself.", "gcf_lcm_confusion")
            },
            { c ->
                val g = c.n(2..4, 3..6, 4..8); val a = g * c.n(2..3, 3..5, 4..7); val b = g * c.n(4..5, 6..7, 8..11)
                Item(ConceptType.TRANSFER, "You pack $a apples and $b pears into identical bags with nothing left over, using as many bags as possible. Why use the GCF and not the LCM?",
                    "The number of bags must divide both counts, and you want the greatest such number",
                    "Splitting into equal groups needs a common factor; the most bags is the greatest common factor.",
                    listOf(
                        Wrong("The LCM is always the right tool for sharing problems", "gcf_lcm_confusion", "Multiples answer “when do they line up”, not “how to split evenly”."),
                        Wrong("Because the GCF is always the larger answer", "gcf_lcm_confusion", "The GCF is never larger than the LCM.")
                    ))
            }
        ),
        "6.NS.C.5" to listOf(
            { c ->
                val w = c.n(5..20, 20..80, 80..300)
                Item(ConceptType.TRANSFER, "A deposit of \$$w is written +$w. How should a withdrawal of \$$w be written?",
                    "−$w", "Opposite directions get opposite signs; 0 means no change.",
                    listOf(
                        Wrong("+$w", "ignore_direction", "A withdrawal is the opposite direction of a deposit."),
                        Wrong("0", "zero_means_nothing", "0 means no change in the balance.")
                    ))
            },
            { c ->
                val place = c.pick(listOf("elevation, where 0 is sea level", "temperature in °C, where 0 is the freezing point of water", "a bank balance, where 0 means you have nothing and owe nothing"))
                Item(ConceptType.WHY, "For $place, what does a negative value mean?",
                    "A value on the opposite side of the 0 reference point",
                    "0 is a chosen reference point; positive and negative describe opposite directions from it.",
                    listOf(
                        Wrong("There is nothing there", "zero_means_nothing", "Negative values are real amounts in the opposite direction."),
                        Wrong("A smaller positive amount", "negative_as_small", "Negative values are on the other side of 0, not near it.")
                    ))
            },
            { c ->
                val v = c.n(2..9, 10..50, 51..200)
                asn("The opposite of −$v is a positive number.", Asn.ALWAYS, "the opposite of a negative number is the same distance from 0 on the positive side.", "opposite_is_negative")
            }
        ),
        "6.NS.C.6" to listOf(
            { c ->
                val a = c.n(2..9, 3..15, 5..40)
                asn("−(−$a) = $a", Asn.ALWAYS, "the opposite of the opposite of a number is the number itself.", "double_negative")
            },
            { c ->
                val a = c.n(1..5, 2..8, 3..12); val b = c.n(1..5, 2..8, 3..12)
                Item(ConceptType.WHY, "Why are ($a, $b) and ($a, −$b) reflections of each other across the x-axis?",
                    "Only the sign of y changes, so the points are the same distance above and below the x-axis",
                    "Changing the sign of one coordinate reflects across the other axis.",
                    listOf(
                        Wrong("Because the x-coordinates are opposites", "axis_mixup", "The x-coordinates are the same; the y-coordinates are opposites."),
                        Wrong("They are reflections across the y-axis", "axis_mixup", "Changing y flips over the x-axis, not the y-axis.")
                    ))
            },
            { c ->
                val a = c.n(2..5, 3..9, 5..20); val b = a + c.n(1..4, 2..6, 3..10)
                Item(ConceptType.SPOT_ERROR, "A student says −$b is to the right of −$a on the number line because $b > $a. What is wrong?",
                    "−$b is farther from 0 on the negative side, so it is to the left of −$a",
                    "On the negative side, numbers farther from 0 are farther left.",
                    listOf(
                        Wrong("Nothing is wrong", "negative_order_like_positive", "Negatives get smaller as their distance from 0 grows."),
                        Wrong("They are at the same place", "ignore_sign", "Different numbers have different positions.")
                    ))
            }
        ),
        "6.NS.C.7" to listOf(
            { c ->
                val a = c.n(2..5, 3..9, 5..20); val b = a + c.n(1..4, 2..6, 3..10)
                Item(ConceptType.SPOT_ERROR, "Kai writes −$a < −$b because $a < $b. What is wrong?",
                    "For negatives, the one farther from 0 is smaller, so −$b < −$a",
                    "−$b is to the left of −$a on the number line.",
                    listOf(
                        Wrong("Nothing is wrong", "negative_order_like_positive", "Ordering negatives is reversed compared with their distances from 0."),
                        Wrong("They are equal because they are both negative", "ignore_sign", "−$a and −$b are different numbers.")
                    ))
            },
            { c ->
                val a = c.n(2..5, 3..9, 5..20); val b = a + c.n(1..4, 2..6, 3..10)
                asn("If one number is less than another, its absolute value is also less (try −$b and $a).", Asn.SOMETIMES,
                    "it holds for positives, but −$b < $a while |−$b| = $b is greater.", "abs_vs_order")
            },
            { c ->
                val d = c.n(5..30, 20..90, 90..400)
                Item(ConceptType.WHY, "An account balance of −\$$d means a debt. Why is the size of the debt |−$d| = $d dollars?",
                    "Absolute value is the distance from 0, which is the size of the debt regardless of direction",
                    "Absolute value measures size (distance from 0), not direction.",
                    listOf(
                        Wrong("Because absolute value makes a number bigger", "abs_makes_bigger", "Absolute value does not add anything; it drops the direction."),
                        Wrong("Because a debt of \$$d is more money than a balance of \$$d", "abs_vs_order", "Both are $d dollars from 0; one is owed and one is held.")
                    ))
            }
        ),
        "6.NS.C.8" to listOf(
            { c ->
                val a = c.n(1..5, 2..8, 4..15); val b = c.n(1..5, 2..8, 4..15); val y = c.n(1..5, -6..6, -12..12)
                Item(ConceptType.WHY, "Why is the distance from ($a, $y) to (−$b, $y) equal to $a + $b?",
                    "The points are on opposite sides of the y-axis, so you add their distances to the axis",
                    "Same y-coordinate means a horizontal segment; opposite signs mean the distances add.",
                    listOf(
                        Wrong("Distances are always found by adding coordinates", "add_coordinates_always", "If both points were on the same side you would subtract."),
                        Wrong("It should be $a − $b because one coordinate is negative", "subtract_signed", "Subtracting distances finds the gap only when the points are on the same side.")
                    ))
            },
            { c ->
                val x = c.n(-5..5, -9..9, -20..20)
                asn("Two points with the same first coordinate (x = $x) lie on a vertical line.", Asn.ALWAYS,
                    "a fixed x-coordinate means the points differ only up and down.", "axis_mixup")
            },
            { c ->
                val x = c.n(1..5, -6..6, -15..15); val p = c.n(1..5, 2..8, 4..15); val q = c.n(1..5, 2..8, 4..15)
                Item(ConceptType.SPOT_ERROR, "Ana finds the distance from ($x, −$p) to ($x, $q) as ${if (q >= p) "$q − $p = ${q - p}" else "$p − $q = ${p - q}"}. What is wrong?",
                    "The points are on opposite sides of the x-axis, so the distance is $p + $q = ${p + q}",
                    "Distances from the axis add when the points are on opposite sides.",
                    listOf(
                        Wrong("Nothing is wrong", "subtract_signed", "Subtracting only works when both points are on the same side of the axis."),
                        Wrong("Matching x-coordinates mean the distance is |$x|", "axis_mixup", "Matching x-coordinates tell you the segment is vertical, not its length.")
                    ))
            }
        ),
        "6.EE.A.1" to listOf(
            { c ->
                val b = c.n(2..5, 3..7, 4..9); val e = c.n(3..3, 3..4, 3..5)
                Item(ConceptType.SPOT_ERROR, "A student says $b^$e = $b × $e = ${b * e}. What is wrong?",
                    "An exponent counts repeated factors: $b^$e means $e factors of $b multiplied together",
                    "Exponents mean repeated multiplication, not multiplying by the exponent.",
                    listOf(
                        Wrong("Nothing is wrong", "exponent_as_multiplier", "$b × $e is repeated addition of $b; $b^$e is repeated multiplication."),
                        Wrong("It should be $b + $e", "exponent_as_addend", "Exponents are not added to the base.")
                    ))
            },
            { c ->
                val a = c.n(3..5, 4..9, 6..15)
                asn("a² is greater than 2a (try a = 1, a = 2, and a = $a).", Asn.SOMETIMES,
                    "at a = 1 it is less, at a = 2 they are equal, and for a = 3 or more a² is greater.", "exponent_as_multiplier")
            },
            { c ->
                val a = c.n(2..9, 5..20, 10..40); val b = c.n(2..4, 3..6, 4..9)
                Item(ConceptType.WHY, "In $a + $b², why is $b² found before adding?",
                    "Order of operations evaluates exponents before addition, since $b² is a single number, $b × $b",
                    "Exponents come before multiplication, division, addition and subtraction.",
                    listOf(
                        Wrong("Because you always work left to right", "left_to_right_only", "Left to right only breaks ties between operations of the same rank."),
                        Wrong("It is not: add first, then square", "order_ignored", "($a + $b)² is a different expression.")
                    ))
            }
        ),
        "6.EE.A.2" to listOf(
            { c ->
                val k = c.n(2..5, 3..9, 4..12)
                Item(ConceptType.VALID_STEP, "In the expression $k(x + y), which statement is true?",
                    "$k is a factor that multiplies the whole sum (x + y)",
                    "Parentheses make (x + y) a single quantity, and $k multiplies it.",
                    listOf(
                        Wrong("$k and x are two separate terms", "term_vs_factor", "Terms are separated by + or −; $k is a factor."),
                        Wrong("$k multiplies only x", "partial_distribution", "$k multiplies the whole parentheses: ${k}x + ${k}y.")
                    ))
            },
            { c ->
                val k = c.n(2..9, 5..20, 10..50)
                Item(ConceptType.WHY, "Why is “$k less than n” written n − $k, not $k − n?",
                    "It means start with n and take away $k",
                    "“Less than” reverses the order of the words.",
                    listOf(
                        Wrong("Because numbers are written in the same order as the words", "order_reversed", "Writing in word order gives $k − n, which means n less than $k."),
                        Wrong("Both are the same because subtraction can be done in any order", "subtraction_commutes", "Subtraction is not commutative: 100 − $k is not $k − 100.")
                    ))
            },
            { c ->
                val s = c.n(2..5, 3..9, 6..15)
                Item(ConceptType.TRANSFER, "The area of a square is A = s². If a side changes from $s to ${2 * s}, what happens to the area?",
                    "It becomes 4 times as large", "A = (${2 * s})² = ${4 * s * s}, which is 4 × ${s * s}.",
                    listOf(
                        Wrong("It becomes 2 times as large", "linear_thinking", "Both factors of s double, so the area is multiplied by 2 × 2."),
                        Wrong("It increases by 2", "additive_not_multiplicative", "Doubling the side multiplies the area; it does not add a fixed amount.")
                    ))
            }
        ),
        "6.EE.A.3" to listOf(
            { c ->
                val a = c.n(2..5, 3..9, 4..12); val b = c.n(2..6, 3..9, 5..15)
                Item(ConceptType.ALLOWED_MOVE, "Is it allowed to rewrite $a(x + $b) as ${a}x + $b?",
                    "No: $a must multiply every term inside, giving ${a}x + ${a * b}",
                    "The distributive property multiplies each term in the parentheses.",
                    listOf(
                        Wrong("Yes: you only multiply the first term", "partial_distribution", "That skips multiplying $b by $a."),
                        Wrong("Yes, parentheses can always be dropped", "drop_parentheses", "Dropping parentheses changes the value; try x = 1.")
                    ))
            },
            { c ->
                val a = c.n(2..5, 3..9, 4..12); val b = c.n(2..6, 3..9, 5..15)
                Item(ConceptType.PROPERTY, "Which property justifies $a(x + $b) = ${a}x + ${a * b}?",
                    "The distributive property", "Multiplying a sum equals the sum of the products.",
                    listOf(
                        Wrong("The commutative property", "property_mixup", "Commutative only changes order."),
                        Wrong("The associative property", "property_mixup", "Associative only changes grouping.")
                    ))
            },
            { c ->
                val p = c.n(2..6, 3..9, 4..15); val q = c.n(2..6, 3..9, 4..15)
                Item(ConceptType.ALLOWED_MOVE, "Is it allowed to simplify ${p}x + $q to ${p + q}x?",
                    "No: ${p}x and $q are unlike terms, so they cannot be combined",
                    "Only like terms (same variable part) can be combined.",
                    listOf(
                        Wrong("Yes: add the numbers you see", "combine_unlike_terms", "$q has no x, so it is not a number of x's."),
                        Wrong("Yes, because it works when x = 1", "single_value_check", "Equivalent expressions must match for every value of x.")
                    ))
            }
        ),
        "6.EE.A.4" to listOf(
            { c ->
                val k = c.n(3..4, 3..6, 5..8)
                val sum = List(k) { "y" }.joinToString(" + ")
                Item(ConceptType.WHY, "Why are $sum and ${k}y equivalent?",
                    "They name the same number for every value of y, since both mean $k copies of y",
                    "Equivalent expressions are equal for every value of the variable.",
                    listOf(
                        Wrong("Because they are equal when y = 1", "single_value_check", "Matching at one value is not enough; they match at every value."),
                        Wrong("They are not equivalent because they look different", "surface_feature", "Equivalent expressions can look different.")
                    ))
            },
            { c ->
                val k = c.n(2..3, 2..4, 3..5)
                asn("If two expressions are equal for one value of x (like ${k}x and x + ${k * (k - 1)} at x = $k), they are equivalent.", Asn.SOMETIMES,
                    "being equal at one value does not guarantee equality at every value; try x = 0.", "single_value_check")
            },
            { c ->
                val a = c.n(2..4, 3..7, 4..9); val b = c.n(2..5, 3..8, 4..12)
                Item(ConceptType.SPOT_ERROR, "Ana says ${a}x + $b and $a(x + $b) are equivalent. Test x = 1. What do you find?",
                    "Not equivalent: they give ${a + b} and ${a * (1 + b)}",
                    "One value that disagrees is enough to show two expressions are not equivalent.",
                    listOf(
                        Wrong("Equivalent: both give ${a + b}", "partial_distribution", "$a(1 + $b) = ${a * (1 + b)} because $a multiplies $b too."),
                        Wrong("You cannot tell by testing a value", "testing_invalid", "A single counterexample proves they are not equivalent.")
                    ))
            }
        ),
        "6.EE.B.5" to listOf(
            { c ->
                val a = c.n(2..9, 5..20, 10..60); val s = c.n(2..9, 5..20, 10..60)
                Item(ConceptType.WHY, "What does it mean that x = $s is a solution of x + $a = ${s + a}?",
                    "Replacing x with $s makes the equation true",
                    "A solution is a value that makes the equation true.",
                    listOf(
                        Wrong("$s is the number on the right side", "solution_is_rhs", "The right side is ${s + a}, not the solution."),
                        Wrong("$s is what you get by adding $a to ${s + a}", "inverse_op", "${s + a} + $a = ${s + a + a}; the solution is the value of x that makes x + $a = ${s + a}.")
                    ))
            },
            { c ->
                val k = c.n(2..9, 5..20, 10..60)
                asn("The inequality x > $k has exactly one solution.", Asn.NEVER,
                    "every number greater than $k makes it true, so there are infinitely many.", "inequality_one_solution")
            },
            { c ->
                val m = c.n(2..5, 3..9, 4..9); val v = c.n(2..6, 3..9, 4..9)
                Item(ConceptType.VALID_STEP, "To check whether $v makes ${m}x = ${m * v} true, which step is valid?",
                    "Replace x with $v and check that $m × $v equals ${m * v}",
                    "Substitution means replacing the variable with the value, keeping the operation.",
                    listOf(
                        Wrong("Write $m$v = ${m * v}", "concatenation", "${m}x means $m times x, not the digits side by side."),
                        Wrong("Check that $m + $v equals ${m * v}", "op_confusion", "${m}x is multiplication, not addition.")
                    ))
            }
        ),
        "6.EE.B.6" to listOf(
            { c ->
                val k = c.n(3..6, 4..9, 6..15)
                Item(ConceptType.TRANSFER, "A pen costs p dollars. What does ${k}p represent?",
                    "The cost of $k pens", "${k}p means $k times p.",
                    listOf(
                        Wrong("$k dollars more than one pen", "multiply_vs_add", "That would be p + $k."),
                        Wrong("The price of one pen", "variable_as_label", "One pen costs p.")
                    ))
            },
            { c ->
                val n = c.n(2..9, 10..30, 30..90)
                Item(ConceptType.WHY, "Why write the number of students as s instead of a number like $n?",
                    "s can stand for any number of students, so one expression works for every case",
                    "Variables let one rule describe many situations.",
                    listOf(
                        Wrong("Because s always means $n", "variable_fixed_value", "s can take different values in different situations."),
                        Wrong("Because s stands for the word “students”, not a number", "variable_as_label", "A variable stands for a number.")
                    ))
            },
            { c ->
                val a = c.n(2..9, 5..20, 10..40)
                asn("In one equation, like n + n = ${2 * a}, the two n's can stand for different numbers.", Asn.NEVER,
                    "within one equation the same letter always has the same value (here n = $a).", "variable_two_values")
            }
        ),
        "6.EE.B.7" to listOf(
            { c ->
                val a = c.n(2..9, 5..30, 20..90); val b = a + c.n(3..9, 5..30, 20..90)
                Item(ConceptType.ALLOWED_MOVE, "To solve x + $a = $b, is it allowed to subtract $a from both sides?",
                    "Yes: doing the same operation to both sides keeps them equal",
                    "An equation is a balance; the same change to both sides keeps it balanced.",
                    listOf(
                        Wrong("Only from the left side", "one_side_only", "Changing only one side breaks the equality."),
                        Wrong("No: you must add $a to both sides", "inverse_op", "Adding $a does not undo + $a; subtracting does.")
                    ))
            },
            { c ->
                val p = c.n(2..5, 3..9, 4..12); val x = c.n(2..6, 3..9, 4..15)
                Item(ConceptType.SPOT_ERROR, "Solving ${p}x = ${p * x}, a student writes x = ${p * x} − $p = ${p * x - p}. What is wrong?",
                    "x is multiplied by $p, so divide both sides by $p: x = $x",
                    "Undo multiplication with division.",
                    listOf(
                        Wrong("Nothing is wrong", "inverse_op", "Subtracting $p does not undo multiplying by $p; check: $p × ${p * x - p} ≠ ${p * x}."),
                        Wrong("They should add $p instead", "inverse_op", "Adding does not undo multiplication either.")
                    ))
            },
            { c ->
                val p = c.n(2..5, 3..9, 4..12); val x = c.n(2..6, 3..9, 4..15)
                Item(ConceptType.ALLOWED_MOVE, "Is dividing both sides of ${p}x = ${p * x} by $p allowed?",
                    "Yes: dividing both sides by the same nonzero number keeps them equal",
                    "Equal amounts split into $p equal parts give equal parts.",
                    listOf(
                        Wrong("No: dividing changes the solution", "one_side_only", "The solution x = $x still makes the new equation true."),
                        Wrong("Only the left side may be divided", "one_side_only", "Dividing one side only would break the equality.")
                    ))
            }
        ),
        "6.EE.B.8" to listOf(
            { c ->
                val k = c.n(2..9, 10..50, 40..200)
                Item(ConceptType.WHY, "Why does x > $k have infinitely many solutions?",
                    "Every number greater than $k, including fractions and decimals, makes it true",
                    "An inequality describes a whole range of values.",
                    listOf(
                        Wrong("It doesn't: the only solution is ${k + 1}", "inequality_one_solution", "${k + 1}, $k.5, ${k + 100} and many more all work."),
                        Wrong("Because $k is a solution", "boundary_included", "x > $k does not include $k.")
                    ))
            },
            { c ->
                val k = c.n(36..48, 40..54, 48..60)
                Item(ConceptType.TRANSFER, "A ride requires riders to be taller than $k inches. Is a rider exactly $k inches tall allowed?",
                    "No: “taller than” means h > $k, which does not include $k",
                    "A strict inequality excludes the boundary value.",
                    listOf(
                        Wrong("Yes: $k is the limit, so it counts", "boundary_included", "Only “at least $k” would include $k."),
                        Wrong("Yes, because $k > $k is true", "boundary_included", "$k > $k is false.")
                    ))
            },
            { c ->
                val k = c.n(2..9, 10..50, 40..200)
                asn("x < $k is shown on a number line with an open circle at $k and shading to the left.", Asn.ALWAYS,
                    "the open circle excludes $k, and smaller numbers are to the left.", "boundary_included")
            }
        ),
        "6.EE.C.9" to listOf(
            { c ->
                val r = c.n(20..40, 30..60, 45..75)
                Item(ConceptType.WHY, "A car travels at $r miles per hour, so d = ${r}t. Why is t the independent variable?",
                    "You choose the time, and the distance depends on it",
                    "The independent variable is the input; the dependent variable is computed from it.",
                    listOf(
                        Wrong("Because t comes last in the equation", "position_not_role", "Position in the equation does not decide which variable depends on the other."),
                        Wrong("Because time never changes", "variable_fixed_value", "t changes; that is why it is a variable.")
                    ))
            },
            { c ->
                val k = c.n(3..5, 3..9, 6..15)
                Item(ConceptType.TRANSFER, "In y = ${k}x, when x increases by 1, what happens to y?",
                    "y increases by $k", "Each extra 1 of x adds $k to y.",
                    listOf(
                        Wrong("y increases by 1", "additive_not_multiplicative", "y changes by the multiplier $k for each 1 of x."),
                        Wrong("y doubles", "linear_thinking", "Adding 1 to x adds $k to y; it does not double y.")
                    ))
            },
            { c ->
                val k = c.n(2..9, 5..20, 10..40)
                asn("In y = x + $k, when a positive x doubles, y also doubles.", Asn.NEVER,
                    "2x + $k is less than 2(x + $k) = 2x + ${2 * k}, so y grows by less than double.", "additive_vs_multiplicative")
            }
        ),
        "6.G.A.1" to listOf(
            { c ->
                val b = c.n(3..8, 6..14, 10..30); val h = c.n(2..8, 4..12, 8..25)
                Item(ConceptType.WHY, "Why is the area of a triangle with base $b and height $h equal to ½ × $b × $h?",
                    "Two copies of the triangle fit together into a parallelogram with area $b × $h",
                    "A triangle is half of a parallelogram with the same base and height.",
                    listOf(
                        Wrong("Because triangles have 3 sides, so you halve", "formula_without_meaning", "The ½ comes from two triangles making a parallelogram, not from the number of sides."),
                        Wrong("Because you average the base and the height", "average_dimensions", "Averaging $b and $h is not an area.")
                    ))
            },
            { c ->
                val b = c.n(4..8, 6..14, 10..30); val h = c.n(3..7, 4..12, 8..25); val s = h + c.n(1..3, 1..4, 2..6)
                Item(ConceptType.SPOT_ERROR, "A triangle has base $b, slanted side $s and height $h. A student computes ½ × $b × $s. What is wrong?",
                    "The height must be perpendicular to the base; the slanted side is not the height",
                    "Area uses the perpendicular height: ½ × $b × $h = ${MasteryNumberFormat.exact(b * h, 2)}.",
                    listOf(
                        Wrong("Nothing is wrong", "slant_as_height", "A slanted side is longer than the height and overestimates the area."),
                        Wrong("They should not use ½", "drop_half", "The ½ is right; the length used is wrong.")
                    ))
            },
            { c ->
                val b = c.n(3..8, 6..14, 10..30); val h = c.n(2..8, 4..12, 8..25)
                asn("Two triangles that both have base $b and height $h have the same area.", Asn.ALWAYS,
                    "area depends only on base and perpendicular height, not on how slanted the triangle is.", "shape_changes_area")
            }
        ),
        "6.G.A.2" to listOf(
            { c ->
                val d = c.pick(2, 3, 4)
                Item(ConceptType.WHY, "Why does V = l × w × h still work when the edges are fractions like 1/$d?",
                    "Packing the prism with 1/$d-unit cubes and counting gives the same volume as multiplying the edge lengths",
                    "Unit-fraction cubes show that multiplying fractional edges counts the volume exactly.",
                    listOf(
                        Wrong("It doesn't: round edges to whole numbers first", "round_fractions", "Rounding changes the volume."),
                        Wrong("Because you add the edge lengths", "add_dimensions", "Volume multiplies edge lengths.")
                    ))
            },
            { c ->
                val k = c.n(2..3, 2..3, 3..4)
                Item(ConceptType.TRANSFER, "Every edge of a rectangular prism is multiplied by $k. What happens to its volume?",
                    "It is multiplied by ${k * k * k}", "Each of the three dimensions is multiplied by $k: $k × $k × $k = ${k * k * k}.",
                    listOf(
                        Wrong("It is multiplied by $k", "linear_thinking", "All three dimensions grow, not just one."),
                        Wrong("It is multiplied by ${k * k}", "area_vs_volume", "That would be an area factor; volume has three dimensions.")
                    ))
            },
            { c ->
                val d = c.pick(2, 3, 4)
                asn("A cube with edges of 1/$d unit has a volume of 1/$d cubic unit.", Asn.NEVER,
                    "its volume is 1/$d × 1/$d × 1/$d = 1/${d * d * d} cubic unit.", "linear_thinking")
            }
        ),
        "6.G.A.3" to listOf(
            { c ->
                val a = c.n(1..4, -6..2, -12..-1); val b = a + c.n(2..6, 3..9, 4..15); val y = c.n(1..5, -6..6, -12..12)
                Item(ConceptType.WHY, "Why is the side from ($a, $y) to ($b, $y) exactly ${b - a} units long?",
                    "The points share a y-coordinate, so the side is horizontal and its length is the difference of the x-coordinates",
                    "Horizontal length = |x₂ − x₁| when y is the same.",
                    listOf(
                        Wrong("Because you add all four coordinates", "add_coordinates_always", "Adding coordinates does not give a length."),
                        Wrong("Because the y-coordinates are equal, the length is |$y|", "axis_mixup", "The shared y only tells you the side is horizontal.")
                    ))
            },
            { c ->
                val x = c.n(-5..5, -9..9, -20..20)
                asn("Two vertices with the same x-coordinate ($x) make a horizontal side.", Asn.NEVER,
                    "a fixed x-coordinate means the side is vertical.", "axis_mixup")
            },
            { c ->
                val a = c.n(1..5, 2..8, 4..15); val b = c.n(1..5, 2..8, 4..15); val y = c.n(1..5, -6..6, -12..12)
                Item(ConceptType.SPOT_ERROR, "A student finds the side from (−$a, $y) to ($b, $y) as $b − $a. What is wrong?",
                    "The vertices are on opposite sides of the y-axis, so the length is $a + $b = ${a + b}",
                    "Length = $b − (−$a) = ${a + b}.",
                    listOf(
                        Wrong("Nothing is wrong", "subtract_signed", "Subtracting distances only works on the same side of the axis."),
                        Wrong("The length is |$y|", "axis_mixup", "The y-coordinate is not the length.")
                    ))
            }
        ),
        "6.G.A.4" to listOf(
            { c ->
                val n = c.pick(listOf("rectangular prism" to 6, "triangular prism" to 5, "square pyramid" to 5))
                Item(ConceptType.WHY, "Why can a net be used to find the surface area of a ${n.first}?",
                    "Unfolding shows all ${n.second} faces flat, so adding their areas covers the surface exactly once",
                    "Surface area is the total area of all faces.",
                    listOf(
                        Wrong("Because a net shows the volume", "area_vs_volume", "A net shows faces (area), not the space inside."),
                        Wrong("Because you only need the largest face", "missing_faces", "Every face counts toward surface area.")
                    ))
            },
            { c ->
                val l = c.n(2..5, 3..8, 4..12); val w = c.n(2..5, 3..8, 4..12); val h = c.n(2..5, 3..8, 4..12)
                Item(ConceptType.SPOT_ERROR, "For a $l × $w × $h box, a student says the surface area is $l × $w × $h = ${l * w * h}. What is wrong?",
                    "That is the volume; surface area adds the areas of the 6 faces",
                    "Surface area = 2(${l * w}) + 2(${l * h}) + 2(${w * h}) = ${2 * (l * w + l * h + w * h)}.",
                    listOf(
                        Wrong("Nothing is wrong", "area_vs_volume", "Multiplying three edges measures the space inside, not the surface."),
                        Wrong("They should add the three edges", "add_dimensions", "Adding edges is not an area.")
                    ))
            },
            { c ->
                val s = c.n(1..4, 2..8, 5..15)
                asn("A net of a cube with $s-unit edges is made of 6 squares.", Asn.ALWAYS, "a cube has 6 square faces, and a net shows each face once.", "missing_faces")
            }
        ),
        "6.SP.A.1" to listOf(
            { c ->
                val group = c.pick(listOf("students in my class", "dogs at the shelter", "players on the team"))
                Item(ConceptType.WHY, "Why is “How tall are the $group?” a statistical question?",
                    "The answers vary, so the question anticipates variability in the data",
                    "A statistical question expects many different answers.",
                    listOf(
                        Wrong("Because it has a number answer", "number_means_statistical", "“How tall am I?” has a number answer but only one value."),
                        Wrong("It is not statistical", "statistical_vs_not", "Heights differ across the group.")
                    ))
            },
            { c ->
                val n = c.n(2..9, 10..30, 30..90)
                asn("A question with exactly one answer, like “How many days are in $n weeks?”, is a statistical question.", Asn.NEVER,
                    "a statistical question anticipates variability; a single answer has none.", "number_means_statistical")
            },
            { c ->
                val topic = c.pick(listOf("How old am I?" to "How old are the students in my school?", "How many pets do I have?" to "How many pets do students in my grade have?", "What is my shoe size?" to "What are the shoe sizes of the players on my team?"))
                Item(ConceptType.TRANSFER, "Which rewording turns “${topic.first}” into a statistical question?",
                    topic.second, "Asking about a group creates data that varies.",
                    listOf(
                        Wrong("${topic.first.removeSuffix("?")} today?", "statistical_vs_not", "Adding “today” still asks for one answer."),
                        Wrong("${topic.first.removeSuffix("?")} exactly?", "statistical_vs_not", "Asking for more precision still gives one value.")
                    ))
            }
        ),
        "6.SP.A.2" to listOf(
            { c ->
                val n = c.n(10..20, 20..40, 40..100)
                Item(ConceptType.WHY, "Why describe a data set of $n test scores by its center, spread and shape instead of by one number?",
                    "One number cannot show how the values are spread out or how they are distributed",
                    "Center, spread and shape together describe the distribution.",
                    listOf(
                        Wrong("Because the mean always tells you everything", "center_only", "Data sets with the same mean can look very different."),
                        Wrong("Because the largest value is enough", "max_as_summary", "The largest value says nothing about the rest.")
                    ))
            },
            { c ->
                val m = c.n(4..9, 10..30, 30..90)
                asn("Two data sets with the same mean ($m) have the same spread.", Asn.SOMETIMES,
                    "{$m, $m, $m} and {${m - 3}, $m, ${m + 3}} share a mean but differ in spread.", "center_only")
            },
            { c ->
                val v = c.n(3..6, 5..12, 10..30); val out = v * 10
                Item(ConceptType.SPOT_ERROR, "Data: $v, ${v + 1}, ${v + 1}, ${v + 2}, $out. A student says “the data are close together, so the spread is small.” What is wrong?",
                    "The value $out is far from the rest, so the overall spread (range) is large",
                    "Spread describes all the values, including outliers.",
                    listOf(
                        Wrong("Nothing is wrong", "ignore_outlier", "$out − $v = ${out - v} is a large range."),
                        Wrong("The spread is the mean of the data", "center_vs_spread", "The mean measures center, not spread.")
                    ))
            }
        ),
        "6.SP.A.3" to listOf(
            { c ->
                val v = c.n(2..6, 5..15, 10..40)
                Item(ConceptType.WHY, "In the data $v, ${v + 1}, ${v + 2}, ${v + 3}, ${v * 20}, why is the median a better summary than the mean?",
                    "The median depends on the middle value, so the outlier ${v * 20} barely affects it",
                    "The mean uses every value, so one extreme value pulls it.",
                    listOf(
                        Wrong("The median always equals the mean", "mean_equals_median", "Here the mean is pulled up by ${v * 20}."),
                        Wrong("The mean ignores the outlier", "outlier_ignored_by_mean", "The mean includes every value.")
                    ))
            },
            { c ->
                val a = c.n(1..5, 2..10, 5..20)
                asn("The mean of a data set is one of the data values (try the data $a, ${a + 1}).", Asn.SOMETIMES,
                    "the mean of $a and ${a + 1} is $a.5, which is not in the data, but some data sets do contain their mean.", "mean_is_data_value")
            },
            { c ->
                val k = c.n(2..5, 3..10, 5..25)
                Item(ConceptType.TRANSFER, "If you add $k to every value in a data set, what happens to the mean?",
                    "It increases by $k", "Every value shifts by $k, so the balance point shifts by $k.",
                    listOf(
                        Wrong("It stays the same", "center_unchanged", "All values moved, so the center moves too."),
                        Wrong("It is multiplied by $k", "additive_not_multiplicative", "Adding shifts values; it does not scale them.")
                    ))
            }
        ),
        "6.SP.B.4" to listOf(
            { c ->
                val w = c.pick(5, 10, 20)
                Item(ConceptType.WHY, "A histogram uses intervals of width $w. Why can't you read the exact data values from it?",
                    "It groups values into intervals and shows only how many fall in each interval",
                    "A histogram shows counts per interval.",
                    listOf(
                        Wrong("Because histograms show the mean", "histogram_shows_mean", "A histogram shows frequencies, not the mean."),
                        Wrong("You can: each bar is one value", "bar_is_value", "Each bar is an interval of $w values wide.")
                    ))
            },
            { c ->
                val n = c.n(8..12, 12..30, 30..80)
                asn("In a box plot of $n values, the box contains about half of the data.", Asn.ALWAYS,
                    "the box runs from Q1 to Q3, which holds the middle 50%.", "box_is_all_data")
            },
            { c ->
                val v = c.n(1..5, 3..10, 10..30)
                Item(ConceptType.SPOT_ERROR, "In a dot plot, the tallest stack is at $v. Sam says the median is $v. What is wrong?",
                    "The tallest stack shows the mode; the median is the middle value when the data are ordered",
                    "The mode is the most common value; the median splits the data in half.",
                    listOf(
                        Wrong("Nothing: the tallest stack is always the median", "mode_median_confusion", "The most frequent value need not be in the middle."),
                        Wrong("The tallest stack shows the mean", "mode_mean_confusion", "The mean is the balance point, not the most frequent value.")
                    ))
            }
        ),
        "6.SP.B.5" to listOf(
            { c ->
                val what = c.pick("house prices", "commute times", "allowances")
                Item(ConceptType.WHY, "Why are the median and IQR usually better than the mean and MAD for strongly skewed data like $what?",
                    "They depend on the middle of the ordered data, so extreme values barely change them",
                    "Median and IQR are resistant to outliers.",
                    listOf(
                        Wrong("Because the mean cannot be computed for skewed data", "mean_impossible", "The mean can be computed; it is just pulled by the tail."),
                        Wrong("Because the IQR uses only the largest value", "iqr_uses_max", "The IQR uses Q1 and Q3.")
                    ))
            },
            { c ->
                val k = c.n(2..9, 5..20, 10..50)
                asn("Making only the largest value of a data set $k bigger makes the range bigger.", Asn.ALWAYS,
                    "the range is largest − smallest, so a bigger largest value gives a bigger range.", "range_unchanged")
            },
            { c ->
                val m = c.n(2..9, 10..40, 40..120)
                Item(ConceptType.TRANSFER, "A data set has a mean of $m and a mean absolute deviation (MAD) of 0. What must be true?",
                    "Every value equals $m", "A MAD of 0 means no value is any distance from the mean.",
                    listOf(
                        Wrong("Half the values are $m", "mad_meaning", "Any value away from $m would make the MAD positive."),
                        Wrong("The data have no values", "zero_means_nothing", "A MAD of 0 describes data with no spread, not no data.")
                    ))
            }
        )
    )

    /** Standards (by code) that have conceptual items. */
    val coveredCodes: Set<String> get() = templates.keys

    fun hasConceptual(code: String): Boolean = templates.containsKey(code)

    /** Number of distinct conceptual templates for a standard. */
    fun templateCount(code: String): Int = templates[code]?.size ?: 0

    /** The sub-skill that carries a standard's conceptual items: the first one with no cross-standard requirement. */
    fun anchorFor(standard: MasteryStandard): MasterySubSkill? =
        standard.subSkills.sortedBy { it.sortOrder }.firstOrNull { it.requiresStandards.isEmpty() }
            ?: standard.subSkills.firstOrNull()

    fun isAnchor(standard: MasteryStandard, subSkill: MasterySubSkill): Boolean =
        hasConceptual(standard.code) && anchorFor(standard)?.id == subSkill.id

    /** The concept type of each template for a standard, in template order. */
    fun conceptTypes(code: String): List<ConceptType> =
        templates[code].orEmpty().map { it(Ctx(MasteryDifficulty.MEDIUM, Random(1))).type }

    /**
     * A conceptual item for [standard], or null when the standard has none.
     * [templateIndex] pins a template (tests); otherwise one is chosen at random.
     */
    fun generate(
        standard: MasteryStandard,
        difficulty: MasteryDifficulty,
        kind: MasteryItemKind,
        rng: Random,
        id: String,
        templateIndex: Int? = null
    ): MathProblem? {
        val list = templates[standard.code] ?: return null
        val anchor = anchorFor(standard) ?: return null
        val template = list[(templateIndex ?: rng.nextInt(list.size)).mod(list.size)]
        val item = template(Ctx(difficulty, rng))
        val wrong = item.wrong
            .filter { it.text.trim() != item.correct.trim() }
            .distinctBy { it.text.trim().lowercase() }
        val choices = (listOf(TaggedChoice(item.correct, null, item.why)) +
            wrong.map { TaggedChoice(it.text, it.tag, it.why) }).shuffled(rng)
        return MathProblem(
            id = id,
            tier = standard.tier,
            topicTag = "[${standard.code}] ${anchor.title}",
            prompt = item.prompt,
            formulaDisplay = item.type.label,
            inputType = ProblemInputType.CHOICE,
            options = choices.map { it.answer },
            correctAnswer = item.correct,
            acceptedAliases = emptyList(),
            hint = if (kind.hintsAllowed) item.why else "",
            solutionSteps = listOf(item.why),
            complexity = difficulty.complexity,
            masteryMeta = MasteryProblemMeta(
                standardCode = standard.code,
                subSkillId = anchor.id,
                difficulty = difficulty,
                itemKind = kind,
                hintsAllowed = kind.hintsAllowed,
                taggedChoices = choices,
                skillTitle = anchor.title,
                stepLabel = "Understanding check · ${item.type.label}",
                conceptual = true
            )
        )
    }
}
