package com.chandilab.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chandilab.app.ui.theme.LocalAssayPalette

@Composable
fun PinLockScreen(labName: String, onVerifyPin: (String) -> Boolean, onUnlocked: () -> Unit) {
    var entered by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    val p = LocalAssayPalette.current

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Lock, null, tint = p.gold, modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(12.dp))
        Text(labName, style = MaterialTheme.typography.headlineMedium)
        Text("Enter 4-digit PIN", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(4) { i ->
                Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(if (error) MaterialTheme.colorScheme.error else if (i < entered.length) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant))
            }
        }
        if (error) { Spacer(Modifier.height(10.dp)); Text("Incorrect PIN. Try again.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelLarge) }
        Spacer(Modifier.height(28.dp))
        listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("", "0", "DEL")).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.height(78.dp), verticalAlignment = Alignment.CenterVertically) {
                row.forEach { key ->
                    if (key.isEmpty()) Spacer(Modifier.size(64.dp))
                    else Box(
                        modifier = Modifier.size(64.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant).clickable {
                            error = false
                            if (key == "DEL") { if (entered.isNotEmpty()) entered = entered.dropLast(1) }
                            else if (entered.length < 4) {
                                entered += key
                                if (entered.length == 4) { if (onVerifyPin(entered)) onUnlocked() else { error = true; entered = "" } }
                            }
                        },
                        contentAlignment = Alignment.Center
                    ) {
                        if (key == "DEL") Icon(Icons.AutoMirrored.Filled.Backspace, "Backspace")
                        else Text(key, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
