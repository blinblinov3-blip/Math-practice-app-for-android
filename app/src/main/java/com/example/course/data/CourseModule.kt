package com.example.course.data

import android.content.Context
import com.example.course.ui.CourseWebHost
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CourseModule {
    @Provides
    @Singleton
    fun providePhetSimCache(@ApplicationContext context: Context): PhetSimCache = PhetSimCache(CourseWebHost.phetDir(context))
}
