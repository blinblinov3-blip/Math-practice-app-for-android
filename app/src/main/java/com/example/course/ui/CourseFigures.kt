package com.example.course.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.course.domain.FigureSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Every figure in the pilot lesson is drawn here from the figure's props; no IM images are copied.
 * Each figure carries the item's alt text as its content description, so TalkBack reads the same
 * description a sighted learner sees. Pattern-block colors follow the usual manipulative colors.
 */
object FigureColors {
    val blue = Color(0xFF2F6FDE)
    val yellow = Color(0xFFF2C230)
    val red = Color(0xFFD9413A)
    val green = Color(0xFF3BA55C)
    val orange = Color(0xFFF08A24)
    val purple = Color(0xFF8E5BD0)
    val ink = Color(0xFF222222)
}

/** Logical figure coordinates: a list of polygons plus labels, fitted to the canvas with padding. */
private class Sketch {
    data class Poly(val pts: List<Offset>, val fill: Color?, val stroke: Color = FigureColors.ink, val width: Float = 1.5f, val alpha: Float = 1f, val clip: androidx.compose.ui.geometry.Rect? = null)
    data class Label(val text: String, val at: Offset, val bold: Boolean = false)
    data class Line(val a: Offset, val b: Offset, val color: Color, val width: Float = 1f)
    val polys = mutableListOf<Poly>()
    val labels = mutableListOf<Label>()
    val lines = mutableListOf<Line>()
    fun poly(pts: List<Offset>, fill: Color?, stroke: Color = FigureColors.ink, width: Float = 1.5f, alpha: Float = 1f) { polys += Poly(pts, fill, stroke, width, alpha) }
    fun rect(x: Float, y: Float, w: Float, h: Float, fill: Color?, alpha: Float = 1f, stroke: Color = FigureColors.ink) =
        poly(listOf(Offset(x, y), Offset(x + w, y), Offset(x + w, y + h), Offset(x, y + h)), fill, stroke, alpha = alpha)
    fun label(text: String, x: Float, y: Float, bold: Boolean = false) { labels += Label(text, Offset(x, y), bold) }
    fun grid(cols: Int, rows: Int, color: Color) {
        for (c in 0..cols) lines += Line(Offset(c.toFloat(), 0f), Offset(c.toFloat(), rows.toFloat()), color)
        for (r in 0..rows) lines += Line(Offset(0f, r.toFloat()), Offset(cols.toFloat(), r.toFloat()), color)
    }
    fun bounds(): FloatArray {
        val all = polys.flatMap { p -> p.clip?.let { listOf(it.topLeft, it.bottomRight) } ?: p.pts } + labels.map { it.at } + lines.flatMap { listOf(it.a, it.b) }
        return floatArrayOf(all.minOf { it.x }, all.minOf { it.y }, all.maxOf { it.x }, all.maxOf { it.y })
    }
}

private fun DrawScope.render(sk: Sketch, tm: TextMeasurer, textColor: Color, pad: Float = 0.6f) {
    val (x0, y0, x1, y1) = sk.bounds().let { listOf(it[0] - pad, it[1] - pad, it[2] + pad, it[3] + pad) }
    val scale = min(size.width / (x1 - x0), size.height / (y1 - y0))
    val ox = (size.width - (x1 - x0) * scale) / 2f
    val oy = (size.height - (y1 - y0) * scale) / 2f
    fun map(p: Offset) = Offset(ox + (p.x - x0) * scale, oy + (p.y - y0) * scale)
    for (l in sk.lines) drawLine(l.color, map(l.a), map(l.b), strokeWidth = l.width * density)
    for (p in sk.polys) {
        val path = Path().apply { p.pts.forEachIndexed { i, o -> val m = map(o); if (i == 0) moveTo(m.x, m.y) else lineTo(m.x, m.y) }; close() }
        val draw: DrawScope.() -> Unit = {
            p.fill?.let { drawPath(path, it, alpha = p.alpha) }
            drawPath(path, p.stroke, style = Stroke(width = p.width * density))
        }
        val c = p.clip
        if (c == null) draw() else {
            val a = map(c.topLeft); val b = map(c.bottomRight)
            clipRect(a.x, a.y, b.x, b.y) { draw() }
            drawRect(FigureColors.ink, topLeft = a, size = androidx.compose.ui.geometry.Size(b.x - a.x, b.y - a.y), style = Stroke(width = 1.5f * density))
        }
    }
    for (l in sk.labels) {
        val layout = tm.measure(l.text, TextStyle(fontSize = 14.sp, color = textColor, fontWeight = if (l.bold) FontWeight.Bold else FontWeight.Medium))
        val m = map(l.at)
        drawText(layout, topLeft = Offset(m.x - layout.size.width / 2f, m.y - layout.size.height / 2f))
    }
}

@Composable
fun CourseFigure(spec: FigureSpec, modifier: Modifier = Modifier) {
    val tm = rememberTextMeasurer()
    val text = MaterialTheme.colorScheme.onSurface
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val sketch = buildFigure(spec, gridColor) ?: return
    val b = sketch.bounds()
    val ratio = ((b[2] - b[0] + 1.2f) / (b[3] - b[1] + 1.2f)).coerceIn(0.8f, 3f)
    Canvas(
        modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .aspectRatio(ratio)
            .semantics { contentDescription = spec.alt }
            .testTag("figure_${spec.type}")
    ) { render(sketch, tm, text) }
}

private fun Map<String, Any?>.int(k: String): Int = when (val v = this[k]) { is Number -> v.toInt(); is String -> v.trim().toInt(); else -> error("figure prop $k missing") }

private val S3 = sqrt(3f)
private fun unit(k: Int): Offset { val a = PI / 3 * k; return Offset(cos(a).toFloat(), -sin(a).toFloat()) }

private fun buildFigure(spec: FigureSpec, gridColor: Color): Sketch? = runCatching {
    val p = spec.props
    Sketch().apply {
        when (spec.type) {
            "pattern-blocks" -> patternBlocks(p["matching"] as? String ?: "rhombus")
            "tiling" -> tilings((p["pattern"] as? String) ?: "ABCD")
            "squares-pattern" -> squaresPattern()
            "staircase" -> staircase(p.int("a"), p.int("b"), p.int("c"), p.int("p"), p.int("q"), p.int("s"), gridColor)
            "grid-outline" -> gridOutline(p, gridColor)
            "grid-cells" -> gridCells((p["rows"] as String).split("/"), gridColor)
            "rect-arrangements" -> rectArrangements()
            "glossary-area" -> glossaryArea(gridColor)
            else -> error("unknown figure")
        }
    }
}.getOrNull()

/** The base block on the left, and the same block with green triangles matched on top on the right. */
private fun Sketch.patternBlocks(matching: String) {
    val h = S3 / 2
    fun base(dx: Float): List<Offset> = when (matching) {
        "trapezoid" -> listOf(Offset(dx, h), Offset(dx + 2, h), Offset(dx + 1.5f, 0f), Offset(dx + 0.5f, 0f))
        else -> listOf(Offset(dx, h), Offset(dx + 1, h), Offset(dx + 1.5f, 0f), Offset(dx + 0.5f, 0f))
    }
    val color = if (matching == "trapezoid") FigureColors.red else FigureColors.blue
    poly(base(0f), color)
    val dx = 3f
    poly(base(dx), color)
    if (matching == "trapezoid") {
        poly(listOf(Offset(dx, h), Offset(dx + 1, h), Offset(dx + 0.5f, 0f)), FigureColors.green)
        poly(listOf(Offset(dx + 1, h), Offset(dx + 1.5f, 0f), Offset(dx + 0.5f, 0f)), FigureColors.green)
        poly(listOf(Offset(dx + 1, h), Offset(dx + 2, h), Offset(dx + 1.5f, 0f)), FigureColors.green)
    } else {
        poly(listOf(Offset(dx, h), Offset(dx + 1, h), Offset(dx + 0.5f, 0f)), FigureColors.green)
        poly(listOf(Offset(dx + 1, h), Offset(dx + 1.5f, 0f), Offset(dx + 0.5f, 0f)), FigureColors.green)
    }
}

/** Four small patches labeled A–D (or just one, e.g. "D"). */
private fun Sketch.tilings(which: String) {
    // Two per row so each patch is big enough to see on a phone.
    which.forEachIndexed { i, ch ->
        val x = if (which.length > 1) (i % 2) * 6.5f else 0f
        val dy = if (which.length > 1) (i / 2) * 7f else 0f
        val start = polys.size
        when (ch) {
            'A' -> pentagonTilingPatch(x)
            'B' -> rhombillePatch(x)
            'C' -> octagonSquarePatch(x)
            'D' -> pentagonGapPatch(x)
        }
        for (k in start until polys.size) polys[k] = polys[k].copy(
            pts = polys[k].pts.map { Offset(it.x, it.y + dy) },
            clip = polys[k].clip?.translate(0f, dy)
        )
        if (which.length > 1) label(ch.toString(), x + 2.5f, dy + 6.55f, bold = true)
    }
}

/** Clips the polygons added by [block] to a 5-by-6 window, so a patch shows a piece of an endless tiling. */
private fun Sketch.window(x0: Float, block: Sketch.() -> Unit) {
    val start = polys.size
    block()
    val r = androidx.compose.ui.geometry.Rect(x0, 0f, x0 + 5f, 6f)
    for (k in start until polys.size) polys[k] = polys[k].copy(clip = r)
}

/** A: congruent "house" pentagons (a square with a roof), half of them upside down, with no gaps or overlaps. */
private fun Sketch.pentagonTilingPatch(x0: Float) = window(x0) {
    fun up(x: Float, y: Float) = listOf(Offset(x, y + 2), Offset(x + 2, y + 2), Offset(x + 2, y + 1), Offset(x + 1, y), Offset(x, y + 1))
    fun down(x: Float, y: Float) = listOf(Offset(x, y), Offset(x + 2, y), Offset(x + 2, y + 1), Offset(x + 1, y + 2), Offset(x, y + 1))
    // Bands of height 3: down-houses hang from the band's top line; up-houses stand on its bottom line between them.
    for (band in -1 until 3) {
        val top = band * 3f
        val shift = if (band % 2 == 0) 0f else 1f
        for (i in -1 until 4) {
            poly(down(x0 - 1 + shift + i * 2f, top), FigureColors.blue)
            poly(up(x0 + shift + i * 2f, top + 1), FigureColors.blue)
        }
    }
}

/** B: rhombuses (all yellow); six of their sharp corners meet at a point like a star. */
private fun Sketch.rhombillePatch(x0: Float) = window(x0) {
    for (col in -1 until 6) for (row in -1 until 5) {
        val c = Offset(x0 + col * 1.5f, row * S3 + if (col % 2 != 0) S3 / 2 else 0f)
        // Each hexagon is three rhombuses meeting at its center.
        for (k in 0 until 3) poly(listOf(c, c + unit(2 * k), c + unit(2 * k + 1), c + unit(2 * k + 2)), FigureColors.yellow)
    }
}

private fun Sketch.octagonSquarePatch(x0: Float) = window(x0) { octagonSquareTiles(x0) }

private fun Sketch.octagonSquareTiles(x0: Float) {
    // Regular octagons (blue) with squares (yellow) in the gaps: the truncated square tiling.
    val s = 0.75f
    val k = s / sqrt(2f)
    val step = s + 2 * k
    for (i in -1 until 4) for (j in -1 until 4) {
        val ox = x0 + i * step
        val oy = j * step
        poly(listOf(Offset(ox + k, oy), Offset(ox + k + s, oy), Offset(ox + step, oy + k), Offset(ox + step, oy + k + s),
            Offset(ox + k + s, oy + step), Offset(ox + k, oy + step), Offset(ox, oy + k + s), Offset(ox, oy + k)), FigureColors.blue)
        run {
            val cx = ox + step
            val cy = oy + step
            poly(listOf(Offset(cx, cy - k), Offset(cx + k, cy), Offset(cx, cy + k), Offset(cx - k, cy)), FigureColors.yellow)
        }
    }
}

private fun Sketch.pentagonGapPatch(x0: Float) {
    // Regular pentagons (yellow) and squares (blue) side by side; regular pentagons leave blank gaps.
    val r = 0.85f
    for (row in 0 until 3) for (i in 0 until 3) {
        val cx = x0 + 0.9f + i * 1.75f
        val cy = 0.9f + row * 1.75f
        if ((i + row) % 2 == 0) {
            poly((0 until 5).map { k -> val a = -PI / 2 + 2 * PI * k / 5; Offset(cx + r * cos(a).toFloat(), cy + r * sin(a).toFloat()) }, FigureColors.yellow)
        } else {
            rect(cx - 0.7f, cy - 0.7f, 1.4f, 1.4f, FigureColors.blue)
        }
    }
}

/** IM practice problem 1: 5 large (3x3), 10 medium (2x2), 10 small (1x1) squares covering part of the plane. */
private fun Sketch.squaresPattern() {
    for (i in 0 until 5) rect(i * 3f, 0f, 3f, 3f, FigureColors.purple)
    for (i in 0 until 7) rect(i * 2f, 3f, 2f, 2f, FigureColors.orange)
    rect(14f, 3f, 1f, 1f, FigureColors.green); rect(14f, 4f, 1f, 1f, FigureColors.green)
    for (i in 0 until 3) rect(i * 2f, 5f, 2f, 2f, FigureColors.orange)
    for (r in 0 until 2) for (c in 0 until 4) rect(6f + c, 5f + r, 1f, 1f, FigureColors.green)
}

/** The staircase region of IM practice problem 5, drawn to scale on a unit grid with its side lengths. */
private fun Sketch.staircase(a: Int, b: Int, c: Int, p: Int, q: Int, s: Int, gridColor: Color) {
    val w = a + b + c
    val h = p + q + s
    grid(w, h, gridColor)
    fun pt(x: Int, y: Int) = Offset(x.toFloat(), (h - y).toFloat())
    poly(listOf(pt(0, 0), pt(w, 0), pt(w, h), pt(a + b, h), pt(a + b, p + q), pt(a, p + q), pt(a, p), pt(0, p)), FigureColors.blue, width = 2.5f, alpha = 0.45f)
    label("$w", w / 2f, h + 0.55f)
    label("$h", w + 0.6f, h / 2f)
    label("$p", -0.6f, h - p / 2f)
    label("$a", a / 2f, h - p - 0.5f)
    label("$q", a - 0.45f, h - p - q / 2f)
    label("$b", a + b / 2f, h - p - q - 0.5f)
    label("$s", a + b - 0.45f, h - p - q - s / 2f)
    label("$c", a + b + c / 2f, -0.5f)
}

private fun Sketch.gridOutline(p: Map<String, Any?>, gridColor: Color) {
    grid(p.int("cols"), p.int("rows"), gridColor)
    val pts = (p["outline"] as List<*>).map { v -> val l = v as List<*>; Offset((l[0] as Number).toFloat(), (l[1] as Number).toFloat()) }
    poly(pts, FigureColors.blue, width = 2.5f, alpha = 0.35f)
    (p["labels"] as? List<*>)?.forEach { v -> val m = v as Map<*, *>; label(m["text"].toString(), (m["x"] as Number).toFloat(), (m["y"] as Number).toFloat()) }
}

private fun Sketch.gridCells(rows: List<String>, gridColor: Color) {
    val cols = rows.maxOf { it.length } + 2
    grid(cols, rows.size + 2, gridColor)
    rows.forEachIndexed { r, line -> line.forEachIndexed { c, ch -> if (ch == 'X') rect(c + 1f, r + 1f, 1f, 1f, FigureColors.green, alpha = 0.75f) } }
}

/** Four arrangements of a 3-by-2 rectangle for the "which do not tile?" question. */
private fun Sketch.rectArrangements() {
    val gap = 11f
    // A: rows lined up edge to edge.
    for (r in 0 until 3) for (c in 0 until 3) rect(c * 3f, r * 2f, 3f, 2f, FigureColors.blue, alpha = 0.7f)
    label("A", 4.5f, 7f, bold = true)
    // B: each row shifted over 1 unit, still edge to edge.
    for (r in 0 until 3) for (c in 0 until 3) rect(gap + c * 3f + r, r * 2f, 3f, 2f, FigureColors.yellow, alpha = 0.8f)
    label("B", gap + 5.5f, 7f, bold = true)
    // C: spaces between the rectangles.
    for (r in 0 until 2) for (c in 0 until 3) rect(c * 3.6f, 8.5f + r * 2.6f, 3f, 2f, FigureColors.green, alpha = 0.7f)
    label("C", 5f, 14.5f, bold = true)
    // D: rectangles that partly cover each other.
    for (r in 0 until 2) for (c in 0 until 3) rect(gap + c * 2.4f, 8.5f + r * 1.6f, 3f, 2f, FigureColors.red, alpha = 0.45f)
    label("D", gap + 4f, 14.5f, bold = true)
}

/** Glossary picture for "area": region A is 8 unit squares; in B, half of one unit square is shaded. */
private fun Sketch.glossaryArea(gridColor: Color) {
    for (r in 0 until 2) for (c in 0 until 4) rect(c.toFloat(), r.toFloat(), 1f, 1f, FigureColors.blue, alpha = 0.6f)
    label("A", 2f, 2.6f, bold = true)
    rect(6f, 0.5f, 1f, 1f, null)
    poly(listOf(Offset(6f, 1.5f), Offset(7f, 1.5f), Offset(7f, 0.5f)), FigureColors.blue, alpha = 0.6f)
    label("B", 6.5f, 2.6f, bold = true)
}
