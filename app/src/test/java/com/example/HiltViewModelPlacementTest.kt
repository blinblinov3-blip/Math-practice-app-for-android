package com.example

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Static guard behind the release crash: a Hilt view model requested with `viewModel()` inside a
 * navigation destination gets the back-stack entry's plain factory and fails to construct. Hilt view
 * models must be created once in the activity-scoped part of MainActivity (before the NavHost) and
 * passed down; screens must not default a parameter to `viewModel()`.
 */
class HiltViewModelPlacementTest {

    private val main = File("src/main/java").takeIf { it.exists() } ?: File("app/src/main/java")

    @Test
    fun noScreenOrComponentCallsViewModelDirectly() {
        val offenders = main.walkTopDown().filter { it.extension == "kt" && it.name != "MainActivity.kt" }
            .filter { Regex("""\bviewModel\(\)""").containsMatchIn(it.readText()) }
            .map { it.name }.toList()
        assertTrue("viewModel() outside MainActivity (breaks Hilt view models in nav destinations): $offenders", offenders.isEmpty())
    }

    @Test
    fun mainActivityCreatesViewModelsOnlyAboveTheNavHost() {
        val text = File(main, "com/example/MainActivity.kt").readText()
        val navHost = text.indexOf("NavHost(")
        assertTrue("NavHost not found", navHost > 0)
        val inside = Regex("""\bviewModel\(\)""").findAll(text).filter { it.range.first > navHost }.count()
        assertTrue("viewModel() called inside the NavHost; create it above and pass it down", inside == 0)
    }
}
