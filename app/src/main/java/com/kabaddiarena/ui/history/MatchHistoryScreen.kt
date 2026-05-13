package com.kabaddiarena.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kabaddiarena.data.entities.Match
import com.kabaddiarena.ui.*
import com.kabaddiarena.ui.raider.DashboardHeader
import com.kabaddiarena.viewmodel.KabaddiViewModel

@Composable
fun MatchHistoryScreen(
    viewModel: KabaddiViewModel,
    innerPadding: PaddingValues,
    onMatchSelected: (Int) -> Unit,
    onBack: () -> Unit
) {
    val matches by viewModel.allMatches.collectAsState(initial = emptyList())

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(KabaddiDark, KabaddiDarkSurface)))
            .padding(bottom = innerPadding.calculateBottomPadding())
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            DashboardHeader("📋 MATCH HISTORY", onBack)

            if (matches.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🤼", fontSize = 64.sp)
                        Spacer(Modifier.height(16.dp))
                        Text("No matches recorded yet", fontSize = 18.sp, color = Color.White.copy(0.6f))
                        Text("Start a new match to see history", fontSize = 14.sp, color = Color.White.copy(0.4f))
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            "${matches.size} Match${if (matches.size != 1) "es" else ""} Recorded",
                            fontSize = 14.sp,
                            color = Color.White.copy(0.6f),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    items(matches) { match ->
                        MatchHistoryCard(match = match, onSelect = { onMatchSelected(match.id) }, onDelete = { viewModel.deleteMatch(match.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun MatchHistoryCard(match: Match, onSelect: () -> Unit, onDelete: () -> Unit) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = KabaddiCard),
        onClick = onSelect
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(48.dp).background(KabaddiOrange, shape = RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Text("🤼", fontSize = 22.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("vs ${match.opponentTeam}", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                Text(match.playerName, color = KabaddiGold, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("📅 ${match.matchDate}", color = Color.White.copy(0.5f), fontSize = 11.sp)
                    Text("⏰ ${match.matchTime}", color = Color.White.copy(0.5f), fontSize = 11.sp)
                }
                if (match.matchLocation.isNotBlank()) {
                    Text("📍 ${match.matchLocation}", color = Color.White.copy(0.5f), fontSize = 11.sp)
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onSelect) { Icon(Icons.Default.Analytics, contentDescription = "View", tint = KabaddiOrange) }
                IconButton(onClick = { showDeleteDialog = true }) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = KabaddiRed) }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Match", color = KabaddiOrange) },
            text = { Text("Delete match vs ${match.opponentTeam}? This cannot be undone.", color = Color.White) },
            confirmButton = { TextButton(onClick = { onDelete(); showDeleteDialog = false }) { Text("Delete", color = KabaddiRed, fontWeight = FontWeight.Bold) } },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel", color = Color.White) } },
            containerColor = KabaddiDarkSurface
        )
    }
}
