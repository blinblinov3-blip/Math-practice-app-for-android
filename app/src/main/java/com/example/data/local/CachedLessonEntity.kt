package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.domain.model.FoundationalLesson
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.InteractiveLesson
import com.example.domain.model.LessonVisualType
import com.example.domain.model.MathTier
import com.example.domain.model.MisconceptionNote
import com.example.domain.model.ParameterSpec
import com.example.domain.model.PedagogicalTheorySpec
import com.example.domain.model.StandardMiniLesson
import com.example.domain.model.StandardQuickCheck
import com.example.domain.model.StandardTopic
import com.example.domain.model.WorkedExample

@Entity(
    tableName = "cached_lessons",
    indices = [
        Index(value = ["tierLevel", "highSchoolTrack"]),
        Index(value = ["isCachedOffline"])
    ]
)
data class CachedLessonEntity(
    @PrimaryKey val id: String,
    val tierLevel: Int,
    val highSchoolTrack: String,
    val title: String,
    val subtitle: String,
    val intuition: String,
    val keyFormula: String,
    val engineeringNote: String,
    val visualType: String,
    val param1Label: String,
    val param1Min: Float,
    val param1Max: Float,
    val param1Default: Float,
    val param1Unit: String,
    val param2Label: String,
    val param2Min: Float,
    val param2Max: Float,
    val param2Default: Float,
    val param2Unit: String,
    val exampleProblem: String,
    val exampleSteps: List<String>,
    val exampleConclusion: String,
    val checkQuestion: String,
    val checkOptions: List<String>,
    val checkCorrectIndex: Int,
    val checkExplanation: String,
    val standardBadge: String,
    val theorySpec: PedagogicalTheorySpec = PedagogicalTheorySpec(),
    val isCachedOffline: Boolean = true,
    val cacheVersion: Int = CURRENT_CACHE_VERSION,
    val cachedAtMillis: Long = 0L,
    val lastVerifiedAtMillis: Long = 0L
) {
    fun toDomain(standards: List<CachedStandardEntity>): InteractiveLesson {
        val sortedStandards = standards.sortedBy { it.orderIndex }
        val resolvedTier = MathTier.fromLevel(tierLevel)
        val resolvedVisual = LessonVisualType.entries.firstOrNull { it.name == visualType }
            ?: LessonVisualType.LINEAR_SLOPE
        val topics = if (sortedStandards.isNotEmpty()) {
            sortedStandards.map { it.toStandardTopic() }
        } else {
            val parsedTrack = HighSchoolTrack.entries.firstOrNull { it.name == highSchoolTrack }
                ?: HighSchoolTrack.CCSSM_TRADITIONAL
            resolvedTier.standardTopics(parsedTrack)
        }
        return InteractiveLesson(
            id = id,
            tier = resolvedTier,
            title = title,
            subtitle = subtitle,
            intuition = intuition,
            keyFormula = keyFormula,
            engineeringNote = engineeringNote,
            visualType = resolvedVisual,
            param1 = ParameterSpec(
                label = param1Label,
                min = param1Min,
                max = param1Max,
                defaultValue = param1Default,
                unit = param1Unit
            ),
            param2 = ParameterSpec(
                label = param2Label,
                min = param2Min,
                max = param2Max,
                defaultValue = param2Default,
                unit = param2Unit
            ),
            workedExample = WorkedExample(
                problem = exampleProblem,
                steps = exampleSteps,
                conclusion = exampleConclusion
            ),
            checkQuestion = checkQuestion,
            checkOptions = checkOptions,
            checkCorrectIndex = checkCorrectIndex,
            checkExplanation = checkExplanation,
            standardBadge = standardBadge,
            standardTopics = topics,
            standardLessons = sortedStandards.map { it.toStandardMiniLesson() },
            theorySpec = theorySpec
        )
    }

    companion object {
        const val CURRENT_CACHE_VERSION = 3

        fun fromDomain(
            lesson: InteractiveLesson,
            track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
            isCachedOffline: Boolean = true,
            nowMillis: Long = System.currentTimeMillis()
        ): CachedLessonEntity = CachedLessonEntity(
            id = lesson.id,
            tierLevel = lesson.tier.level,
            highSchoolTrack = track.name,
            title = lesson.title,
            subtitle = lesson.subtitle,
            intuition = lesson.intuition,
            keyFormula = lesson.keyFormula,
            engineeringNote = lesson.engineeringNote,
            visualType = lesson.visualType.name,
            param1Label = lesson.param1.label,
            param1Min = lesson.param1.min,
            param1Max = lesson.param1.max,
            param1Default = lesson.param1.defaultValue,
            param1Unit = lesson.param1.unit,
            param2Label = lesson.param2.label,
            param2Min = lesson.param2.min,
            param2Max = lesson.param2.max,
            param2Default = lesson.param2.defaultValue,
            param2Unit = lesson.param2.unit,
            exampleProblem = lesson.workedExample.problem,
            exampleSteps = lesson.workedExample.steps,
            exampleConclusion = lesson.workedExample.conclusion,
            checkQuestion = lesson.checkQuestion,
            checkOptions = lesson.checkOptions,
            checkCorrectIndex = lesson.checkCorrectIndex,
            checkExplanation = lesson.checkExplanation,
            standardBadge = lesson.standardBadge,
            theorySpec = lesson.theorySpec,
            isCachedOffline = isCachedOffline,
            cacheVersion = CURRENT_CACHE_VERSION,
            cachedAtMillis = nowMillis,
            lastVerifiedAtMillis = nowMillis
        )
    }
}

@Entity(
    tableName = "cached_standards",
    primaryKeys = ["lessonId", "standardCode"],
    foreignKeys = [
        ForeignKey(
            entity = CachedLessonEntity::class,
            parentColumns = ["id"],
            childColumns = ["lessonId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["lessonId"]),
        Index(value = ["tierLevel", "highSchoolTrack"]),
        Index(value = ["standardCode"]),
        Index(value = ["isCachedOffline"])
    ]
)
data class CachedStandardEntity(
    val lessonId: String,
    val standardCode: String,
    val orderIndex: Int,
    val tierLevel: Int,
    val highSchoolTrack: String,
    val title: String,
    val summary: String,
    val keyFormula: String,
    val exampleProblem: String,
    val exampleSteps: List<String>,
    val exampleConclusion: String,
    val realWorldApplication: String = "",
    val regularChecks: List<StandardQuickCheck>,
    val increasedChecks: List<StandardQuickCheck>,
    val maximumChecks: List<StandardQuickCheck>,
    val isCachedOffline: Boolean = true,
    val cachedAtMillis: Long = 0L
) {
    fun toStandardTopic(): StandardTopic = StandardTopic(
        code = standardCode,
        title = title
    )

    fun toStandardMiniLesson(): StandardMiniLesson = StandardMiniLesson(
        standardCode = standardCode,
        title = title,
        summary = summary,
        keyFormula = keyFormula,
        miniExample = WorkedExample(
            problem = exampleProblem,
            steps = exampleSteps,
            conclusion = exampleConclusion
        ),
        realWorldApplication = realWorldApplication,
        regularChecks = regularChecks,
        increasedChecks = increasedChecks,
        maximumChecks = maximumChecks
    )

    companion object {
        fun fromLesson(
            lesson: InteractiveLesson,
            track: HighSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL,
            isCachedOffline: Boolean = true,
            nowMillis: Long = System.currentTimeMillis()
        ): List<CachedStandardEntity> {
            val miniByCode = lesson.standardLessons.associateBy { it.standardCode }
            return lesson.standardTopics.mapIndexed { index, topic ->
                val mini = miniByCode[topic.code]
                CachedStandardEntity(
                    lessonId = lesson.id,
                    standardCode = topic.code,
                    orderIndex = index,
                    tierLevel = lesson.tier.level,
                    highSchoolTrack = track.name,
                    title = topic.title,
                    summary = mini?.summary ?: topic.title,
                    keyFormula = mini?.keyFormula ?: lesson.keyFormula,
                    exampleProblem = mini?.miniExample?.problem ?: lesson.workedExample.problem,
                    exampleSteps = mini?.miniExample?.steps ?: lesson.workedExample.steps,
                    exampleConclusion = mini?.miniExample?.conclusion ?: lesson.workedExample.conclusion,
                    realWorldApplication = mini?.realWorldApplication.orEmpty(),
                    regularChecks = mini?.regularChecks.orEmpty(),
                    increasedChecks = mini?.increasedChecks.orEmpty(),
                    maximumChecks = mini?.maximumChecks.orEmpty(),
                    isCachedOffline = isCachedOffline,
                    cachedAtMillis = nowMillis
                )
            }
        }
    }
}

data class CachedLessonWithStandards(
    @Embedded val lesson: CachedLessonEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "lessonId"
    )
    val standards: List<CachedStandardEntity>
) {
    fun toDomain(): InteractiveLesson = lesson.toDomain(standards)
}

@Entity(
    tableName = "cached_foundations",
    indices = [
        Index(value = ["orderIndex"]),
        Index(value = ["isReviewed"])
    ]
)
data class CachedFoundationEntity(
    @PrimaryKey val id: String,
    val orderIndex: Int,
    val title: String,
    val subtitle: String,
    val standardTag: String,
    val coreFormulaBanner: String,
    val intuition: String,
    val axiomsAndTheorems: List<String>,
    val nctmConceptBridge: String,
    val nctmRepresentations: List<String>,
    val nctmInquiryPrompts: List<String>,
    val amteProgressionLink: String,
    val amteMisconceptions: List<MisconceptionNote>,
    val exampleProblem: String,
    val exampleSteps: List<String>,
    val exampleConclusion: String,
    val realWorldConnection: String,
    val isReviewed: Boolean = false,
    val reviewedAtMillis: Long? = null,
    val cacheVersion: Int = CachedLessonEntity.CURRENT_CACHE_VERSION,
    val cachedAtMillis: Long = 0L
) {
    fun toDomain(): FoundationalLesson = FoundationalLesson(
        id = id,
        orderIndex = orderIndex,
        title = title,
        subtitle = subtitle,
        standardTag = standardTag,
        coreFormulaBanner = coreFormulaBanner,
        intuition = intuition,
        axiomsAndTheorems = axiomsAndTheorems,
        nctmConceptBridge = nctmConceptBridge,
        nctmRepresentations = nctmRepresentations,
        nctmInquiryPrompts = nctmInquiryPrompts,
        amteProgressionLink = amteProgressionLink,
        amteMisconceptions = amteMisconceptions,
        workedExample = WorkedExample(
            problem = exampleProblem,
            steps = exampleSteps,
            conclusion = exampleConclusion
        ),
        realWorldConnection = realWorldConnection,
        isReviewed = isReviewed
    )

    companion object {
        fun fromDomain(
            lesson: FoundationalLesson,
            isReviewed: Boolean = lesson.isReviewed,
            reviewedAtMillis: Long? = null,
            nowMillis: Long = System.currentTimeMillis()
        ): CachedFoundationEntity = CachedFoundationEntity(
            id = lesson.id,
            orderIndex = lesson.orderIndex,
            title = lesson.title,
            subtitle = lesson.subtitle,
            standardTag = lesson.standardTag,
            coreFormulaBanner = lesson.coreFormulaBanner,
            intuition = lesson.intuition,
            axiomsAndTheorems = lesson.axiomsAndTheorems,
            nctmConceptBridge = lesson.nctmConceptBridge,
            nctmRepresentations = lesson.nctmRepresentations,
            nctmInquiryPrompts = lesson.nctmInquiryPrompts,
            amteProgressionLink = lesson.amteProgressionLink,
            amteMisconceptions = lesson.amteMisconceptions,
            exampleProblem = lesson.workedExample.problem,
            exampleSteps = lesson.workedExample.steps,
            exampleConclusion = lesson.workedExample.conclusion,
            realWorldConnection = lesson.realWorldConnection,
            isReviewed = isReviewed,
            reviewedAtMillis = reviewedAtMillis,
            cacheVersion = CachedLessonEntity.CURRENT_CACHE_VERSION,
            cachedAtMillis = nowMillis
        )
    }
}
