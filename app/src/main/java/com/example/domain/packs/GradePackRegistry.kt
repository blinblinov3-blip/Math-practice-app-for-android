package com.example.domain.packs

import com.example.domain.mastery.MasteryCurriculum
import com.example.domain.mastery.MasteryEngine
import com.example.domain.mastery.MasteryStage
import com.example.domain.mastery.PilotTierAdvanceStatus
import com.example.domain.mastery.RpMasteryJson
import com.example.domain.mastery.StandardMasteryProgress
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * The installed grade packs.
 *
 * Packs are discovered from `packs/index.json` (a list of pack folders) in the app's assets; each
 * folder has a `manifest.json`. A pack either points at curriculum files plus a Kotlin plugin (the
 * built-in packs) or carries everything in its own `content.json` (a data-only pack).
 * Progress stays keyed by standard code, and codes are unique across packs (the validator checks).
 */
class GradePackRegistry(packs: List<GradePack>) {

    /** Packs in unlock order (manifest order, then grade). */
    val packs: List<GradePack> = packs.sortedWith(compareBy({ it.manifest.order }, { it.manifest.grade }, { it.id }))

    private val byCode: Map<String, GradePack> = this.packs.flatMap { p -> p.standards.map { it.code to p } }.toMap()

    fun pack(id: String): GradePack? = packs.firstOrNull { it.id == id }

    fun packForStandard(code: String): GradePack? = byCode[code]

    fun packForGrade(grade: Int, track: String = "ccssm"): GradePack? =
        packs.firstOrNull { it.manifest.grade == grade && it.manifest.track == track }

    /**
     * Every pack's standards as one curriculum: deduplicated by code and sorted by teaching order,
     * exactly as the app merged its catalog files before packs existed.
     */
    fun mergedCurriculum(): MasteryCurriculum {
        val seen = mutableSetOf<String>()
        val all = packs.flatMap { it.standards }.filter { seen.add(it.code) }
            .sortedBy { if (it.teachingOrder > 0) it.teachingOrder else Int.MAX_VALUE }
        val first = packs.firstOrNull()?.curriculum
        return MasteryCurriculum(
            schemaVersion = first?.schemaVersion ?: 1,
            pilotId = "grade-6-ccssm-with-rp-pilot",
            sourceTitle = first?.sourceTitle.orEmpty(),
            sourceUrl = first?.sourceUrl.orEmpty(),
            sourceRetrieved = first?.sourceRetrieved.orEmpty(),
            standards = all
        )
    }

    /** The pack before [pack] on its track, or null for the first one. */
    fun previous(pack: GradePack): GradePack? =
        packs.filter { it.manifest.track == pack.manifest.track && it.manifest.order < pack.manifest.order }.lastOrNull()

    fun next(pack: GradePack): GradePack? =
        packs.firstOrNull { it.manifest.track == pack.manifest.track && it.manifest.order > pack.manifest.order }

    /** Whether [pack]'s own gate is met (which is what unlocks the next pack). */
    fun gateStatus(pack: GradePack, progress: Map<String, StandardMasteryProgress>): PilotTierAdvanceStatus {
        val codes = pack.gateCodes
        val base = MasteryEngine.evaluateTierAdvance(pack.manifest.grade, codes, progress)
        val rule = pack.manifest.gate
        val mastered = codes.isNotEmpty() && codes.all { (progress[it]?.stage ?: MasteryStage.NOT_STARTED).isAtLeast(MasteryStage.MASTERED) }
        val meets = base.retainedFraction >= rule.retainedFraction
        return base.copy(
            allMastered = mastered,
            meetsRetentionThreshold = meets,
            eligible = (mastered || !rule.allMastered) && meets
        )
    }

    /** A pack is unlocked when it is available and the previous pack on its track has met its gate. */
    fun isUnlocked(pack: GradePack, progress: Map<String, StandardMasteryProgress>): Boolean {
        if (pack.manifest.status != PackStatus.AVAILABLE) return false
        val prev = previous(pack) ?: return true
        return gateStatus(prev, progress).eligible
    }

    /** The pack id for a standard code; falls back to the built-in grade packs for codes not installed. */
    fun packIdFor(code: String): String = byCode[code]?.id ?: defaultPackIdFor(code)

    companion object {
        const val INDEX_PATH = "packs/index.json"
        const val GRADE_6_PACK_ID = "ccssm-grade-6"
        const val GRADE_7_PREVIEW_PACK_ID = "ccssm-grade-7-rp-preview"

        val EMPTY = GradePackRegistry(emptyList())

        /** The pack a stored progress row belongs to before packs existed (used by the v19 -> v20 migration). */
        fun defaultPackIdFor(code: String): String = if (code.startsWith("7.")) GRADE_7_PREVIEW_PACK_ID else GRADE_6_PACK_ID

        /**
         * Loads every pack listed in [INDEX_PATH] using [read] (asset path -> text, or null if absent).
         * [extra] adds packs from somewhere else (tests). A pack that fails to load is skipped and
         * reported through [onError] so one bad download can never stop the app from starting.
         */
        fun load(
            read: (String) -> String?,
            extra: List<GradePack> = emptyList(),
            onError: (String, Throwable) -> Unit = { _, _ -> }
        ): GradePackRegistry {
            val index = read(INDEX_PATH)?.let { JSONArray(it) } ?: JSONArray()
            val packs = (0 until index.length()).mapNotNull { i ->
                val dir = "packs/" + index.getString(i)
                try {
                    loadPack(dir, read)
                } catch (t: Throwable) {
                    onError(dir, t); null
                }
            }
            return GradePackRegistry(packs + extra)
        }

        /** Loads one pack folder ([dir] holds manifest.json and, for data packs, content.json). */
        fun loadPack(dir: String, read: (String) -> String?): GradePack {
            val manifestText = read("$dir/manifest.json") ?: error("$dir/manifest.json is missing")
            val root = JSONObject(manifestText)
            val manifest = PackJson.parseManifest(root)
            require(manifest.schemaVersion <= PackFormat.SCHEMA_VERSION) { "${manifest.id} needs pack schema ${manifest.schemaVersion}; this app reads ${PackFormat.SCHEMA_VERSION}" }
            require(manifest.minAppVersionCode <= PackFormat.APP_VERSION_CODE) { "${manifest.id} needs app version ${manifest.minAppVersionCode} or newer" }
            val content = root.optString("content").ifBlank { null }?.let { name ->
                JSONObject(read("$dir/$name") ?: error("$dir/$name is missing"))
            }
            val curriculumRef = root.optJSONObject("curriculum")
            val curriculum = when {
                curriculumRef != null -> {
                    val files = PackJson.strings(curriculumRef.getJSONArray("files"))
                    val merged = RpMasteryJson.merge(files.map { f -> RpMasteryJson.parse(read(f) ?: error("$f is missing")) })
                    val grade = curriculumRef.optInt("grade", manifest.grade)
                    merged.copy(pilotId = manifest.id, standards = merged.standards.filter { it.grade == grade })
                }
                content != null -> PackJson.parseStandards(manifest.id, content.getJSONArray("standards"))
                else -> error("${manifest.id} has neither curriculum files nor content")
            }
            val formulas = PackJson.parseFormulas(content?.optJSONArray("formulas") ?: root.optJSONArray("formulas"))
            val applets = PackJson.parseApplets(content?.optJSONArray("applets") ?: root.optJSONArray("applets"))
            val plugin = manifest.plugin?.let { PackPlugins.get(it) ?: error("${manifest.id} needs plugin '$it', which this app does not have") }
                ?: TemplateGeneratorPlugin(
                    manifest.id,
                    PackJson.parseTemplates(content?.optJSONArray("templates")),
                    PackJson.parseConceptual(content?.optJSONArray("conceptual"))
                )
            return GradePack(manifest, curriculum, plugin, formulas, applets, builtIn = manifest.plugin != null)
        }

        /** Reads pack files from the classpath, falling back to the source tree (JVM unit tests). */
        fun classpathReader(): (String) -> String? = { path ->
            val stream = Thread.currentThread().contextClassLoader?.getResourceAsStream(path)
                ?: GradePackRegistry::class.java.classLoader?.getResourceAsStream(path)
            stream?.bufferedReader()?.use { it.readText() }
                ?: listOf("src/test/resources/$path", "src/main/assets/$path", "app/src/test/resources/$path", "app/src/main/assets/$path")
                    .map(::File).firstOrNull { it.exists() }?.readText()
        }
    }
}

/**
 * The registry the running app uses. [com.example.data.repository.MasteryRepository] sets it when
 * it loads the catalog; generators look up non-built-in packs here.
 */
object GradePacks {
    @Volatile
    var registry: GradePackRegistry = GradePackRegistry.EMPTY
}
