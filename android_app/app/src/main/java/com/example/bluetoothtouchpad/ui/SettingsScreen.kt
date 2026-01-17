package com.example.bluetoothtouchpad.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bluetoothtouchpad.data.TouchpadSettings

@Composable
fun SettingsScreen(
    currentSettings: TouchpadSettings,
    onSettingsChanged: (TouchpadSettings) -> Unit,
    onBack: () -> Unit
) {
    // We use a local state so sliders move smoothly before saving
    var tempSettings by remember { mutableStateOf(currentSettings) }

    // When the user stops sliding, we verify we want to save?
    // For simplicity in this app, we will pass updates immediately,
    // but usually you might want a "Save" button.
    // Here we update state immediately for instant feedback.

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()) // Allow scrolling if screen is small
    ) {
        // --- Header ---
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Settings",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // --- Section: Sensitivity ---
        SettingsSectionHeader("Sensitivity")

        // Move Sensitivity Slider
        SettingsSlider(
            label = "Cursor Speed",
            value = tempSettings.moveSensitivity,
            range = 0.5f..5.0f,
            icon = Icons.Default.Mouse,
            onValueChange = { newValue ->
                tempSettings = tempSettings.copy(moveSensitivity = newValue)
                onSettingsChanged(tempSettings)
            }
        )

        // Scroll Sensitivity Slider
        SettingsSlider(
            label = "Scroll Speed",
            value = tempSettings.scrollSensitivity,
            range = 0.1f..3.0f,
            icon = Icons.Default.Speed,
            onValueChange = { newValue ->
                tempSettings = tempSettings.copy(scrollSensitivity = newValue)
                onSettingsChanged(tempSettings)
            }
        )

        Divider(modifier = Modifier.padding(vertical = 16.dp))

        // --- Section: Feedback ---
        SettingsSectionHeader("Feedback & Display")

        // Haptic Feedback Switch
        SettingsSwitch(
            label = "Haptic Vibration",
            isChecked = tempSettings.enableHaptics,
            icon = Icons.Default.Vibration,
            onCheckedChange = { isChecked ->
                tempSettings = tempSettings.copy(enableHaptics = isChecked)
                onSettingsChanged(tempSettings)
            }
        )

        // Dark Mode Switch
        SettingsSwitch(
            label = "Dark Mode",
            isChecked = tempSettings.isDarkMode,
            icon = Icons.Default.DarkMode,
            onCheckedChange = { isChecked ->
                tempSettings = tempSettings.copy(isDarkMode = isChecked)
                onSettingsChanged(tempSettings)
            }
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Version Info
        Text(
            text = "Bluetooth Touchpad v1.0 (Modular Edition)",
            color = Color.Gray,
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

// --- REUSABLE COMPONENTS (For cleaner code) ---

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
fun SettingsSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    icon: ImageVector,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = label, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.weight(1f))
            // Display the number value nicely formatted (e.g., "1.5x")
            Text(text = String.format("%.1fx", value), color = Color.Gray)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Composable
fun SettingsSwitch(
    label: String,
    isChecked: Boolean,
    icon: ImageVector,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.weight(1f))
        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange
        )
    }
}