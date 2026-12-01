package com.example.data.local

import androidx.room.TypeConverter
import com.example.domain.model.MisconceptionNote
import com.example.domain.model.PedagogicalTheorySpec
import com.example.domain.model.StandardCheckDifficulty
import com.example.domain.model.StandardQuickCheck

class AxiomTypeConverters {
    private val delimiter = "\u001F"

    @TypeConverter
    fun fromStringList(list: List<String>?): String {
        if (list.isNullOrEmpty()) return ""
        return list.joinToString(separator = delimiter)
    }

    @TypeConverter
    fun toStringList(raw: String?): List<String> {
        if (raw.isNullOrEmpty()) return emptyList()
        return raw.split(delimiter)
    }

    @TypeConverter
    fun fromStandardQuickCheckList(checks: List<StandardQuickCheck>?): String {
        if (checks.isNullOrEmpty()) return ""
        return buildString {
            appendEncodedInt(checks.size)
            checks.forEach { check ->
                appendEncodedString(check.question)
                appendEncodedInt(check.options.size)
                check.options.forEach { option ->
                    appendEncodedString(option)
                }
                appendEncodedInt(check.correctIndex)
                appendEncodedString(check.explanation)
                appendEncodedString(check.difficulty.name)
            }
        }
    }

    @TypeConverter
    fun toStandardQuickCheckList(raw: String?): List<StandardQuickCheck> {
        if (raw.isNullOrEmpty()) return emptyList()
        val cursor = LengthCursor(raw)
        val count = cursor.readInt()
        if (count <= 0) return emptyList()
        return buildList(count) {
            repeat(count) {
                val question = cursor.readString()
                val optionCount = cursor.readInt().coerceAtLeast(0)
                val options = List(optionCount) { cursor.readString() }
                val correctIndex = cursor.readInt()
                val explanation = cursor.readString()
                val difficultyName = cursor.readString()
                val difficulty = StandardCheckDifficulty.entries.firstOrNull { it.name == difficultyName }
                    ?: StandardCheckDifficulty.REGULAR
                add(
                    StandardQuickCheck(
                        question = question,
                        options = options,
                        correctIndex = correctIndex,
                        explanation = explanation,
                        difficulty = difficulty
                    )
                )
            }
        }
    }

    @TypeConverter
    fun fromMisconceptionNoteList(notes: List<MisconceptionNote>?): String {
        if (notes.isNullOrEmpty()) return ""
        return buildString {
            appendEncodedInt(notes.size)
            notes.forEach { note ->
                appendEncodedString(note.misconception)
                appendEncodedString(note.whyItHappens)
                appendEncodedString(note.correctionStrategy)
            }
        }
    }

    @TypeConverter
    fun toMisconceptionNoteList(raw: String?): List<MisconceptionNote> {
        if (raw.isNullOrEmpty()) return emptyList()
        val cursor = LengthCursor(raw)
        val count = cursor.readInt()
        if (count <= 0) return emptyList()
        return buildList(count) {
            repeat(count) {
                add(
                    MisconceptionNote(
                        misconception = cursor.readString(),
                        whyItHappens = cursor.readString(),
                        correctionStrategy = cursor.readString()
                    )
                )
            }
        }
    }

    @TypeConverter
    fun fromPedagogicalTheorySpec(spec: PedagogicalTheorySpec?): String {
        if (spec == null) return ""
        val isEmpty = spec.formalTheory.isEmpty() &&
            spec.nctmConceptBridge.isEmpty() &&
            spec.nctmRepresentations.isEmpty() &&
            spec.nctmInquiryPrompts.isEmpty() &&
            spec.amteProgressionLink.isEmpty() &&
            spec.amteMisconceptions.isEmpty()
        if (isEmpty) return ""
        return buildString {
            appendEncodedInt(spec.formalTheory.size)
            spec.formalTheory.forEach { appendEncodedString(it) }
            appendEncodedString(spec.nctmConceptBridge)
            appendEncodedInt(spec.nctmRepresentations.size)
            spec.nctmRepresentations.forEach { appendEncodedString(it) }
            appendEncodedInt(spec.nctmInquiryPrompts.size)
            spec.nctmInquiryPrompts.forEach { appendEncodedString(it) }
            appendEncodedString(spec.amteProgressionLink)
            appendEncodedInt(spec.amteMisconceptions.size)
            spec.amteMisconceptions.forEach { note ->
                appendEncodedString(note.misconception)
                appendEncodedString(note.whyItHappens)
                appendEncodedString(note.correctionStrategy)
            }
        }
    }

    @TypeConverter
    fun toPedagogicalTheorySpec(raw: String?): PedagogicalTheorySpec {
        if (raw.isNullOrEmpty()) return PedagogicalTheorySpec()
        val cursor = LengthCursor(raw)
        val theoryCount = cursor.readInt().coerceAtLeast(0)
        val formalTheory = List(theoryCount) { cursor.readString() }
        val conceptBridge = cursor.readString()
        val repCount = cursor.readInt().coerceAtLeast(0)
        val representations = List(repCount) { cursor.readString() }
        val promptCount = cursor.readInt().coerceAtLeast(0)
        val inquiryPrompts = List(promptCount) { cursor.readString() }
        val progressionLink = cursor.readString()
        val misconceptionCount = cursor.readInt().coerceAtLeast(0)
        val misconceptions = List(misconceptionCount) {
            MisconceptionNote(
                misconception = cursor.readString(),
                whyItHappens = cursor.readString(),
                correctionStrategy = cursor.readString()
            )
        }
        return PedagogicalTheorySpec(
            formalTheory = formalTheory,
            nctmConceptBridge = conceptBridge,
            nctmRepresentations = representations,
            nctmInquiryPrompts = inquiryPrompts,
            amteProgressionLink = progressionLink,
            amteMisconceptions = misconceptions
        )
    }

    private fun StringBuilder.appendEncodedInt(value: Int) {
        val text = value.toString()
        append(text.length)
        append(':')
        append(text)
    }

    private fun StringBuilder.appendEncodedString(value: String) {
        append(value.length)
        append(':')
        append(value)
    }

    private class LengthCursor(private val source: String) {
        private var index = 0

        fun readInt(): Int = readString().toIntOrNull() ?: 0

        fun readString(): String {
            if (index >= source.length) return ""
            val colonIdx = source.indexOf(':', index)
            if (colonIdx == -1) {
                index = source.length
                return ""
            }
            val length = source.substring(index, colonIdx).toIntOrNull()?.coerceAtLeast(0) ?: 0
            val start = colonIdx + 1
            val end = (start + length).coerceAtMost(source.length)
            index = end
            return source.substring(start, end)
        }
    }
}

