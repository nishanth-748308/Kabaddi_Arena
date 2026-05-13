package com.kabaddiarena.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kabaddiarena.ui.*

@Composable
fun HomeScreen(
    innerPadding: PaddingValues,
    onStartMatch: () -> Unit,
    onViewHistory: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(KabaddiDark, KabaddiDarkSurface)))
            .padding(bottom = innerPadding.calculateBottomPadding())
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(48.dp))

            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = KabaddiOrange,
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text("KabaddiArena", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Track. Analyze. Dominate.", fontSize = 14.sp, color = KabaddiGold)

            Spacer(Modifier.height(48.dp))

            HomeActionCard(
                icon = Icons.Filled.PlayCircle,
                title = "Start Match",
                subtitle = "Record a new kabaddi match",
                onClick = onStartMatch
            )
            Spacer(Modifier.height(16.dp))
            HomeActionCard(
                icon = Icons.Filled.History,
                title = "Match History",
                subtitle = "Review past performances",
                onClick = onViewHistory
            )
        }
    }
}

@Composable
private fun HomeActionCard(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = KabaddiCard)
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = KabaddiOrange, modifier = Modifier.size(36.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                Text(subtitle, color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
            }
        }
    }
}
