package com.kabaddiarena.ui.raider

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kabaddiarena.ui.*
import com.kabaddiarena.viewmodel.KabaddiViewModel

@Composable
fun RaiderDashboardScreen(
    matchId: Int,
    viewModel: KabaddiViewModel,
    innerPadding: PaddingValues,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    val stats by viewModel.currentStats.collectAsState()

    LaunchedEffect(matchId) { viewModel.loadStats(matchId) }

    val raidSuccessRate = if ((stats?.totalRaids ?: 0) > 0)
        (stats!!.successfulRaids.toFloat() / stats!!.totalRaids * 100).toInt() else 0
    val raidFailRate = if ((stats?.totalRaids ?: 0) > 0)
        (stats!!.failedRaids.toFloat() / stats!!.totalRaids * 100).toInt() else 0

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
            DashboardHeader("⚡ RAIDER DASHBOARD", onBack)

            Column(modifier = Modifier.padding(16.dp)) {
                // Main stats row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(modifier = Modifier.weight(1f), title = "Total Raids", value = "${stats?.totalRaids ?: 0}", color = KabaddiGold, icon = "🏃")
                    StatCard(modifier = Modifier.weight(1f), title = "Raid Points", value = "${stats?.raidPoints ?: 0}", color = KabaddiOrange, icon = "🎯")
                }
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(modifier = Modifier.weight(1f), title = "Successful", value = "${stats?.successfulRaids ?: 0}", color = KabaddiGreen, icon = "✅")
                    StatCard(modifier = Modifier.weight(1f), title = "Failed Raids", value = "${stats?.failedRaids ?: 0}", color = KabaddiRed, icon = "❌")
                }
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(modifier = Modifier.weight(1f), title = "Empty Raids", value = "${stats?.emptyRaids ?: 0}", color = Color.Gray, icon = "⬜")
                    StatCard(modifier = Modifier.weight(1f), title = "Super Raids", value = "${stats?.superRaids ?: 0}", color = Color(0xFFAA00FF), icon = "⚡")
                }
                Spacer(Modifier.height(12.dp))
                StatCard(modifier = Modifier.fillMaxWidth(), title = "Bonus Points", value = "${stats?.bonusPoints ?: 0}", color = KabaddiGold, icon = "🌟")

                Spacer(Modifier.height(16.dp))

                // Percentage cards
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Performance Rates", fontWeight = FontWeight.Bold, color = KabaddiGold, fontSize = 16.sp)
                        Spacer(Modifier.height(12.dp))
                        PercentageBar("Raid Success Rate", raidSuccessRate, KabaddiGreen)
                        Spacer(Modifier.height(8.dp))
                        PercentageBar("Raid Failed Rate", raidFailRate, KabaddiRed)
                    }
                }

                Spacer(Modifier.height(24.dp))
                NavigationButtons(onBack = onBack, onNext = onNext, nextLabel = "Defender Stats →")
            }
        }
    }
}

@Composable
fun DashboardHeader(title: String, onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(KabaddiOrange, KabaddiDarkOrange)))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
fun StatCard(modifier: Modifier = Modifier, title: String, value: String, color: Color, icon: String) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = KabaddiCard)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, fontSize = 24.sp)
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Text(title, fontSize = 11.sp, color = Color.White.copy(0.7f))
        }
    }
}

@Composable
fun PercentageBar(label: String, percent: Int, color: Color) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 13.sp, color = Color.White.copy(0.8f))
            Text("$percent%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(Color.White.copy(0.1f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(percent / 100f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
fun NavigationButtons(onBack: () -> Unit, onNext: () -> Unit, nextLabel: String = "Next →") {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.weight(1f).height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = KabaddiOrange)
        ) { Text("← Back") }
        Button(
            onClick = onNext,
            modifier = Modifier.weight(1f).height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = KabaddiOrange),
            shape = RoundedCornerShape(12.dp)
        ) { Text(nextLabel, fontWeight = FontWeight.Bold) }
    }
}
