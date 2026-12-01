package com.example

import com.example.domain.mastery.MasteryCurriculum
import com.example.domain.mastery.RpMasteryJson
import java.io.File

object RpMasteryCatalogSupport {
    fun load(): MasteryCurriculum {
        val candidates = listOf(
            File("src/test/resources/curriculum/rp_mastery_pilot.json"),
            File("src/main/assets/curriculum/rp_mastery_pilot.json"),
            File("app/src/test/resources/curriculum/rp_mastery_pilot.json"),
            File("../app/src/test/resources/curriculum/rp_mastery_pilot.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("rp_mastery_pilot.json not found. Looked in ${candidates.map { it.absolutePath }}")
        return RpMasteryJson.parse(file.readText())
    }
}
