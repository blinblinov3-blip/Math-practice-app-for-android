package com.example.domain.mastery

import org.json.JSONArray
import org.json.JSONObject

object MasteryMetaJson {
    fun stringify(meta: MasteryProblemMeta?): String? {
        if (meta == null) return null
        val obj = JSONObject()
            .put("standardCode", meta.standardCode)
            .put("subSkillId", meta.subSkillId)
            .put("difficulty", meta.difficulty.name)
            .put("itemKind", meta.itemKind.name)
            .put("hintsAllowed", meta.hintsAllowed)
            .put("conceptual", meta.conceptual)
        if (meta.skillTitle != null) obj.put("skillTitle", meta.skillTitle)
        if (meta.stepLabel != null) obj.put("stepLabel", meta.stepLabel)
        val choices = JSONArray()
        meta.taggedChoices.forEach { choice ->
            val c = JSONObject()
                .put("answer", choice.answer)
            if (choice.misconceptionId != null) c.put("misconceptionId", choice.misconceptionId)
            if (choice.explanation != null) c.put("explanation", choice.explanation)
            choices.put(c)
        }
        obj.put("taggedChoices", choices)
        return obj.toString()
    }

    fun parse(json: String?): MasteryProblemMeta? {
        if (json.isNullOrBlank()) return null
        return runCatching {
            val obj = JSONObject(json)
            val choicesJson = obj.optJSONArray("taggedChoices")
            val choices = buildList {
                if (choicesJson != null) {
                    for (i in 0 until choicesJson.length()) {
                        val c = choicesJson.getJSONObject(i)
                        add(
                            TaggedChoice(
                                answer = c.getString("answer"),
                                misconceptionId = c.optString("misconceptionId").takeIf { it.isNotBlank() },
                                explanation = c.optString("explanation").takeIf { it.isNotBlank() }
                            )
                        )
                    }
                }
            }
            MasteryProblemMeta(
                standardCode = obj.getString("standardCode"),
                subSkillId = obj.getString("subSkillId"),
                difficulty = MasteryDifficulty.valueOf(obj.getString("difficulty")),
                itemKind = MasteryItemKind.valueOf(obj.getString("itemKind")),
                hintsAllowed = obj.optBoolean("hintsAllowed", false),
                taggedChoices = choices,
                skillTitle = obj.optString("skillTitle").takeIf { it.isNotBlank() },
                stepLabel = obj.optString("stepLabel").takeIf { it.isNotBlank() },
                conceptual = obj.optBoolean("conceptual", false)
            )
        }.getOrNull()
    }
}
