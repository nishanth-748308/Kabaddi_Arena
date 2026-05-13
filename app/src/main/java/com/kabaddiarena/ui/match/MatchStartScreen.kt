package com.kabaddiarena.ui.match

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kabaddiarena.data.entities.Match
import com.kabaddiarena.ui.*
import com.kabaddiarena.viewmodel.KabaddiViewModel

@Composable
fun MatchStartScreen(
    viewModel: KabaddiViewModel,
    innerPadding: PaddingValues,
    onMatchStarted: (Int) -> Unit,
    onNavigateToHistory: () -> Unit,
    onLogout: () -> Unit
) {
    var playerName by remember { mutableStateOf("") }
    var opponentTeam by remember { mutableStateOf("") }
    var matchDate by remember { mutableStateOf("") }
    var matchTime by remember { mutableStateOf("") }
    var matchLocation by remember { mutableStateOf("") }
    var youtubeLink by remember { mutableStateOf("") }
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    val currentUser by viewModel.currentUser.collectAsState()

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> videoUri = uri }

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
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(KabaddiOrange, KabaddiDarkOrange)))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("KABADDI-ARENA", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = androidx.compose.ui.graphics.Color.White)
                        Text("Welcome, ${currentUser?.name ?: "Player"}!", fontSize = 13.sp, color = androidx.compose.ui.graphics.Color.White.copy(0.8f))
                    }
                    Row {
                        IconButton(onClick = onNavigateToHistory) {
                            Icon(Icons.Default.History, contentDescription = "History", tint = androidx.compose.ui.graphics.Color.White)
                        }
                        IconButton(onClick = onLogout) {
                            Icon(Icons.Default.Logout, contentDescription = "Logout", tint = androidx.compose.ui.graphics.Color.White)
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(24.dp)) {
                Text("New Match", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = KabaddiOrange)
                Text("Fill in match details to begin tracking", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                Spacer(Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Player Details", fontWeight = FontWeight.SemiBold, color = KabaddiGold, fontSize = 14.sp)
                        Spacer(Modifier.height(12.dp))
                        MatchTextField(playerName, { playerName = it }, "Player Name *", Icons.Default.Person)
                        Spacer(Modifier.height(12.dp))
                        MatchTextField(opponentTeam, { opponentTeam = it }, "Opponent Team Name *", Icons.Default.Group)
                    }
                }

                Spacer(Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Match Info", fontWeight = FontWeight.SemiBold, color = KabaddiGold, fontSize = 14.sp)
                        Spacer(Modifier.height(12.dp))
                        MatchTextField(matchDate, { matchDate = it }, "Match Date (DD/MM/YYYY) *", Icons.Default.CalendarToday)
                        Spacer(Modifier.height(12.dp))
                        MatchTextField(matchTime, { matchTime = it }, "Match Time (HH:MM) *", Icons.Default.AccessTime)
                        Spacer(Modifier.height(12.dp))
                        MatchTextField(matchLocation, { matchLocation = it }, "Match Location (Optional)", Icons.Default.LocationOn)
                    }
                }

                Spacer(Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Video & Media", fontWeight = FontWeight.SemiBold, color = KabaddiGold, fontSize = 14.sp)
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { videoPickerLauncher.launch("video/*") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = KabaddiOrange)
                        ) {
                            Icon(Icons.Default.VideoLibrary, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (videoUri != null) "Video Selected ✓" else "Upload Match Video")
                        }
                        Spacer(Modifier.height(12.dp))
                        MatchTextField(youtubeLink, { youtubeLink = it }, "YouTube Link (Optional)", Icons.Default.Link)
                    }
                }

                error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = KabaddiRed, fontSize = 13.sp)
                }

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = {
                        when {
                            playerName.isBlank() -> error = "Player name is required"
                            opponentTeam.isBlank() -> error = "Opponent team is required"
                            matchDate.isBlank() -> error = "Match date is required"
                            matchTime.isBlank() -> error = "Match time is required"
                            else -> {
                                error = null
                                val match = Match(
                                    playerName = playerName,
                                    opponentTeam = opponentTeam,
                                    matchDate = matchDate,
                                    matchTime = matchTime,
                                    matchLocation = matchLocation,
                                    videoUri = videoUri?.toString() ?: "",
                                    youtubeLink = youtubeLink
                                )
                                viewModel.startMatch(match) { matchId ->
                                    onMatchStarted(matchId)
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KabaddiOrange),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("START MATCH", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun MatchTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 13.sp) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = KabaddiOrange, modifier = Modifier.size(20.dp)) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = KabaddiOrange,
            unfocusedBorderColor = KabaddiOrange.copy(0.4f),
            focusedLabelColor = KabaddiOrange,
            cursorColor = KabaddiOrange
        )
    )
}
