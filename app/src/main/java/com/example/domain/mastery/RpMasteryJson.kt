package com.example.domain.mastery

import org.json.JSONArray
import java.io.File
import org.json.JSONObject

object RpMasteryJson {
    const val ASSET_PATH = "curriculum/rp_mastery_pilot.json"
    val EXTRA_ASSET_PATHS: List<String> = listOf("curriculum/grade6_mastery.json")

    fun loadFromClasspath(): MasteryCurriculum {
        val texts = (listOf(ASSET_PATH) + EXTRA_ASSET_PATHS).map { path -> readResource(path) }
        return merge(texts.map { parse(it) })
    }

    fun merge(catalogs: List<MasteryCurriculum>): MasteryCurriculum {
        val primary = catalogs.first()
        val seen = mutableSetOf<String>()
        val standards = buildList {
            catalogs.forEach { catalog ->
                catalog.standards.forEach { standard ->
                    if (seen.add(standard.code)) add(standard)
                }
            }
        }.sortedBy { if (it.teachingOrder > 0) it.teachingOrder else Int.MAX_VALUE }
        return primary.copy(
            pilotId = "grade-6-ccssm-with-rp-pilot",
            standards = standards
        )
    }

    private fun readResource(path: String): String {
        val stream = Thread.currentThread().contextClassLoader?.getResourceAsStream(path)
            ?: RpMasteryJson::class.java.classLoader?.getResourceAsStream(path)
        if (stream != null) {
            return stream.bufferedReader().use { it.readText() }
        }
        val name = path.substringAfterLast('/')
        val fallback = listOf(
            File("src/test/resources/curriculum/$name"),
            File("src/main/assets/curriculum/$name"),
            File("app/src/test/resources/curriculum/$name"),
            File("app/src/main/assets/curriculum/$name")
        ).firstOrNull { it.exists() }
            ?: error("Missing catalog resource $path")
        return fallback.readText()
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
            subSkills = subSkills,
            teachingOrder = obj.optInt("teachingOrder", 0),
            unit = obj.optInt("unit", 0),
            unitTitle = obj.optString("unitTitle"),
            rulesAndWhy = parseRules(obj.optJSONArray("rulesAndWhy"))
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
            ),
            requiresStandards = stringList(obj.optJSONArray("requires"))
        )
    }

    private fun parseRules(array: JSONArray?): List<RuleAndWhy> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                add(RuleAndWhy(rule = item.getString("rule"), why = item.optString("why")))
            }
        }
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
