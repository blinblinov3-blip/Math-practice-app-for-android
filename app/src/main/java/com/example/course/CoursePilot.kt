package com.example.course

import com.example.BuildConfig

/**
 * 8.0 pilot switch. On (the release default) the app shows only the new course; the 7.x Grade 6 code stays
 * in the source tree, dormant, so its tests keep running. Tests of the old shell turn this off.
 */
object CoursePilot {
    @Volatile
    var enabled: Boolean = BuildConfig.COURSE_PILOT
}
