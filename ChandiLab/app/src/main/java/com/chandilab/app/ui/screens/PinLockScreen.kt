package com.chandilab.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chandilab.app.ui.components.AuroraMeshOverlay
import com.chandilab.app.ui.components.ClayCircleKey
import com.chandilab.app.ui.components.ClayIconBox
import com.chandilab.app.ui.components.clayCircleSurface
import com.chandilab.app.ui.components.clayDarken
import com.chandilab.app.ui.components.clayLighten
import com.chandilab.app.ui.components.rememberLabAudio
import com.chandilab.app.ui.components.rememberLabHaptics
import com.chandilab.app.ui.components.specularSweep
import com.chandilab.app.ui.theme.LocalAssayPalette

@Composable
fun PinLockScreen(labName: String, onVerifyPin: (String) -> Boolean, onUnlocked: () -> Unit) {
    var entered by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    val p = LocalAssayPalette.current
    val haptics = rememberLabHaptics()
    val audio = rememberLabAudio()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AuroraMeshOverlay(
            primaryGlow = if (error) Color(0xFFDC3545) else Color(0xFF1D84FF),
            secondaryGlow = if (error) Color(0xFFF97316) else Color(0xFF6366F1),
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ClayIconBox(
                icon = Icons.Default.Lock,
                color = if (error) Color(0xFFDC3545) else Color(0xFF1572F5),
                size = 76.dp,
                cornerRadius = 24.dp,
                iconSize = 36.dp,
                elevation = 14.dp,
                modifier = Modifier.specularSweep(alpha = 0.22f, periodMs = 4400)
            )
            Spacer(Modifier.height(16.dp))
            Text(labName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Enter 4-digit PIN", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            repeat(4) { i ->
                val dotColor = when {
                    error -> Color(0xFFDC3545)
                    i < entered.length -> Color(0xFF1572F5)
                    else -> p.wellTop
                }
                val isLit = error || i < entered.length
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clayCircleSurface(
                            topColor = if (isLit) dotColor.clayLighten(0.32f) else p.wellBottom,
                            bottomColor = if (isLit) dotColor.clayDarken(0.24f) else p.wellTop,
                            highlightColor = if (isLit) Color.White.copy(alpha = 0.65f) else p.cardHighlight,
                            bevelBottomColor = if (isLit) dotColor.clayDarken(0.45f) else p.cardBevelBottom,
                            elevation = if (isLit) 6.dp else 2.dp,
                            shadowAmbient = if (isLit) dotColor.copy(alpha = 0.35f) else p.shadowAmbient,
                            shadowSpot = if (isLit) dotColor.copy(alpha = 0.50f) else p.shadowSpot,
                            rimWidth = 1.dp
                        )
                )
            }
        }
        if (error) {
            Spacer(Modifier.height(12.dp))
            Text("Incorrect PIN. Try again.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(30.dp))
        listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("", "0", "DEL")
        ).forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                modifier = Modifier.height(84.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                row.forEach { key ->
                    if (key.isEmpty()) {
                        Spacer(Modifier.size(68.dp))
                    } else {
                        ClayCircleKey(
                            onClick = {
                                error = false
                                if (key == "DEL") {
                                    haptics.tick()
                                    audio.click()
                                    if (entered.isNotEmpty()) entered = entered.dropLast(1)
                                } else if (entered.length < 4) {
                                    haptics.tick()
                                    audio.click()
                                    entered += key
                                    if (entered.length == 4) {
                                        if (onVerifyPin(entered)) {
                                            haptics.confirm()
                                            onUnlocked()
                                        } else {
                                            haptics.warning()
                                            error = true
                                            entered = ""
                                        }
                                    }
                                }
                            },
                            size = 68.dp,
                            tint = if (key == "DEL") p.surfaceElevated.copy(alpha = 0.9f) else null
                        ) {
                            if (key == "DEL") {
                                Icon(
                                    Icons.AutoMirrored.Filled.Backspace,
                                    contentDescription = "Backspace",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            } else {
                                Text(
                                    key,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
        }
    }
}
