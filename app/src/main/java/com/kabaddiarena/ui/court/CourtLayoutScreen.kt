package com.kabaddiarena.ui.court

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.unit.*
import com.kabaddiarena.ui.*
import com.kabaddiarena.ui.raider.DashboardHeader
import com.kabaddiarena.ui.raider.NavigationButtons
import com.kabaddiarena.viewmodel.KabaddiViewModel

// ─── Data models ─────────────────────────────────────────────────────────────

data class PlayerMarker(
    val id: Int,
    val label: String,
    val role: String,   // "raider" | "defender"
    var x: Float,       // 0..1 normalised
    var y: Float        // 0..1 normalised
)

private val FORMATIONS = mapOf(
    "Standard (3-3)" to listOf(
        PlayerMarker(1, "R1", "raider",   0.25f, 0.30f),
        PlayerMarker(2, "R2", "raider",   0.50f, 0.20f),
        PlayerMarker(3, "R3", "raider",   0.75f, 0.30f),
        PlayerMarker(4, "D1", "defender", 0.20f, 0.72f),
        PlayerMarker(5, "D2", "defender", 0.50f, 0.80f),
        PlayerMarker(6, "D3", "defender", 0.80f, 0.72f)
    ),
    "Attack (4-2)" to listOf(
        PlayerMarker(1, "R1", "raider",   0.20f, 0.25f),
        PlayerMarker(2, "R2", "raider",   0.40f, 0.18f),
        PlayerMarker(3, "R3", "raider",   0.60f, 0.18f),
        PlayerMarker(4, "R4", "raider",   0.80f, 0.25f),
        PlayerMarker(5, "D1", "defender", 0.35f, 0.78f),
        PlayerMarker(6, "D2", "defender", 0.65f, 0.78f)
    ),
    "Defensive (2-4)" to listOf(
        PlayerMarker(1, "R1", "raider",   0.35f, 0.20f),
        PlayerMarker(2, "R2", "raider",   0.65f, 0.20f),
        PlayerMarker(3, "D1", "defender", 0.15f, 0.75f),
        PlayerMarker(4, "D2", "defender", 0.38f, 0.82f),
        PlayerMarker(5, "D3", "defender", 0.62f, 0.82f),
        PlayerMarker(6, "D4", "defender", 0.85f, 0.75f)
    )
)

// ─── Screen ───────────────────────────────────────────────────────────────────

@Composable
fun CourtLayoutScreen(
    matchId: Int,
    viewModel: KabaddiViewModel,
    innerPadding: PaddingValues,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    val heatmapPoints by viewModel.heatmapPoints.collectAsState()
    LaunchedEffect(matchId) { viewModel.loadStats(matchId) }

    var players by remember {
        mutableStateOf(FORMATIONS["Standard (3-3)"]!!.map { it.copy() })
    }
    var selectedFormation by remember { mutableStateOf("Standard (3-3)") }
    var showFormationMenu by remember { mutableStateOf(false) }
    var draggedPlayerId by remember { mutableIntStateOf(-1) }
    var selectedPlayerId by remember { mutableIntStateOf(-1) }
    var showHeatmap by remember { mutableStateOf(true) }
    var showZoneLabels by remember { mutableStateOf(true) }

    var canvasWidthPx by remember { mutableFloatStateOf(1f) }
    var canvasHeightPx by remember { mutableFloatStateOf(1f) }

    // Pulse for selected player
    val pulseAnim = rememberInfiniteTransition(label = "pulse")
    val pulseRadius by pulseAnim.animateFloat(
        initialValue = 24f, targetValue = 36f,
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulseR"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(KabaddiDark, KabaddiDarkSurface)))
            .padding(bottom = innerPadding.calculateBottomPadding())
    ) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            DashboardHeader("🏟️ COURT LAYOUT", onBack)

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {

                // Title + formation picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Interactive Court", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = KabaddiOrange)
                        Text("Drag players  •  Tap to select", fontSize = 12.sp, color = Color.White.copy(0.5f))
                    }
                    Box {
                        OutlinedButton(
                            onClick = { showFormationMenu = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = KabaddiGold),
                            border = androidx.compose.foundation.BorderStroke(1.dp, KabaddiGold),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.GridOn, null, Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(selectedFormation, fontSize = 11.sp)
                        }
                        DropdownMenu(
                            expanded = showFormationMenu,
                            onDismissRequest = { showFormationMenu = false },
                            modifier = Modifier.background(KabaddiCard)
                        ) {
                            FORMATIONS.keys.forEach { name ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            name,
                                            color = if (name == selectedFormation) KabaddiOrange else Color.White
                                        )
                                    },
                                    onClick = {
                                        selectedFormation = name
                                        players = FORMATIONS[name]!!.map { it.copy() }
                                        selectedPlayerId = -1
                                        showFormationMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Toggle chips
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CourtToggleChip("🔥 Heatmap", showHeatmap, KabaddiOrange) { showHeatmap = it }
                    CourtToggleChip("🏷 Zone Labels", showZoneLabels, KabaddiGold) { showZoneLabels = it }
                }

                Spacer(Modifier.height(10.dp))

                // ── Court canvas ──────────────────────────────────────────
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                ) {
                    Box(Modifier.padding(10.dp)) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(10f / 13f)
                                .onGloballyPositioned { coords ->
                                    canvasWidthPx  = coords.size.width.toFloat().coerceAtLeast(1f)
                                    canvasHeightPx = coords.size.height.toFloat().coerceAtLeast(1f)
                                }
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            val nx = offset.x / canvasWidthPx
                                            val ny = offset.y / canvasHeightPx
                                            draggedPlayerId = players
                                                .minByOrNull { p ->
                                                    val dx = p.x - nx; val dy = p.y - ny
                                                    dx * dx + dy * dy
                                                }
                                                ?.takeIf { p ->
                                                    val dx = p.x - nx; val dy = p.y - ny
                                                    (dx * dx + dy * dy) < 0.007f  // ~8% radius
                                                }?.id ?: -1
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            if (draggedPlayerId != -1) {
                                                val nx = (change.position.x / canvasWidthPx).coerceIn(0.03f, 0.97f)
                                                val ny = (change.position.y / canvasHeightPx).coerceIn(0.03f, 0.97f)
                                                players = players.map { p ->
                                                    if (p.id == draggedPlayerId) p.copy(x = nx, y = ny) else p
                                                }
                                            }
                                        },
                                        onDragEnd = { draggedPlayerId = -1 }
                                    )
                                }
                                .pointerInput(Unit) {
                                    detectTapGestures { offset ->
                                        val nx = offset.x / canvasWidthPx
                                        val ny = offset.y / canvasHeightPx
                                        val tapped = players.minByOrNull { p ->
                                            val dx = p.x - nx; val dy = p.y - ny; dx * dx + dy * dy
                                        }?.takeIf { p ->
                                            val dx = p.x - nx; val dy = p.y - ny
                                            (dx * dx + dy * dy) < 0.007f
                                        }
                                        selectedPlayerId = tapped?.id ?: -1
                                    }
                                }
                        ) {
                            val w = size.width; val h = size.height
                            drawCourtBg(w, h, showZoneLabels)

                            // Heatmap dots
                            if (showHeatmap) {
                                heatmapPoints.forEach { (x, y, type) ->
                                    val px = x * w; val py = y * h
                                    val (inner, outer) = when (type) {
                                        "success" -> Color(0xCC00C853) to Color(0x3300C853)
                                        "failed"  -> Color(0xCCFF1744) to Color(0x33FF1744)
                                        else      -> Color(0xCCFFB800) to Color(0x33FFB800)
                                    }
                                    drawCircle(outer, 38f, Offset(px, py))
                                    drawCircle(inner, 14f, Offset(px, py))
                                    drawCircle(Color.White.copy(0.85f), 5f, Offset(px, py))
                                }
                            }

                            // Players
                            players.forEach { player ->
                                val px = player.x * w; val py = player.y * h
                                val isSel  = player.id == selectedPlayerId
                                val isDrag = player.id == draggedPlayerId
                                val color  = if (player.role == "raider") KabaddiOrange else Color(0xFF1565C0)
                                val r = if (isDrag) 28f else if (isSel) 26f else 22f

                                if (isSel) drawCircle(color.copy(0.3f), pulseRadius, Offset(px, py))
                                drawCircle(Color.Black.copy(0.35f), r + 4f, Offset(px + 2f, py + 2f))
                                drawCircle(color, r, Offset(px, py))
                                drawCircle(Color.White, r, Offset(px, py), style = Stroke(3f))

                                drawIntoCanvas { canvas ->
                                    val paint = android.graphics.Paint().apply {
                                        this.color = android.graphics.Color.WHITE
                                        textAlign = android.graphics.Paint.Align.CENTER
                                        textSize = r * 0.72f
                                        isFakeBoldText = true
                                    }
                                    canvas.nativeCanvas.drawText(player.label, px, py + r * 0.30f, paint)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Selected player card
                val sel = players.find { it.id == selectedPlayerId }
                if (sel != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (sel.role == "raider") KabaddiOrange.copy(0.15f)
                            else Color(0xFF0D2137)
                        )
                    ) {
                        Row(
                            Modifier.padding(14.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    Modifier.size(40.dp).clip(CircleShape)
                                        .background(if (sel.role == "raider") KabaddiOrange else Color(0xFF1565C0)),
                                    contentAlignment = Alignment.Center
                                ) { Text(sel.label, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp) }
                                Column {
                                    Text(sel.label, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                                    Text(sel.role.replaceFirstChar { it.uppercase() }, color = Color.White.copy(0.6f), fontSize = 12.sp)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("X: ${"%.2f".format(sel.x)}", color = Color.White.copy(0.7f), fontSize = 11.sp)
                                Text("Y: ${"%.2f".format(sel.y)}", color = Color.White.copy(0.7f), fontSize = 11.sp)
                                Text("Drag to reposition", color = KabaddiGold, fontSize = 10.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                // Legend
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                ) {
                    Row(
                        Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        LegendDot("Raider",   KabaddiOrange)
                        LegendDot("Defender", Color(0xFF1565C0))
                        if (showHeatmap) {
                            LegendDot("Success", KabaddiGreen)
                            LegendDot("Failed",  KabaddiRed)
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
                NavigationButtons(onBack = onBack, onNext = onNext, nextLabel = "Live Action →")
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

// ─── Court background ─────────────────────────────────────────────────────────

private fun DrawScope.drawCourtBg(w: Float, h: Float, showLabels: Boolean) {
    drawRect(Color(0xFF1B5E20), size = size)
    // Stripe texture
    for (i in 0..12) {
        if (i % 2 == 0) drawRect(Color(0xFF1A5720), Offset(0f, i * h / 13f), Size(w, h / 13f))
    }
    val lw = 3f; val lc = Color.White
    drawRect(lc, size = size, style = Stroke(lw + 1f))
    // Mid (red)
    drawLine(Color(0xFFFF1744), Offset(0f, h * .5f), Offset(w, h * .5f), lw + 2f)
    // Baulk
    drawLine(lc, Offset(0f, h * .25f), Offset(w, h * .25f), lw)
    drawLine(lc, Offset(0f, h * .75f), Offset(w, h * .75f), lw)
    // Bonus (gold)
    drawLine(Color(0xFFFFD700), Offset(0f, h * .12f), Offset(w, h * .12f), lw)
    drawLine(Color(0xFFFFD700), Offset(0f, h * .88f), Offset(w, h * .88f), lw)
    // Lobby boxes
    val lbW = w * 0.09f
    drawRect(lc, Offset(0f, h*.25f), Size(lbW, h*.25f), style = Stroke(2f))
    drawRect(lc, Offset(w-lbW, h*.25f), Size(lbW, h*.25f), style = Stroke(2f))
    drawRect(lc, Offset(0f, h*.50f), Size(lbW, h*.25f), style = Stroke(2f))
    drawRect(lc, Offset(w-lbW, h*.50f), Size(lbW, h*.25f), style = Stroke(2f))
    // Centre circle
    drawCircle(lc.copy(.4f), h*.06f, Offset(w*.5f, h*.5f), style = Stroke(2f))
    // Corner markers
    val cs = 16f
    for (o in listOf(Offset(0f,0f), Offset(w-cs,0f), Offset(0f,h-cs), Offset(w-cs,h-cs)))
        drawRect(Color(0xFFFF6B00), o, Size(cs, cs))

    if (showLabels) {
        drawIntoCanvas { canvas ->
            val p = android.graphics.Paint().apply {
                color = android.graphics.Color.argb(160, 255, 255, 255)
                textAlign = android.graphics.Paint.Align.CENTER
                textSize = h * 0.028f
            }
            val g = android.graphics.Paint().apply {
                color = android.graphics.Color.argb(180, 255, 215, 0)
                textAlign = android.graphics.Paint.Align.CENTER
                textSize = h * 0.022f
            }
            canvas.nativeCanvas.apply {
                drawText("OPPONENT HALF", w*.5f, h*.07f, p)
                drawText("BAULK ZONE", w*.5f, h*.37f, p)
                drawText("BAULK ZONE", w*.5f, h*.63f, p)
                drawText("YOUR HALF", w*.5f, h*.93f, p)
                drawText("BONUS", w*.5f, h*.10f, g)
                drawText("BONUS", w*.5f, h*.91f, g)
            }
        }
    }
}

// ─── Shared helpers ───────────────────────────────────────────────────────────

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(12.dp).background(color, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 12.sp, color = Color.White.copy(0.8f))
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(11.dp).clip(CircleShape).background(color))
        Text(label, fontSize = 11.sp, color = Color.White.copy(0.8f))
    }
}

@Composable
private fun CourtToggleChip(label: String, checked: Boolean, activeColor: Color, onToggle: (Boolean) -> Unit) {
    val bg by animateColorAsState(if (checked) activeColor.copy(0.22f) else Color.White.copy(0.07f), label = "chip_bg")
    val bd by animateColorAsState(if (checked) activeColor else Color.White.copy(0.18f), label = "chip_bd")
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(1.dp, bd, RoundedCornerShape(20.dp))
            .pointerInput(checked) { detectTapGestures { onToggle(!checked) } }
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            label,
            fontSize = 12.sp,
            color = if (checked) activeColor else Color.White.copy(0.65f),
            fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal
        )
    }
}

/** Kept for backward-compat with HeatmapAnalysisScreen / HeatmapOverviewScreen */
fun drawKabaddiCourt(scope: DrawScope) {
    scope.drawCourtBg(scope.size.width, scope.size.height, showLabels = false)
}
