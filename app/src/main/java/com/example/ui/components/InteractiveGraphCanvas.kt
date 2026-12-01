package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.domain.model.LessonVisualType
import com.example.ui.theme.LocalAxiomColors
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

@Composable
fun InteractiveGraphCanvas(
    visualType: LessonVisualType,
    param1: Float,
    param2: Float,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val accentColor = LocalAxiomColors.current.streak
    val masteryColor = LocalAxiomColors.current.mastery
    val gridColor = LocalAxiomColors.current.hairline
    val axisColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
    val surfaceColor = MaterialTheme.colorScheme.surface

    val readout = computeReadout(visualType, param1, param2)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(surfaceColor)
            .border(1.dp, gridColor, RoundedCornerShape(18.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "INTERACTIVE MODEL",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = readout,
                style = MaterialTheme.typography.labelMedium,
                color = primaryColor
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawGridAndAxes(gridColor = gridColor, axisColor = axisColor)
                when (visualType) {
                    LessonVisualType.LINEAR_SLOPE -> {
                        drawFunctionCurve(primaryColor, 3.2f) { x -> param1 * x + param2 }
                    }
                    LessonVisualType.SYSTEM_INTERSECT -> {
                        val b1 = -1.0f
                        val b2 = 1.2f
                        drawFunctionCurve(primaryColor, 3f) { x -> param1 * x + b1 }
                        drawFunctionCurve(accentColor, 3f) { x -> param2 * x + b2 }
                        val denom = param1 - param2
                        if (abs(denom) > 0.08f) {
                            val xi = (b2 - b1) / denom
                            val yi = param1 * xi + b1
                            drawMathPoint(xi, yi, masteryColor, 8.dp.toPx())
                        }
                    }
                    LessonVisualType.PARABOLA_VERTEX -> {
                        drawFunctionCurve(primaryColor, 3.2f) { x ->
                            param1 * (x - param2) * (x - param2) - 1.5f
                        }
                        drawMathPoint(param2, -1.5f, accentColor, 7.dp.toPx())
                    }
                    LessonVisualType.TRIG_WAVE -> {
                        drawFunctionCurve(primaryColor, 3.2f) { x ->
                            param1 * sin(param2 * x)
                        }
                    }
                    LessonVisualType.LIMIT_SECANT -> {
                        val f = { x: Float -> 0.45f * x * x - 1.2f }
                        drawFunctionCurve(primaryColor, 3f, f)
                        val x0 = param1
                        val x1 = param1 + param2
                        val y0 = f(x0)
                        val y1 = f(x1)
                        val slope = (y1 - y0) / (x1 - x0)
                        drawFunctionCurve(accentColor, 2.2f) { x -> y0 + slope * (x - x0) }
                        drawMathPoint(x0, y0, masteryColor, 7.dp.toPx())
                        drawMathPoint(x1, y1, accentColor, 6.dp.toPx())
                    }
                    LessonVisualType.MATRIX_TRANSFORM -> {
                        // Draw original unit square and transformed parallelogram under [[a, b], [0, 1.1]]
                        val a = param1
                        val b = param2
                        val d = 1.1f
                        val o = Offset(toCanvasX(0f), toCanvasY(0f))
                        val p1 = Offset(toCanvasX(a), toCanvasY(0f))
                        val p2 = Offset(toCanvasX(a + b), toCanvasY(d))
                        val p3 = Offset(toCanvasX(b), toCanvasY(d))
                        val poly = Path().apply {
                            moveTo(o.x, o.y)
                            lineTo(p1.x, p1.y)
                            lineTo(p2.x, p2.y)
                            lineTo(p3.x, p3.y)
                            close()
                        }
                        drawPath(poly, color = primaryColor.copy(alpha = 0.22f))
                        drawPath(poly, color = primaryColor, style = Stroke(width = 2.6f))
                        drawLine(accentColor, o, p1, strokeWidth = 3.2f, cap = StrokeCap.Round)
                        drawLine(masteryColor, o, p3, strokeWidth = 3.2f, cap = StrokeCap.Round)
                    }
                    LessonVisualType.TANGENT_DERIVATIVE -> {
                        val c = param2
                        val f = { x: Float -> c * x * x * x - 1.2f * x }
                        val df = { x: Float -> 3f * c * x * x - 1.2f }
                        drawFunctionCurve(primaryColor, 3.2f, f)
                        val x0 = param1
                        val y0 = f(x0)
                        val slope = df(x0)
                        drawFunctionCurve(accentColor, 2.4f) { x -> y0 + slope * (x - x0) }
                        drawMathPoint(x0, y0, accentColor, 7.5.dp.toPx())
                    }
                    LessonVisualType.RIEMANN_INTEGRAL -> {
                        val n = param1.toInt().coerceIn(4, 40)
                        val b = param2
                        val f = { x: Float -> 1.3f * sin(x * 0.9f) + 1.7f }
                        val a = -2.5f
                        val dx = (b - a) / n
                        for (i in 0 until n) {
                            val xi = a + i * dx
                            val heightVal = f(xi + dx * 0.5f)
                            val leftPx = toCanvasX(xi)
                            val rightPx = toCanvasX(xi + dx)
                            val topPx = toCanvasY(heightVal)
                            val zeroPx = toCanvasY(0f)
                            drawRect(
                                color = primaryColor.copy(alpha = 0.24f),
                                topLeft = Offset(leftPx, topPx),
                                size = Size((rightPx - leftPx).coerceAtLeast(1f), zeroPx - topPx)
                            )
                            drawRect(
                                color = primaryColor.copy(alpha = 0.6f),
                                topLeft = Offset(leftPx, topPx),
                                size = Size((rightPx - leftPx).coerceAtLeast(1f), zeroPx - topPx),
                                style = Stroke(width = 1f)
                            )
                        }
                        drawFunctionCurve(accentColor, 3f, f)
                    }
                    LessonVisualType.EIGEN_STRETCH -> {
                        val l1 = param1
                        val l2 = param2
                        val origin = Offset(toCanvasX(0f), toCanvasY(0f))
                        // Reference unit circle
                        val rxUnit = toCanvasX(1f) - origin.x
                        val ryUnit = origin.y - toCanvasY(1f)
                        drawOval(
                            color = axisColor.copy(alpha = 0.45f),
                            topLeft = Offset(origin.x - rxUnit, origin.y - ryUnit),
                            size = Size(rxUnit * 2f, ryUnit * 2f),
                            style = Stroke(width = 1.8f)
                        )
                        // Stretched ellipse along principal eigenvectors
                        drawOval(
                            color = primaryColor.copy(alpha = 0.22f),
                            topLeft = Offset(origin.x - rxUnit * l1, origin.y - ryUnit * l2),
                            size = Size(rxUnit * 2f * l1, ryUnit * 2f * l2)
                        )
                        drawOval(
                            color = primaryColor,
                            topLeft = Offset(origin.x - rxUnit * l1, origin.y - ryUnit * l2),
                            size = Size(rxUnit * 2f * l1, ryUnit * 2f * l2),
                            style = Stroke(width = 2.6f)
                        )
                        val e1End = Offset(toCanvasX(l1), toCanvasY(0f))
                        val e2End = Offset(toCanvasX(0f), toCanvasY(l2))
                        drawLine(accentColor, origin, e1End, strokeWidth = 3.4f, cap = StrokeCap.Round)
                        drawLine(masteryColor, origin, e2End, strokeWidth = 3.4f, cap = StrokeCap.Round)
                    }
                    LessonVisualType.GRADIENT_CONTOUR -> {
                        val k = param1
                        val levels = listOf(0.8f, 1.8f, 3.2f, 5.0f)
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val unitX = size.width / 10f
                        val unitY = size.height / 6.5f
                        levels.forEach { level ->
                            val rx = sqrt(level) * unitX
                            val ry = sqrt(level / k) * unitY
                            drawOval(
                                color = primaryColor.copy(alpha = 0.55f),
                                topLeft = Offset(cx - rx, cy - ry),
                                size = Size(rx * 2f, ry * 2f),
                                style = Stroke(width = 2f)
                            )
                        }
                        val samplePoints = listOf(
                            Offset(1.4f, 0.9f),
                            Offset(-1.4f, 0.9f),
                            Offset(1.4f, -0.9f),
                            Offset(-1.4f, -0.9f),
                            Offset(2.1f, 0f),
                            Offset(-2.1f, 0f)
                        )
                        samplePoints.forEach { pt ->
                            val gx = 2f * pt.x * 0.18f * param2
                            val gy = 2f * k * pt.y * 0.18f * param2
                            val start = Offset(toCanvasX(pt.x), toCanvasY(pt.y))
                            val end = Offset(toCanvasX(pt.x + gx), toCanvasY(pt.y + gy))
                            drawLine(accentColor, start, end, strokeWidth = 2.6f, cap = StrokeCap.Round)
                            drawCircle(accentColor, radius = 3.2f, center = end)
                        }
                    }
                    LessonVisualType.ODE_EQUILIBRIUM -> {
                        val a = param1
                        val yInf = param2
                        // Equilibrium asymptote line
                        val eqY = toCanvasY(yInf)
                        drawLine(
                            color = masteryColor.copy(alpha = 0.7f),
                            start = Offset(0f, eqY),
                            end = Offset(size.width, eqY),
                            strokeWidth = 2f
                        )
                        // Multiple initial trajectories converging to equilibrium
                        listOf(-2.4f, 0.2f, 2.8f).forEachIndexed { idx, y0 ->
                            drawFunctionCurve(
                                color = if (idx == 0) primaryColor else accentColor.copy(alpha = 0.75f),
                                strokeWidth = if (idx == 0) 3.2f else 2.2f
                            ) { x ->
                                val t = (x + 5f) * 0.5f
                                yInf + (y0 - yInf) * exp(-a * t)
                            }
                        }
                    }
                    LessonVisualType.ODE_OSCILLATOR -> {
                        val zeta = param1
                        val omega = param2
                        drawFunctionCurve(primaryColor, 3.2f) { x ->
                            val t = (x + 5f) * 0.65f
                            if (t < 0f) 0f
                            else if (zeta < 0.98f) {
                                val wd = omega * sqrt(1f - zeta * zeta)
                                2.4f * exp(-zeta * omega * t) * cos(wd * t)
                            } else if (zeta <= 1.02f) {
                                2.4f * (1f + omega * t) * exp(-omega * t)
                            } else {
                                val rootPart = sqrt(zeta * zeta - 1f)
                                val r1 = -omega * (zeta - rootPart)
                                val r2 = -omega * (zeta + rootPart)
                                2.4f * ((r2 * exp(r1 * t) - r1 * exp(r2 * t)) / (r2 - r1))
                            }
                        }
                    }
                    LessonVisualType.FOURIER_MODES -> {
                        val harmonics = param1.toInt().coerceIn(1, 9)
                        val amp = param2
                        drawFunctionCurve(primaryColor, 3.1f) { x ->
                            var sum = 0f
                            for (k in 0 until harmonics) {
                                val n = 2 * k + 1
                                sum += (4f / PI.toFloat()) * sin(n * x) / n
                            }
                            amp * sum
                        }
                    }
                    LessonVisualType.PDE_HEAT -> {
                        val t = param1
                        val alpha = param2
                        drawSpatialProfile(
                            color = axisColor.copy(alpha = 0.45f),
                            strokeWidth = 1.8f
                        ) { s ->
                            1.8f * sin(PI.toFloat() * s) + 0.9f * sin(3f * PI.toFloat() * s)
                        }
                        drawSpatialProfile(
                            color = accentColor,
                            strokeWidth = 3.4f
                        ) { s ->
                            val mode1 = 1.8f * sin(PI.toFloat() * s) * exp(-PI.toFloat() * PI.toFloat() * alpha * t)
                            val mode3 = 0.9f * sin(3f * PI.toFloat() * s) * exp(-9f * PI.toFloat() * PI.toFloat() * alpha * t)
                            mode1 + mode3
                        }
                    }
                    LessonVisualType.GEOMETRY_CIRCLE -> {
                        val r = param1.coerceIn(0.6f, 2.9f)
                        val sweepDeg = param2.coerceIn(10f, 355f)
                        val origin = Offset(toCanvasX(0f), toCanvasY(0f))
                        val rx = toCanvasX(r) - origin.x
                        val ry = origin.y - toCanvasY(r)
                        val ovalTopLeft = Offset(origin.x - rx, origin.y - ry)
                        val ovalSize = Size(rx * 2f, ry * 2f)
                        drawArc(
                            color = primaryColor.copy(alpha = 0.24f),
                            startAngle = -sweepDeg,
                            sweepAngle = sweepDeg,
                            useCenter = true,
                            topLeft = ovalTopLeft,
                            size = ovalSize
                        )
                        drawOval(
                            color = primaryColor,
                            topLeft = ovalTopLeft,
                            size = ovalSize,
                            style = Stroke(width = 2.8f)
                        )
                        val rad = sweepDeg * (PI.toFloat() / 180f)
                        val edgePt = Offset(toCanvasX(r * cos(rad)), toCanvasY(r * sin(rad)))
                        val zeroPt = Offset(toCanvasX(r), toCanvasY(0f))
                        drawLine(accentColor, origin, zeroPt, strokeWidth = 2.6f, cap = StrokeCap.Round)
                        drawLine(masteryColor, origin, edgePt, strokeWidth = 2.8f, cap = StrokeCap.Round)
                        drawMathPoint(r * cos(rad), r * sin(rad), masteryColor, 6.5.dp.toPx())
                    }
                    LessonVisualType.MECHANICS_PROJECTILE -> {
                        val v0 = param1.coerceIn(6f, 26f)
                        val angleRad = param2.coerceIn(10f, 80f) * (PI.toFloat() / 180f)
                        val g = 9.81f
                        val scaleX = 0.16f
                        val scaleY = 0.2f
                        val cosA = cos(angleRad)
                        val tanA = tan(angleRad)
                        val range = (v0 * v0 * sin(2f * angleRad)) / g
                        val path = Path()
                        val samples = 100
                        for (i in 0..samples) {
                            val dist = range * (i.toFloat() / samples)
                            val height = dist * tanA - (g * dist * dist) / (2f * v0 * v0 * cosA * cosA)
                            val xMath = -4.2f + dist * scaleX
                            val yMath = -2.3f + height * scaleY
                            val px = toCanvasX(xMath)
                            val py = toCanvasY(yMath.coerceIn(-3f, 3.1f))
                            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                        }
                        drawPath(path, color = primaryColor, style = Stroke(width = 3.2f, cap = StrokeCap.Round))
                        val hMax = (v0 * sin(angleRad)).let { vy -> (vy * vy) / (2f * g) }
                        drawMathPoint(-4.2f + (range * 0.5f) * scaleX, -2.3f + hMax * scaleY, accentColor, 6.5.dp.toPx())
                    }
                    LessonVisualType.DISTRIBUTION_CURVE -> {
                        val mu = param1
                        val sigma = param2.coerceAtLeast(0.35f)
                        val bell: (Float) -> Float = { x ->
                            val z = (x - mu) / sigma
                            (2.4f / sigma).coerceAtMost(2.9f) * exp(-0.5f * z * z) - 2.0f
                        }
                        // Shade ±1σ area
                        val shadePath = Path()
                        val leftX = (mu - sigma).coerceIn(-4.8f, 4.8f)
                        val rightX = (mu + sigma).coerceIn(-4.8f, 4.8f)
                        val basePxY = toCanvasY(-2.0f)
                        shadePath.moveTo(toCanvasX(leftX), basePxY)
                        val steps = 40
                        for (i in 0..steps) {
                            val x = leftX + (rightX - leftX) * (i.toFloat() / steps)
                            shadePath.lineTo(toCanvasX(x), toCanvasY(bell(x)))
                        }
                        shadePath.lineTo(toCanvasX(rightX), basePxY)
                        shadePath.close()
                        drawPath(shadePath, color = masteryColor.copy(alpha = 0.25f))
                        drawFunctionCurve(primaryColor, 3.2f, bell)
                        drawMathPoint(mu, bell(mu), accentColor, 6.5.dp.toPx())
                    }
                    LessonVisualType.NUMERICAL_APPROX -> {
                        val x0 = param1
                        val panels = param2.toInt().coerceIn(2, 16)
                        val f = { x: Float -> 0.45f * x * x - 1.3f }
                        val df = { x: Float -> 0.9f * x }
                        // Shade trapezoidal quadrature on [0, 3]
                        val a = 0f
                        val b = 3.0f
                        val dx = (b - a) / panels
                        val zeroY = toCanvasY(0f)
                        for (i in 0 until panels) {
                            val xa = a + i * dx
                            val xb = xa + dx
                            val trap = Path().apply {
                                moveTo(toCanvasX(xa), zeroY)
                                lineTo(toCanvasX(xa), toCanvasY(f(xa)))
                                lineTo(toCanvasX(xb), toCanvasY(f(xb)))
                                lineTo(toCanvasX(xb), zeroY)
                                close()
                            }
                            drawPath(trap, color = primaryColor.copy(alpha = 0.18f))
                            drawPath(trap, color = primaryColor.copy(alpha = 0.55f), style = Stroke(width = 1.2f))
                        }
                        drawFunctionCurve(primaryColor, 3.0f, f)
                        val y0 = f(x0)
                        val slope = df(x0)
                        drawFunctionCurve(accentColor, 2.2f) { x -> y0 + slope * (x - x0) }
                        drawMathPoint(x0, y0, accentColor, 7.dp.toPx())
                        if (abs(slope) > 0.1f) {
                            val x1 = x0 - y0 / slope
                            drawMathPoint(x1, 0f, masteryColor, 6.dp.toPx())
                        }
                    }
                }
            }
        }
    }
}

private fun computeReadout(type: LessonVisualType, p1: Float, p2: Float): String {
    return when (type) {
        LessonVisualType.LINEAR_SLOPE -> String.format(Locale.US, "y = %.1fx %+.1f", p1, p2)
        LessonVisualType.SYSTEM_INTERSECT -> {
            val denom = p1 - p2
            if (abs(denom) < 0.08f) "Parallel (No intersection)"
            else {
                val xi = 2.2f / denom
                val yi = p1 * xi - 1.0f
                String.format(Locale.US, "x*=%.2f, y*=%.2f", xi, yi)
            }
        }
        LessonVisualType.PARABOLA_VERTEX -> String.format(Locale.US, "Vertex (%.1f, -1.5)", p2)
        LessonVisualType.TRIG_WAVE -> String.format(Locale.US, "A=%.1f, ω=%.1f", p1, p2)
        LessonVisualType.LIMIT_SECANT -> {
            val slope = 0.45f * (2f * p1 + p2)
            String.format(Locale.US, "Secant slope = %.2f", slope)
        }
        LessonVisualType.MATRIX_TRANSFORM -> String.format(Locale.US, "det(A) = %.2f", p1 * 1.1f)
        LessonVisualType.TANGENT_DERIVATIVE -> {
            val slope = 3f * p2 * p1 * p1 - 1.2f
            String.format(Locale.US, "f'(%.1f) = %.2f", p1, slope)
        }
        LessonVisualType.RIEMANN_INTEGRAL -> String.format(Locale.US, "N = %d rectangles", p1.toInt())
        LessonVisualType.EIGEN_STRETCH -> String.format(Locale.US, "tr=%.2f | det=%.2f", p1 + p2, p1 * p2)
        LessonVisualType.GRADIENT_CONTOUR -> String.format(Locale.US, "∇f = ⟨2x, %.1fy⟩", 2f * p1)
        LessonVisualType.ODE_EQUILIBRIUM -> String.format(Locale.US, "a=%.1f | y_∞=%.1f", p1, p2)
        LessonVisualType.ODE_OSCILLATOR -> {
            val regime = when {
                p1 < 0.98f -> "Underdamped"
                p1 <= 1.02f -> "Critically Damped"
                else -> "Overdamped"
            }
            "$regime (ζ=${String.format(Locale.US, "%.2f", p1)})"
        }
        LessonVisualType.FOURIER_MODES -> String.format(Locale.US, "%d odd harmonics", p1.toInt())
        LessonVisualType.PDE_HEAT -> {
            val m1 = exp(-PI.toFloat() * PI.toFloat() * p2 * p1)
            val m3 = exp(-9f * PI.toFloat() * PI.toFloat() * p2 * p1)
            String.format(Locale.US, "n=1: %.0f%% | n=3: %.0f%%", m1 * 100f, m3 * 100f)
        }
        LessonVisualType.GEOMETRY_CIRCLE -> {
            val sectorArea = (p2 / 360f) * PI.toFloat() * p1 * p1
            String.format(Locale.US, "r=%.1f | Sector=%.2f", p1, sectorArea)
        }
        LessonVisualType.MECHANICS_PROJECTILE -> {
            val rad = p2 * (PI.toFloat() / 180f)
            val range = (p1 * p1 * sin(2f * rad)) / 9.81f
            String.format(Locale.US, "v₀=%.0f | Range=%.1fm", p1, range)
        }
        LessonVisualType.DISTRIBUTION_CURVE -> String.format(Locale.US, "μ=%.1f | σ=%.1f (68%%)", p1, p2)
        LessonVisualType.NUMERICAL_APPROX -> {
            val y0 = 0.45f * p1 * p1 - 1.3f
            val dy0 = 0.9f * p1
            val x1 = if (abs(dy0) > 0.1f) p1 - y0 / dy0 else p1
            String.format(Locale.US, "x₁=%.2f | N=%d", x1, p2.toInt())
        }
    }
}

private fun DrawScope.toCanvasX(xMath: Float): Float =
    ((xMath + 5f) / 10f) * size.width

private fun DrawScope.toCanvasY(yMath: Float): Float =
    size.height / 2f - (yMath / 6.5f) * size.height

private fun DrawScope.drawGridAndAxes(gridColor: Color, axisColor: Color) {
    val stepsX = 10
    val stepsY = 6
    for (i in 1 until stepsX) {
        val x = size.width * i / stepsX
        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
    }
    for (j in 1 until stepsY) {
        val y = size.height * j / stepsY
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
    }
    drawLine(axisColor, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = 1.6f)
    drawLine(axisColor, Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), strokeWidth = 1.6f)
}

private fun DrawScope.drawFunctionCurve(
    color: Color,
    strokeWidth: Float,
    fn: (Float) -> Float
) {
    val path = Path()
    val samples = 140
    for (i in 0..samples) {
        val x = -5f + 10f * (i.toFloat() / samples)
        val y = fn(x).coerceIn(-8f, 8f)
        val px = toCanvasX(x)
        val py = toCanvasY(y)
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    drawPath(path = path, color = color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
}

private fun DrawScope.drawSpatialProfile(
    color: Color,
    strokeWidth: Float,
    fn: (Float) -> Float
) {
    val path = Path()
    val samples = 140
    val baseY = size.height * 0.72f
    val ampScale = size.height * 0.22f
    for (i in 0..samples) {
        val s = i.toFloat() / samples
        val u = fn(s)
        val px = size.width * (0.08f + 0.84f * s)
        val py = baseY - u * ampScale
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    drawPath(path = path, color = color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
}

private fun DrawScope.drawMathPoint(xMath: Float, yMath: Float, color: Color, radiusPx: Float) {
    val px = toCanvasX(xMath)
    val py = toCanvasY(yMath)
    if (px in -20f..(size.width + 20f) && py in -20f..(size.height + 20f)) {
        drawCircle(color = color, radius = radiusPx, center = Offset(px, py))
        drawCircle(color = Color.White, radius = radiusPx * 0.42f, center = Offset(px, py))
    }
}
