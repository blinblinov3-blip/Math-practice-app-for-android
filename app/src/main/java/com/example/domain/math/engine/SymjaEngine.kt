package com.example.domain.math.engine

import java.util.concurrent.Callable
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit

/**
 * Symja (matheclipse-core, LGPL-3.0) as a [MathEngine].
 *
 * Symja's start-up builds a large symbol table (about a second on a desktop JVM, more on a phone),
 * so it is never created on the calling thread: [start] begins loading on a single background
 * thread and [isReady] stays false until it has finished. Every query runs on that same thread
 * with a time limit, so a pathological input cannot freeze the UI. Only expressions that passed
 * [SymbolicInput.normalize] (numbers, single-letter variables, + - * / ^ and brackets) are sent;
 * variables are renamed (`x` -> `vx`) so none can collide with a Symja constant such as E or I.
 */
class SymjaEngine(private val timeoutMillis: Long = 1500L) : MathEngine {
    override val id = "symja"

    private val executor: ExecutorService = Executors.newSingleThreadExecutor { r ->
        Thread(r, "symja-engine").apply { isDaemon = true; priority = Thread.MIN_PRIORITY }
    }

    @Volatile
    private var evaluator: org.matheclipse.core.eval.ExprEvaluator? = null

    @Volatile
    private var failed: Throwable? = null

    private var startup: Future<*>? = null

    override val isReady: Boolean get() = evaluator != null

    /** Why start-up failed, if it did (the app then keeps using the exact-rational engine). */
    val startupError: Throwable? get() = failed

    /** Starts loading in the background. Safe to call more than once. */
    @Synchronized
    fun start(delayMillis: Long = 0L): SymjaEngine {
        if (startup == null) {
            startup = executor.submit {
                try {
                    if (delayMillis > 0) Thread.sleep(delayMillis)
                    val ev = org.matheclipse.core.eval.ExprEvaluator()
                    ev.eval("PossibleZeroQ(vx-vx)") // warm the parser and simplifier once
                    evaluator = ev
                } catch (t: Throwable) {
                    failed = t
                }
            }
        }
        return this
    }

    /** Blocks until start-up finishes or [millis] pass. For tests and background warm-up only. */
    fun awaitReady(millis: Long): Boolean {
        start()
        try { startup?.get(millis, TimeUnit.MILLISECONDS) } catch (_: Exception) { }
        return isReady
    }

    override fun equivalent(a: SymbolicInput.Normalized, b: SymbolicInput.Normalized): Boolean? {
        val ev = evaluator ?: return null
        if (a.isEquation != b.isEquation) return false
        val fa = rename(a.zeroForm)
        val fb = rename(b.zeroForm)
        val query = if (!a.isEquation) {
            "PossibleZeroQ(($fa)-($fb))"
        } else {
            // Equations match when one zero-form is a non-zero constant multiple of the other.
            "With({r=Together(($fa)/($fb))}, FreeQ(r, _Symbol) && r =!= 0 && NumberQ(r))"
        }
        return ask(ev, query)
    }

    private fun ask(ev: org.matheclipse.core.eval.ExprEvaluator, query: String): Boolean? {
        val job = executor.submit(Callable { ev.eval(query).toString() })
        val out = try {
            job.get(timeoutMillis, TimeUnit.MILLISECONDS)
        } catch (e: Exception) {
            job.cancel(true)
            return null
        }
        return when (out) {
            "True" -> true
            "False" -> false
            else -> null
        }
    }

    /**
     * Symja `Trace` of a plain arithmetic expression (digits, + - * / ^, brackets only), e.g. "4*3+6*2" ->
     * "{{3*4,12},{2*6,12},12+12,24}". Null when not ready, not plain arithmetic, or timed out. Used only to show
     * worked steps after an answer is submitted.
     */
    fun trace(expr: String): String? {
        val ev = evaluator ?: return null
        if (!Regex("""^[0-9+\-*/^(). ]+$""").matches(expr)) return null
        val job = executor.submit(Callable { ev.eval("Trace($expr)").toString() })
        return try {
            job.get(timeoutMillis, TimeUnit.MILLISECONDS)
        } catch (e: Exception) {
            job.cancel(true)
            null
        }
    }

    private fun rename(form: String): String = form.replace(Regex("""[a-z]""")) { "v${it.value}" }
}
