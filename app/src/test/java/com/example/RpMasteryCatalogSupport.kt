package com.example

import com.example.domain.mastery.MasteryCurriculum
import com.example.domain.mastery.RpMasteryJson

object RpMasteryCatalogSupport {
    fun load(): MasteryCurriculum = RpMasteryJson.loadFromClasspath()
}
