package com.example.course

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.course.data.PhetSimCache
import com.example.course.domain.fsrs.FsrsCard
import com.example.course.domain.SkillState
import com.example.course.domain.TrackEvidence
import com.example.course.domain.UpNext
import com.example.course.domain.UpNextCard
import com.example.course.ui.CourseWebHost
import com.example.course.ui.CourseWebHost.Route
import com.example.data.local.AppDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.nio.file.Files
import java.security.MessageDigest

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CourseInfraTest {

    // ------------------------------------------------------------------ WebView request routing

    @Test
    fun webHostServesOnlyBundledJsxPagesAndTheCachedSim() {
        assertEquals(Route.Asset("course/jsx/patterns.html"), CourseWebHost.route(CourseWebHost.jsxUrl("patterns.html")))
        assertEquals(Route.Asset("course/jsx/jsxgraph/jsxgraphcore.js"), CourseWebHost.route("https://course.local/jsx/jsxgraph/jsxgraphcore.js"))
        assertEquals(Route.PhetFile(PhetSimCache.AREA_BUILDER), CourseWebHost.route(CourseWebHost.phetUrl(PhetSimCache.AREA_BUILDER)))
        assertTrue(CourseWebHost.phetUrl(PhetSimCache.AREA_BUILDER).endsWith("?yotta=false"))
        val blocked = listOf(
            "https://phet.colorado.edu/yotta/immediate.gif?id=area-builder",
            "https://www.googletagmanager.com/gtm.js?id=GTM-1",
            "https://phet.colorado.edu/services/check-html-updates",
            "https://phet-io.colorado.edu/metadata",
            "http://course.local/jsx/patterns.html",
            "https://course.local:8443/jsx/patterns.html",
            "https://user@course.local/jsx/patterns.html",
            "https://course.local/jsx/",
            "https://course.local/jsx/../course.json",
            "https://course.local/jsx/%2e%2e/%2e%2e/course.json",
            "https://course.local/phet/other-sim-1.0-en.html",
            "https://course.local/phet/area-builder-1.1.37-en.html",
            "https://course.local/",
            "file:///android_asset/course/jsx/patterns.html",
            "content://com.example/file",
            "javascript:alert(1)",
            "not a url"
        )
        blocked.forEach { assertEquals(it, Route.Blocked, CourseWebHost.route(it)) }
    }

    @Test
    fun cspAllowsNoOutsideConnections() {
        val csp = CourseWebHost.CSP
        assertTrue(csp.contains("connect-src 'self'"))
        assertTrue(csp.contains("frame-src 'none'"))
        assertTrue(csp.contains("form-action 'none'"))
        assertFalse(csp.contains("http"))
    }

    @Test
    fun bundledJsxPagesLoadOnlyLocalScripts() {
        listOf("patterns.html", "grid.html").forEach { page ->
            val html = File("src/main/assets/course/jsx/$page").readText()
            assertFalse("$page must not load remote resources", Regex("""(src|href)\s*=\s*["']https?://""").containsMatchIn(html))
            assertTrue(html.contains("jsxgraph/jsxgraphcore.js"))
            // 8.0 bug: a drag selected the caption and opened the WebView's Copy/Share toolbar.
            assertTrue("$page must disable text selection", html.contains("user-select: none") && html.contains("-webkit-touch-callout: none"))
            assertTrue("$page must cancel selection and the context menu", html.contains("'selectstart'") && html.contains("'contextmenu'"))
        }
        assertTrue(File("src/main/assets/course/jsx/jsxgraph/LICENSE.MIT").readText().contains("MIT"))
    }

    // ------------------------------------------------------------------ PhET download and cache

    private fun sim(bytes: ByteArray) = PhetSimCache.Sim(
        "area-builder", "Area Builder", "1.1.35", "https://example.invalid/sim.html",
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }, bytes.size.toLong()
    )

    @Test
    fun phetDownloadsOnceVerifiesHashAndServesFromCache() = runBlocking {
        val dir = Files.createTempDirectory("phet").toFile()
        val body = "<html>sim</html>".toByteArray()
        var opens = 0
        val cache = PhetSimCache(dir) { opens++; ByteArrayInputStream(body) }
        val s = sim(body)
        assertNull(cache.cached(s))
        val progress = mutableListOf<Float>()
        val f = cache.download(s) { progress += it }.getOrThrow()
        assertTrue(f.readBytes().contentEquals(body))
        assertEquals(1f, progress.last())
        assertNotNull(cache.cached(s))
        cache.download(s).getOrThrow()
        assertEquals("second download must come from the cache", 1, opens)
        assertFalse(File(dir, s.fileName + ".part").exists())
    }

    @Test
    fun phetRejectsTamperedOrOversizedDownloads() = runBlocking {
        val dir = Files.createTempDirectory("phet").toFile()
        val good = "<html>sim</html>".toByteArray()
        val tampered = PhetSimCache(dir) { ByteArrayInputStream("<html>evil</html>".toByteArray()) }
        assertTrue(tampered.download(sim(good)).isFailure)
        assertNull(tampered.cached(sim(good)))
        assertFalse(File(dir, sim(good).fileName).exists())

        val endless = object : InputStream() { override fun read(): Int = 'a'.code }
        val huge = PhetSimCache(dir) { endless }
        val r = huge.download(sim(good))
        assertTrue(r.isFailure)
        assertTrue(r.exceptionOrNull() is IOException)

        val offline = PhetSimCache(dir) { throw IOException("offline") }
        assertTrue(offline.download(sim(good)).isFailure)
    }

    /** The element a Cloudflare edge added to the PhET page on Firebase Test Lab (8.0 bug: hash mismatch). */
    private val cfBeacon = "<script type=\"module\" src=\"https://static.cloudflareinsights.com/beacon.min.js/vce701823e78c4301a35b7e07294d87301792088814092\" " +
        "integrity=\"sha512-UKNk8GbxkABxKcXYuLkO16EleLGUkcvJWtpSNmExE0Too3ZaFAxTscNWEc1OdAv5/BikHawapSCaiD2XCmp+Bw==\" " +
        "data-cf-beacon='{\"version\":\"2024.11.0\",\"token\":\"57ed97624d4c401fb934c2dd728ace72\",\"spa\":2}' crossorigin=\"anonymous\"></script>\n"

    @Test
    fun phetAcceptsThePinnedBuildWhenTheEdgeInjectsItsBeacon() = runBlocking {
        val dir = Files.createTempDirectory("phet").toFile()
        val pristine = "<html><script>sim()</script>\n</body>\n</html>\n".toByteArray()
        val injected = String(pristine).replace("</body>", cfBeacon + "</body>").toByteArray()
        assertEquals(361, injected.size - pristine.size)
        val cache = PhetSimCache(dir) { ByteArrayInputStream(injected) }
        val f = cache.download(sim(pristine)).getOrThrow()
        assertTrue("the cached file is byte-for-byte the pinned build", f.readBytes().contentEquals(pristine))
        assertNotNull(cache.cached(sim(pristine)))
    }

    @Test
    fun phetBeaconRepairNeverAcceptsOtherChanges() = runBlocking {
        val dir = Files.createTempDirectory("phet").toFile()
        val pristine = "<html><script>sim()</script>\n</body>\n</html>\n".toByteArray()
        // Beacon plus any other edit: still rejected by the pinned hash.
        val tampered = String(pristine).replace("sim()", "evil()").replace("</body>", cfBeacon + "</body>").toByteArray()
        assertTrue(PhetSimCache(dir) { ByteArrayInputStream(tampered) }.download(sim(pristine)).isFailure)
        // A look-alike script from another host is not removed.
        val other = String(pristine).replace("</body>", cfBeacon.replace("static.cloudflareinsights.com", "evil.example") + "</body>").toByteArray()
        assertNull(PhetSimCache.stripCloudflareBeacon(other))
        assertTrue(PhetSimCache(dir) { ByteArrayInputStream(other) }.download(sim(pristine)).isFailure)
        assertNull(PhetSimCache(dir).cached(sim(pristine)))
    }

    @Test
    fun phetPinIsTheCcByBuild() {
        val s = PhetSimCache.AREA_BUILDER
        assertEquals("1.1.35", s.version)
        assertTrue(s.url.endsWith("/area-builder/1.1.35/area-builder_en.html"))
        assertTrue(s.attribution.contains("PhET Interactive Simulations"))
        assertTrue(s.attribution.contains("CC BY 4.0"))
        assertTrue(s.bytes < PhetSimCache.MAX_BYTES)
        // Never bundled in the APK.
        assertFalse(File("src/main/assets").walkTopDown().any { it.name.contains("area-builder") })
    }

    // ------------------------------------------------------------------ Room migration 20 -> 21

    @Test
    fun migration20To21AddsCourseTablesAndKeepsOldData() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val name = "migration-test.db"
        ctx.deleteDatabase(name)
        // A real v21 database, turned back into v20 by dropping the course tables.
        Room.databaseBuilder(ctx, AppDatabase::class.java, name).allowMainThreadQueries().build().apply {
            runBlocking { dailySessionDao().upsertSession(com.example.data.local.DailySessionEntity(20_000, 1, 3, 2, 5, false, false, 1)) }
            close()
        }
        val raw = android.database.sqlite.SQLiteDatabase.openDatabase(ctx.getDatabasePath(name).path, null, 0)
        listOf("course_lesson_progress", "course_skill_state", "course_review_card", "course_attempt").forEach { raw.execSQL("DROP TABLE `$it`") }
        raw.version = 20
        raw.close()

        // Reopen with only the real migration (no destructive fallback): Room validates every table against the entities.
        val db = Room.databaseBuilder(ctx, AppDatabase::class.java, name)
            .addMigrations(AppDatabase.MIGRATION_20_21).allowMainThreadQueries().build()
        db.openHelper.writableDatabase.query("SELECT COUNT(*) FROM daily_sessions").use { c -> c.moveToFirst(); assertEquals(1, c.getInt(0)) }
        listOf("course_lesson_progress", "course_skill_state", "course_review_card", "course_attempt").forEach { t ->
            db.openHelper.writableDatabase.query("SELECT COUNT(*) FROM `$t`").use { c -> c.moveToFirst(); assertEquals(0, c.getInt(0)) }
        }
        assertEquals(21, db.openHelper.writableDatabase.version)
        db.close()
        ctx.deleteDatabase(name)
    }

    // ------------------------------------------------------------------ Today's "Up next"

    @Test
    fun upNextOrdersReviewTestsLessonsAndTests() {
        val pack = CourseTestSupport.pack
        val skills = pack.course.skills.associate { it.id to SkillState(it.id, TrackEvidence(0.1), TrackEvidence(0.1)) }
        assertEquals(listOf(UpNextCard.FinishUpgrade), UpNext.compute(pack, skills, emptySet(), upgradeNeeded = true, nowMillis = 0))
        val fresh = UpNext.compute(pack, skills, emptySet(), false, 0)
        assertTrue(fresh.single() is UpNextCard.StartLesson)

        val done = setOf("6.1.1")
        val afterLesson = UpNext.compute(pack, skills, done, false, 0)
        assertEquals(listOf(UpNextCard.TakeTest("6.1.1", pack.lessons.getValue("6.1.1").title)), afterLesson)

        val t = pack.course.skills.first().id
        val mastered = skills + (t to skills.getValue(t).copy(masteredAtMillis = 1, card = FsrsCard(dueMillis = 100)))
        val due = UpNext.compute(pack, mastered, done, false, 200)
        assertEquals(UpNextCard.ReviewTest("6.1.1", pack.lessons.getValue("6.1.1").title, listOf(t)), due.first())
        assertEquals(1, due.count { it is UpNextCard.TakeTest })
        assertEquals(listOf(t), UpNext.dueSkills(pack, "6.1.1", mastered, 200))

        val allMastered = pack.course.skills.associate { it.id to SkillState(it.id, TrackEvidence(0.99), TrackEvidence(0.99), masteredAtMillis = 1, card = FsrsCard(dueMillis = 5_000)) }
        val caught = UpNext.compute(pack, allMastered, done, false, 1_000).single()
        assertEquals(UpNextCard.AllCaughtUp(5_000), caught)
    }
}
