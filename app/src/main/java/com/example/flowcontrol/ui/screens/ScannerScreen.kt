package com.example.flowcontrol.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.flowcontrol.ui.components.*
import com.example.flowcontrol.viewmodel.ScannerViewModel
import com.example.flowcontrol.viewmodel.ScannedItemState

@Composable
fun ScannerScreen(
    viewModel: ScannerViewModel,
    onOpenScanner: () -> Unit,
    onNavigateToReport: () -> Unit
) {
    // Dialogs
    if (viewModel.showCancelDialog) {
        CancelProcessDialog(
            onConfirm = { viewModel.cancelProcess() },
            onDismiss = { viewModel.showCancelDialog = false }
        )
    }
    if (viewModel.showConfirmDialog) {
        ConfirmSubmissionDialog(
            onConfirm = { viewModel.confirmSubmission() },
            onDismiss = { viewModel.showConfirmDialog = false }
        )
    }
    if (viewModel.showLockConflictDialog) {
        PelletLockedDialog(
            message = viewModel.lockConflictMessage,
            lockedBy = viewModel.lockConflictEmployee,
            onDismiss = { viewModel.dismissLockConflict() }
        )
    }
    if (viewModel.submissionSuccess) {
        SubmissionSuccessDialog(onDismiss = { viewModel.resetAfterSubmission() })
    }
    if (viewModel.errorMessage != null) {
        ErrorDialog(message = viewModel.errorMessage!!, onDismiss = { viewModel.dismissError() })
    }

    Scaffold(
        topBar = { IndustrialTopBar("Scanner") },
        bottomBar = { ScannerBottomNav(onNavigateToReport) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            // Dropdowns
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                IndustrialDropdown(
                    label = "PL Number",
                    items = viewModel.plNumbers,
                    selectedItem = viewModel.selectedPL,
                    displayText = { it.plNumber },
                    onItemSelected = { viewModel.selectPL(it) }
                )
                IndustrialDropdown(
                    label = "Batch",
                    items = viewModel.batches,
                    selectedItem = viewModel.selectedBatch,
                    displayText = { it.batchNumber },
                    onItemSelected = { viewModel.selectBatch(it) },
                    enabled = viewModel.selectedPL != null
                )
                IndustrialDropdown(
                    label = "Pellet",
                    items = viewModel.pellets,
                    selectedItem = viewModel.selectedPellet,
                    displayText = { pellet ->
                        val lockInfo = pellet.lockedBy?.let { " 🔒 ${it.name}" } ?: ""
                        "${pellet.pelletNumber} (${pellet.totalItems} items)$lockInfo"
                    },
                    onItemSelected = { viewModel.selectPellet(it) },
                    enabled = viewModel.selectedBatch != null
                )
            }

            // Scan result snackbar
            viewModel.lastScanResult?.let { result ->
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = if (result.startsWith("✓")) MaterialTheme.colorScheme.tertiaryContainer
                           else MaterialTheme.colorScheme.errorContainer
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(result, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                        IconButton(onClick = { viewModel.clearScanResult() }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, "Dismiss", modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // Checklist Card
            if (viewModel.scannedItems.isNotEmpty()) {
                Surface(
                    modifier = Modifier.padding(horizontal = 16.dp).weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Checklist", style = MaterialTheme.typography.headlineSmall)
                            Text("${viewModel.pendingCount} ITEMS PENDING", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        LazyColumn(modifier = Modifier.weight(1f)) {
                            items(viewModel.scannedItems) { item ->
                                ChecklistRow(item)
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            } else {
                // Empty state
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (viewModel.isLoading) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    } else {
                        Text("Select PL Number, Batch, and Pellet to start scanning",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Cancel / Confirm buttons (only when a pellet is selected and locked)
            if (viewModel.isLocked && viewModel.scannedItems.isNotEmpty()) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { viewModel.showCancelDialog = true },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                    ) { Text("Cancel Process", style = MaterialTheme.typography.labelLarge) }
                    Button(
                        onClick = { viewModel.showConfirmDialog = true },
                        enabled = viewModel.allScanned && !viewModel.isLoading,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        if (viewModel.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                        } else {
                            Text("Confirm Submission", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Scanner button (only when pellet is locked)
            if (viewModel.isLocked) {
                Button(
                    onClick = onOpenScanner,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(64.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(Icons.Default.QrCodeScanner, null, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Scanner", style = MaterialTheme.typography.headlineSmall)
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun ChecklistRow(item: ScannedItemState) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Checkbox(
            checked = item.isScanned,
            onCheckedChange = null,
            colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.primary,
                uncheckedColor = MaterialTheme.colorScheme.outline
            )
        )
        Column(modifier = Modifier.weight(1f)) {
            Text("Item #${item.pelletItem.itemNumber}", style = MaterialTheme.typography.labelLarge)
            Text(
                if (item.isScanned) "VERIFIED" else "PENDING VERIFICATION",
                style = MaterialTheme.typography.labelMedium,
                color = if (item.isScanned) MaterialTheme.colorScheme.onTertiaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (item.isScanned) {
            Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
        }
    }
}

@Composable
fun ScannerBottomNav(onNavigateToReport: () -> Unit) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        NavigationBarItem(
            selected = true, onClick = {},
            icon = { Icon(Icons.Default.QrCodeScanner, null) },
            label = { Text("Scan", style = MaterialTheme.typography.labelMedium) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                indicatorColor = MaterialTheme.colorScheme.secondaryContainer
            )
        )
        NavigationBarItem(
            selected = false, onClick = onNavigateToReport,
            icon = { Icon(Icons.Default.Description, null) },
            label = { Text("Reports", style = MaterialTheme.typography.labelMedium) },
            colors = NavigationBarItemDefaults.colors(unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant)
        )
        NavigationBarItem(
            selected = false, onClick = {},
            icon = { Icon(Icons.Default.Settings, null) },
            label = { Text("Settings", style = MaterialTheme.typography.labelMedium) },
            colors = NavigationBarItemDefaults.colors(unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant)
        )
    }
}
