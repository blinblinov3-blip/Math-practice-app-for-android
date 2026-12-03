package com.example.course.domain

import org.json.JSONArray

/**
 * Loader for MaE ("Math Misconceptions Examples", github.com/nancyotero-projects/math-misconceptions, MIT,
 * (c) 2024 Nancy Otero) items, for use as Why questions ("Here is a student's wrong answer: what went wrong?").
 *
 * Pilot status: none of the 220 MaE items fit IM 6.1.1 (the nearest Grade 6 items, MaE37 and MaE43, are about
 * coordinate grids, 6.G.A.3). Nothing is bundled; [forLesson] returns an empty list for this lesson. The loader
 * and its filter are tested with a two-item fixture so later lessons can use MaE items.
 */
data class MaeItem(
    val id: String,
    val misconception: String,
    val topic: String,
    val question: String,
    val incorrectAnswer: String,
    val correctAnswer: String,
    val source: String,
    val standards: List<String>,
    val needsImage: Boolean
)

object MaeLoader {
    fun parse(json: String): List<MaeItem> {
        val a = JSONArray(json)
        return (0 until a.length()).map { i ->
            val o = a.getJSONObject(i)
            val align = o.optJSONObject("grade_alignment")
            val codes = align?.optJSONArray("standard_codes")
            MaeItem(
                id = o.getString("Misconception ID"),
                misconception = o.getString("Misconception"),
                topic = o.optString("Topic"),
                question = o.getString("Question"),
                incorrectAnswer = o.optString("Incorrect Answer"),
                correctAnswer = o.optString("Correct Answer"),
                source = o.optString("Source"),
                standards = if (codes == null) emptyList() else (0 until codes.length()).map { codes.getString(it) },
                needsImage = o.optString("Question image").isNotBlank()
            )
        }
    }

    /**
     * Items usable for a lesson: aligned to one of its standards (exact code or a cluster prefix such as
     * "6.G.A.1" matching "6.G.A.1"), with a text-only question and both answers present.
     */
    fun forLesson(items: List<MaeItem>, lesson: Lesson): List<MaeItem> {
        val wanted = lesson.standardsBuildingOn + lesson.standardsBuildingTowards
        return items.filter { item ->
            !item.needsImage && item.incorrectAnswer.isNotBlank() && item.correctAnswer.isNotBlank() &&
                item.standards.any { code -> wanted.any { w -> code == w || code.startsWith("$w.") } }
        }
    }
}
