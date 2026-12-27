package com.chandilab.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chandilab.app.domain.Formatters
import com.chandilab.app.ui.components.AssayCard
import com.chandilab.app.ui.theme.LocalAssayPalette
import com.chandilab.app.ui.viewmodel.MainViewModel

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
    val p = LocalAssayPalette.current

    val totalDues = dueGroups.sumOf { it.totalDue }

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
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Menu", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    "${settings.labName}  •  Silver ${Formatters.rupees(settings.silverRatePerGram)}/g",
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
                        iconTint = MaterialTheme.colorScheme.primary,
                        title = "Business Analytics",
                        subtitle = "KPIs, monthly goals, purity & customer trends",
                        onClick = onOpenAnalytics
                    )
                    HorizontalDivider(color = p.dividerSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuRow(
                        icon = Icons.Default.CalendarMonth,
                        iconTint = p.gold,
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
                        iconTint = p.purityRed,
                        title = "Pending Dues",
                        subtitle = if (dueGroups.isEmpty()) "All fees collected" else "${dueGroups.size} customer(s) • ${Formatters.rupees(totalDues)}",
                        badgeText = if (dueGroups.isNotEmpty()) "${dueGroups.size}" else null,
                        badgeColor = p.purityRed,
                        onClick = onOpenDues
                    )
                    HorizontalDivider(color = p.dividerSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuRow(
                        icon = Icons.Default.ReceiptLong,
                        iconTint = p.purityAmber,
                        title = "Expenses",
                        subtitle = "Acids, consumables, rent & shop costs",
                        onClick = onOpenExpenses
                    )
                    HorizontalDivider(color = p.dividerSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuRow(
                        icon = Icons.Default.MenuBook,
                        iconTint = p.purityGreen,
                        title = "Daily Daybook",
                        subtitle = "Opening/closing cash check & PDF sheet",
                        onClick = onOpenDaybook
                    )
                }
            }
        }

        // Contacts & App Settings Group
        item {
            GroupTitle("Tools & Settings")
            Spacer(Modifier.height(6.dp))
            AssayCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    MenuRow(
                        icon = Icons.Default.Contacts,
                        iconTint = MaterialTheme.colorScheme.primary,
                        title = "Import Phone Contacts",
                        subtitle = "Sync contacts into customers (${customers.size} saved)",
                        onClick = { triggerImportContacts() }
                    )
                    HorizontalDivider(color = p.dividerSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuRow(
                        icon = Icons.Default.Settings,
                        iconTint = p.silver,
                        title = "Settings & Lab Defaults",
                        subtitle = "Sikaa factor, kept sample grams, backup & PIN",
                        onClick = onOpenSettings
                    )
                }
            }
        }

        // Clean Offline Badge
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = p.purityGreenBg.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, p.purityGreen.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.VerifiedUser, null, tint = p.purityGreen, modifier = Modifier.size(18.dp))
                    Text(
                        "100% Offline • All shop records & certificates stay safely on this phone.",
                        style = MaterialTheme.typography.labelMedium,
                        color = p.purityGreen
                    )
                }
            }
        }
    }
}

@Composable
private fun GroupTitle(text: String) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun MenuRow(
    icon: ImageVector,
    iconTint: Color,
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
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(iconTint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (badgeText != null) {
            Surface(shape = RoundedCornerShape(10.dp), color = badgeColor) {
                Text(
                    badgeText,
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
            Spacer(Modifier.width(6.dp))
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
