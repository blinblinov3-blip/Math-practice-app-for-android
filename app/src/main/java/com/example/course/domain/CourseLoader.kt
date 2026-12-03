package com.example.course.domain

import org.json.JSONArray
import org.json.JSONObject

/** Reads text files from the course root (the app's assets, or a folder in tests). */
fun interface CourseFiles {
    fun read(path: String): String
}

class CourseFormatException(message: String, cause: Throwable? = null) : IllegalStateException(message, cause)

/**
 * Loads `course/<id>/course.json`, each lesson's `lesson.json`, its OATutor content pool (`index.json`,
 * `content-pool/<pid>/<pid>.json`, `steps/<sid>/<sid>.json`, `steps/<sid>/tutoring/<sid>DefaultPathway.json`),
 * `skillModel.json`, `bktParams.json`, and the Eedi subset. Any malformed field throws [CourseFormatException]
 * naming the file, so a bad pack fails loudly in tests rather than half-working in the app.
 */
object CourseLoader {

    fun load(files: CourseFiles, root: String = "course/im-g6"): CoursePack {
        val courseJson = obj(files, "$root/course.json")
        val course = parseCourse(courseJson)
        val lessons = linkedMapOf<String, Lesson>()
        val problems = linkedMapOf<String, OatProblem>()
        val bkt = linkedMapOf<String, BktParams>()
        for (unit in course.units) for (ref in unit.lessons) {
            val dir = "$root/${ref.path}"
            val lesson = parseLesson(obj(files, "$dir/lesson.json"), "$dir/lesson.json")
            lessons[lesson.id] = lesson
            val skillModel = obj(files, "$dir/skillModel.json")
            val index = obj(files, "$dir/index.json").getJSONArray("problems")
            for (i in 0 until index.length()) {
                val entry = index.getJSONObject(i)
                val pid = entry.getString("id")
                val stepIds = strings(entry.getJSONArray("steps"))
                val p = parseProblem(files, "$dir/content-pool/$pid", pid, stepIds, skillModel)
                if (problems.put(pid, p) != null) throw CourseFormatException("Duplicate problem id $pid")
            }
            val bp = obj(files, "$dir/bktParams.json")
            for (k in bp.keys()) {
                val o = bp.getJSONObject(k)
                bkt[k] = BktParams(
                    probMastery = o.getDouble("probMastery"),
                    probTransit = o.getDouble("probTransit"),
                    probSlip = o.getDouble("probSlip"),
                    probGuessChoice = o.getDouble("probGuess"),
                    probGuessTyped = o.optDouble("probGuessTyped", o.getDouble("probGuess"))
                )
            }
        }
        val eedi = parseEedi(obj(files, "$root/${course.misconceptionsPath}"))
        return CoursePack(course, lessons, problems, bkt, eedi)
    }

    private fun obj(files: CourseFiles, path: String): JSONObject = try {
        JSONObject(files.read(path))
    } catch (e: Exception) {
        throw CourseFormatException("Cannot read $path: ${e.message}", e)
    }

    private fun arr(files: CourseFiles, path: String): JSONArray = try {
        JSONArray(files.read(path))
    } catch (e: Exception) {
        throw CourseFormatException("Cannot read $path: ${e.message}", e)
    }

    private fun strings(a: JSONArray?): List<String> = if (a == null) emptyList() else (0 until a.length()).map { a.getString(it) }

    private fun parseCourse(o: JSONObject): Course {
        val units = o.getJSONArray("units").let { a ->
            (0 until a.length()).map { i ->
                val u = a.getJSONObject(i)
                val ls = u.getJSONArray("lessons")
                CourseUnit(u.getString("id"), u.getString("title"), (0 until ls.length()).map { j ->
                    val l = ls.getJSONObject(j)
                    LessonRef(l.getString("id"), l.getString("title"), l.getString("path"))
                })
            }
        }
        val skills = o.getJSONArray("skills").let { a ->
            (0 until a.length()).map { i ->
                val s = a.getJSONObject(i)
                CourseSkill(s.getString("id"), s.getString("title"), s.getString("description"), s.getString("lesson"), strings(s.optJSONArray("eediConstructs")))
            }
        }
        return Course(
            id = o.getString("id"), schemaVersion = o.getInt("schemaVersion"), title = o.getString("title"),
            edition = o.getString("edition"), units = units, skills = skills, credit = o.getString("credit"),
            misconceptionsPath = o.getString("misconceptions")
        )
    }

    internal fun figure(o: JSONObject?): FigureSpec? {
        if (o == null) return null
        val props = linkedMapOf<String, Any?>()
        for (k in o.keys()) if (k != "type" && k != "alt") props[k] = toKotlin(o.get(k))
        return FigureSpec(o.getString("type"), props, o.optString("alt", ""))
    }

    private fun toKotlin(v: Any?): Any? = when (v) {
        is JSONArray -> (0 until v.length()).map { toKotlin(v.get(it)) }
        is JSONObject -> v.keys().asSequence().associateWith { toKotlin(v.get(it)) }
        JSONObject.NULL -> null
        else -> v
    }

    private fun parseLesson(o: JSONObject, file: String): Lesson = try {
        val src = o.getJSONObject("source")
        val std = o.getJSONObject("standards")
        val check = o.getJSONObject("check")
        val sections = o.getJSONArray("sections").let { a ->
            (0 until a.length()).map { i ->
                val s = a.getJSONObject(i)
                val paths = strings(s.getJSONArray("paths")).map { LessonPath.of(it) ?: throw CourseFormatException("$file: unknown path '$it'") }.toSet()
                val blocks = s.getJSONArray("blocks").let { b -> (0 until b.length()).map { j -> parseBlock(b.getJSONObject(j), file) } }
                LessonSection(s.getString("id"), s.getString("title"), paths, s.optInt("minutes", 0), blocks)
            }
        }
        Lesson(
            id = o.getString("id"), unitId = o.getString("unitId"), unitTitle = o.getString("unitTitle"),
            number = o.getInt("number"), title = o.getString("title"), studentGoal = o.getString("studentGoal"),
            learningTargets = strings(o.getJSONArray("learningTargets")), learningGoals = strings(o.getJSONArray("learningGoals")),
            standardsBuildingOn = strings(std.optJSONArray("buildingOn")), standardsBuildingTowards = strings(std.optJSONArray("buildingTowards")),
            skills = strings(o.getJSONArray("skills")),
            source = LessonSource(src.getString("title"), src.getString("url"), src.getString("practiceUrl"), src.getString("license"),
                src.getString("licenseUrl"), src.getString("notice"), src.getString("changes")),
            checkHow = check.getInt("how"), checkWhy = check.getInt("why"), sections = sections
        )
    } catch (e: CourseFormatException) {
        throw e
    } catch (e: Exception) {
        throw CourseFormatException("$file: ${e.message}", e)
    }

    private fun parseBlock(b: JSONObject, file: String): Block = when (val type = b.getString("type")) {
        "text" -> Block.Text(b.getString("text"), b.optString("source", "IM"), b.optString("revealAfter").ifBlank { null })
        "figure" -> Block.Figure(figure(b.getJSONObject("figure"))!!)
        "pick" -> {
            val fb = b.getJSONObject("feedback")
            Block.Pick(b.getString("id"), b.getString("prompt"), strings(b.getJSONArray("choices")),
                fb.keys().asSequence().associateWith { fb.getString(it) }, b.getString("afterPick"))
        }
        "jsx" -> jsx(b)
        "item" -> Block.Item(b.getString("problem"))
        "phet" -> Block.Phet(b.getString("sim"), b.optBoolean("optional", true), b.getString("text"))
        "challenge" -> Block.Challenge(b.getString("title"), b.getString("text"), b.optJSONObject("jsx")?.let { jsx(it) })
        "keyIdea" -> Block.KeyIdea(b.getString("text"))
        "rules" -> Block.Rules(b.getJSONArray("rules").let { a ->
            (0 until a.length()).map { val r = a.getJSONObject(it); Rule(r.getString("rule"), r.getString("why"), r.optString("source", "IM")) }
        })
        "glossary" -> Block.Glossary(b.getJSONArray("terms").let { a ->
            (0 until a.length()).map { val t = a.getJSONObject(it); Term(t.getString("term"), t.getString("definition"), figure(t.optJSONObject("figure"))) }
        })
        "check" -> Block.Check(b.getString("text"))
        "reflect" -> Block.Reflect(b.getString("id"), b.getString("prompt"), b.optString("note"))
        else -> throw CourseFormatException("$file: unknown block type '$type'")
    }

    private fun jsx(b: JSONObject) = Block.Jsx(b.getString("page"), b.optInt("height", 360), b.getString("alt"))

    private fun parseProblem(files: CourseFiles, dir: String, pid: String, stepIds: List<String>, skillModel: JSONObject): OatProblem {
        val file = "$dir/$pid.json"
        val o = obj(files, file)
        try {
            if (o.getString("id") != pid) throw CourseFormatException("$file: id ${o.getString("id")} does not match folder $pid")
            val vz = o.optJSONObject("variabilization")
            val variabilization = linkedMapOf<String, List<String>>()
            if (vz != null) for (k in vz.keys()) variabilization[k] = strings(vz.getJSONArray(k))
            val steps = stepIds.map { sid -> parseStep(files, "$dir/steps/$sid", sid, pid, skillModel) }
            return OatProblem(
                id = pid, title = o.getString("title"), body = o.optString("body"),
                variabilization = variabilization, oer = o.getString("oer"), license = o.getString("license"),
                lessonId = o.getString("lessonId"),
                role = if (o.optString("role", "check") == "explore") ProblemRole.EXPLORE else ProblemRole.CHECK,
                source = o.optString("source"), sourceNote = o.optString("sourceNote"), steps = steps
            )
        } catch (e: CourseFormatException) {
            throw e
        } catch (e: Exception) {
            throw CourseFormatException("$file: ${e.message}", e)
        }
    }

    private fun parseStep(files: CourseFiles, dir: String, sid: String, pid: String, skillModel: JSONObject): OatStep {
        val file = "$dir/$sid.json"
        val s = obj(files, file)
        try {
            val skills = skillModel.optJSONArray(sid) ?: throw CourseFormatException("skillModel.json has no entry for step $sid")
            if (skills.length() != 1) throw CourseFormatException("Step $sid must map to exactly one skill")
            val pathway = arr(files, "$dir/tutoring/${sid}DefaultPathway.json").let { a ->
                (0 until a.length()).map { i ->
                    val h = a.getJSONObject(i)
                    val kind = when (h.getString("type")) {
                        "hint" -> PathwayEntry.Kind.HINT
                        "scaffold" -> PathwayEntry.Kind.SCAFFOLD
                        else -> throw CourseFormatException("$sid pathway: unknown type ${h.getString("type")}")
                    }
                    PathwayEntry(
                        id = h.getString("id"), kind = kind, title = h.optString("title", "Hint"), text = h.getString("text"),
                        dependencies = strings(h.optJSONArray("dependencies")), bottomOut = h.optBoolean("bottomOut", false),
                        scaffoldType = if (kind == PathwayEntry.Kind.SCAFFOLD) StepType.of(h.getString("problemType")) else null,
                        scaffoldAnswers = strings(h.optJSONArray("hintAnswer")), scaffoldChoices = strings(h.optJSONArray("choices"))
                    )
                }
            }
            val mis = s.optJSONArray("misconceptions")?.let { a ->
                (0 until a.length()).map { i ->
                    val m = a.getJSONObject(i)
                    MisconceptionRule(MisconceptionRule.When.of(m.getString("when")), m.optString("value").ifEmpty { null },
                        m.optString("eedi").ifEmpty { null }, m.optString("source", "Math Mastery"), m.getString("feedback"))
                }
            } ?: emptyList()
            val worked = s.optJSONArray("workedSteps")?.let { a ->
                (0 until a.length()).map { i -> val w = a.getJSONObject(i); WorkedStep(w.getString("label"), w.getString("expr")) }
            } ?: emptyList()
            return OatStep(
                id = sid, problemId = pid, title = s.optString("stepTitle"), body = s.getString("stepBody"),
                answers = strings(s.getJSONArray("stepAnswer")), type = StepType.of(s.getString("problemType")),
                answerType = s.optString("answerType", "string"), choices = strings(s.optJSONArray("choices")),
                skillId = skills.getString(0), track = Track.of(s.getString("track")), tier = s.getInt("tier"),
                figure = figure(s.optJSONObject("figure")), unit = s.optString("unit").ifEmpty { null },
                misconceptions = mis, workedSteps = worked, explanation = s.optString("explanation"), pathway = pathway
            )
        } catch (e: CourseFormatException) {
            throw e
        } catch (e: Exception) {
            throw CourseFormatException("$file: ${e.message}", e)
        }
    }

    private fun parseEedi(o: JSONObject): EediSubset {
        val list = o.getJSONArray("misconceptions")
        val map = linkedMapOf<String, EediMisconception>()
        for (i in 0 until list.length()) {
            val m = list.getJSONObject(i)
            val cs = m.getJSONArray("constructs")
            map[m.getString("publisherIdentifier")] = EediMisconception(
                m.getString("identifier"), m.getString("publisherIdentifier"), m.getString("description"),
                (0 until cs.length()).map { val c = cs.getJSONObject(it); EediConstruct(c.getString("identifier"), c.getString("publisherIdentifier"), c.getString("description")) }
            )
        }
        return EediSubset(o.getString("source"), o.getString("license"), o.getString("attribution"), map)
    }
}
