package com.example.namma_shale.ui.dashboard

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.example.namma_shale.ui.navigation.Screen
import com.example.namma_shale.ui.shared.StatCard
import com.example.namma_shale.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isDark = isSystemInDarkTheme()

    var showLogoutDialog by remember { mutableStateOf(false) }

    // Subtle floating animation for FAB
    val infiniteTransition = rememberInfiniteTransition(label = "fab_pulse")
    val fabScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fab_scale"
    )

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to logout? This will clear your teacher profile.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.logout()
                    showLogoutDialog = false
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                    }
                }) { Text("LOGOUT", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("CANCEL") }
            },
            shape = MaterialTheme.shapes.large
        )
    }

    Scaffold(
        floatingActionButton = {
            BadgedBox(
                badge = {
                    if (uiState.needsHealthCheck) {
                        Badge(containerColor = MaterialTheme.colorScheme.error) {
                            Text("!")
                        }
                    }
                }
            ) {
                ExtendedFloatingActionButton(
                    onClick = {
                        if (uiState.needsHealthCheck) {
                            navController.navigate(Screen.HealthCheckWizard.route)
                        }
                    },
                    icon = {
                        Icon(
                            if (uiState.needsHealthCheck) Icons.Default.FactCheck else Icons.Default.Lock,
                            contentDescription = null
                        )
                    },
                    text = {
                        if (uiState.needsHealthCheck) {
                            Text("Monthly Audit", fontWeight = FontWeight.SemiBold)
                        } else {
                            Text("${uiState.daysUntilNextAudit} days left", fontWeight = FontWeight.SemiBold)
                        }
                    },
                    containerColor = if (uiState.needsHealthCheck) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (uiState.needsHealthCheck) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    shape = MaterialTheme.shapes.large
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // ── Gradient Header ──
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isDark) Brush.verticalGradient(
                                listOf(Color(0xFF0C1018), Color(0xFF141A24), Color(0xFF141A24))
                            )
                            else Brush.verticalGradient(
                                listOf(Color(0xFF1B3A6B), Color(0xFF2B5EA7), Color(0xFF3573C4))
                            )
                        )
                ) {
                    // Floating particles overlay
                    val infiniteTransition2 = rememberInfiniteTransition(label = "header_particles")
                    val pPhase by infiniteTransition2.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(6000, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "p_phase"
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        listOf(
                            Offset(w * 0.1f, h * (0.2f + pPhase * 0.1f)),
                            Offset(w * 0.85f, h * (0.6f - pPhase * 0.15f)),
                            Offset(w * 0.55f, h * (0.3f + pPhase * 0.08f)),
                            Offset(w * 0.3f, h * (0.75f - pPhase * 0.1f)),
                        ).forEach { pos ->
                            drawCircle(Color.White.copy(alpha = 0.06f), 5.dp.toPx(), pos)
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .padding(top = 48.dp, bottom = 28.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = "Welcome back,",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.65f)
                                )
                                Text(
                                    text = uiState.teacherName,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.School,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = Color.White.copy(alpha = 0.5f)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = uiState.schoolName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.5f)
                                    )
                                }
                            }

                            // Logout icon
                            IconButton(
                                onClick = { showLogoutDialog = true },
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        Color.White.copy(alpha = 0.12f),
                                        shape = MaterialTheme.shapes.small
                                    )
                            ) {
                                Icon(
                                    Icons.Default.Logout,
                                    contentDescription = "Logout",
                                    tint = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ── Stats Grid ──
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Asset Overview",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard(
                            label = "Total Assets",
                            value = uiState.totalAssets,
                            icon = Icons.Default.Inventory2,
                            accentColor = if (isDark) StatTotalDark else StatTotalLight,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            label = "Working",
                            value = uiState.workingAssets,
                            icon = Icons.Default.CheckCircle,
                            accentColor = if (isDark) StatWorkingDark else StatWorkingLight,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard(
                            label = "Needs Repair",
                            value = uiState.repairNeededAssets,
                            icon = Icons.Default.Build,
                            accentColor = if (isDark) StatRepairDark else StatRepairLight,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            label = "Lost / Broken",
                            value = uiState.brokenAssets,
                            icon = Icons.Default.Cancel,
                            accentColor = if (isDark) StatLostDark else StatLostLight,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // ── Quick Actions ──
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "Quick Actions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        QuickActionButton(
                            icon = Icons.Default.Add,
                            label = "Add Asset",
                            tintColor = if (isDark) StatTotalDark else StatTotalLight,
                            onClick = { navController.navigate(Screen.AddEditAsset.createRoute()) }
                        )
                        QuickActionButton(
                            icon = Icons.Default.AssignmentTurnedIn,
                            label = "Health Check",
                            tintColor = if (isDark) StatWorkingDark else StatWorkingLight,
                            onClick = {
                                if (uiState.needsHealthCheck) {
                                    navController.navigate(Screen.HealthCheckWizard.route)
                                }
                            }
                        )
                        QuickActionButton(
                            icon = Icons.Default.Handyman,
                            label = "Repair List",
                            tintColor = if (isDark) StatRepairDark else StatRepairLight,
                            onClick = { navController.navigate(Screen.RepairList.route) }
                        )
                        QuickActionButton(
                            icon = Icons.Default.IosShare,
                            label = "Share Report",
                            tintColor = if (isDark) DarkTertiary else LightTertiary,
                            onClick = { navController.navigate(Screen.Report.route) }
                        )
                    }
                }
            }

            // ── Asset Health Bar ──
            item {
                val total = uiState.totalAssets.coerceAtLeast(1).toFloat()
                val workingFraction = uiState.workingAssets / total
                val repairFraction = uiState.repairNeededAssets / total
                val brokenFraction = uiState.brokenAssets / total

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Asset Health Distribution",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Stacked bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(MaterialTheme.shapes.extraLarge)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            if (workingFraction > 0f) {
                                Box(
                                    modifier = Modifier
                                        .weight(workingFraction)
                                        .fillMaxHeight()
                                        .background(if (isDark) ConditionGreenDark else ConditionGreenLight)
                                )
                            }
                            if (repairFraction > 0f) {
                                Box(
                                    modifier = Modifier
                                        .weight(repairFraction)
                                        .fillMaxHeight()
                                        .background(if (isDark) ConditionAmberDark else ConditionAmberLight)
                                )
                            }
                            if (brokenFraction > 0f) {
                                Box(
                                    modifier = Modifier
                                        .weight(brokenFraction)
                                        .fillMaxHeight()
                                        .background(if (isDark) ConditionRedDark else ConditionRedLight)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Legend
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            HealthLegend("Working", if (isDark) ConditionGreenDark else ConditionGreenLight, "${(workingFraction * 100).toInt()}%")
                            HealthLegend("Repair", if (isDark) ConditionAmberDark else ConditionAmberLight, "${(repairFraction * 100).toInt()}%")
                            HealthLegend("Lost", if (isDark) ConditionRedDark else ConditionRedLight, "${(brokenFraction * 100).toInt()}%")
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun HealthLegend(label: String, color: Color, percentage: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(MaterialTheme.shapes.extraSmall)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Text(percentage, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun QuickActionButton(
    icon: ImageVector,
    label: String,
    tintColor: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(76.dp)
    ) {
        Surface(
            onClick = onClick,
            modifier = Modifier.size(56.dp),
            shape = MaterialTheme.shapes.medium,
            color = tintColor.copy(alpha = 0.12f),
            tonalElevation = 0.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = tintColor, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            maxLines = 1
        )
    }
}

@Composable
fun ActivityItem(
    title: String,
    subtitle: String,
    time: String,
    icon: ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
        Text(
            time,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
        )
    }
}
