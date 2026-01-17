package com.example.bluetoothtouchpad.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.forEachGesture
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bluetoothtouchpad.data.TouchpadSettings
import com.example.bluetoothtouchpad.input.TouchProcessor

@Composable
fun TouchpadScreen(
    onSendCommand: (String) -> Unit,
    onNavigateToKeyboard: () -> Unit,
    onNavigateToSettings: () -> Unit,
    currentSettings: TouchpadSettings
) {
    val touchProcessor = remember { TouchProcessor() }

    // State for "Select Mode" (Drag Lock)
    var isSelectionMode by remember { mutableStateOf(false) }

    // Apply Settings
    LaunchedEffect(currentSettings) {
        touchProcessor.moveSensitivity = currentSettings.moveSensitivity
        touchProcessor.scrollSensitivity = currentSettings.scrollSensitivity
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF222222))
            .systemBarsPadding()
    ) {

        // --- HEADER ---
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = onNavigateToSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White)
            }
        }

        // --- TOUCHPAD SURFACE ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 0.dp, bottom = 16.dp)
                .background(Color(0xFF333333), RoundedCornerShape(24.dp))
                .pointerInput(Unit) {
                    forEachGesture {
                        awaitPointerEventScope {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val startTime = System.currentTimeMillis()
                            var maxPointers = 0
                            var hasMoved = false

                            while (true) {
                                val event = awaitPointerEvent()
                                val pointerCount = event.changes.size
                                val change = event.changes.firstOrNull()
                                if (pointerCount > maxPointers) maxPointers = pointerCount

                                if (change != null && change.pressed) {
                                    val currentPos = change.position
                                    val command = touchProcessor.processMove(currentPos, pointerCount)
                                    if (command != null) {
                                        onSendCommand(command)
                                        hasMoved = true
                                    }
                                }
                                if (!event.changes.any { it.pressed }) break
                            }

                            val duration = System.currentTimeMillis() - startTime
                            // Click Logic (Only if NOT in Selection Mode)
                            if (!hasMoved && duration < 500 && !isSelectionMode) {
                                if (maxPointers == 1) onSendCommand(touchProcessor.getLeftClickCommand())
                                else if (maxPointers == 2) onSendCommand(touchProcessor.getRightClickCommand())
                            }
                            touchProcessor.reset()
                        }
                    }
                }
        ) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Trackpad Area", color = Color.Gray.copy(alpha = 0.5f), style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Maharaj TouchPad",
                    color = Color.Red,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Cursive,
                    textAlign = TextAlign.Center,
                    lineHeight = 44.sp
                )
                // Selection Mode Indicator
                if (isSelectionMode) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Selection Mode Active\n(Drag to Select)",
                        color = Color.Green,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // --- PRODUCTIVITY DOCK (Bottom Bar) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF181818))
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {

            // 1. VOLUME DOWN
            CircleButton(Icons.Default.VolumeDown) { onSendCommand("KEYPRESS volumedown") }

            // 2. VOLUME UP
            CircleButton(Icons.Default.VolumeUp) { onSendCommand("KEYPRESS volumeup") }

            // 3. SELECT (Toggle)
            // Turns Green when active (Holding Mouse Down)
            val selectColor = if (isSelectionMode) Color(0xFF2E7D32) else Color(0xFF444444)
            CircleButton(Icons.Rounded.DragHandle, selectColor) {
                isSelectionMode = !isSelectionMode
                if (isSelectionMode) {
                    onSendCommand("MOUSE_DOWN") // Hold Click
                } else {
                    onSendCommand("MOUSE_UP")   // Release Click
                }
            }

            // 4. COPY (Ctrl + C)
            CircleButton(Icons.Rounded.ContentCopy) {
                // Auto-release selection if active
                if (isSelectionMode) {
                    isSelectionMode = false
                    onSendCommand("MOUSE_UP")
                }
                onSendCommand("COMBO ctrl c")
            }

            // 5. PASTE (Ctrl + V)
            CircleButton(Icons.Rounded.ContentPaste) {
                onSendCommand("COMBO ctrl v")
            }

            // 6. KEYBOARD SWITCH (Highlighted)
            Button(
                onClick = onNavigateToKeyboard,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Default.Keyboard, contentDescription = "Keyboard")
            }
        }
    }
}

// --- HELPER COMPONENT ---
@Composable
fun CircleButton(
    icon: ImageVector,
    color: Color = Color(0xFF333333),
    onClick: () -> Unit
) {
    FilledIconButton(
        onClick = onClick,
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = color),
        modifier = Modifier.size(48.dp) // Nice big touch targets
    ) {
        Icon(icon, contentDescription = null, tint = Color.White)
    }
}