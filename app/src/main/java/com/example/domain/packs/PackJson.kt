package com.example.domain.packs

import com.example.domain.mastery.ConceptType
import com.example.domain.mastery.MasteryCurriculum
import com.example.domain.mastery.MasteryDifficulty
import com.example.domain.mastery.RpMasteryJson
import com.example.domain.math.Rational
import com.example.domain.model.ProblemInputType
import org.json.JSONArray
import org.json.JSONObject

/** Reads pack manifests and pack content (see docs/GRADE_PACKS.md for the format). */
object PackJson {

    fun parseManifest(json: String): GradePackManifest = parseManifest(JSONObject(json))

    fun parseManifest(o: JSONObject): GradePackManifest {
        val gate = o.optJSONObject("gate")
        return GradePackManifest(
            id = o.getString("id"),
            grade = o.getInt("grade"),
            title = o.getString("title"),
            subtitle = o.optString("subtitle"),
            version = o.getString("version"),
            schemaVersion = o.getInt("schemaVersion"),
            minAppVersionCode = o.optInt("minAppVersionCode", 1),
            order = o.optInt("order", o.getInt("grade")),
            status = when (o.optString("status", "available").lowercase()) {
                "preview", "coming-soon", "coming_soon" -> PackStatus.PREVIEW
                else -> PackStatus.AVAILABLE
            },
            track = o.optString("track", "ccssm"),
            plugin = o.optString("plugin").ifBlank { null },
            gate = if (gate == null) PackGateRule() else PackGateRule(
                allMastered = gate.optBoolean("allMastered", true),
                retainedFraction = gate.optDouble("retainedFraction", PackGateRule().retainedFraction.toDouble()).toFloat(),
                standards = gate.optJSONArray("standards")?.let(::strings)
            ),
            requiresPacks = strings(o.optJSONArray("requiresPacks")),
            capabilities = strings(o.optJSONArray("capabilities")).toSet(),
            license = o.optString("license")
        )
    }

    /** Standards in the same JSON shape as the built-in catalogs (lessons, Rules & why, units). */
    fun parseStandards(packId: String, array: JSONArray): MasteryCurriculum =
        RpMasteryJson.parse(JSONObject().put("pilotId", packId).put("schemaVersion", PackFormat.SCHEMA_VERSION).put("standards", array).toString())

    fun parseFormulas(array: JSONArray?): List<FormulaDefinition> = objects(array).map { f ->
        FormulaDefinition(
            id = f.getString("id"),
            name = f.getString("name"),
            latex = f.optString("latex"),
            expression = f.getString("expression"),
            variables = f.optJSONObject("variables")?.let { v -> v.keys().asSequence().associateWith { v.getString(it) } }.orEmpty()
        )
    }

    fun parseApplets(array: JSONArray?): List<GeoGebraApplet> = objects(array).map { a ->
        GeoGebraApplet(
            id = a.getString("id"),
            title = a.getString("title"),
            appName = a.optString("appName", "geometry"),
            subSkills = strings(a.optJSONArray("subSkills")),
            commands = strings(a.optJSONArray("commands")),
            caption = a.optString("caption"),
            fallbackText = a.optString("fallbackText"),
            showAlgebraInput = a.optBoolean("showAlgebraInput", false)
        )
    }

    fun parseTemplates(array: JSONArray?): List<ProblemTemplate> = objects(array).mapIndexed { i, t ->
        val id = t.optString("id").ifBlank { "template-$i" }
        ProblemTemplate(
            id = id,
            subSkill = t.getString("subSkill"),
            inputType = if (t.optString("inputType", "NUMERIC").uppercase() == "CHOICE") ProblemInputType.CHOICE else ProblemInputType.NUMERIC,
            difficulties = t.optJSONArray("difficulties")?.let { a -> strings(a).map { MasteryDifficulty.valueOf(it.uppercase()) }.toSet() }
                ?: MasteryDifficulty.entries.toSet(),
            params = parseParams(t.optJSONObject("params")),
            constraints = strings(t.optJSONArray("constraints")),
            prompt = t.getString("prompt"),
            answer = t.getString("answer"),
            format = t.optJSONObject("format")?.let { f ->
                AnswerFormat(f.optString("type", "exact"), if (f.has("places")) f.getInt("places") else null)
            } ?: AnswerFormat(),
            unit = t.optString("unit").ifBlank { null },
            formula = t.optString("formula"),
            hint = t.optString("hint"),
            steps = strings(t.optJSONArray("steps")),
            distractors = parseDistractors(t.optJSONArray("distractors"))
        )
    }

    fun parseConceptual(array: JSONArray?): List<ConceptualTemplate> = objects(array).map { c ->
        ConceptualTemplate(
            standard = c.getString("standard"),
            type = ConceptType.valueOf(c.getString("type").uppercase()),
            params = parseParams(c.optJSONObject("params")),
            constraints = strings(c.optJSONArray("constraints")),
            prompt = c.getString("prompt"),
            correct = c.getString("correct"),
            why = c.getString("why"),
            wrong = parseDistractors(c.optJSONArray("wrong"))
        )
    }

    private fun parseDistractors(array: JSONArray?) = objects(array).map { d ->
        DistractorTemplate(d.getString("answer"), d.getString("misconception"), d.getString("explanation"))
    }

    /**
     * `"b": [2, 12]` (integers, every level), `"b": {"BASIC": [2, 9], "HARD": [10, 40, 2]}`
     * (per level, optional step), `"b": {"choices": [1.5, 2.5]}` or `"area": {"expr": "b*h"}`.
     */
    private fun parseParams(o: JSONObject?): LinkedHashMap<String, ParamSpec> {
        val out = LinkedHashMap<String, ParamSpec>()
        if (o == null) return out
        o.keys().forEach { name ->
            val v = o.get(name)
            out[name] = when {
                v is JSONArray -> ParamSpec.IntRange(MasteryDifficulty.entries.associateWith { range(v) })
                v is JSONObject && v.has("expr") -> ParamSpec.Derived(v.getString("expr"))
                v is JSONObject && v.has("choices") -> {
                    val c = v.get("choices")
                    if (c is JSONArray) ParamSpec.Choices(MasteryDifficulty.entries.associateWith { numbers(c) })
                    else { val co = c as JSONObject; ParamSpec.Choices(levels(co) { numbers(co.getJSONArray(it)) }) }
                }
                v is JSONObject -> ParamSpec.IntRange(levels(v) { range(v.getJSONArray(it)) })
                else -> throw TemplateException("parameter '$name' has an unknown shape")
            }
        }
        return out
    }

    private fun <T> levels(o: JSONObject, read: (String) -> T): Map<MasteryDifficulty, T> {
        val known = MasteryDifficulty.entries.filter { o.has(it.name) }.associateWith { read(it.name) }
        if (known.isEmpty()) throw TemplateException("per-level parameter needs BASIC/MEDIUM/HARD keys")
        // A level that is not listed uses the nearest easier listed level (or the first one).
        return MasteryDifficulty.entries.associateWith { d ->
            known[d] ?: MasteryDifficulty.entries.take(d.ordinal).reversed().firstNotNullOfOrNull { known[it] } ?: known.values.first()
        }
    }

    private fun range(a: JSONArray): Triple<Long, Long, Long> {
        val lo = a.getLong(0); val hi = a.getLong(1); val step = if (a.length() > 2) a.getLong(2) else 1L
        if (hi < lo || step <= 0) throw TemplateException("bad range $a")
        return Triple(lo, hi, step)
    }

    private fun numbers(a: JSONArray): List<Rational> = (0 until a.length()).map { i ->
        Rational.parse(a.get(i).toString()) ?: throw TemplateException("bad number ${a.get(i)}")
    }

    fun strings(a: JSONArray?): List<String> = if (a == null) emptyList() else (0 until a.length()).map { a.getString(it) }

    private fun objects(a: JSONArray?): List<JSONObject> = if (a == null) emptyList() else (0 until a.length()).map { a.getJSONObject(it) }
}
