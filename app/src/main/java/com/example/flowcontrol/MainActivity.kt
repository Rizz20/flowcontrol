package com.example.flowcontrol

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.flowcontrol.scanner.CameraScannerScreen
import com.example.flowcontrol.ui.screens.LoginScreen
import com.example.flowcontrol.ui.screens.ReportPreviewScreen
import com.example.flowcontrol.ui.screens.ScannerScreen
import com.example.flowcontrol.ui.theme.FlowcontrolTheme
import com.example.flowcontrol.viewmodel.AuthViewModel
import com.example.flowcontrol.viewmodel.ScannerViewModel

class MainActivity : ComponentActivity() {

    private var hasCameraPermission by mutableStateOf(false)

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check camera permission
        hasCameraPermission = ContextCompat.checkSelfPermission(
            this, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        setContent {
            FlowcontrolTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppNavigation(
                        hasCameraPermission = hasCameraPermission,
                        onRequestCameraPermission = {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    )
                }
            }
        }
    }
}

// ── Navigation Routes ──
object Routes {
    const val LOGIN = "login"
    const val SCANNER = "scanner"
    const val CAMERA = "camera"
    const val REPORT = "report_preview"
}

@Composable
fun AppNavigation(
    hasCameraPermission: Boolean,
    onRequestCameraPermission: () -> Unit
) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val scannerViewModel: ScannerViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.LOGIN) {

        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.SCANNER) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.SCANNER) {
            ScannerScreen(
                viewModel = scannerViewModel,
                onOpenScanner = {
                    if (hasCameraPermission) {
                        navController.navigate(Routes.CAMERA)
                    } else {
                        onRequestCameraPermission()
                    }
                },
                onNavigateToReport = { navController.navigate(Routes.REPORT) }
            )
        }

        composable(Routes.CAMERA) {
            CameraScannerScreen(
                onBarcodeScanned = { barcode ->
                    scannerViewModel.onBarcodeScanned(barcode)
                    navController.popBackStack()
                },
                onClose = { navController.popBackStack() }
            )
        }

        composable(Routes.REPORT) {
            ReportPreviewScreen(
                plNumbers = scannerViewModel.plNumbers,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
