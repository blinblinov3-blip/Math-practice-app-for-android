package com.example.course

import com.example.course.domain.CourseFiles
import com.example.course.domain.CourseLoader
import com.example.course.domain.CoursePack
import java.io.File

object CourseTestSupport {
    /** Reads straight from src/main/assets (unit tests run in the app module folder). */
    val files = CourseFiles { path -> File("src/main/assets/$path").readText() }
    val pack: CoursePack by lazy { CourseLoader.load(files) }
}
