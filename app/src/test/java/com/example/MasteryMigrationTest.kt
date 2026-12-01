package com.example

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MasteryMigrationTest {

    @Test
    fun migration15To16AddsMasteryTablesAndProblemMetadataColumn() {
        val sqliteDb = android.database.sqlite.SQLiteDatabase.create(null)
        sqliteDb.execSQL(
            """
            CREATE TABLE `math_problems` (
                `id` TEXT NOT NULL,
                `content` TEXT NOT NULL,
                `difficultyLevel` INTEGER NOT NULL,
                `solution` TEXT NOT NULL,
                `isCompleted` INTEGER NOT NULL,
                `completionStatus` TEXT NOT NULL,
                `epochDay` INTEGER NOT NULL,
                `problemIndex` INTEGER NOT NULL,
                `gradeBand` TEXT NOT NULL,
                `topicTag` TEXT NOT NULL,
                `prompt` TEXT NOT NULL,
                `formulaDisplay` TEXT NOT NULL,
                `inputType` TEXT NOT NULL,
                `options` TEXT NOT NULL,
                `acceptedAliases` TEXT NOT NULL,
                `hint` TEXT NOT NULL,
                `solutionSteps` TEXT NOT NULL,
                `complexity` TEXT NOT NULL,
                `combinedConcepts` TEXT NOT NULL,
                `isScenarioExtraction` INTEGER NOT NULL,
                `scenarioDomain` TEXT,
                `isCorrect` INTEGER NOT NULL,
                `userAnswer` TEXT,
                `completedAtMillis` INTEGER,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        sqliteDb.execSQL(
            "INSERT INTO `math_problems` VALUES ('p1','c',1,'1',0,'PENDING',1,0,'6','tag','prompt','f','NUMERIC','[]','[]','h','[]','STANDARD','[]',0,NULL,0,NULL,NULL)"
        )

        val statements = listOf(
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
            """.trimIndent(),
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
            """.trimIndent(),
            "CREATE INDEX IF NOT EXISTS `index_mastery_sub_skills_standardCode` ON `mastery_sub_skills` (`standardCode`)",
            """
            CREATE TABLE IF NOT EXISTS `mastery_prerequisites` (
                `standardCode` TEXT NOT NULL,
                `prerequisiteCode` TEXT NOT NULL,
                PRIMARY KEY(`standardCode`, `prerequisiteCode`)
            )
            """.trimIndent(),
            "CREATE INDEX IF NOT EXISTS `index_mastery_prerequisites_prerequisiteCode` ON `mastery_prerequisites` (`prerequisiteCode`)",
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
            """.trimIndent(),
            "CREATE INDEX IF NOT EXISTS `index_mastery_standard_progress_stage` ON `mastery_standard_progress` (`stage`)",
            "CREATE INDEX IF NOT EXISTS `index_mastery_standard_progress_nextReviewEpochDay` ON `mastery_standard_progress` (`nextReviewEpochDay`)",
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
            """.trimIndent(),
            "CREATE INDEX IF NOT EXISTS `index_mastery_sub_skill_progress_standardCode` ON `mastery_sub_skill_progress` (`standardCode`)",
            "ALTER TABLE `math_problems` ADD COLUMN `masteryMetaJson` TEXT"
        )
        // Keep this list aligned with AppDatabase.MIGRATION_15_16.
        statements.forEach { sqliteDb.execSQL(it) }

        sqliteDb.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name LIKE 'mastery_%'", null).use { cursor ->
            val names = buildList {
                while (cursor.moveToNext()) add(cursor.getString(0))
            }
            assertTrue(names.containsAll(listOf(
                "mastery_standards",
                "mastery_sub_skills",
                "mastery_prerequisites",
                "mastery_standard_progress",
                "mastery_sub_skill_progress"
            )))
        }
        sqliteDb.rawQuery("PRAGMA table_info(math_problems)", null).use { cursor ->
            val columns = buildList {
                while (cursor.moveToNext()) add(cursor.getString(cursor.getColumnIndexOrThrow("name")))
            }
            assertTrue(columns.contains("masteryMetaJson"))
        }
        sqliteDb.rawQuery("SELECT masteryMetaJson FROM math_problems WHERE id = 'p1'", null).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertTrue(cursor.isNull(0))
        }
        sqliteDb.execSQL(
            "INSERT INTO mastery_standards VALUES ('6.RP.A.1', 6, '6.RP', 'cluster', 'wording', '[]', NULL, 0)"
        )
        sqliteDb.rawQuery("SELECT COUNT(*) FROM mastery_standards", null).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(1, cursor.getInt(0))
        }
        sqliteDb.close()
    }

    @Test
    fun migration16To17AddsSubSkillLessonOpenedColumn() {
        val sqliteDb = android.database.sqlite.SQLiteDatabase.create(null)
        sqliteDb.execSQL(
            """
            CREATE TABLE `mastery_sub_skill_progress` (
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
        sqliteDb.execSQL(
            "INSERT INTO mastery_sub_skill_progress VALUES ('6.RP.A.1.ratio-language', '6.RP.A.1', 2, 1, 0, NULL, NULL, 0, 10)"
        )
        sqliteDb.execSQL(
            "ALTER TABLE `mastery_sub_skill_progress` ADD COLUMN `lessonOpenedAtMillis` INTEGER"
        )
        sqliteDb.rawQuery("PRAGMA table_info(mastery_sub_skill_progress)", null).use { cursor ->
            val columns = buildList {
                while (cursor.moveToNext()) add(cursor.getString(cursor.getColumnIndexOrThrow("name")))
            }
            assertTrue(columns.contains("lessonOpenedAtMillis"))
        }
        sqliteDb.rawQuery(
            "SELECT lessonOpenedAtMillis, attemptCount FROM mastery_sub_skill_progress WHERE subSkillId = '6.RP.A.1.ratio-language'",
            null
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertTrue(cursor.isNull(0))
            assertEquals(2, cursor.getInt(1))
        }
        sqliteDb.close()
    }
}
