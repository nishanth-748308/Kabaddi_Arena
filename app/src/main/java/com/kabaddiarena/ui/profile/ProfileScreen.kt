package com.kabaddiarena.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
fun ProfileScreen(
    viewModel: KabaddiViewModel,
    innerPadding: PaddingValues,
    onLogout: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()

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

            Box(
                modifier = Modifier.size(96.dp).clip(CircleShape).background(KabaddiCard),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = KabaddiOrange, modifier = Modifier.size(56.dp))
            }

            Spacer(Modifier.height(16.dp))

            Text(currentUser?.name ?: "Player", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(currentUser?.email ?: "", fontSize = 14.sp, color = Color.White.copy(alpha = 0.5f))

            Spacer(Modifier.height(40.dp))

            currentUser?.role?.let { role ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = KabaddiCard)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Role", color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
                        Spacer(Modifier.weight(1f))
                        Text(role.replaceFirstChar { it.uppercase() }, color = KabaddiGold, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KabaddiRed)
            ) {
                Text("Log Out", fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
