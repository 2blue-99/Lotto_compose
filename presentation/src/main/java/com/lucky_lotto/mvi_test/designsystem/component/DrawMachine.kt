package com.lucky_lotto.mvi_test.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lucky_lotto.mvi_test.designsystem.theme.LocalReduceMotion
import com.lucky_lotto.mvi_test.designsystem.theme.LottoColor
import com.lucky_lotto.mvi_test.designsystem.theme.Pretendard
import kotlin.math.hypot
import kotlin.random.Random

/**
 * 추첨기 안 공 45개의 움직임(원본 mockups/05-drum-physics-v1.html 과 같은 계산).
 * 좌표는 240 x 240 칸 기준.
 */
@Stable
class DrumState(seed: Long = System.nanoTime()) {
    private val rnd = Random(seed)
    private val x = FloatArray(45)
    private val y = FloatArray(45)
    private val vx = FloatArray(45)
    private val vy = FloatArray(45)
    private val x0 = FloatArray(45)
    private val y0 = FloatArray(45)
    private var out = BooleanArray(45)
    /**
     * 멈춘 공은 잠재운다. 잠든 공은 움직이지 않는 벽처럼 다른 공을 받쳐 주고,
     * 세게 부딪혀야 깨어난다. 그래서 가만히 두면 떨리지 않고, 누르면 근처 공만 움직인다.
     */
    private val asleep = BooleanArray(45)
    private val slowSteps = IntArray(45)
    private var mixFrames = 0
    /** 그릴 때마다 바뀌는 값(다시 그리기 신호) */
    var frame by mutableLongStateOf(0L); internal set
    var reduceMotion = false

    init {
        for (i in 0 until 45) {
            x[i] = C + (rnd.nextFloat() - 0.5f) * 150f
            y[i] = C + 20f + rnd.nextFloat() * 80f
        }
        repeat(1500) { if (!step()) return@repeat }
        for (i in 0 until 45) sleep(i)
    }

    /** 공이 모두 잠들어 계산할 것이 없는지 */
    val isResting: Boolean
        get() {
            for (i in 0 until 45) if (!out[i] && !asleep[i]) return false
            return true
        }

    /** 추첨 섞는 중인지(이때는 빨리 움직인다) */
    val isMixing get() = mixFrames > 0

    private fun sleep(i: Int) { asleep[i] = true; vx[i] = 0f; vy[i] = 0f; slowSteps[i] = 0 }
    private fun wake(i: Int) { asleep[i] = false; slowSteps[i] = 0 }
    private fun wakeAll() { for (i in 0 until 45) wake(i) }

    /** 섞기(계산 횟수) */
    fun mix(frames: Int) { if (!reduceMotion) { mixFrames = frames; wakeAll() } }

    /** 뽑힌 공을 통에서 뺀다. 빈자리로 공이 내려앉도록 모두 깨운다 */
    fun takeOut(numbers: Collection<Int>) {
        numbers.forEach { if (it in 1..45) out[it - 1] = true }
        wakeAll()
    }

    fun putBackAll() { out = BooleanArray(45); mixFrames = 0; wakeAll() }

    fun isOut(n: Int) = out[n - 1]

    /** 손가락으로 누른 곳 근처 공만 살짝 들썩인다. px, py 는 240칸 기준 */
    fun tap(px: Float, py: Float) {
        if (reduceMotion) return
        for (i in 0 until 45) {
            if (out[i]) continue
            val dx = x[i] - px; val dy = y[i] - py; val q = hypot(dx, dy)
            // 누른 곳 근처 공 8~10개가 공 한 개 반 높이까지 통통 튀었다가 1초 안에 멈춘다
            if (q < 70f) {
                val f = 1 - q / 70f
                wake(i)
                vy[i] -= 3.0f + 3.5f * f + rnd.nextFloat() * 1.0f
                vx[i] += (dx / (if (q == 0f) 1f else q)) * 1.4f * f + (rnd.nextFloat() - 0.5f) * 0.8f
            }
        }
    }

    /** 한 번 계산한다. 움직인 것이 있으면 true */
    fun step(): Boolean {
        if (isResting) return false
        val mixing = mixFrames > 0
        val mx = R - BR
        x.copyInto(x0); y.copyInto(y0)
        for (i in 0 until 45) {
            if (out[i] || asleep[i]) continue
            if (mixing && y[i] > C - 10 && rnd.nextFloat() < 0.035f) {
                vy[i] -= 4.5f + rnd.nextFloat() * 4; vx[i] += (rnd.nextFloat() - 0.5f) * 2.4f
            }
            val drag = if (mixing) 0.996f else 0.985f
            vy[i] += G; vx[i] *= drag; vy[i] *= drag
            x[i] += vx[i]; y[i] += vy[i]
            val dx = x[i] - C; val dy = y[i] - C; val q = hypot(dx, dy)
            if (q > mx) {
                val nx = dx / q; val ny = dy / q
                x[i] = C + nx * mx; y[i] = C + ny * mx
                val vn = vx[i] * nx + vy[i] * ny
                if (vn > 0) {
                    val e = if (mixing) 1.55f else 1.3f
                    vx[i] -= e * vn * nx; vy[i] -= e * vn * ny; vx[i] *= 0.97f; vy[i] *= 0.97f
                }
            }
        }
        val m = 2 * BR
        // 섞지 않을 때는 겹친 공을 세 번 밀어내 쌓인 공이 서로 파고들지 않게 한다
        repeat(if (mixing) 1 else 3) { resolveContacts(mixing, m) }
        if (!mixing) {
            for (i in 0 until 45) {
                if (out[i] || asleep[i]) continue
                // 실제로 움직인 거리만 속도로 남긴다. 다른 공에 막혀 못 움직인 공은 바로 느려져 잠든다
                vx[i] = x[i] - x0[i]; vy[i] = y[i] - y0[i]
                val v = kotlin.math.abs(vx[i]) + kotlin.math.abs(vy[i])
                if (v < SLEEP_SPEED) slowSteps[i]++ else slowSteps[i] = 0
                if (slowSteps[i] >= SLEEP_STEPS) sleep(i)
            }
        }
        if (mixFrames > 0) mixFrames--
        return true
    }

    private fun resolveContacts(mixing: Boolean, m: Float) {
        for (i in 0 until 45) {
            if (out[i]) continue
            for (j in i + 1 until 45) {
                if (out[j] || (asleep[i] && asleep[j])) continue
                val dx = x[j] - x[i]; val dy = y[j] - y[i]; val d2 = dx * dx + dy * dy
                if (d2 >= m * m || d2 <= 1e-4f) continue
                val q = kotlin.math.sqrt(d2); val nx = dx / q; val ny = dy / q
                val rv = (vx[j] - vx[i]) * nx + (vy[j] - vy[i]) * ny
                // 잠든 공은 세게(2 이상) 부딪힐 때만 깨어난다
                if (asleep[i] && -rv > WAKE_SPEED) wake(i)
                if (asleep[j] && -rv > WAKE_SPEED) wake(j)
                if (!asleep[i] && !asleep[j]) {
                    val ov = (m - q) / 2
                    x[i] -= nx * ov; y[i] -= ny * ov; x[j] += nx * ov; y[j] += ny * ov
                    if (rv < 0) {
                        val im = -(if (mixing) 1.45f else 1.2f) * rv / 2
                        vx[i] -= im * nx; vy[i] -= im * ny; vx[j] += im * nx; vy[j] += im * ny
                    }
                } else {
                    // 한쪽이 잠들어 있으면 깨어 있는 공만 밀려나고, 부딪히는 속도는 거의 없어진다
                    val a = if (asleep[i]) j else i
                    val sx = if (a == j) nx else -nx; val sy = if (a == j) ny else -ny
                    val ov = m - q
                    x[a] += sx * ov; y[a] += sy * ov
                    val vn = vx[a] * sx + vy[a] * sy
                    if (vn < 0) { vx[a] -= 1.2f * vn * sx; vy[a] -= 1.2f * vn * sy }
                }
            }
        }
    }

    internal fun ballX(i: Int) = x[i]
    internal fun ballY(i: Int) = y[i]
    internal fun outAt(i: Int) = out[i]

    companion object {
        const val W = 240f
        const val C = 120f
        const val R = 116f
        const val BR = 12.5f
        private const val G = 0.32f
        private const val WAKE_SPEED = 2f
        private const val SLEEP_SPEED = 0.5f
        private const val SLEEP_STEPS = 10
        /** 1초에 계산하는 횟수. 섞을 때는 목업과 같게, 누른 뒤에는 그보다 느리게 */
        const val MIX_STEPS_PER_SEC = 120f
        const val TAP_STEPS_PER_SEC = 65f
    }
}

/**
 * 행운 추첨기. 통을 누르면 공이 튄다(motion.md).
 */
@Composable
fun DrawMachine(state: DrumState, modifier: Modifier = Modifier, size: Dp = 196.dp, onTap: () -> Unit = {}) {
    val reduce = LocalReduceMotion.current
    state.reduceMotion = reduce
    LaunchedEffect(state) {
        // 화면을 1초에 몇 번 그리든(60 · 120번) 같은 빠르기로 움직이도록 시간에 맞춰 계산한다.
        // 공이 모두 멈춰 있으면 계산도 다시 그리기도 하지 않는다.
        var last = 0L
        var pending = 0f
        while (true) {
            val now = withFrameNanos { it }
            val dt = if (last == 0L) 0f else ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
            last = now
            if (state.isResting) { pending = 0f; continue }
            pending += dt * if (state.isMixing) DrumState.MIX_STEPS_PER_SEC else DrumState.TAP_STEPS_PER_SEC
            var moved = false
            while (pending >= 1f) { moved = state.step() or moved; pending -= 1f }
            if (moved) state.frame++
        }
    }
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer(cacheSize = 64)
    val scale = with(density) { size.toPx() } / DrumState.W
    val numberStyle = remember(scale) {
        TextStyle(fontFamily = Pretendard, fontWeight = FontWeight.Bold, fontSize = with(density) { (10.5f * scale).toSp() }, color = LottoColor.DrumNumber)
    }
    val layouts = remember(numberStyle) { (1..45).map { measurer.measure(it.toString(), numberStyle) } }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(
            Modifier
                .size(size)
                .pointerInput(state) {
                    detectTapGestures { p ->
                        state.tap(p.x / scale, p.y / scale); onTap()
                    }
                },
        ) {
            @Suppress("UNUSED_VARIABLE") val f = state.frame
            val c = Offset(DrumState.C * scale, DrumState.C * scale)
            val outerR = (DrumState.R + 2) * scale
            drawCircle(
                Brush.radialGradient(
                    0f to Color.White, 0.62f to LottoColor.DrumInner, 1f to LottoColor.DrumEdge,
                    center = Offset(c.x * 0.76f, c.y * 0.6f), radius = outerR,
                ),
                radius = outerR, center = c,
            )
            drawCircle(LottoColor.DrumLine, radius = outerR, center = c, style = Stroke(2 * scale))
            val clip = Path().apply { addOval(androidx.compose.ui.geometry.Rect(c, DrumState.R * scale)) }
            clipPath(clip) {
                for (i in 0 until 45) {
                    if (state.outAt(i)) continue
                    val bc = Offset(state.ballX(i) * scale, state.ballY(i) * scale)
                    drawCircle(LottoColor.ballLight(i + 1), DrumState.BR * scale, bc)
                    val l = layouts[i]
                    drawText(l, topLeft = Offset(bc.x - l.size.width / 2f, bc.y - l.size.height / 2f + 0.5f * scale))
                }
            }
            rotate(-25.8f, pivot = Offset(c.x * 0.62f, c.y * 0.38f)) {
                drawOval(
                    Color.White.copy(alpha = 0.75f),
                    topLeft = Offset(c.x * 0.62f - 30 * scale, c.y * 0.38f - 13 * scale),
                    size = Size(60 * scale, 26 * scale),
                )
            }
        }
        Box(Modifier.width(40.dp).height(16.dp).clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp)).background(LottoColor.DrumLine))
        Spacer(Modifier.height(6.dp))
        Box(Modifier.width(110.dp).height(9.dp).clip(RoundedCornerShape(5.dp)).background(LottoColor.DrumLine))
    }
}
