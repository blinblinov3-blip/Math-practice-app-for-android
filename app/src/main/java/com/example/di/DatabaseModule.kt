package com.example.di

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.DailySessionDao
import com.example.data.local.LessonCacheDao
import com.example.data.local.LessonDao
import com.example.data.local.LessonProgressDao
import com.example.data.local.MathProblemDao
import com.example.data.local.ProblemAttemptDao
import com.example.data.local.StandardLessonProgressDao
import com.example.data.local.StatsDao
import com.example.data.local.StreakDao
import com.example.data.local.TierProgressDao
import com.example.data.local.MasteryDao
import com.example.data.local.UserProgressDao
import com.example.domain.mastery.EpochClock
import com.example.domain.mastery.SystemEpochClock
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module responsible for providing the singleton Room [AppDatabase] instance
 * and its DAO accessors across the application.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return AppDatabase.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideMathProblemDao(database: AppDatabase): MathProblemDao =
        database.mathProblemDao()

    @Provides
    @Singleton
    fun provideUserProgressDao(database: AppDatabase): UserProgressDao =
        database.userProgressDao()

    @Provides
    @Singleton
    fun provideStreakDao(database: AppDatabase): StreakDao =
        database.streakDao()

    @Provides
    @Singleton
    fun provideDailySessionDao(database: AppDatabase): DailySessionDao =
        database.dailySessionDao()

    @Provides
    @Singleton
    fun provideProblemAttemptDao(database: AppDatabase): ProblemAttemptDao =
        database.problemAttemptDao()

    @Provides
    @Singleton
    fun provideTierProgressDao(database: AppDatabase): TierProgressDao =
        database.tierProgressDao()

    @Provides
    @Singleton
    fun provideLessonProgressDao(database: AppDatabase): LessonProgressDao =
        database.lessonProgressDao()

    @Provides
    @Singleton
    fun provideLessonDao(database: AppDatabase): LessonDao =
        database.lessonDao()

    @Provides
    @Singleton
    fun provideStandardLessonProgressDao(database: AppDatabase): StandardLessonProgressDao =
        database.standardLessonProgressDao()

    @Provides
    @Singleton
    fun provideLessonCacheDao(database: AppDatabase): LessonCacheDao =
        database.lessonCacheDao()

    @Provides
    @Singleton
    fun provideMasteryDao(database: AppDatabase): MasteryDao = database.masteryDao()

    @Provides
    @Singleton
    fun provideStatsDao(database: AppDatabase): StatsDao = database.statsDao()

    @Provides
    @Singleton
    fun provideEpochClock(): EpochClock = SystemEpochClock()
}
