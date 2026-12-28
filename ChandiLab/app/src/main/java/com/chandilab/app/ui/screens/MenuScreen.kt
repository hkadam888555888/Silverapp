package com.chandilab.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chandilab.app.domain.Formatters
import com.chandilab.app.ui.components.AssayCard
import com.chandilab.app.ui.components.ClayIconBox
import com.chandilab.app.ui.components.clayDarken
import com.chandilab.app.ui.components.clayLighten
import com.chandilab.app.ui.components.claySurface
import com.chandilab.app.ui.components.maskFinancial
import com.chandilab.app.ui.components.rememberLabAudio
import com.chandilab.app.ui.components.rememberLabHaptics
import com.chandilab.app.ui.theme.LocalAssayPalette
import com.chandilab.app.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun MenuScreen(
    viewModel: MainViewModel,
    onOpenAnalytics: () -> Unit,
    onOpenRegister: () -> Unit,
    onOpenDues: () -> Unit,
    onOpenExpenses: () -> Unit,
    onOpenDaybook: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val dueGroups by viewModel.dueGroups.collectAsStateWithLifecycle()
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberLabHaptics()
    val audio = rememberLabAudio()
    val p = LocalAssayPalette.current

    val totalDues = dueGroups.sumOf { it.totalDue }
    val isBrightTheme = !settings.isDarkTheme
    val hideMoney = settings.hideFinancials
    val earconsOn = settings.earconsEnabled

    val importPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.importAllContacts(context)
        else viewModel.emitToast("Contacts permission needed to import customers")
    }

    fun triggerImportContacts() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        if (granted) viewModel.importAllContacts(context)
        else importPermLauncher.launch(Manifest.permission.READ_CONTACTS)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Menu", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    "${settings.labName}  ·  Silver ${Formatters.rupees(settings.silverRatePerGram)}/g",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Business Reports & Analytics Group
        item {
            GroupTitle("Business Reports")
            Spacer(Modifier.height(6.dp))
            AssayCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    MenuRow(
                        icon = Icons.Default.Analytics,
                        iconColor = Color(0xFF1D74F5),
                        title = "Business Analytics",
                        subtitle = "KPIs, monthly goals, purity & customer trends",
                        onClick = onOpenAnalytics
                    )
                    HorizontalDivider(color = p.dividerSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuRow(
                        icon = Icons.Default.CalendarMonth,
                        iconColor = Color(0xFFD9820B),
                        title = "Daily & Monthly Register",
                        subtitle = "Day-wise / month-wise summary, CSV & PDF",
                        onClick = onOpenRegister
                    )
                }
            }
        }

        // Cash & Accounts Group
        item {
            GroupTitle("Accounts & Cash")
            Spacer(Modifier.height(6.dp))
            AssayCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    MenuRow(
                        icon = Icons.Default.AccountBalanceWallet,
                        iconColor = Color(0xFFDC3545),
                        title = "Pending Dues",
                        subtitle = if (dueGroups.isEmpty()) "All fees collected" else "${dueGroups.size} customer(s) · ${maskFinancial(Formatters.rupees(totalDues), hideMoney)}",
                        badgeText = if (dueGroups.isNotEmpty()) "${dueGroups.size}" else null,
                        badgeColor = Color(0xFFDC3545),
                        onClick = onOpenDues
                    )
                    HorizontalDivider(color = p.dividerSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuRow(
                        icon = Icons.Default.ReceiptLong,
                        iconColor = Color(0xFFEA6B0C),
                        title = "Expenses",
                        subtitle = "Acids, consumables, rent & shop costs",
                        onClick = onOpenExpenses
                    )
                    HorizontalDivider(color = p.dividerSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuRow(
                        icon = Icons.Default.MenuBook,
                        iconColor = Color(0xFF0E9F6E),
                        title = "Daily Daybook",
                        subtitle = "Opening/closing cash check & PDF sheet",
                        onClick = onOpenDaybook
                    )
                }
            }
        }

        // Contacts, Theme & App Settings Group
        item {
            GroupTitle("Tools & Settings")
            Spacer(Modifier.height(6.dp))
            AssayCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    // Quick Bright / Dark Theme Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                scope.launch {
                                    viewModel.container.settingsStore.setDarkTheme(isBrightTheme)
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ClayIconBox(
                            icon = if (isBrightTheme) Icons.Default.WbSunny else Icons.Default.DarkMode,
                            color = if (isBrightTheme) Color(0xFFF59E0B) else Color(0xFF4F46E5),
                            size = 44.dp,
                            cornerRadius = 14.dp,
                            iconSize = 22.dp,
                            elevation = 7.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Bright Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (isBrightTheme) "On · Bright sky daylight look" else "Off · Dark charcoal look",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isBrightTheme,
                            onCheckedChange = { bright ->
                                haptics.tick()
                                audio.click()
                                scope.launch {
                                    viewModel.container.settingsStore.setDarkTheme(!bright)
                                }
                            }
                        )
                    }
                    HorizontalDivider(color = p.dividerSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                    // Discreet Counter Mode (Privacy Blur Toggle)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptics.tick()
                                audio.click()
                                scope.launch {
                                    viewModel.container.settingsStore.setHideFinancials(!hideMoney)
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ClayIconBox(
                            icon = if (hideMoney) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            color = if (hideMoney) Color(0xFF0F766E) else Color(0xFF2563EB),
                            size = 44.dp,
                            cornerRadius = 14.dp,
                            iconSize = 22.dp,
                            elevation = 7.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Discreet Counter Mode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (hideMoney) "On · Rupee totals blurred & masked" else "Off · All rupee totals visible",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = hideMoney,
                            onCheckedChange = { hidden ->
                                haptics.tick()
                                audio.click()
                                scope.launch {
                                    viewModel.container.settingsStore.setHideFinancials(hidden)
                                }
                            }
                        )
                    }
                    HorizontalDivider(color = p.dividerSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                    // Optional Subtle Sound Cues ("Earcons")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptics.tick()
                                scope.launch {
                                    viewModel.container.settingsStore.setEarconsEnabled(!earconsOn)
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ClayIconBox(
                            icon = if (earconsOn) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            color = if (earconsOn) Color(0xFF8B5CF6) else Color(0xFF64748B),
                            size = 44.dp,
                            cornerRadius = 14.dp,
                            iconSize = 22.dp,
                            elevation = 7.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Subtle Sound Cues", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (earconsOn) "On · Soft tap feedback paired with haptics" else "Off · Silent tactile mode",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = earconsOn,
                            onCheckedChange = { on ->
                                haptics.tick()
                                scope.launch {
                                    viewModel.container.settingsStore.setEarconsEnabled(on)
                                }
                            }
                        )
                    }
                    HorizontalDivider(color = p.dividerSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuRow(
                        icon = Icons.Default.Contacts,
                        iconColor = Color(0xFF0EA5E9),
                        title = "Import Phone Contacts",
                        subtitle = "Sync contacts into customers (${customers.size} saved)",
                        onClick = { triggerImportContacts() }
                    )
                    HorizontalDivider(color = p.dividerSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuRow(
                        icon = Icons.Default.Settings,
                        iconColor = Color(0xFF5B6B82),
                        title = "Settings & Lab Defaults",
                        subtitle = "Sikaa factor, kept sample grams, backup & PIN",
                        onClick = onOpenSettings
                    )
                }
            }
        }

        // Quiet Offline Caption
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ClayIconBox(
                    icon = Icons.Default.VerifiedUser,
                    color = Color(0xFF10B981),
                    size = 28.dp,
                    cornerRadius = 9.dp,
                    iconSize = 15.dp,
                    elevation = 4.dp
                )
                Text(
                    "100% offline · All shop records and certificates stay privately on this phone.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun GroupTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun MenuRow(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    badgeColor: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ClayIconBox(
            icon = icon,
            color = iconColor,
            size = 44.dp,
            cornerRadius = 14.dp,
            iconSize = 22.dp,
            elevation = 7.dp
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .claySurface(
                        cornerRadius = 12.dp,
                        topColor = badgeColor.clayLighten(0.24f),
                        bottomColor = badgeColor.clayDarken(0.22f),
                        highlightColor = Color.White.copy(alpha = 0.55f),
                        bevelBottomColor = badgeColor.clayDarken(0.45f),
                        elevation = 5.dp,
                        shadowAmbient = badgeColor.copy(alpha = 0.35f),
                        shadowSpot = badgeColor.copy(alpha = 0.45f),
                        rimWidth = 1.dp
                    )
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    badgeText,
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(6.dp))
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
