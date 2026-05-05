package com.example.namma_shale.ui.healthcheck.monthly

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.namma_shale.domain.model.Condition
import com.example.namma_shale.ui.navigation.Screen
import com.example.namma_shale.ui.theme.PoppinsFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthCheckWizardScreen(
    navController: NavController,
    viewModel: HealthCheckWizardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState
    val isDark = isSystemInDarkTheme()

    if (uiState.isCompleted) {
        CompletionScreen(uiState.summary, navController)
        return
    }

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isDark) Brush.verticalGradient(listOf(Color(0xFF0C1018), Color(0xFF141A24)))
                        else Brush.verticalGradient(listOf(Color(0xFF1B3A6B), Color(0xFF2B5EA7)))
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Column {
                        Text(
                            text = "Monthly Audit",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "${uiState.assetsToReview.size} assets to review",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp
            ) {
                Button(
                    onClick = { viewModel.submitAll() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(54.dp),
                    shape = MaterialTheme.shapes.medium,
                    enabled = !uiState.isSubmitting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text("SUBMIT AUDIT", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    )
                ) {
                    Text(
                        "Review all assets and update their current condition. Tap the status to change it.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            itemsIndexed(uiState.assetsToReview) { index, reviewState ->
                AssetAuditCard(
                    index = index + 1,
                    reviewState = reviewState,
                    onConditionSelected = { viewModel.onConditionSelected(reviewState.asset.id, it) }
                )
            }
        }
    }
}

@Composable
fun AssetAuditCard(
    index: Int,
    reviewState: AssetReviewState,
    onConditionSelected: (Condition) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val asset = reviewState.asset
    val selectedCondition = reviewState.selectedCondition ?: Condition.valueOf(asset.currentCondition)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Index badge
                Surface(
                    modifier = Modifier.size(28.dp),
                    shape = MaterialTheme.shapes.extraSmall,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            "$index",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(asset.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "S/N: ${asset.serialNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AuditToggle(
                    label = "Working",
                    selected = selectedCondition == Condition.WORKING,
                    color = if (isDark) com.example.namma_shale.ui.theme.ConditionGreenDark else com.example.namma_shale.ui.theme.ConditionGreenLight,
                    onClick = { onConditionSelected(Condition.WORKING) },
                    modifier = Modifier.weight(1f)
                )
                AuditToggle(
                    label = "Repair",
                    selected = selectedCondition == Condition.NEEDS_REPAIR,
                    color = if (isDark) com.example.namma_shale.ui.theme.ConditionAmberDark else com.example.namma_shale.ui.theme.ConditionAmberLight,
                    onClick = { onConditionSelected(Condition.NEEDS_REPAIR) },
                    modifier = Modifier.weight(1f)
                )
                AuditToggle(
                    label = "Broken",
                    selected = selectedCondition == Condition.BROKEN,
                    color = if (isDark) com.example.namma_shale.ui.theme.ConditionRedDark else com.example.namma_shale.ui.theme.ConditionRedLight,
                    onClick = { onConditionSelected(Condition.BROKEN) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun AuditToggle(
    label: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(42.dp),
        shape = MaterialTheme.shapes.small,
        color = if (selected) color.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = if (selected) androidx.compose.foundation.BorderStroke(1.5.dp, color) else
            androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) color else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
fun CompletionScreen(summary: HealthCheckSummary, navController: NavController) {
    val isDark = isSystemInDarkTheme()
    val checkScale = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        checkScale.animateTo(
            1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (isDark) Brush.verticalGradient(listOf(Color(0xFF0C1018), Color(0xFF141A24)))
                else Brush.verticalGradient(listOf(Color(0xFFF5F7FB), Color(0xFFFFFFFF)))
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            shape = MaterialTheme.shapes.large,
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier
                        .size(80.dp)
                        .scale(checkScale.value),
                    tint = if (isDark) com.example.namma_shale.ui.theme.ConditionGreenDark
                    else com.example.namma_shale.ui.theme.ConditionGreenLight
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    "Audit Complete!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Monthly records updated successfully",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Divider
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                Spacer(modifier = Modifier.height(20.dp))

                SummaryItem(
                    "Working",
                    summary.workingCount,
                    if (isDark) com.example.namma_shale.ui.theme.ConditionGreenDark else com.example.namma_shale.ui.theme.ConditionGreenLight
                )
                SummaryItem(
                    "Needs Repair",
                    summary.repairCount,
                    if (isDark) com.example.namma_shale.ui.theme.ConditionAmberDark else com.example.namma_shale.ui.theme.ConditionAmberLight
                )
                SummaryItem(
                    "Broken / Lost",
                    summary.brokenCount,
                    if (isDark) com.example.namma_shale.ui.theme.ConditionRedDark else com.example.namma_shale.ui.theme.ConditionRedLight
                )

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = { navController.popBackStack(Screen.Dashboard.route, false) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text("Back to Dashboard", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SummaryItem(label: String, count: Int, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(label, style = MaterialTheme.typography.bodyLarge)
        }
        Text(
            count.toString(),
            style = MaterialTheme.typography.titleLarge,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}
