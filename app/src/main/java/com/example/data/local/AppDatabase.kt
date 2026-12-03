package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        MathProblem::class,
        UserProgressEntity::class,
        StreakEntity::class,
        DailySessionEntity::class,
        ProblemAttemptEntity::class,
        TierProgressEntity::class,
        LessonProgressEntity::class,
        Lesson::class,
        StandardLessonProgressEntity::class,
        CachedLessonEntity::class,
        CachedStandardEntity::class,
        CachedFoundationEntity::class,
        MasteryStandardEntity::class,
        MasterySubSkillEntity::class,
        MasteryPrerequisiteEntity::class,
        MasteryStandardProgressEntity::class,
        MasterySubSkillProgressEntity::class,
        MisconceptionEventEntity::class,
        AnswerKindEventEntity::class,
        com.example.course.data.CourseLessonProgressEntity::class,
        com.example.course.data.CourseSkillTrackEntity::class,
        com.example.course.data.CourseReviewCardEntity::class,
        com.example.course.data.CourseAttemptEntity::class
    ],
    version = 21,
    exportSchema = false
)
@TypeConverters(AxiomTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mathProblemDao(): MathProblemDao
    abstract fun userProgressDao(): UserProgressDao
    abstract fun streakDao(): StreakDao
    abstract fun dailySessionDao(): DailySessionDao
    abstract fun problemAttemptDao(): ProblemAttemptDao
    abstract fun tierProgressDao(): TierProgressDao
    abstract fun lessonProgressDao(): LessonProgressDao
    abstract fun lessonDao(): LessonDao
    abstract fun standardLessonProgressDao(): StandardLessonProgressDao
    abstract fun lessonCacheDao(): LessonCacheDao
    abstract fun masteryDao(): MasteryDao
    abstract fun statsDao(): StatsDao
    abstract fun courseDao(): com.example.course.data.CourseDao

    companion object {
        const val DATABASE_NAME = "axiom_math.db"

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `lesson_progress` (
                        `moduleId` TEXT NOT NULL,
                        `tierLevel` INTEGER NOT NULL,
                        `highSchoolTrack` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `standardBadge` TEXT NOT NULL,
                        `keyFormula` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `checkpointAttempted` INTEGER NOT NULL,
                        `checkpointPassed` INTEGER NOT NULL,
                        `selectedCheckOptionIndex` INTEGER,
                        `savedParam1` REAL,
                        `savedParam2` REAL,
                        `completionCount` INTEGER NOT NULL,
                        `lastOpenedEpochDay` INTEGER,
                        `completedEpochDay` INTEGER,
                        `lastAccessedAtMillis` INTEGER NOT NULL,
                        `completedAtMillis` INTEGER,
                        `isOfflineAvailable` INTEGER NOT NULL,
                        `offlineStatus` TEXT NOT NULL,
                        `offlineCachedAtMillis` INTEGER NOT NULL,
                        `needsSync` INTEGER NOT NULL,
                        `lastSyncedAtMillis` INTEGER,
                        PRIMARY KEY(`moduleId`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_lesson_progress_tierLevel` ON `lesson_progress` (`tierLevel`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_lesson_progress_isCompleted` ON `lesson_progress` (`isCompleted`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_lesson_progress_isOfflineAvailable` ON `lesson_progress` (`isOfflineAvailable`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_lesson_progress_offlineStatus` ON `lesson_progress` (`offlineStatus`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_lesson_progress_lastAccessedAtMillis` ON `lesson_progress` (`lastAccessedAtMillis`)")
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `lessons` (
                        `id` TEXT NOT NULL,
                        `lessonTitle` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `tierLevel` INTEGER NOT NULL,
                        `highSchoolTrack` TEXT NOT NULL,
                        `standardBadge` TEXT NOT NULL,
                        `progress` REAL NOT NULL,
                        `progressPercent` INTEGER NOT NULL,
                        `completionStatus` TEXT NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `isOfflineCached` INTEGER NOT NULL,
                        `offlineCachedAtMillis` INTEGER NOT NULL,
                        `lastUpdatedAtMillis` INTEGER NOT NULL,
                        `completedAtMillis` INTEGER,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_lessons_category` ON `lessons` (`category`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_lessons_tierLevel` ON `lessons` (`tierLevel`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_lessons_completionStatus` ON `lessons` (`completionStatus`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_lessons_isCompleted` ON `lessons` (`isCompleted`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_lessons_isOfflineCached` ON `lessons` (`isOfflineCached`)")
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `standard_lesson_progress` (
                        `moduleId` TEXT NOT NULL,
                        `standardCode` TEXT NOT NULL,
                        `tierLevel` INTEGER NOT NULL,
                        `highSchoolTrack` TEXT NOT NULL,
                        `selectedOptionIndex` INTEGER,
                        `isCompleted` INTEGER NOT NULL,
                        `completedAtMillis` INTEGER,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`moduleId`, `standardCode`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_standard_lesson_progress_moduleId` ON `standard_lesson_progress` (`moduleId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_standard_lesson_progress_tierLevel` ON `standard_lesson_progress` (`tierLevel`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_standard_lesson_progress_isCompleted` ON `standard_lesson_progress` (`isCompleted`)")
            }
        }

        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `standard_lesson_progress` ADD COLUMN `masteryCount` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `standard_lesson_progress` ADD COLUMN `variantOffset` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `standard_lesson_progress` ADD COLUMN `attemptCount` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `standard_lesson_progress` ADD COLUMN `lastAttemptCorrect` INTEGER")
                db.execSQL("UPDATE `standard_lesson_progress` SET `masteryCount` = 3 WHERE `isCompleted` = 1")
            }
        }

        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cached_lessons` (
                        `id` TEXT NOT NULL,
                        `tierLevel` INTEGER NOT NULL,
                        `highSchoolTrack` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `subtitle` TEXT NOT NULL,
                        `intuition` TEXT NOT NULL,
                        `keyFormula` TEXT NOT NULL,
                        `engineeringNote` TEXT NOT NULL,
                        `visualType` TEXT NOT NULL,
                        `param1Label` TEXT NOT NULL,
                        `param1Min` REAL NOT NULL,
                        `param1Max` REAL NOT NULL,
                        `param1Default` REAL NOT NULL,
                        `param1Unit` TEXT NOT NULL,
                        `param2Label` TEXT NOT NULL,
                        `param2Min` REAL NOT NULL,
                        `param2Max` REAL NOT NULL,
                        `param2Default` REAL NOT NULL,
                        `param2Unit` TEXT NOT NULL,
                        `exampleProblem` TEXT NOT NULL,
                        `exampleSteps` TEXT NOT NULL,
                        `exampleConclusion` TEXT NOT NULL,
                        `checkQuestion` TEXT NOT NULL,
                        `checkOptions` TEXT NOT NULL,
                        `checkCorrectIndex` INTEGER NOT NULL,
                        `checkExplanation` TEXT NOT NULL,
                        `standardBadge` TEXT NOT NULL,
                        `isCachedOffline` INTEGER NOT NULL,
                        `cacheVersion` INTEGER NOT NULL,
                        `cachedAtMillis` INTEGER NOT NULL,
                        `lastVerifiedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_lessons_tierLevel_highSchoolTrack` ON `cached_lessons` (`tierLevel`, `highSchoolTrack`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_lessons_isCachedOffline` ON `cached_lessons` (`isCachedOffline`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cached_standards` (
                        `lessonId` TEXT NOT NULL,
                        `standardCode` TEXT NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        `tierLevel` INTEGER NOT NULL,
                        `highSchoolTrack` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `summary` TEXT NOT NULL,
                        `keyFormula` TEXT NOT NULL,
                        `exampleProblem` TEXT NOT NULL,
                        `exampleSteps` TEXT NOT NULL,
                        `exampleConclusion` TEXT NOT NULL,
                        `regularChecks` TEXT NOT NULL,
                        `increasedChecks` TEXT NOT NULL,
                        `maximumChecks` TEXT NOT NULL,
                        `isCachedOffline` INTEGER NOT NULL,
                        `cachedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`lessonId`, `standardCode`),
                        FOREIGN KEY(`lessonId`) REFERENCES `cached_lessons`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_standards_lessonId` ON `cached_standards` (`lessonId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_standards_tierLevel_highSchoolTrack` ON `cached_standards` (`tierLevel`, `highSchoolTrack`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_standards_standardCode` ON `cached_standards` (`standardCode`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_standards_isCachedOffline` ON `cached_standards` (`isCachedOffline`)")
            }
        }

        val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `cached_standards` ADD COLUMN `realWorldApplication` TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `cached_lessons` ADD COLUMN `theorySpec` TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cached_foundations` (
                        `id` TEXT NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `subtitle` TEXT NOT NULL,
                        `standardTag` TEXT NOT NULL,
                        `coreFormulaBanner` TEXT NOT NULL,
                        `intuition` TEXT NOT NULL,
                        `axiomsAndTheorems` TEXT NOT NULL,
                        `nctmConceptBridge` TEXT NOT NULL,
                        `nctmRepresentations` TEXT NOT NULL,
                        `nctmInquiryPrompts` TEXT NOT NULL,
                        `amteProgressionLink` TEXT NOT NULL,
                        `amteMisconceptions` TEXT NOT NULL,
                        `exampleProblem` TEXT NOT NULL,
                        `exampleSteps` TEXT NOT NULL,
                        `exampleConclusion` TEXT NOT NULL,
                        `realWorldConnection` TEXT NOT NULL,
                        `isReviewed` INTEGER NOT NULL,
                        `reviewedAtMillis` INTEGER,
                        `cacheVersion` INTEGER NOT NULL,
                        `cachedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_foundations_orderIndex` ON `cached_foundations` (`orderIndex`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cached_foundations_isReviewed` ON `cached_foundations` (`isReviewed`)")
            }
        }


        /** Adds the local misconception log used by the Stats screen; existing data is untouched. */
        val MIGRATION_17_18 = object : Migration(17, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `misconception_events` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`standardCode` TEXT NOT NULL, " +
                        "`subSkillId` TEXT NOT NULL, " +
                        "`misconceptionId` TEXT NOT NULL, " +
                        "`epochDay` INTEGER NOT NULL, " +
                        "`timestampMillis` INTEGER NOT NULL)"
                )
            }
        }

        /** Adds the understanding-vs-procedure answer log; existing data is untouched. */
        val MIGRATION_18_19 = object : Migration(18, 19) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `answer_kind_events` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`standardCode` TEXT NOT NULL, " +
                        "`conceptual` INTEGER NOT NULL, " +
                        "`isCorrect` INTEGER NOT NULL, " +
                        "`source` TEXT NOT NULL, " +
                        "`epochDay` INTEGER NOT NULL, " +
                        "`timestampMillis` INTEGER NOT NULL)"
                )
            }
        }

        /**
         * Grade packs: tags every progress row with its pack. Purely additive (two columns with a
         * default); no row is deleted or rewritten except to fill in the pack id.
         */
        val MIGRATION_19_20 = object : Migration(19, 20) {
            override fun migrate(db: SupportSQLiteDatabase) {
                for (table in listOf("mastery_standard_progress", "mastery_sub_skill_progress")) {
                    db.execSQL("ALTER TABLE `$table` ADD COLUMN `packId` TEXT NOT NULL DEFAULT '$DEFAULT_PACK_ID'")
                    db.execSQL("UPDATE `$table` SET `packId` = 'ccssm-grade-7-rp-preview' WHERE `standardCode` LIKE '7.%'")
                }
            }
        }

        val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `mastery_sub_skill_progress` ADD COLUMN `lessonOpenedAtMillis` INTEGER"
                )
            }
        }

        val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mastery_standards` (
                        `code` TEXT NOT NULL,
                        `grade` INTEGER NOT NULL,
                        `clusterCode` TEXT NOT NULL,
                        `clusterTitle` TEXT NOT NULL,
                        `officialWording` TEXT NOT NULL,
                        `officialExamplesJson` TEXT NOT NULL,
                        `officialFootnote` TEXT,
                        `sortOrder` INTEGER NOT NULL,
                        PRIMARY KEY(`code`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mastery_sub_skills` (
                        `id` TEXT NOT NULL,
                        `standardCode` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        `officialWording` TEXT,
                        `explanation` TEXT NOT NULL,
                        `workedExample` TEXT NOT NULL,
                        `realWorldApplication` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_mastery_sub_skills_standardCode` ON `mastery_sub_skills` (`standardCode`)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mastery_prerequisites` (
                        `standardCode` TEXT NOT NULL,
                        `prerequisiteCode` TEXT NOT NULL,
                        PRIMARY KEY(`standardCode`, `prerequisiteCode`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_mastery_prerequisites_prerequisiteCode` ON `mastery_prerequisites` (`prerequisiteCode`)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mastery_standard_progress` (
                        `standardCode` TEXT NOT NULL,
                        `stage` TEXT NOT NULL,
                        `lessonOpenedAtMillis` INTEGER,
                        `learnedAtMillis` INTEGER,
                        `practicedAtMillis` INTEGER,
                        `masteredAtMillis` INTEGER,
                        `retainedAtMillis` INTEGER,
                        `practiceLadderIndex` INTEGER NOT NULL,
                        `consecutiveMisses` INTEGER NOT NULL,
                        `reviewIndex` INTEGER NOT NULL,
                        `nextReviewEpochDay` INTEGER,
                        `suggestedPrerequisiteCode` TEXT,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`standardCode`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_mastery_standard_progress_stage` ON `mastery_standard_progress` (`stage`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_mastery_standard_progress_nextReviewEpochDay` ON `mastery_standard_progress` (`nextReviewEpochDay`)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mastery_sub_skill_progress` (
                        `subSkillId` TEXT NOT NULL,
                        `standardCode` TEXT NOT NULL,
                        `attemptCount` INTEGER NOT NULL,
                        `correctCount` INTEGER NOT NULL,
                        `consecutiveCorrect` INTEGER NOT NULL,
                        `lastCorrectAtMillis` INTEGER,
                        `lastMissMisconception` TEXT,
                        `mixedCheckPassed` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`subSkillId`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_mastery_sub_skill_progress_standardCode` ON `mastery_sub_skill_progress` (`standardCode`)")
                db.execSQL("ALTER TABLE `math_problems` ADD COLUMN `masteryMetaJson` TEXT")
            }
        }

        /** 8.0 pilot: the course tables. Additive only; legacy tables are untouched until the learner confirms the upgrade reset. */
        val MIGRATION_20_21 = object : Migration(20, 21) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `course_lesson_progress` (
                        `lessonId` TEXT NOT NULL,
                        `lastPath` TEXT,
                        `startedAtMillis` INTEGER,
                        `completedAtMillis` INTEGER,
                        `shortCompletions` INTEGER NOT NULL,
                        `fullCompletions` INTEGER NOT NULL,
                        PRIMARY KEY(`lessonId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `course_skill_state` (
                        `skillId` TEXT NOT NULL,
                        `track` TEXT NOT NULL,
                        `pLearned` REAL NOT NULL,
                        `attempts` INTEGER NOT NULL,
                        `correct` INTEGER NOT NULL,
                        `correctTiers` TEXT NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`skillId`, `track`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `course_review_card` (
                        `skillId` TEXT NOT NULL,
                        `masteredAtMillis` INTEGER,
                        `fsrsState` INTEGER,
                        `fsrsStep` INTEGER,
                        `stability` REAL,
                        `difficulty` REAL,
                        `dueMillis` INTEGER,
                        `lastReviewMillis` INTEGER,
                        `successfulReviews` INTEGER NOT NULL,
                        `lapses` INTEGER NOT NULL,
                        `sessionsAfterLesson` INTEGER NOT NULL,
                        PRIMARY KEY(`skillId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `course_attempt` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `sessionKind` TEXT NOT NULL,
                        `lessonId` TEXT NOT NULL,
                        `problemId` TEXT NOT NULL,
                        `stepId` TEXT NOT NULL,
                        `variant` INTEGER NOT NULL,
                        `skillId` TEXT NOT NULL,
                        `track` TEXT NOT NULL,
                        `tier` INTEGER NOT NULL,
                        `correct` INTEGER NOT NULL,
                        `hintsUsed` INTEGER NOT NULL,
                        `response` TEXT NOT NULL,
                        `eediMisconception` TEXT,
                        `answeredAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_course_attempt_stepId` ON `course_attempt` (`stepId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_course_attempt_skillId` ON `course_attempt` (`skillId`)")
            }
        }

        val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `standard_lesson_progress` ADD COLUMN `howToOpenedAtMillis` INTEGER"
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10,
                        MIGRATION_10_11,
                        MIGRATION_11_12,
                        MIGRATION_12_13,
                        MIGRATION_13_14,
                        MIGRATION_14_15,
                        MIGRATION_15_16,
                        MIGRATION_16_17,
                        MIGRATION_17_18,
                        MIGRATION_18_19,
                        MIGRATION_19_20,
                        MIGRATION_20_21
                    )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
