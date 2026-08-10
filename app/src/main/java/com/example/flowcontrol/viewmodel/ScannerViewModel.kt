package com.example.flowcontrol.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flowcontrol.models.*
import com.example.flowcontrol.repository.PelletLockedException
import com.example.flowcontrol.repository.ScannerRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class ScannedItemState(
    val pelletItem: PelletItemDTO,
    val isScanned: Boolean = false,
    val scannedAt: String? = null
)

private fun nowIso(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
    sdf.timeZone = TimeZone.getTimeZone("UTC")
    return sdf.format(Date())
}

class ScannerViewModel : ViewModel() {

    private val repository = ScannerRepository()

    // Data lists
    var plNumbers by mutableStateOf<List<PLNumberDTO>>(emptyList())
    var batches by mutableStateOf<List<BatchDTO>>(emptyList())
    var pellets by mutableStateOf<List<PelletDTO>>(emptyList())

    // Selected items
    var selectedPL by mutableStateOf<PLNumberDTO?>(null)
    var selectedBatch by mutableStateOf<BatchDTO?>(null)
    var selectedPellet by mutableStateOf<PelletDTO?>(null)

    // Pellet items & scan state
    val scannedItems = mutableStateListOf<ScannedItemState>()
    val allScanned: Boolean get() = scannedItems.isNotEmpty() && scannedItems.all { it.isScanned }
    val pendingCount: Int get() = scannedItems.count { !it.isScanned }

    // Lock state
    var isLocked by mutableStateOf(false)
    var lockConflictMessage by mutableStateOf<String?>(null)
    var lockConflictEmployee by mutableStateOf<EmployeeDTO?>(null)

    // UI state
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var showCancelDialog by mutableStateOf(false)
    var showConfirmDialog by mutableStateOf(false)
    var showLockConflictDialog by mutableStateOf(false)
    var submissionSuccess by mutableStateOf(false)
    var lastScanResult by mutableStateOf<String?>(null)

    // Heartbeat job
    private var heartbeatJob: Job? = null

    init {
        loadPLNumbers()
    }

    // ── Data Loading ──

    private fun loadPLNumbers() {
        viewModelScope.launch {
            isLoading = true
            repository.getPLNumbers()
                .onSuccess { plNumbers = it }
                .onFailure { errorMessage = it.message }
            isLoading = false
        }
    }

    fun selectPL(pl: PLNumberDTO) {
        selectedPL = pl
        selectedBatch = null
        selectedPellet = null
        batches = emptyList()
        pellets = emptyList()
        scannedItems.clear()
        releaseLockIfNeeded()

        viewModelScope.launch {
            repository.getBatches(pl.id)
                .onSuccess { batches = it }
                .onFailure { errorMessage = it.message }
        }
    }

    fun selectBatch(batch: BatchDTO) {
        selectedBatch = batch
        selectedPellet = null
        pellets = emptyList()
        scannedItems.clear()
        releaseLockIfNeeded()

        viewModelScope.launch {
            repository.getPellets(batch.id)
                .onSuccess { pellets = it }
                .onFailure { errorMessage = it.message }
        }
    }

    fun selectPellet(pellet: PelletDTO) {
        releaseLockIfNeeded()
        selectedPellet = pellet
        scannedItems.clear()
        acquireLock(pellet.id)
    }

    // ── Lock Management ──

    private fun acquireLock(pelletId: Int) {
        viewModelScope.launch {
            isLoading = true
            repository.acquireLock(pelletId)
                .onSuccess {
                    isLocked = true
                    loadPelletItems(pelletId)
                    startHeartbeat(pelletId)
                }
                .onFailure { e ->
                    isLocked = false
                    if (e is PelletLockedException) {
                        lockConflictMessage = e.message
                        lockConflictEmployee = e.lockedBy
                        showLockConflictDialog = true
                        selectedPellet = null
                    } else {
                        errorMessage = e.message
                    }
                }
            isLoading = false
        }
    }

    private fun loadPelletItems(pelletId: Int) {
        viewModelScope.launch {
            repository.getPelletItems(pelletId)
                .onSuccess { items ->
                    scannedItems.clear()
                    scannedItems.addAll(items.map { ScannedItemState(it) })
                }
                .onFailure { errorMessage = it.message }
        }
    }

    private fun startHeartbeat(pelletId: Int) {
        heartbeatJob?.cancel()
        heartbeatJob = viewModelScope.launch {
            while (true) {
                delay(60_000)
                repository.heartbeat(pelletId)
            }
        }
    }

    private fun releaseLockIfNeeded() {
        heartbeatJob?.cancel()
        heartbeatJob = null
        val pelletId = selectedPellet?.id ?: return
        if (isLocked) {
            viewModelScope.launch {
                repository.releaseLock(pelletId)
            }
            isLocked = false
        }
    }

    // ── Barcode Scanning ──

    fun onBarcodeScanned(barcodeValue: String) {
        val trimmed = barcodeValue.trim()
        val index = scannedItems.indexOfFirst {
            !it.isScanned && it.pelletItem.barcodeValue == trimmed
        }
        if (index >= 0) {
            val now = nowIso()
            scannedItems[index] = scannedItems[index].copy(isScanned = true, scannedAt = now)
            lastScanResult = "✓ Item ${scannedItems[index].pelletItem.itemNumber} verified"
        } else {
            val alreadyScanned = scannedItems.any {
                it.isScanned && it.pelletItem.barcodeValue == trimmed
            }
            lastScanResult = if (alreadyScanned) "Item already scanned"
                             else "✗ No matching item for barcode: $trimmed"
        }
    }

    fun clearScanResult() { lastScanResult = null }

    // ── Cancel & Submit ──

    fun cancelProcess() {
        releaseLockIfNeeded()
        scannedItems.clear()
        selectedPellet = null
        showCancelDialog = false
        // Refresh pellets to update lock status
        selectedBatch?.let { selectBatch(it) }
    }

    fun confirmSubmission() {
        val pelletId = selectedPellet?.id ?: return
        viewModelScope.launch {
            isLoading = true
            showConfirmDialog = false
            val items = scannedItems.map {
                SubmitItemRequest(
                    pelletItemId = it.pelletItem.id,
                    scannedAt = it.scannedAt ?: nowIso()
                )
            }
            repository.submitPellet(pelletId, items)
                .onSuccess {
                    heartbeatJob?.cancel()
                    isLocked = false
                    submissionSuccess = true
                }
                .onFailure { errorMessage = it.message }
            isLoading = false
        }
    }

    fun resetAfterSubmission() {
        submissionSuccess = false
        scannedItems.clear()
        selectedPellet = null
        selectedBatch?.let { selectBatch(it) }
    }

    fun dismissError() { errorMessage = null }
    fun dismissLockConflict() { showLockConflictDialog = false }

    override fun onCleared() {
        super.onCleared()
        releaseLockIfNeeded()
    }
}
