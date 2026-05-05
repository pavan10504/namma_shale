package com.example.namma_shale.ui.repair

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.namma_shale.data.local.entity.RepairRequestEntity
import com.example.namma_shale.domain.model.RepairStatus
import com.example.namma_shale.ui.theme.PoppinsFamily
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepairListScreen(
    navController: NavController,
    viewModel: RepairListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isDark = isSystemInDarkTheme()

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
                    Text(
                        text = "Repair Requests",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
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
            items(uiState.requests) { request ->
                RepairItem(
                    request = request,
                    assetName = uiState.assets.find { it.id == request.assetId }?.name ?: "Unknown Asset",
                    onStatusChange = { viewModel.updateStatus(request, it) }
                )
            }

            if (uiState.requests.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillParentMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.Handyman,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "No repair requests",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "All assets are in good condition",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RepairItem(
    request: RepairRequestEntity,
    assetName: String,
    onStatusChange: (RepairStatus) -> Unit
) {
    val isDark = isSystemInDarkTheme()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            // Priority Accent
            val accentColor = when (request.priority) {
                "HIGH" -> if (isDark) com.example.namma_shale.ui.theme.ConditionRedDark else com.example.namma_shale.ui.theme.ConditionRedLight
                "MEDIUM" -> if (isDark) com.example.namma_shale.ui.theme.ConditionAmberDark else com.example.namma_shale.ui.theme.ConditionAmberLight
                else -> if (isDark) com.example.namma_shale.ui.theme.ConditionGreenDark else com.example.namma_shale.ui.theme.ConditionGreenLight
            }
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(5.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(
                        Brush.verticalGradient(listOf(accentColor, accentColor.copy(alpha = 0.4f)))
                    )
            )

            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = assetName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Surface(
                        color = accentColor.copy(alpha = 0.12f),
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text(
                            text = request.priority,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Flagged: ${SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(request.flaggedAt))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )

                if (request.sdmcNotes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = request.sdmcNotes, style = MaterialTheme.typography.bodySmall, lineHeight = 18.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Status:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RepairStatusChip(
                        status = RepairStatus.PENDING,
                        selected = request.status == RepairStatus.PENDING.name,
                        onClick = { onStatusChange(RepairStatus.PENDING) }
                    )
                    RepairStatusChip(
                        status = RepairStatus.IN_PROGRESS,
                        selected = request.status == RepairStatus.IN_PROGRESS.name,
                        onClick = { onStatusChange(RepairStatus.IN_PROGRESS) }
                    )
                    RepairStatusChip(
                        status = RepairStatus.REPAIRED,
                        selected = request.status == RepairStatus.REPAIRED.name,
                        onClick = { onStatusChange(RepairStatus.REPAIRED) }
                    )
                }
            }
        }
    }
}

@Composable
fun RepairStatusChip(status: RepairStatus, selected: Boolean, onClick: () -> Unit) {
    val containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    val labelColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)

    Surface(
        onClick = onClick,
        modifier = Modifier.height(34.dp),
        shape = MaterialTheme.shapes.small,
        color = containerColor,
        border = androidx.compose.foundation.BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = status.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = labelColor,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}
