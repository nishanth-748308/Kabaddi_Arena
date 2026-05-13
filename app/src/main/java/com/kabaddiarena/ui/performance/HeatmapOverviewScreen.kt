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
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.kabaddiarena.ui.*
import com.kabaddiarena.ui.court.LegendItem
import com.kabaddiarena.ui.court.drawKabaddiCourt
import com.kabaddiarena.viewmodel.KabaddiViewModel

// Same zone model reused (already defined in HeatmapAnalysisScreen)
private data class OverviewZone(val id: String, val label: String, val yStart: Float, val yEnd: Float)
private val OVERVIEW_ZONES = listOf(
    OverviewZone("end_top",   "End (Opp)",    0.00f, 0.12f),
    OverviewZone("bonus_top", "Bonus (Opp)",  0.12f, 0.25f),
    OverviewZone("baulk_top", "Baulk (Opp)",  0.25f, 0.50f),
    OverviewZone("baulk_bot", "Baulk (Home)", 0.50f, 0.75f),
    OverviewZone("bonus_bot", "Bonus (Home)", 0.75f, 0.88f),
    OverviewZone("end_bot",   "End (Home)",   0.88f, 1.00f)
)
private fun Triple<Float,Float,String>.inOvZone(z: OverviewZone) = second >= z.yStart && second < z.yEnd

@Composable
fun HeatmapOverviewScreen(
    viewModel: KabaddiViewModel,
    innerPadding: PaddingValues
) {
    val heatmapPoints by viewModel.heatmapPoints.collectAsState()
    val stats by viewModel.currentStats.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadLatestHeatmap() }

    var filterType by remember { mutableStateOf<String?>(null) }
    var selectedZoneId by remember { mutableStateOf<String?>(null) }
    var canvasW by remember { mutableFloatStateOf(1f) }
    var canvasH by remember { mutableFloatStateOf(1f) }

    val filtered = heatmapPoints.filter { filterType == null || it.third == filterType }
    val successCount = heatmapPoints.count { it.third == "success" }
    val failedCount  = heatmapPoints.count { it.third == "failed"  }
    val bonusCount   = heatmapPoints.count { it.third == "bonus"   }
    val selectedZone = OVERVIEW_ZONES.find { it.id == selectedZoneId }
    val zonePoints   = selectedZone?.let { z -> heatmapPoints.filter { it.inOvZone(z) } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(KabaddiDark, KabaddiDarkSurface)))
            .padding(bottom = innerPadding.calculateBottomPadding())
    ) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(KabaddiOrange, KabaddiDarkOrange)))
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Column {
                    Text("🔥 HEATMAP", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(
                        if (stats != null) "Most recent match  •  Tap a zone to inspect" else "No match data yet",
                        fontSize = 13.sp, color = Color.White.copy(0.8f)
                    )
                }
            }

            Column(Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(14.dp))

                if (heatmapPoints.isEmpty()) {
                    // Empty state
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🤼", fontSize = 56.sp)
                            Spacer(Modifier.height(16.dp))
                            Text("No Heatmap Data Yet", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Complete a match and record raid/tackle actions to see your heatmap here.",
                                fontSize = 13.sp, color = Color.White.copy(0.6f),
                                textAlign = TextAlign.Center, lineHeight = 20.sp
                            )
                        }
                    }
                } else {
                    // ── Filter chips ──────────────────────────────────────
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OvFilterChip("All",       null,       filterType, KabaddiOrange) { filterType = null }
                        OvFilterChip("✅ Success", "success",  filterType, KabaddiGreen)  { filterType = it }
                        OvFilterChip("❌ Failed",  "failed",   filterType, KabaddiRed)    { filterType = it }
                        OvFilterChip("⭐ Bonus",   "bonus",    filterType, KabaddiGold)   { filterType = it }
                    }
                    Spacer(Modifier.height(12.dp))

                    // ── Court canvas ──────────────────────────────────────
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text("Raid Zone Map", fontWeight = FontWeight.Bold, color = KabaddiOrange, fontSize = 15.sp)
                            Text("Tap a zone for details", fontSize = 12.sp, color = Color.White.copy(0.5f))
                            Spacer(Modifier.height(10.dp))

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
                                            val tapped = OVERVIEW_ZONES.firstOrNull { ny >= it.yStart && ny < it.yEnd }
                                            selectedZoneId = if (tapped?.id == selectedZoneId) null else tapped?.id
                                        }
                                    }
                            ) {
                                val w = size.width; val h = size.height
                                drawKabaddiCourt(this)

                                // Zone intensity overlays
                                OVERVIEW_ZONES.forEach { zone ->
                                    val cnt = filtered.count { it.inOvZone(zone) }
                                    val intensity = if (filtered.isNotEmpty()) cnt.toFloat() / filtered.size else 0f
                                    val alpha = (intensity * 0.55f).coerceIn(0.04f, 0.55f)
                                    val overlayColor = when {
                                        intensity > 0.35f -> Color(0xFFFF1744).copy(alpha = alpha)
                                        intensity > 0.15f -> Color(0xFFFFB300).copy(alpha = alpha)
                                        else              -> Color(0xFF4CAF50).copy(alpha = alpha.coerceAtMost(0.12f))
                                    }
                                    drawRect(overlayColor, Offset(0f, zone.yStart * h), Size(w, (zone.yEnd - zone.yStart) * h))

                                    if (zone.id == selectedZoneId) {
                                        drawRect(
                                            Color.White.copy(0.85f),
                                            Offset(4f, zone.yStart * h + 4f),
                                            Size(w - 8f, (zone.yEnd - zone.yStart) * h - 8f),
                                            style = androidx.compose.ui.graphics.drawscope.Stroke(3f)
                                        )
                                    }

                                    if (zone.yEnd - zone.yStart > 0.12f) {
                                        drawIntoCanvas { canvas ->
                                            val p = android.graphics.Paint().apply {
                                                color = android.graphics.Color.argb(200, 255, 255, 255)
                                                textAlign = android.graphics.Paint.Align.LEFT
                                                textSize = h * 0.026f
                                            }
                                            val midY = ((zone.yStart + zone.yEnd) * 0.5f * h) + h * 0.013f
                                            canvas.nativeCanvas.drawText(zone.label, w * 0.02f, midY, p)
                                            if (cnt > 0) {
                                                val cp = android.graphics.Paint().apply {
                                                    color = android.graphics.Color.argb(230, 255, 183, 0)
                                                    textAlign = android.graphics.Paint.Align.RIGHT
                                                    textSize = h * 0.026f
                                                    isFakeBoldText = true
                                                }
                                                canvas.nativeCanvas.drawText("$cnt", w * 0.98f, midY, cp)
                                            }
                                        }
                                    }
                                }

                                // Dots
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
                                LegendItem("Successful", KabaddiGreen)
                                LegendItem("Failed",     KabaddiRed)
                                LegendItem("Bonus",      KabaddiGold)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // ── Tapped zone detail ────────────────────────────────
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

                    // ── Summary ───────────────────────────────────────────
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

                    // ── Zone activity bars ────────────────────────────────
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Activity per Zone", fontWeight = FontWeight.Bold, color = KabaddiGold, fontSize = 15.sp)
                            Spacer(Modifier.height(10.dp))
                            val maxCnt = OVERVIEW_ZONES.maxOf { z -> heatmapPoints.count { it.inOvZone(z) } }.coerceAtLeast(1)
                            OVERVIEW_ZONES.forEach { zone ->
                                val cnt  = heatmapPoints.count { it.inOvZone(zone) }
                                val frac = cnt.toFloat() / maxCnt
                                OvZoneBar(zone.label, cnt, frac, zone.id == selectedZoneId) {
                                    selectedZoneId = if (zone.id == selectedZoneId) null else zone.id
                                }
                                Spacer(Modifier.height(6.dp))
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // ── Insight ───────────────────────────────────────────
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("💡 Insight", fontWeight = FontWeight.Bold, color = KabaddiGold, fontSize = 14.sp)
                            Spacer(Modifier.height(8.dp))
                            val insight = when {
                                successCount > failedCount  -> "Strong performance! More successful raids than failed ones."
                                successCount == failedCount -> "Balanced performance. Focus on high-success zones."
                                else                        -> "More failed zones detected. Adjust raid strategy."
                            }
                            Text(insight, color = Color.White.copy(0.8f), fontSize = 13.sp, lineHeight = 20.sp)
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

// ─── Local helpers ────────────────────────────────────────────────────────────

@Composable
private fun OvFilterChip(label: String, value: String?, current: String?, activeColor: Color, onClick: (String?) -> Unit) {
    val active = value == current
    val bg by animateColorAsState(if (active) activeColor.copy(0.25f) else Color.White.copy(0.07f), label = "ovfc")
    val bd by animateColorAsState(if (active) activeColor else Color.White.copy(0.18f), label = "ovfb")
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(1.dp, bd, RoundedCornerShape(20.dp))
            .pointerInput(active) { detectTapGestures { onClick(value) } }
            .padding(horizontal = 11.dp, vertical = 6.dp)
    ) {
        Text(label, fontSize = 11.sp, color = if (active) activeColor else Color.White.copy(0.7f),
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun OvZoneBar(label: String, count: Int, fraction: Float, isSelected: Boolean, onTap: () -> Unit) {
    val animFrac by animateFloatAsState(fraction, tween(500), label = "ovbar")
    val barColor by animateColorAsState(if (isSelected) KabaddiOrange else KabaddiGold.copy(0.7f), label = "ovbc")
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) KabaddiOrange.copy(0.08f) else Color.Transparent)
            .pointerInput(isSelected) { detectTapGestures { onTap() } }
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Text(label, fontSize = 11.sp, color = Color.White.copy(0.7f), modifier = Modifier.width(92.dp))
        Box(
            modifier = Modifier.weight(1f).height(16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(0.1f))
        ) {
            Box(
                modifier = Modifier.fillMaxHeight()
                    .fillMaxWidth(animFrac.coerceAtLeast(0.02f))
                    .clip(RoundedCornerShape(8.dp))
                    .background(barColor)
            )
        }
        Spacer(Modifier.width(8.dp))
        Text("$count", fontSize = 11.sp, color = barColor, fontWeight = FontWeight.Bold,
            modifier = Modifier.width(20.dp), textAlign = TextAlign.End)
    }
}
