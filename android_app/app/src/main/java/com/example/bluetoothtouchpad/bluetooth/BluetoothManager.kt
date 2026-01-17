package com.example.bluetoothtouchpad.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.OutputStream
import java.util.UUID

enum class ConnectionState {
    DISCONNECTED, SCANNING, CONNECTING, CONNECTED, RECONNECTING, ERROR
}

data class ConnectedDevice(val name: String, val address: String)

class BluetoothManager(private val context: Context) {

    // Standard SPP UUID (Common for Serial connections)
    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        manager.adapter
    }

    private var bluetoothSocket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null

    // --- STATE MANAGEMENT ---
    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    val connectionState: StateFlow<ConnectionState> = _connectionState

    private val _connectedDevice = MutableStateFlow<ConnectedDevice?>(null)
    val connectedDevice: StateFlow<ConnectedDevice?> = _connectedDevice

    // --- ACTIONS ---

    @SuppressLint("MissingPermission")
    suspend fun connectToDevice(device: BluetoothDevice) {
        _connectionState.value = ConnectionState.CONNECTING

        withContext(Dispatchers.IO) {
            try {
                // 1. Try Standard UUID Connection first
                // This is the "Correct" way, but often fails with Python Native Sockets on Windows
                try {
                    Log.d("BluetoothManager", "Attempting UUID connection...")
                    bluetoothSocket = device.createRfcommSocketToServiceRecord(SPP_UUID)
                    bluetoothSocket?.connect()
                    Log.d("BluetoothManager", "Connected via UUID")
                } catch (e: IOException) {
                    Log.w("BluetoothManager", "UUID connection failed. Attempting Port Fallback...")

                    // 2. FALLBACK: Try Specific Ports (Channels)
                    // Windows Python often hosts on Port 4 or 5. We loop to find it.
                    var connected = false
                    // Try Port 4 (Common), 5 (Your Screenshot), then 3, then 1
                    val portsToTry = listOf(4, 5, 3, 1)

                    for (port in portsToTry) {
                        try {
                            Log.d("BluetoothManager", "Trying Port $port...")
                            // Reflection magic to force connection to a specific port
                            val method = device.javaClass.getMethod("createRfcommSocket", Int::class.javaPrimitiveType)
                            bluetoothSocket = method.invoke(device, port) as BluetoothSocket
                            bluetoothSocket?.connect()

                            connected = true
                            Log.d("BluetoothManager", "Connected via Port $port Fallback")
                            break // It worked! Stop trying other ports.
                        } catch (e2: Exception) {
                            Log.e("BluetoothManager", "Port $port failed")
                        }
                    }

                    if (!connected) {
                        throw IOException("Could not connect to device on any port")
                    }
                }

                // Success! Setup the output stream
                outputStream = bluetoothSocket?.outputStream
                _connectedDevice.value = ConnectedDevice(device.name ?: "Unknown", device.address)
                _connectionState.value = ConnectionState.CONNECTED

            } catch (e: Exception) {
                Log.e("BluetoothManager", "Final Connection Failed", e)
                _connectionState.value = ConnectionState.ERROR
                disconnect()
            }
        }
    }

    suspend fun sendCommand(command: String) {
        if (_connectionState.value != ConnectionState.CONNECTED) return

        withContext(Dispatchers.IO) {
            try {
                outputStream?.write("$command\n".toByteArray())
                outputStream?.flush()
            } catch (e: IOException) {
                Log.e("BluetoothManager", "Send failed", e)
                disconnect()
            }
        }
    }

    fun disconnect() {
        try {
            outputStream?.close()
            bluetoothSocket?.close()
        } catch (e: Exception) {
            Log.e("BluetoothManager", "Disconnect error", e)
        }
        _connectionState.value = ConnectionState.DISCONNECTED
        _connectedDevice.value = null
        bluetoothSocket = null
        outputStream = null
    }
}