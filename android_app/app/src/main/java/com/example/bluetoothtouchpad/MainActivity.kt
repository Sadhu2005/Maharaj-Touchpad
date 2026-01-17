package com.example.bluetoothtouchpad

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bluetoothtouchpad.bluetooth.BluetoothManager
import com.example.bluetoothtouchpad.bluetooth.ConnectionState
import com.example.bluetoothtouchpad.bluetooth.DeviceScanner
import com.example.bluetoothtouchpad.data.SettingsManager
import com.example.bluetoothtouchpad.data.TouchpadSettings
import com.example.bluetoothtouchpad.ui.KeyboardScreen
import com.example.bluetoothtouchpad.ui.SettingsScreen
import com.example.bluetoothtouchpad.ui.TouchpadScreen
import com.example.bluetoothtouchpad.utils.PermissionsHelper
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Initialize Managers
        val settingsManager = SettingsManager(this)
        val bluetoothManager = BluetoothManager(this)
        val deviceScanner = DeviceScanner(this)

        setContent {
            // 2. Load Settings from DataStore
            val currentSettings by settingsManager.settingsFlow.collectAsState(initial = TouchpadSettings())

            // 3. Apply Theme (Dark/Light Mode)
            val isDark = currentSettings.isDarkMode
            val colorScheme = if (isDark) darkColorScheme() else lightColorScheme()

            MaterialTheme(colorScheme = colorScheme) {
                Surface(color = MaterialTheme.colorScheme.background) {

                    // 4. Main App Navigation Logic
                    AppNavigationHost(
                        bluetoothManager = bluetoothManager,
                        deviceScanner = deviceScanner,
                        settingsManager = settingsManager,
                        currentSettings = currentSettings
                    )
                }
            }
        }
    }
}

@Composable
fun AppNavigationHost(
    bluetoothManager: BluetoothManager,
    deviceScanner: DeviceScanner,
    settingsManager: SettingsManager,
    currentSettings: TouchpadSettings
) {
    // State to track which screen is visible
    var currentScreen by remember { mutableStateOf("scan") }

    val scope = rememberCoroutineScope()

    // Observe Bluetooth State
    val connectionState by bluetoothManager.connectionState.collectAsState()
    val scannedDevices by deviceScanner.scannedDevices.collectAsState()
    val isScanning by deviceScanner.isScanning.collectAsState()

    // Auto-navigate to Touchpad when connected
    LaunchedEffect(connectionState) {
        if (connectionState == ConnectionState.CONNECTED && currentScreen == "scan") {
            currentScreen = "touchpad"
        }
    }

    // --- NAVIGATION SWITCH ---
    when (currentScreen) {
        "scan" -> {
            ScanScreen(
                scannedDevices = scannedDevices,
                isScanning = isScanning,
                onStartScan = { deviceScanner.startScanning() },
                onStopScan = { deviceScanner.stopScanning() },
                onDeviceClick = { device ->
                    deviceScanner.stopScanning()
                    scope.launch { bluetoothManager.connectToDevice(device) }
                },
                onNavigateToSettings = { currentScreen = "settings" }
            )
        }
        "touchpad" -> {
            // FIX APPLIED HERE: Added 'currentSettings = currentSettings'
            TouchpadScreen(
                onSendCommand = { command ->
                    scope.launch { bluetoothManager.sendCommand(command) }
                },
                onNavigateToKeyboard = { currentScreen = "keyboard" },
                onNavigateToSettings = { currentScreen = "settings" },
                currentSettings = currentSettings
            )
        }
        "keyboard" -> {
            KeyboardScreen(
                onSendCommand = { command ->
                    scope.launch { bluetoothManager.sendCommand(command) }
                },
                onBack = { currentScreen = "touchpad" }
            )
        }
        "settings" -> {
            SettingsScreen(
                currentSettings = currentSettings,
                onSettingsChanged = { newSettings ->
                    scope.launch { settingsManager.updateSettings(newSettings) }
                },
                onBack = {
                    // Go back to Touchpad if connected, otherwise Scan
                    currentScreen = if (connectionState == ConnectionState.CONNECTED) "touchpad" else "scan"
                }
            )
        }
    }
}

// --- SCAN SCREEN (With Paired Devices) ---
@Composable
fun ScanScreen(
    scannedDevices: List<android.bluetooth.BluetoothDevice>,
    isScanning: Boolean,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onDeviceClick: (android.bluetooth.BluetoothDevice) -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current

    // Logic to get Paired Devices
    val bluetoothManager = remember { context.getSystemService(android.bluetooth.BluetoothManager::class.java) }
    val adapter = bluetoothManager?.adapter

    @SuppressLint("MissingPermission")
    val pairedDevices = remember { adapter?.bondedDevices?.toList() ?: emptyList() }

    // Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.all { it }) onStartScan()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Select Device", style = MaterialTheme.typography.headlineSmall)
            IconButton(onClick = onNavigateToSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Settings")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- PAIRED DEVICES SECTION ---
        if (pairedDevices.isNotEmpty()) {
            Text(
                "Paired Devices",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                items(pairedDevices) { device ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { onDeviceClick(device) },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF333333))
                    ) {
                        Row(modifier = Modifier.padding(16.dp)) {
                            Icon(Icons.Default.Bluetooth, contentDescription = null, tint = Color.Green)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                @SuppressLint("MissingPermission")
                                val name = device.name ?: "Unknown Device"
                                Text(name, style = MaterialTheme.typography.bodyLarge, color = Color.White)
                                Text(device.address, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- SCANNING SECTION ---
        Text("Scan for New Devices", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                // Use PermissionsHelper logic
                if (PermissionsHelper.hasAllPermissions(context)) {
                    if (isScanning) onStopScan() else onStartScan()
                } else {
                    permissionLauncher.launch(PermissionsHelper.getRequiredPermissions())
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isScanning) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Stop Scanning")
            } else {
                Text("Start Scan")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Scanned List
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(scannedDevices) { device ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onDeviceClick(device) },
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Default.Bluetooth, contentDescription = null)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            @SuppressLint("MissingPermission")
                            val name = device.name ?: "Unknown Device"
                            Text(name, style = MaterialTheme.typography.bodyLarge)
                            Text(device.address, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}