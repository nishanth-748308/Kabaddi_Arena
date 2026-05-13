package com.kabaddiarena.ui.performance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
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
import com.kabaddiarena.ui.raider.DashboardHeader
import com.kabaddiarena.ui.raider.NavigationButtons
import com.kabaddiarena.ui.raider.PercentageBar
import com.kabaddiarena.viewmodel.KabaddiViewModel

@Composable
fun PerformanceCardScreen(
    matchId: Int,
    viewModel: KabaddiViewModel,
    innerPadding: PaddingValues,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    val stats by viewModel.currentStats.collectAsState()
    val aiSummary by viewModel.aiSummary.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(matchId) {
        viewModel.loadStats(matchId)
        viewModel.generateAISummary(matchId)
    }

    val totalPoints = (stats?.raidPoints ?: 0) + (stats?.tacklePoints ?: 0)
    val raidSuccessRate = if ((stats?.totalRaids ?: 0) > 0)
        (stats!!.successfulRaids.toFloat() / stats!!.totalRaids * 100).toInt() else 0
    val tackleSuccessRate = if ((stats?.totalTackles ?: 0) > 0)
        (stats!!.successfulTackles.toFloat() / stats!!.totalTackles * 100).toInt() else 0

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
            DashboardHeader("📊 PERFORMANCE CARD", onBack)

            Column(modifier = Modifier.padding(16.dp)) {
                // Hero performance card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(KabaddiOrange, KabaddiDarkOrange, Color(0xFF8B0000))))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🏆", fontSize = 48.sp)
                            Text("MATCH PERFORMANCE", fontSize = 14.sp, color = Color.White.copy(0.8f), letterSpacing = 3.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("$totalPoints", fontSize = 64.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text("TOTAL POINTS", fontSize = 12.sp, color = Color.White.copy(0.7f), letterSpacing = 2.sp)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Stats breakdown
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Performance Summary", fontWeight = FontWeight.Bold, color = KabaddiGold, fontSize = 16.sp)
                        Spacer(Modifier.height(12.dp))
                        PerformanceRow("Raid Points", "${stats?.raidPoints ?: 0}", KabaddiOrange)
                        PerformanceRow("Tackle Points", "${stats?.tacklePoints ?: 0}", KabaddiGold)
                        PerformanceRow("Super Raids", "${stats?.superRaids ?: 0}", Color(0xFFAA00FF))
                        PerformanceRow("Super Tackles", "${stats?.superTackles ?: 0}", Color(0xFF00BCD4))
                        PerformanceRow("Bonus Points", "${stats?.bonusPoints ?: 0}", KabaddiGold)
                        Spacer(Modifier.height(8.dp))
                        PercentageBar("Raid Success Rate", raidSuccessRate, KabaddiGreen)
                        Spacer(Modifier.height(8.dp))
                        PercentageBar("Tackle Success Rate", tackleSuccessRate, Color(0xFF00BCD4))
                    }
                }

                Spacer(Modifier.height(16.dp))

                // AI Summary Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = KabaddiGold, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("AI Performance Analysis", fontWeight = FontWeight.Bold, color = KabaddiGold, fontSize = 16.sp)
                        }
                        Spacer(Modifier.height(12.dp))
                        if (isLoading) {
                            CircularProgressIndicator(color = KabaddiOrange, modifier = Modifier.align(Alignment.CenterHorizontally))
                        } else {
                            Text(
                                aiSummary,
                                color = Color.White.copy(0.85f),
                                fontSize = 14.sp,
                                lineHeight = 22.sp,
                                textAlign = TextAlign.Justify
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
                NavigationButtons(onBack = onBack, onNext = onNext, nextLabel = "Heatmap →")
            }
        }
    }
}

@Composable
fun PerformanceRow(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.White.copy(0.7f), fontSize = 14.sp)
        Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}
