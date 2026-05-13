package com.kabaddiarena.ui.performance

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.kabaddiarena.ui.*
import com.kabaddiarena.ui.court.LegendItem
import com.kabaddiarena.ui.court.drawKabaddiCourt
import com.kabaddiarena.ui.raider.DashboardHeader
import com.kabaddiarena.ui.raider.NavigationButtons
import com.kabaddiarena.viewmodel.KabaddiViewModel

// ── Zone definitions (normalised y on court canvas) ───────────────────────────

private data class HeatZone(
    val id: String,
    val label: String,
    val yStart: Float,
    val yEnd: Float,
    val xStart: Float = 0f,
    val xEnd: Float = 1f
)

private val HEAT_ZONES = listOf(
    HeatZone("end_top",    "End (Opp)",   0.00f, 0.12f),
    HeatZone("bonus_top",  "Bonus (Opp)", 0.12f, 0.25f),
    HeatZone("baulk_top",  "Baulk (Opp)", 0.25f, 0.50f),
    HeatZone("baulk_bot",  "Baulk (Home)",0.50f, 0.75f),
    HeatZone("bonus_bot",  "Bonus (Home)",0.75f, 0.88f),
    HeatZone("end_bot",    "End (Home)",  0.88f, 1.00f)
)

private fun Triple<Float,Float,String>.inZone(z: HeatZone) =
    second >= z.yStart && second < z.yEnd && first >= z.xStart && first < z.xEnd

// ─── Screen ───────────────────────────────────────────────────────────────────

@Composable
fun HeatmapAnalysisScreen(
    matchId: Int,
    viewModel: KabaddiViewModel,
    innerPadding: PaddingValues,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    val heatmapPoints by viewModel.heatmapPoints.collectAsState()
    LaunchedEffect(matchId) { viewModel.loadStats(matchId) }

    // Filter state: null = show all
    var filterType by remember { mutableStateOf<String?>(null) }
    // Selected zone highlight
    var selectedZoneId by remember { mutableStateOf<String?>(null) }

    var canvasW by remember { mutableFloatStateOf(1f) }
    var canvasH by remember { mutableFloatStateOf(1f) }

    val filtered = heatmapPoints.filter { filterType == null || it.third == filterType }
    val successCount = heatmapPoints.count { it.third == "success" }
    val failedCount  = heatmapPoints.count { it.third == "failed"  }
    val bonusCount   = heatmapPoints.count { it.third == "bonus"   }

    // Zone counts for the selected zone
    val selectedZone = HEAT_ZONES.find { it.id == selectedZoneId }
    val zonePoints   = selectedZone?.let { z -> heatmapPoints.filter { it.inZone(z) } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(KabaddiDark, KabaddiDarkSurface)))
            .padding(bottom = innerPadding.calculateBottomPadding())
    ) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            DashboardHeader("🔥 HEATMAP ANALYSIS", onBack)

            Column(Modifier.padding(horizontal = 16.dp)) {

                Text("Raid Zone Analysis", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = KabaddiOrange)
                Text("Tap a zone on the court to inspect it", fontSize = 13.sp, color = Color.White.copy(0.6f))
                Spacer(Modifier.height(12.dp))

                // ── Filter chips ──────────────────────────────────────────
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip("All",     null,      filterType, KabaddiOrange)   { filterType = null }
                    FilterChip("✅ Success", "success", filterType, KabaddiGreen) { filterType = it }
                    FilterChip("❌ Failed",  "failed",  filterType, KabaddiRed)   { filterType = it }
                    FilterChip("⭐ Bonus",   "bonus",   filterType, KabaddiGold)  { filterType = it }
                }

                Spacer(Modifier.height(12.dp))

                // ── Court canvas ──────────────────────────────────────────
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(10f / 13f)
                                .onGloballyPositioned { c ->
                                    canvasW = c.size.width.toFloat().coerceAtLeast(1f)
                                    canvasH = c.size.height.toFloat().coerceAtLeast(1f)
                                }
                                .pointerInput(Unit) {
                                    detectTapGestures { offset ->
                                        val ny = offset.y / canvasH
                                        val tapped = HEAT_ZONES.firstOrNull { ny >= it.yStart && ny < it.yEnd }
                                        selectedZoneId = if (tapped?.id == selectedZoneId) null else tapped?.id
                                    }
                                }
                        ) {
                            val w = size.width; val h = size.height
                            drawKabaddiCourt(this)

                            // Zone intensity highlight
                            HEAT_ZONES.forEach { zone ->
                                val zoneCount = filtered.count { it.inZone(zone) }
                                val intensity = if (filtered.isNotEmpty()) zoneCount.toFloat() / filtered.size.toFloat() else 0f
                                val isSelected = zone.id == selectedZoneId

                                // Colour overlay based on density
                                val overlayAlpha = (intensity * 0.55f).coerceIn(0.04f, 0.55f)
                                val overlayColor = when {
                                    intensity > 0.35f -> Color(0xFFFF1744).copy(alpha = overlayAlpha)
                                    intensity > 0.15f -> Color(0xFFFFB300).copy(alpha = overlayAlpha)
                                    else              -> Color(0xFF4CAF50).copy(alpha = overlayAlpha.coerceAtMost(0.12f))
                                }
                                drawRect(overlayColor, Offset(0f, zone.yStart * h), Size(w, (zone.yEnd - zone.yStart) * h))

                                // Selected zone border
                                if (isSelected) {
                                    drawRect(
                                        Color.White.copy(0.85f),
                                        Offset(4f, zone.yStart * h + 4f),
                                        Size(w - 8f, (zone.yEnd - zone.yStart) * h - 8f),
                                        style = Stroke(3f)
                                    )
                                }

                                // Zone label
                                if (zone.yEnd - zone.yStart > 0.12f) {
                                    drawIntoCanvas { canvas ->
                                        val p = android.graphics.Paint().apply {
                                            color = android.graphics.Color.argb(200, 255, 255, 255)
                                            textAlign = android.graphics.Paint.Align.LEFT
                                            textSize = h * 0.026f
                                        }
                                        val midY = ((zone.yStart + zone.yEnd) * 0.5f * h) + h * 0.013f
                                        canvas.nativeCanvas.drawText(zone.label, w * 0.02f, midY, p)
                                        if (zoneCount > 0) {
                                            val cp = android.graphics.Paint().apply {
                                                color = android.graphics.Color.argb(230, 255, 183, 0)
                                                textAlign = android.graphics.Paint.Align.RIGHT
                                                textSize = h * 0.026f
                                                isFakeBoldText = true
                                            }
                                            canvas.nativeCanvas.drawText("$zoneCount", w * 0.98f, midY, cp)
                                        }
                                    }
                                }
                            }

                            // Heatmap dots
                            filtered.forEach { (x, y, type) ->
                                val px = x * w; val py = y * h
                                val (inner, outer) = when (type) {
                                    "success" -> Color(0xCC00C853) to Color(0x4400C853)
                                    "failed"  -> Color(0xCCFF1744) to Color(0x44FF1744)
                                    else      -> Color(0xCCFFB800) to Color(0x44FFB800)
                                }
                                drawCircle(outer, 30f, Offset(px, py))
                                drawCircle(inner, 12f, Offset(px, py))
                                drawCircle(Color.White.copy(0.9f), 4f, Offset(px, py))
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            LegendItem("Success", KabaddiGreen)
                            LegendItem("Failed",  KabaddiRed)
                            LegendItem("Bonus",   KabaddiGold)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // ── Tapped zone detail ────────────────────────────────────
                if (selectedZone != null && zonePoints != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0A2540))
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(KabaddiOrange))
                                Spacer(Modifier.width(8.dp))
                                Text("${selectedZone.label}  —  Zone Detail", fontWeight = FontWeight.Bold, color = KabaddiGold, fontSize = 14.sp)
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                MiniStat("${zonePoints.count { it.third == "success" }}", "Success", KabaddiGreen)
                                MiniStat("${zonePoints.count { it.third == "failed"  }}", "Failed",  KabaddiRed)
                                MiniStat("${zonePoints.count { it.third == "bonus"   }}", "Bonus",   KabaddiGold)
                                MiniStat("${zonePoints.size}", "Total", KabaddiOrange)
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }

                // ── Summary stats ─────────────────────────────────────────
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Zone Summary", fontWeight = FontWeight.Bold, color = KabaddiGold, fontSize = 15.sp)
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            MiniStat("$successCount", "Success", KabaddiGreen)
                            MiniStat("$failedCount",  "Failed",  KabaddiRed)
                            MiniStat("$bonusCount",   "Bonus",   KabaddiGold)
                            MiniStat("${heatmapPoints.size}", "Total", KabaddiOrange)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // ── Per-zone bar chart ────────────────────────────────────
                if (heatmapPoints.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Activity per Zone", fontWeight = FontWeight.Bold, color = KabaddiGold, fontSize = 15.sp)
                            Spacer(Modifier.height(10.dp))
                            val maxZoneCount = HEAT_ZONES.maxOf { z -> heatmapPoints.count { it.inZone(z) } }.coerceAtLeast(1)
                            HEAT_ZONES.forEach { zone ->
                                val count = heatmapPoints.count { it.inZone(zone) }
                                val frac = count.toFloat() / maxZoneCount
                                ZoneBar(zone.label, count, frac, zone.id == selectedZoneId) {
                                    selectedZoneId = if (zone.id == selectedZoneId) null else zone.id
                                }
                                Spacer(Modifier.height(6.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }

                // ── Insight ───────────────────────────────────────────────
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("💡 Insight", fontWeight = FontWeight.Bold, color = KabaddiGold, fontSize = 14.sp)
                        Spacer(Modifier.height(8.dp))
                        val insight = when {
                            heatmapPoints.isEmpty()       -> "No actions recorded yet. Start a live match to see heatmap data."
                            successCount > failedCount    -> "Strong performance! More successful raids than failed ones. Keep attacking confidently."
                            successCount == failedCount   -> "Balanced performance. Focus on high-success zones for better results."
                            else                          -> "More failed zones detected. Analyse opponent defence patterns and adjust raid strategy."
                        }
                        Text(insight, color = Color.White.copy(0.8f), fontSize = 13.sp, lineHeight = 20.sp)
                    }
                }

                Spacer(Modifier.height(24.dp))
                NavigationButtons(onBack = onBack, onNext = onNext, nextLabel = "Match History →")
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

// ─── Shared small composables ─────────────────────────────────────────────────

@Composable
fun MiniStat(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(label, fontSize = 11.sp, color = Color.White.copy(0.6f))
    }
}

@Composable
private fun FilterChip(
    label: String,
    value: String?,
    current: String?,
    activeColor: Color,
    onClick: (String?) -> Unit
) {
    val active = value == current
    val bg by animateColorAsState(if (active) activeColor.copy(0.25f) else Color.White.copy(0.07f), label = "fc")
    val bd by animateColorAsState(if (active) activeColor else Color.White.copy(0.18f), label = "fb")
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(1.dp, bd, RoundedCornerShape(20.dp))
            .pointerInput(active) { detectTapGestures { onClick(value) } }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(label, fontSize = 11.sp, color = if (active) activeColor else Color.White.copy(0.7f),
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun ZoneBar(label: String, count: Int, fraction: Float, isSelected: Boolean, onTap: () -> Unit) {
    val animFrac by animateFloatAsState(fraction, tween(500), label = "bar")
    val barColor by animateColorAsState(if (isSelected) KabaddiOrange else KabaddiGold.copy(0.7f), label = "bc")
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) KabaddiOrange.copy(0.08f) else Color.Transparent)
            .pointerInput(isSelected) { detectTapGestures { onTap() } }
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Text(label, fontSize = 11.sp, color = Color.White.copy(0.7f), modifier = Modifier.width(90.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(0.1f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animFrac.coerceAtLeast(0.02f))
                    .clip(RoundedCornerShape(8.dp))
                    .background(barColor)
            )
        }
        Spacer(Modifier.width(8.dp))
        Text("$count", fontSize = 11.sp, color = barColor, fontWeight = FontWeight.Bold, modifier = Modifier.width(20.dp), textAlign = TextAlign.End)
    }
}
