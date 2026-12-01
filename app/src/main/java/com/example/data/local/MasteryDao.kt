package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MasteryDao {
    @Query("SELECT COUNT(*) FROM mastery_standards")
    suspend fun standardCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStandards(rows: List<MasteryStandardEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubSkills(rows: List<MasterySubSkillEntity>)

    @Query("DELETE FROM mastery_standard_progress")
    suspend fun clearStandardProgress()

    @Query("DELETE FROM mastery_sub_skill_progress")
    suspend fun clearSubSkillProgress()

    @Query("DELETE FROM mastery_prerequisites")
    suspend fun deletePrerequisites()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrerequisites(rows: List<MasteryPrerequisiteEntity>)

    @Query("SELECT * FROM mastery_standards ORDER BY sortOrder ASC")
    suspend fun getStandards(): List<MasteryStandardEntity>

    @Query("SELECT * FROM mastery_sub_skills ORDER BY sortOrder ASC")
    suspend fun getSubSkills(): List<MasterySubSkillEntity>

    @Query("SELECT * FROM mastery_prerequisites")
    suspend fun getPrerequisites(): List<MasteryPrerequisiteEntity>

    @Query("SELECT * FROM mastery_standard_progress")
    fun observeStandardProgress(): Flow<List<MasteryStandardProgressEntity>>

    @Query("SELECT * FROM mastery_standard_progress")
    suspend fun getStandardProgress(): List<MasteryStandardProgressEntity>

    @Query("SELECT * FROM mastery_standard_progress WHERE standardCode = :code")
    suspend fun getStandardProgress(code: String): MasteryStandardProgressEntity?

    @Query("SELECT * FROM mastery_sub_skill_progress")
    fun observeSubSkillProgress(): Flow<List<MasterySubSkillProgressEntity>>

    @Query("SELECT * FROM mastery_sub_skill_progress")
    suspend fun getSubSkillProgress(): List<MasterySubSkillProgressEntity>

    @Query("SELECT * FROM mastery_sub_skill_progress WHERE standardCode = :code")
    suspend fun getSubSkillProgressForStandard(code: String): List<MasterySubSkillProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStandardProgress(row: MasteryStandardProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubSkillProgress(row: MasterySubSkillProgressEntity)

    @Query(
        """
        SELECT * FROM mastery_standard_progress
        WHERE nextReviewEpochDay IS NOT NULL AND nextReviewEpochDay <= :todayEpochDay
          AND stage IN ('MASTERED', 'RETAINED')
        """
    )
    suspend fun getDueReviews(todayEpochDay: Long): List<MasteryStandardProgressEntity>
}
