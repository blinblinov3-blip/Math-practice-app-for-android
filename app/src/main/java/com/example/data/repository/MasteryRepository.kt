package com.example.data.repository

import android.content.Context
import com.example.data.local.MasteryDao
import com.example.data.local.AnswerKindEventEntity
import com.example.data.local.MisconceptionEventEntity
import com.example.data.local.StatsDao
import com.example.data.local.MasteryPrerequisiteEntity
import com.example.data.local.MasteryStandardEntity
import com.example.data.local.MasteryStandardProgressEntity
import com.example.data.local.MasterySubSkillEntity
import com.example.data.local.MasterySubSkillProgressEntity
import com.example.domain.mastery.EpochClock
import com.example.domain.mastery.MasteryCurriculum
import com.example.domain.mastery.MasteryEngine
import com.example.domain.mastery.MasteryItemKind
import com.example.domain.mastery.MasteryProblemMeta
import com.example.domain.mastery.MasteryStage
import com.example.domain.mastery.PilotDailyMixer
import com.example.domain.mastery.PilotSlotKind
import com.example.domain.mastery.PilotTierAdvanceStatus
import com.example.domain.mastery.RpMasteryGenerators
import com.example.domain.mastery.RpMasteryJson
import com.example.domain.mastery.StandardMasteryProgress
import com.example.domain.mastery.SubSkillProgress
import com.example.domain.model.MathProblem
import com.example.domain.model.MathTier
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

data class MasteryAnswerResult(
    val progress: StandardMasteryProgress,
    val misconceptionExplanation: String? = null,
    val suggestedPrerequisiteCode: String? = null
)

@Singleton
class MasteryRepository(
    private val masteryDao: MasteryDao,
    private val clock: EpochClock,
    private val catalogLoader: () -> MasteryCurriculum,
    private val statsDao: StatsDao? = null
) {
    @Inject
    constructor(
        masteryDao: MasteryDao,
        clock: EpochClock,
        statsDao: StatsDao,
        @ApplicationContext context: Context
    ) : this(
        masteryDao = masteryDao,
        clock = clock,
        statsDao = statsDao,
        catalogLoader = {
            // Grade packs are discovered from assets/packs; the merged curriculum is the same one the
            // app built from its two catalog files before packs existed.
            val registry = com.example.domain.packs.GradePackRegistry.load(
                read = { path ->
                    try {
                        context.assets.open(path).bufferedReader().use { it.readText() }
                    } catch (e: java.io.IOException) {
                        null
                    }
                },
                onError = { dir, t -> android.util.Log.w("GradePacks", "Skipped pack $dir: ${t.message}") }
            )
            com.example.domain.packs.GradePacks.registry = registry
            if (registry.packs.isNotEmpty()) {
                registry.mergedCurriculum()
            } else {
                val texts = (listOf(RpMasteryJson.ASSET_PATH) + RpMasteryJson.EXTRA_ASSET_PATHS).map { path ->
                    context.assets.open(path).bufferedReader().use { it.readText() }
                }
                RpMasteryJson.merge(texts.map(RpMasteryJson::parse))
            }
        }
    )

    constructor(
        masteryDao: MasteryDao,
        clock: EpochClock,
        curriculum: MasteryCurriculum,
        statsDao: StatsDao? = null
    ) : this(masteryDao, clock, { curriculum }, statsDao)

    val curriculum: MasteryCurriculum by lazy { catalogLoader() }

    val progressFlow: Flow<Map<String, StandardMasteryProgress>> = combine(
        masteryDao.observeStandardProgress(),
        masteryDao.observeSubSkillProgress()
    ) { standards, skills ->
        val skillsByStandard = skills.map { it.toDomain() }.groupBy { it.standardCode }
        standards.associate { row ->
            val skillMap = skillsByStandard[row.standardCode].orEmpty().associateBy { it.subSkillId }
            row.standardCode to row.toDomain(skillMap)
        }
    }

    val dueReviewCountFlow: Flow<Int> = progressFlow.map { map ->
        MasteryEngine.dueReviews(map.values, clock.todayEpochDay()).size
    }

    /**
     * Part of a complete reset: erases every learner row (mastery stages, sub-skill attempts,
     * review schedule, misconception log, understanding log). The catalog itself is re-seeded.
     */
    suspend fun clearLearnerData() {
        masteryDao.clearSubSkillProgress()
        masteryDao.clearStandardProgress()
        statsDao?.clearMisconceptionEvents()
        statsDao?.clearAnswerKindEvents()
        ensureSeeded()
    }

    suspend fun ensureSeeded() {
        val catalog = curriculum
        val standardEntities = catalog.standards.mapIndexed { index, standard ->
            MasteryStandardEntity(
                code = standard.code,
                grade = standard.grade,
                clusterCode = standard.clusterCode,
                clusterTitle = standard.clusterTitle,
                officialWording = standard.officialWording,
                officialExamplesJson = JSONArray(standard.officialExamples).toString(),
                officialFootnote = standard.officialFootnote,
                sortOrder = if (standard.teachingOrder > 0) standard.teachingOrder else index
            )
        }
        val subSkillEntities = catalog.standards.flatMap { standard ->
            standard.subSkills.map { skill ->
                MasterySubSkillEntity(
                    id = skill.id,
                    standardCode = standard.code,
                    title = skill.title,
                    description = skill.description,
                    sortOrder = skill.sortOrder,
                    officialWording = skill.officialWording,
                    explanation = skill.lesson.explanation,
                    workedExample = skill.lesson.workedExampleText,
                    realWorldApplication = skill.lesson.realWorldApplication
                )
            }
        }
        val prereqEntities = catalog.standards.flatMap { standard ->
            standard.prerequisites.map { prereq ->
                MasteryPrerequisiteEntity(
                    standardCode = standard.code,
                    prerequisiteCode = prereq
                )
            }
        }
        masteryDao.upsertStandards(standardEntities)
        masteryDao.upsertSubSkills(subSkillEntities)
        masteryDao.deletePrerequisites()
        masteryDao.upsertPrerequisites(prereqEntities)
    }

    fun isPilotStandard(code: String): Boolean = curriculum.standardsByCode.containsKey(code)

    fun isPilotProblem(problem: MathProblem): Boolean = problem.masteryMeta != null

    suspend fun snapshot(): Map<String, StandardMasteryProgress> {
        val skills = masteryDao.getSubSkillProgress().map { it.toDomain() }.groupBy { it.standardCode }
        return masteryDao.getStandardProgress().associate { row ->
            row.standardCode to row.toDomain(
                skills[row.standardCode].orEmpty().associateBy { it.subSkillId }
            )
        }
    }

    suspend fun progressFor(code: String): StandardMasteryProgress {
        val skills = masteryDao.getSubSkillProgressForStandard(code)
            .map { it.toDomain() }
            .associateBy { it.subSkillId }
        return masteryDao.getStandardProgress(code)?.toDomain(skills)
            ?: StandardMasteryProgress(standardCode = code)
    }

    suspend fun markLessonOpened(standardCode: String): StandardMasteryProgress {
        ensureSeeded()
        val now = clock.nowMillis()
        val next = MasteryEngine.applyLessonOpened(progressFor(standardCode), now)
        persist(next)
        return next
    }

    /**
     * Marks a sub-skill lesson as opened/read. This is the only allowed mastery
     * side effect of opening a dedicated lesson page: the sub-skill is flagged,
     * the parent standard is flagged, and NOT_STARTED is promoted to LEARNED.
     * Lesson practice must never call [recordAnswer].
     */
    suspend fun markSubSkillLessonOpened(subSkillId: String): StandardMasteryProgress? {
        ensureSeeded()
        val skill = curriculum.subSkillsById[subSkillId] ?: return null
        val now = clock.nowMillis()
        var progress = progressFor(skill.standardCode)
        val existing = progress.subSkillProgress[subSkillId]
            ?: SubSkillProgress(subSkillId = subSkillId, standardCode = skill.standardCode)
        val updatedSkill = existing.copy(
            lessonOpenedAtMillis = existing.lessonOpenedAtMillis ?: now,
            updatedAtMillis = now
        )
        progress = progress.copy(
            subSkillProgress = progress.subSkillProgress + (subSkillId to updatedSkill)
        )
        progress = MasteryEngine.applyLessonOpened(progress, now)
        persist(progress)
        return progress
    }

    suspend fun unreadHowToStandardCodes(problem: MathProblem): List<String> {
        val meta = problem.masteryMeta ?: return emptyList()
        val progress = progressFor(meta.standardCode)
        return if (progress.lessonOpened) emptyList() else listOf(meta.standardCode)
    }

    /** Logs whether an answered item was an understanding or a procedure item (for the Stats split). */
    suspend fun logAnswerKind(meta: MasteryProblemMeta, isCorrect: Boolean, source: String) {
        statsDao?.insertAnswerKindEvent(
            AnswerKindEventEntity(
                standardCode = meta.standardCode,
                conceptual = meta.conceptual,
                isCorrect = isCorrect,
                source = source,
                epochDay = clock.todayEpochDay(),
                timestampMillis = clock.nowMillis()
            )
        )
    }

    suspend fun recordAnswer(
        meta: MasteryProblemMeta,
        isCorrect: Boolean,
        userAnswer: String
    ): MasteryAnswerResult {
        ensureSeeded()
        val now = clock.nowMillis()
        val today = clock.todayEpochDay()
        var progress = progressFor(meta.standardCode)
        val existingSkill = progress.subSkillProgress[meta.subSkillId]
            ?: SubSkillProgress(subSkillId = meta.subSkillId, standardCode = meta.standardCode)
        val misconception = if (isCorrect) null else meta.explanationFor(userAnswer)
        val updatedSkill = existingSkill.copy(
            attemptCount = existingSkill.attemptCount + 1,
            correctCount = existingSkill.correctCount + if (isCorrect) 1 else 0,
            consecutiveCorrect = if (isCorrect) existingSkill.consecutiveCorrect + 1 else 0,
            lastCorrectAtMillis = if (isCorrect) now else existingSkill.lastCorrectAtMillis,
            lastMissMisconception = if (isCorrect) null else (meta.taggedChoices.firstOrNull {
                it.answer.trim().equals(userAnswer.trim(), ignoreCase = true)
            }?.misconceptionId),
            updatedAtMillis = now
        )
        progress = progress.copy(
            subSkillProgress = progress.subSkillProgress + (meta.subSkillId to updatedSkill)
        )
        logAnswerKind(meta, isCorrect, source = "practice")
        updatedSkill.lastMissMisconception?.let { tag ->
            statsDao?.insertMisconceptionEvent(
                MisconceptionEventEntity(
                    standardCode = meta.standardCode,
                    subSkillId = meta.subSkillId,
                    misconceptionId = tag,
                    epochDay = today,
                    timestampMillis = now
                )
            )
        }
        progress = when (meta.itemKind) {
            MasteryItemKind.GUIDED -> MasteryEngine.applyGuidedResult(progress, isCorrect, now)
            MasteryItemKind.PRACTICE, MasteryItemKind.INTERLEAVED ->
                if (progress.stage == MasteryStage.LEARNED) {
                    MasteryEngine.applyPracticeResult(progress, meta.difficulty, isCorrect, now)
                } else {
                    MasteryEngine.applyMissTracking(progress, isCorrect, now)
                }
            MasteryItemKind.MIXED_CHECK -> MasteryEngine.applyMixedCheckResult(
                progress = progress,
                subSkillId = meta.subSkillId,
                isCorrect = isCorrect,
                allSubSkillIds = curriculum.standardsByCode[meta.standardCode]?.subSkills?.map { it.id }.orEmpty(),
                nowMillis = now,
                todayEpochDay = today
            )
            MasteryItemKind.REVIEW -> MasteryEngine.applyReviewResult(
                progress = progress,
                isCorrect = isCorrect,
                nowMillis = now,
                todayEpochDay = today
            )
        }
        val prereqs = curriculum.standardsByCode[meta.standardCode]?.prerequisites.orEmpty()
        val stages = snapshot().mapValues { it.value.stage } + (progress.standardCode to progress.stage)
        progress = MasteryEngine.withSuggestedPrerequisite(progress, prereqs, stages)
        persist(progress)
        return MasteryAnswerResult(
            progress = progress,
            misconceptionExplanation = misconception,
            suggestedPrerequisiteCode = progress.suggestedPrerequisiteCode
        )
    }

    /**
     * Placement credit: moves each standard up to PRACTICED (ladder complete) without touching
     * anything already at PRACTICED or beyond. It never sets MASTERED/RETAINED, so the mixed
     * mastery check and spaced reviews still happen. Returns the codes that changed.
     */
    suspend fun applyPlacementCredit(codes: Collection<String>): List<String> {
        ensureSeeded()
        val now = clock.nowMillis()
        val changed = mutableListOf<String>()
        codes.distinct().filter { curriculum.standardsByCode.containsKey(it) }.forEach { code ->
            val current = progressFor(code)
            if (current.stage.isAtLeast(MasteryStage.PRACTICED)) return@forEach
            persist(
                current.copy(
                    stage = MasteryStage.PRACTICED,
                    learnedAtMillis = current.learnedAtMillis ?: now,
                    practicedAtMillis = now,
                    practiceLadderIndex = 3,
                    consecutiveMisses = 0,
                    updatedAtMillis = now
                )
            )
            changed += code
        }
        return changed
    }

    suspend fun dueReviews(): List<StandardMasteryProgress> {
        ensureSeeded()
        return MasteryEngine.dueReviews(snapshot().values, clock.todayEpochDay())
    }

    suspend fun dueReviewCount(): Int = dueReviews().size

    fun isCovered(progress: StandardMasteryProgress?): Boolean {
        val stage = progress?.stage ?: return false
        return stage.isAtLeast(MasteryStage.MASTERED)
    }

    suspend fun shouldMixPilotDaily(tier: MathTier): Boolean {
        if (tier != MathTier.GRADE_6_CCSSM && tier != MathTier.GRADE_7_CCSSM) return false
        val snap = snapshot()
        if (MasteryEngine.dueReviews(snap.values, clock.todayEpochDay()).isNotEmpty()) return true
        return snap.values.any { it.stage.isAtLeast(MasteryStage.LEARNED) }
    }

    suspend fun generatePilotDailyProblems(
        tier: MathTier,
        epochDay: Long,
        slotCount: Int = 6
    ): List<MathProblem> {
        ensureSeeded()
        val grade = if (tier == MathTier.GRADE_6_CCSSM) 6 else 7
        val catalogStandards = curriculum.standardsForGrade(grade)
        val snap = snapshot()
        val due = MasteryEngine.dueReviews(
            catalogStandards.map { snap[it.code] ?: StandardMasteryProgress(it.code) },
            clock.todayEpochDay()
        )
        val active = catalogStandards.filter { standard ->
            (snap[standard.code]?.stage ?: MasteryStage.NOT_STARTED).isAtLeast(MasteryStage.LEARNED)
        }
        val plan = PilotDailyMixer.plan(
            slotCount = slotCount,
            dueReviewCodes = due.map { it.standardCode },
            activeStandardCodes = active.map { it.code },
            seed = epochDay * 17L + tier.level
        )
        val rng = Random(epochDay * 1009L + tier.level * 97L + 13L)
        val usedReviews = plan.reviewStandardCodes.toMutableList()
        val activeCycle = (plan.activeStandardCodes.ifEmpty { catalogStandards.map { it.code } }).toMutableList()
        var activeIndex = 0
        return plan.slots.mapIndexed { index, kind ->
            when (kind) {
                PilotSlotKind.REVIEW -> {
                    val code = usedReviews.removeFirstOrNull()
                        ?: catalogStandards.first().code
                    problemFor(code, MasteryItemKind.REVIEW, snap[code], rng, "${epochDay}_${tier.level}_${index}_rev")
                }
                PilotSlotKind.ACTIVE -> {
                    val code = activeCycle[activeIndex % activeCycle.size]
                    activeIndex += 1
                    problemFor(code, MasteryItemKind.PRACTICE, snap[code], rng, "${epochDay}_${tier.level}_${index}_act")
                }
                PilotSlotKind.INTERLEAVED -> {
                    val code = catalogStandards.random(rng).code
                    problemFor(code, MasteryItemKind.INTERLEAVED, snap[code], rng, "${epochDay}_${tier.level}_${index}_int")
                }
            }
        }
    }

    fun generateGuidedProblem(standardCode: String, seed: Long): MathProblem {
        val standard = curriculum.standardsByCode.getValue(standardCode)
        val skill = standard.subSkills.first()
        return RpMasteryGenerators.generate(
            standard = standard,
            subSkill = skill,
            difficulty = com.example.domain.mastery.MasteryDifficulty.BASIC,
            kind = MasteryItemKind.GUIDED,
            rng = kotlin.random.Random(seed),
            id = "guided_${standardCode}_$seed"
        )
    }

    fun generatePracticeProblem(
        standardCode: String,
        progress: StandardMasteryProgress,
        seed: Long
    ): MathProblem {
        val standard = curriculum.standardsByCode.getValue(standardCode)
        val skill = when {
            progress.stage == MasteryStage.PRACTICED -> {
                val pending = standard.subSkills.firstOrNull { skill ->
                    progress.subSkillProgress[skill.id]?.mixedCheckPassed != true
                } ?: standard.subSkills.first()
                pending
            }
            else -> standard.subSkills[seed.mod(standard.subSkills.size.toLong()).toInt()]
        }
        val kind = when (progress.stage) {
            MasteryStage.NOT_STARTED, MasteryStage.LEARNED ->
                if (!progress.stage.isAtLeast(MasteryStage.LEARNED)) MasteryItemKind.GUIDED
                else MasteryItemKind.PRACTICE
            MasteryStage.PRACTICED -> MasteryItemKind.MIXED_CHECK
            MasteryStage.MASTERED, MasteryStage.RETAINED -> MasteryItemKind.REVIEW
        }
        val difficulty = when (kind) {
            MasteryItemKind.GUIDED -> com.example.domain.mastery.MasteryDifficulty.BASIC
            MasteryItemKind.MIXED_CHECK, MasteryItemKind.REVIEW, MasteryItemKind.INTERLEAVED ->
                com.example.domain.mastery.MasteryDifficulty.MEDIUM
            MasteryItemKind.PRACTICE -> MasteryEngine.nextPracticeDifficulty(progress)
        }
        return RpMasteryGenerators.generate(
            standard = standard,
            subSkill = skill,
            difficulty = difficulty,
            kind = kind,
            rng = kotlin.random.Random(seed),
            id = "practice_${standardCode}_${kind}_$seed"
        )
    }

    fun tierAdvanceStatus(
        tierLevel: Int,
        progress: Map<String, StandardMasteryProgress>
    ): PilotTierAdvanceStatus? {
        val required = requiredCodesForTier(tierLevel)
        if (required.isEmpty()) return null
        return MasteryEngine.evaluateTierAdvance(tierLevel, required, progress)
    }

    fun requiredCodesForTier(tierLevel: Int): List<String> = when (tierLevel) {
        1 -> curriculum.standardsForGrade(6).map { it.code }
        2 -> curriculum.standardsForGrade(7).map { it.code }.ifEmpty {
            MasteryEngine.requiredCodesForTier(2)
        }
        else -> MasteryEngine.requiredCodesForTier(tierLevel)
    }

    private fun problemFor(
        code: String,
        kind: MasteryItemKind,
        progress: StandardMasteryProgress?,
        rng: Random,
        id: String
    ): MathProblem {
        val standard = curriculum.standardsByCode.getValue(code)
        val skill = standard.subSkills.random(rng)
        val difficulty = when (kind) {
            MasteryItemKind.GUIDED -> com.example.domain.mastery.MasteryDifficulty.BASIC
            MasteryItemKind.PRACTICE ->
                MasteryEngine.nextPracticeDifficulty(progress ?: StandardMasteryProgress(code))
            MasteryItemKind.MIXED_CHECK, MasteryItemKind.REVIEW, MasteryItemKind.INTERLEAVED ->
                com.example.domain.mastery.MasteryDifficulty.entries.random(rng)
        }
        val resolvedKind = when {
            kind == MasteryItemKind.PRACTICE && (progress?.stage == MasteryStage.PRACTICED) ->
                MasteryItemKind.MIXED_CHECK
            kind == MasteryItemKind.PRACTICE &&
                (progress == null || !progress.stage.isAtLeast(MasteryStage.LEARNED)) ->
                MasteryItemKind.GUIDED
            else -> kind
        }
        return RpMasteryGenerators.generate(
            standard = standard,
            subSkill = skill,
            difficulty = difficulty,
            kind = resolvedKind,
            rng = rng,
            id = id
        )
    }

    private suspend fun persist(progress: StandardMasteryProgress) {
        masteryDao.upsertStandardProgress(MasteryStandardProgressEntity.fromDomain(progress))
        progress.subSkillProgress.values.forEach { skill ->
            masteryDao.upsertSubSkillProgress(MasterySubSkillProgressEntity.fromDomain(skill))
        }
    }
}
