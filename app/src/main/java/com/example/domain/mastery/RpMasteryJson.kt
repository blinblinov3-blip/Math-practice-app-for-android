package com.example.domain.mastery

import org.json.JSONArray
import java.io.File
import org.json.JSONObject

object RpMasteryJson {
    const val ASSET_PATH = "curriculum/rp_mastery_pilot.json"

    fun loadFromClasspath(): MasteryCurriculum {
        val stream = Thread.currentThread().contextClassLoader?.getResourceAsStream(ASSET_PATH)
            ?: RpMasteryJson::class.java.classLoader?.getResourceAsStream(ASSET_PATH)
        if (stream != null) {
            return stream.bufferedReader().use { parse(it.readText()) }
        }
        val fallback = listOf(
            File("src/test/resources/curriculum/rp_mastery_pilot.json"),
            File("src/main/assets/curriculum/rp_mastery_pilot.json"),
            File("app/src/test/resources/curriculum/rp_mastery_pilot.json")
        ).firstOrNull { it.exists() }
            ?: error("Missing catalog resource $ASSET_PATH")
        return parse(fallback.readText())
    }


    fun parse(json: String): MasteryCurriculum {
        val root = JSONObject(json)
        val source = root.optJSONObject("source") ?: JSONObject()
        val standardsJson = root.getJSONArray("standards")
        val standards = buildList {
            for (i in 0 until standardsJson.length()) {
                add(parseStandard(standardsJson.getJSONObject(i)))
            }
        }
        return MasteryCurriculum(
            schemaVersion = root.optInt("schemaVersion", 1),
            pilotId = root.getString("pilotId"),
            sourceTitle = source.optString("title"),
            sourceUrl = source.optString("url"),
            sourceRetrieved = source.optString("retrieved"),
            standards = standards
        )
    }

    private fun parseStandard(obj: JSONObject): MasteryStandard {
        val code = obj.getString("code")
        val subSkillsJson = obj.getJSONArray("subSkills")
        val subSkills = buildList {
            for (i in 0 until subSkillsJson.length()) {
                add(parseSubSkill(code, subSkillsJson.getJSONObject(i)))
            }
        }
        return MasteryStandard(
            code = code,
            grade = obj.getInt("grade"),
            clusterCode = obj.getString("clusterCode"),
            clusterTitle = obj.getString("clusterTitle"),
            officialWording = obj.getString("officialWording"),
            officialExamples = stringList(obj.optJSONArray("officialExamples")),
            officialFootnote = obj.optString("officialFootnote").takeIf { it.isNotBlank() },
            prerequisites = stringList(obj.optJSONArray("prerequisites")),
            subSkills = subSkills
        )
    }

    private fun parseSubSkill(standardCode: String, obj: JSONObject): MasterySubSkill {
        val lessonObj = obj.getJSONObject("lesson")
        val chunks = stringList(lessonObj.optJSONArray("explanationChunks"))
        val explanation = if (lessonObj.has("explanation") && lessonObj.opt("explanation") is String) {
            lessonObj.getString("explanation")
        } else {
            chunks.joinToString(" ")
        }
        return MasterySubSkill(
            id = obj.getString("id"),
            standardCode = standardCode,
            title = obj.getString("title"),
            description = obj.getString("description"),
            sortOrder = obj.optInt("sortOrder", 0),
            officialWording = obj.optString("officialWording").takeIf { it.isNotBlank() },
            lesson = SubSkillLesson(
                explanation = explanation,
                explanationChunks = chunks,
                whyItMatters = lessonObj.optString("whyItMatters"),
                watchOut = stringList(lessonObj.optJSONArray("watchOut")),
                recap = lessonObj.optString("recap"),
                workedExample = parseWorkedExample(lessonObj),
                realWorldApplication = lessonObj.optString("realWorldApplication"),
                visualTypeName = lessonObj.optString("visualType").takeIf { it.isNotBlank() }
            )
        )
    }

    private fun parseWorkedExample(lessonObj: JSONObject): LessonWorkedExample {
        val raw = lessonObj.opt("workedExample")
        return if (raw is JSONObject) {
            LessonWorkedExample(
                problem = raw.optString("problem"),
                steps = stringList(raw.optJSONArray("steps")),
                conclusion = raw.optString("conclusion")
            )
        } else {
            val text = raw as? String ?: ""
            LessonWorkedExample(problem = text, steps = emptyList(), conclusion = "")
        }
    }

    private fun stringList(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                add(array.getString(i))
            }
        }
    }
}
