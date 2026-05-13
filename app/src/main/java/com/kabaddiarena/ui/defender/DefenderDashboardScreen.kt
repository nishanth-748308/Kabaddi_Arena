package com.kabaddiarena.ui.defender

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kabaddiarena.ui.*
import com.kabaddiarena.ui.raider.*
import com.kabaddiarena.viewmodel.KabaddiViewModel

@Composable
fun DefenderDashboardScreen(
    matchId: Int,
    viewModel: KabaddiViewModel,
    innerPadding: PaddingValues,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    val stats by viewModel.currentStats.collectAsState()

    LaunchedEffect(matchId) { viewModel.loadStats(matchId) }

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
            DashboardHeader("🛡️ DEFENDER DASHBOARD", onBack)

            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(modifier = Modifier.weight(1f), title = "Total Tackles", value = "${stats?.totalTackles ?: 0}", color = KabaddiGold, icon = "🤼")
                    StatCard(modifier = Modifier.weight(1f), title = "Tackle Points", value = "${stats?.tacklePoints ?: 0}", color = KabaddiOrange, icon = "🎯")
                }
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(modifier = Modifier.weight(1f), title = "Successful", value = "${stats?.successfulTackles ?: 0}", color = KabaddiGreen, icon = "✅")
                    StatCard(modifier = Modifier.weight(1f), title = "Failed", value = "${stats?.failedTackles ?: 0}", color = KabaddiRed, icon = "❌")
                }
                Spacer(Modifier.height(12.dp))
                StatCard(modifier = Modifier.fillMaxWidth(), title = "Super Tackles", value = "${stats?.superTackles ?: 0}", color = Color(0xFFAA00FF), icon = "⚡")

                Spacer(Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Tackle Performance", fontWeight = FontWeight.Bold, color = KabaddiGold, fontSize = 16.sp)
                        Spacer(Modifier.height(12.dp))
                        PercentageBar("Tackle Success Rate", tackleSuccessRate, KabaddiGreen)
                        Spacer(Modifier.height(8.dp))
                        PercentageBar("Failed Tackle Rate",
                            if ((stats?.totalTackles ?: 0) > 0) (stats!!.failedTackles.toFloat() / stats!!.totalTackles * 100).toInt() else 0,
                            KabaddiRed
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
                NavigationButtons(onBack = onBack, onNext = onNext, nextLabel = "Court Layout →")
            }
        }
    }
}
