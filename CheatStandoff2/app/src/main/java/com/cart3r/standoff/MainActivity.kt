package com.cart3r.standoff

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

private val Bg = Color(0xFF090909)
private val Panel = Color(0xFF191111)
private val Red = Color(0xFFFF3434)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Red, background = Bg, surface = Panel,
                    onPrimary = Color.White, onBackground = Color.White,
                    onSurface = Color.White
                )
            ) {
                var overlayAllowed by remember { mutableStateOf(Settings.canDrawOverlays(this)) }
                Surface(Modifier.fillMaxSize(), color = Bg) {
                    Column(
                        Modifier.fillMaxSize().padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("CART3R PANEL", color = Red, fontSize = 26.sp, fontWeight = FontWeight.Black)
                        Text("STANDOFF 2 COMPANION", color = Color.LightGray, fontSize = 12.sp)
                        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Floating companion panel", fontWeight = FontWeight.Bold)
                                Text(
                                    "A movable overlay for practice tools and personal presets. " +
                                        "It does not interact with or automate the game.",
                                    color = Color.LightGray
                                )
                                Text(
                                    if (overlayAllowed) "Overlay permission: granted" else "Overlay permission: required",
                                    color = if (overlayAllowed) Color(0xFF69D58A) else Red
                                )
                                Button(
                                    onClick = {
                                        if (!Settings.canDrawOverlays(this@MainActivity)) {
                                            val intent = Intent(
                                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                                Uri.parse("package:$packageName")
                                            )
                                            startActivity(intent)
                                        } else {
                                            overlayAllowed = true
                                            ContextCompat.startForegroundService(
                                                this@MainActivity,
                                                Intent(this@MainActivity, FloatingPanelService::class.java)
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(if (overlayAllowed) "SHOW FLOATING PANEL" else "GRANT OVERLAY ACCESS") }
                                OutlinedButton(
                                    onClick = {
                                        stopService(Intent(this@MainActivity, FloatingPanelService::class.java))
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("STOP FLOATING PANEL") }
                            }
                        }
                        Text("TOOLS", color = Red, fontWeight = FontWeight.Bold)
                        ToolRow("Aim practice", "Standalone reaction and tracking practice")
                        ToolRow("Crosshair studio", "Preview and customize a visual reticle")
                        ToolRow("Sensitivity notes", "Save personal sensitivity values")
                        ToolRow("Loadout notes", "Keep weapon and equipment presets")
                        Spacer(Modifier.weight(1f))
                        Text(
                            "Companion app only. No aimbot, auto-fire, game memory access, " +
                                "or gameplay automation.",
                            color = Color.Gray, fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Permission state is refreshed when the activity is reopened.
    }
}

@Composable
private fun ToolRow(title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Color.Gray, fontSize = 12.sp)
        }
    }
}
