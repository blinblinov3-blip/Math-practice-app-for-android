package com.example

import com.example.domain.mastery.MasteryCurriculum
import com.example.domain.mastery.MasteryStandard
import com.example.domain.packs.GradePack
import com.example.domain.packs.GradePackRegistry

/**
 * Every grade pack the grade-agnostic tests run over: the packs the app ships (discovered from
 * assets/packs exactly as the app does) plus the test-only sample data pack, which is never shipped.
 */
object PackTestSupport {
    const val SAMPLE_DIR = "packs/test-sample-pack"

    /** The shipped packs only. */
    val shipped: GradePackRegistry by lazy {
        GradePackRegistry.load(GradePackRegistry.classpathReader(), onError = { dir, t -> throw AssertionError("pack $dir failed to load", t) })
    }

    val sample: GradePack by lazy { GradePackRegistry.loadPack(SAMPLE_DIR, GradePackRegistry.classpathReader()) }

    /** Shipped packs plus the sample pack. */
    val all: GradePackRegistry by lazy { GradePackRegistry(shipped.packs + sample) }

    fun packs(): List<GradePack> = all.packs

    /** Every (pack, standard) pair across all packs. */
    fun standards(): List<Pair<GradePack, MasteryStandard>> = packs().flatMap { p -> p.standards.map { p to it } }

    /** The packs covering [catalog]; fails if a catalog standard is in no pack. */
    fun packsCovering(catalog: MasteryCurriculum): List<GradePack> {
        val covered = packs().flatMap { p -> p.standards.map { it.code } }.toSet()
        val missing = catalog.standards.map { it.code }.filter { it !in covered }
        check(missing.isEmpty()) { "standards in no pack: $missing" }
        return packs()
    }
}
