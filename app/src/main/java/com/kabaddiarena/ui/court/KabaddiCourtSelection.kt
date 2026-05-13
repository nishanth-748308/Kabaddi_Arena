package com.kabaddiarena.ui.court

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import com.kabaddiarena.ui.KabaddiCard
import com.kabaddiarena.ui.KabaddiOrange

/**
 * A tappable Kabaddi court canvas that reports normalised (0..1, 0..1)
 * tap coordinates via [onSelection].
 *
 * Replaces the broken `KabaddiCourtSelection` pattern which used:
 *   - `.clickable {}` — delivers no coordinate information at all
 *   - bare `tapX`/`tapY` variables that were never updated
 *   - `drawCourtLines()` — a function that does not exist in this project
 *
 * Usage in LiveActionScreen (pending-action two-step flow):
 * ```
 * KabaddiCourtSelection(
 *     pendingLabel   = pendingAction?.label,
 *     confirmedTapX  = tapX,
 *     confirmedTapY  = tapY,
 *     heatmapPoints  = heatmapPoints,
 *     onSelection    = { nx, ny ->
 *         tapX = nx; tapY = ny
 *         pendingAction?.let { pa ->
 *             viewModel.recordRaidAction(matchId, pa.action, nx, ny)
 *             lastActionLabel = pa.label
 *             pendingAction = null
 *         }
 *     }
 * )
 * ```
 *
 * @param pendingLabel   Label of the raid action waiting for placement, or
 *                       null when no action is staged. Drives the orange
 *                       pulsing border and guide ring.
 * @param confirmedTapX  X coordinate (0..1) of the last confirmed tap.
 *                       Pass -1f before any tap has occurred.
 * @param confirmedTapY  Y coordinate (0..1) of the last confirmed tap.
 *                       Pass -1f before any tap has occurred.
 * @param heatmapPoints  Previously recorded points to overlay on the court
 *                       as coloured dots.
 * @param aspectRatio    Width-to-height ratio of the court canvas. Defaults
 *                       to 10/7 (landscape mini-court). Pass 10/13 for the
 *                       full portrait court used in CourtLayoutScreen.
 * @param onSelection    Called with normalised (x, y) in [0..1] × [0..1]
 *                       whenever the user taps the court surface.
 */
@Composable
fun KabaddiCourtSelection(
    pendingLabel: String?,
    confirmedTapX: Float,
    confirmedTapY: Float,
    heatmapPoints: List<Triple<Float, Float, String>>,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 10f / 7f,
    onSelection: (x: Float, y: Float) -> Unit
) {
    val isWaiting = pendingLabel != null

    // Animated border brightens to orange while waiting for a court tap.
    val borderColor by animateColorAsState(
        targetValue = if (isWaiting) KabaddiOrange else KabaddiCard,
        animationSpec = tween(300),
        label = "court_border"
    )

    // Track the rendered pixel size of the Canvas so we can convert
    // raw pixel offsets → normalised coordinates correctly.
    // onSizeChanged is preferred over onGloballyPositioned here because we
    // only care about the local size, not the global position.
    var canvasWidthPx  by remember { mutableFloatStateOf(1f) }
    var canvasHeightPx by remember { mutableFloatStateOf(1f) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (isWaiting) 2.dp else 1.dp,
            color = borderColor
        ),
        colors = CardDefaults.cardColors(containerColor = KabaddiCard)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspectRatio)
                // 1. Capture rendered pixel dimensions.
                //    onSizeChanged fires on every layout pass with the actual
                //    pixel size — safe to divide by in the gesture handler.
                .onSizeChanged { size ->
                    canvasWidthPx  = size.width.toFloat().coerceAtLeast(1f)
                    canvasHeightPx = size.height.toFloat().coerceAtLeast(1f)
                }
                // 2. Detect taps and normalise coordinates.
                //    pointerInput key = isWaiting so the lambda is recreated
                //    when the waiting state changes (avoids a stale-closure
                //    bug where canvasWidthPx/canvasHeightPx could read 1f).
                .pointerInput(isWaiting) {
                    detectTapGestures { offset ->
                        // Divide raw pixel offset by the Canvas pixel size to
                        // get coordinates in [0..1]. This is the ONLY correct
                        // way to do it; `.clickable {}` delivers no offset at
                        // all and cannot be used here.
                        val nx = (offset.x / canvasWidthPx).coerceIn(0f, 1f)
                        val ny = (offset.y / canvasHeightPx).coerceIn(0f, 1f)
                        onSelection(nx, ny)
                    }
                }
        ) {
            val w = size.width
            val h = size.height

            // ── Court background: grass, lines, zones, bonus lines ────────
            // drawKabaddiCourt() is the shared DrawScope extension defined in
            // CourtLayoutScreen.kt. It covers: mid line (red), baulk lines
            // (white), bonus lines (gold), lobby boxes, centre circle, corner
            // markers, and stripe texture. Do NOT inline court-drawing logic
            // here — keep it in the single source of truth.
            drawKabaddiCourt(this)

            // ── Historical heatmap dots ───────────────────────────────────
            heatmapPoints.forEach { (x, y, type) ->
                val px = x * w
                val py = y * h
                val (inner, outer) = when (type) {
                    "success" -> Color(0xCC00C853) to Color(0x3300C853)
                    "failed"  -> Color(0xCCFF1744) to Color(0x33FF1744)
                    else      -> Color(0xCCFFB800) to Color(0x33FFB800)
                }
                drawCircle(outer, 20f, Offset(px, py))
                drawCircle(inner,  8f, Offset(px, py))
                drawCircle(Color.White.copy(0.85f), 3f, Offset(px, py))
            }

            // ── Confirmed tap marker ──────────────────────────────────────
            // Only drawn after the first successful tap (initial value -1f).
            if (confirmedTapX >= 0f && confirmedTapY >= 0f) {
                val px = confirmedTapX * w
                val py = confirmedTapY * h
                drawCircle(KabaddiOrange.copy(0.35f), 26f, Offset(px, py))
                drawCircle(KabaddiOrange, 10f, Offset(px, py))
                drawCircle(Color.White, 10f, Offset(px, py), style = Stroke(2.5f))
            }

            // ── Pulsing guide ring when waiting for placement ─────────────
            if (isWaiting) {
                drawCircle(
                    color = KabaddiOrange.copy(0.25f),
                    radius = minOf(w, h) * 0.42f,
                    center = Offset(w / 2f, h / 2f),
                    style = Stroke(3f)
                )
            }
        }
    }
}
