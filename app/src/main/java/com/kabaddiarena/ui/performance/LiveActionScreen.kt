package com.kabaddiarena.ui.performance

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kabaddiarena.ui.*
import com.kabaddiarena.ui.court.KabaddiCourtSelection
import com.kabaddiarena.ui.raider.DashboardHeader
import com.kabaddiarena.ui.raider.NavigationButtons
import com.kabaddiarena.viewmodel.KabaddiViewModel

// ─── Pending-action state ─────────────────────────────────────────────────────

/**
 * A raid action the user staged (tapped the button) but has not yet
 * placed on the court. Cleared once the court tap commits it.
 */
private data class PendingRaidAction(val label: String, val action: String)

// ─── Screen ───────────────────────────────────────────────────────────────────

@Composable
fun LiveActionScreen(
    matchId: Int,
    viewModel: KabaddiViewModel,
    innerPadding: PaddingValues,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    val stats        by viewModel.currentStats.collectAsState()
    val heatmapPoints by viewModel.heatmapPoints.collectAsState()

    // -1f sentinel = no tap placed yet this session.
    var tapX by remember { mutableFloatStateOf(-1f) }
    var tapY by remember { mutableFloatStateOf(-1f) }

    var pendingAction   by remember { mutableStateOf<PendingRaidAction?>(null) }
    var lastActionLabel by remember { mutableStateOf("") }

    LaunchedEffect(matchId) { viewModel.loadStats(matchId) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(KabaddiDark, KabaddiDarkSurface)))
            .padding(bottom = innerPadding.calculateBottomPadding())
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            DashboardHeader("⚡ LIVE ACTION", onBack)

            Column(modifier = Modifier.padding(16.dp)) {

                // ── Live score bar ────────────────────────────────────────
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ScorePill("Raid Pts",   "${stats?.raidPoints   ?: 0}", KabaddiOrange)
                        ScorePill("Tackle Pts", "${stats?.tacklePoints ?: 0}", KabaddiGold)
                        ScorePill(
                            "Total",
                            "${(stats?.raidPoints ?: 0) + (stats?.tacklePoints ?: 0)}",
                            KabaddiGreen
                        )
                    }
                }

                // ── Last-action banner ────────────────────────────────────
                if (lastActionLabel.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = KabaddiOrange.copy(alpha = 0.2f)
                        )
                    ) {
                        Text(
                            "Last: $lastActionLabel",
                            modifier = Modifier.padding(12.dp),
                            color = KabaddiGold,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                }

                // ── Court tap surface ─────────────────────────────────────
                Spacer(Modifier.height(16.dp))

                val instructionText = pendingAction
                    ?.let { "👇 Tap the court to place  \"${it.label}\"" }
                    ?: "Court — tap after selecting a raid action"

                Text(
                    text = instructionText,
                    fontSize = 12.sp,
                    color = if (pendingAction != null) KabaddiOrange else Color.White.copy(0.4f),
                    fontWeight = if (pendingAction != null) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))

                // KabaddiCourtSelection owns ALL coordinate capture logic.
                KabaddiCourtSelection(
                    pendingLabel  = pendingAction?.label,
                    confirmedTapX = tapX,
                    confirmedTapY = tapY,
                    heatmapPoints = heatmapPoints,
                    onSelection   = { nx, ny ->
                        tapX = nx
                        tapY = ny
                        pendingAction?.let { pa ->
                            viewModel.recordRaidAction(matchId, pa.action, nx, ny)
                            lastActionLabel = pa.label
                            pendingAction = null
                        }
                    }
                )

                // ── Raid actions ──────────────────────────────────────────
                Spacer(Modifier.height(16.dp))
                Text(
                    "⚡ RAID ACTIONS",
                    fontWeight = FontWeight.ExtraBold,
                    color = KabaddiOrange,
                    fontSize = 15.sp,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Tap an action → then tap the court to place it",
                    fontSize = 11.sp,
                    color = Color.White.copy(0.45f)
                )
                Spacer(Modifier.height(10.dp))

                val raidActions = listOf(
                    Triple("🏃 EMPTY RAID",  "EMPTY_RAID",  Color.Gray),
                    Triple("👆 TOUCH POINT", "TOUCH_POINT", KabaddiGreen),
                    Triple("🌟 BONUS POINT", "BONUS_POINT", KabaddiGold),
                    Triple("⚡ SUPER RAID",  "SUPER_RAID",  Color(0xFFAA00FF)),
                    Triple("❌ FAILED RAID", "FAILED_RAID", KabaddiRed)
                )

                raidActions.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { (label, action, color) ->
                            val isPending = pendingAction?.action == action
                            ActionButton(
                                modifier = Modifier.weight(1f),
                                label = label,
                                color = color,
                                isPending = isPending
                            ) {
                                pendingAction = if (isPending) null
                                else PendingRaidAction(label, action)
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                }

                // ── Tackle actions ────────────────────────────────────────
                Spacer(Modifier.height(8.dp))
                Text(
                    "🛡️ TACKLE ACTIONS",
                    fontWeight = FontWeight.ExtraBold,
                    color = KabaddiGold,
                    fontSize = 15.sp,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Recorded immediately — no court tap needed",
                    fontSize = 11.sp,
                    color = Color.White.copy(0.45f)
                )
                Spacer(Modifier.height(10.dp))

                val tackleActions = listOf(
                    Triple("✅ SUCCESSFUL TACKLE", "SUCCESSFUL_TACKLE", KabaddiGreen),
                    Triple("❌ FAILED TACKLE",     "FAILED_TACKLE",     KabaddiRed),
                    Triple("⚡ SUPER TACKLE",      "SUPER_TACKLE",      Color(0xFFAA00FF))
                )

                tackleActions.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { (label, action, color) ->
                            ActionButton(
                                modifier = Modifier.weight(1f),
                                label = label,
                                color = color,
                                isPending = false
                            ) {
                                pendingAction = null
                                viewModel.recordTackleAction(matchId, action)
                                lastActionLabel = label
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                }

                Spacer(Modifier.height(16.dp))
                NavigationButtons(onBack = onBack, onNext = onNext, nextLabel = "Performance Card →")
            }
        }
    }
}

// ─── Shared composables ───────────────────────────────────────────────────────

@Composable
fun ActionButton(
    modifier: Modifier,
    label: String,
    color: Color,
    isPending: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (isPending) color else color.copy(alpha = 0.85f),
        animationSpec = tween(200),
        label = "btn_bg"
    )
    Button(
        onClick = onClick,
        modifier = modifier.height(54.dp),
        colors = ButtonDefaults.buttonColors(containerColor = bgColor),
        shape = RoundedCornerShape(12.dp),
        border = if (isPending) BorderStroke(2.dp, Color.White) else null
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
fun ScorePill(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(label, fontSize = 11.sp, color = Color.White.copy(0.6f))
    }
}
