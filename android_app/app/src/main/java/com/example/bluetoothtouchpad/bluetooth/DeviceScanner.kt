package com.example.bluetoothtouchpad.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * specific module to handle scanning for NEW (unpaired) devices.
 */
class DeviceScanner(private val context: Context) {

    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()

    // Holds the list of devices found during the scan
    private val _scannedDevices = MutableStateFlow<List<BluetoothDevice>>(emptyList())
    val scannedDevices: StateFlow<List<BluetoothDevice>> = _scannedDevices.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    // Receiver that listens for the system "I found a device" broadcast
    private val scanReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                BluetoothDevice.ACTION_FOUND -> {
                    // 1. Get the device from the broadcast
                    val device = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    }

                    // 2. Add it to our list if it has a name (filtering out unnamed junk signals)
                    device?.let { foundDevice ->
                        @SuppressLint("MissingPermission") // Permissions are checked in UI before calling this
                        if (!foundDevice.name.isNullOrEmpty()) {
                            val currentList = _scannedDevices.value.toMutableList()
                            // Avoid duplicates
                            if (currentList.none { it.address == foundDevice.address }) {
                                currentList.add(foundDevice)
                                _scannedDevices.value = currentList
                            }
                        }
                    }
                }
                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    _isScanning.value = false
                }
            }
        }
    }

    /**
     * Start looking for devices.
     * Note: Permissions (BLUETOOTH_SCAN, ACCESS_FINE_LOCATION) must be checked in UI before calling this.
     */
    @SuppressLint("MissingPermission")
    fun startScanning() {
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) return

        // Clear old results
        _scannedDevices.value = emptyList()

        // Register the receiver to listen for found devices
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        }
        context.registerReceiver(scanReceiver, filter)

        // Start the system scan
        bluetoothAdapter.startDiscovery()
        _isScanning.value = true
        Log.d("DeviceScanner", "Scanning started...")
    }

    /**
     * Stop looking for devices and clean up the receiver.
     */
    @SuppressLint("MissingPermission")
    fun stopScanning() {
        if (_isScanning.value) {
            bluetoothAdapter?.cancelDiscovery()
            try {
                context.unregisterReceiver(scanReceiver)
            } catch (e: IllegalArgumentException) {
                // Receiver was not registered, ignore
            }
            _isScanning.value = false
            Log.d("DeviceScanner", "Scanning stopped.")
        }
    }
}