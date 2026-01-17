package com.example.bluetoothtouchpad.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn // Updated for new Android versions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun KeyboardScreen(
    onSendCommand: (String) -> Unit,
    onBack: () -> Unit
) {
    var isCapsLock by remember { mutableStateOf(false) }
    var showSymbols by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0xFF1C1C1C))
                .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 24.dp) // ADDED BOTTOM PADDING HERE
        ) {

            // --- HEADER ---
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Maharaj Keyboard", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(start = 8.dp))

                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(Icons.Default.Mouse, null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Mouse", fontSize = 12.sp)
                }
            }

            // --- ROW 1: MEDIA ---
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                MediaKey(Icons.Default.VolumeOff) { onSendCommand("KEYPRESS volumemute") }
                MediaKey(Icons.Default.VolumeDown) { onSendCommand("KEYPRESS volumedown") }
                MediaKey(Icons.Default.VolumeUp) { onSendCommand("KEYPRESS volumeup") }
                MediaKey(Icons.Default.PlayArrow) { onSendCommand("KEYPRESS playpause") }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // --- ROW 2: SHORTCUTS ---
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FnKey("Esc", Modifier.weight(1f)) { onSendCommand("KEYPRESS esc") }
                FnKey("Tab", Modifier.weight(1f)) { onSendCommand("KEYPRESS tab") }
                FnKey("Win", Modifier.weight(1f), Color(0xFF00ACC1)) { onSendCommand("KEYPRESS win") }
                FnKey("Alt", Modifier.weight(1f)) { onSendCommand("KEYPRESS alt") }
                FnKey("Ctrl", Modifier.weight(1f)) { onSendCommand("KEYPRESS ctrl") }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // --- MAIN KEYS ---
            if (showSymbols) {
                SymbolKeyboard(onSendCommand)
            } else {
                LetterKeyboard(onSendCommand, isCapsLock) { isCapsLock = it }
            }

            // --- BOTTOM ROW ---
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp) // Tighter spacing
            ) {
                // 1. ?123
                FnKey(if(showSymbols) "ABC" else "?123", Modifier.width(48.dp).height(48.dp)) { showSymbols = !showSymbols }

                // 2. Comma
                FnKey(",", Modifier.width(32.dp).height(48.dp)) { onSendCommand("TYPE ,") }

                // 3. Space
                Button(
                    onClick = { onSendCommand("KEYPRESS space") },
                    modifier = Modifier.weight(1f).height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF444444)),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("Space", color = Color.LightGray)
                }

                // 4. NEW: "NEXT LINE" (Shift + Enter)
                // This forces a new line in chat apps instead of sending.
                Button(
                    onClick = { onSendCommand("COMBO shift enter") }, // Sends Shift+Enter
                    modifier = Modifier.width(42.dp).height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333)),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    // Small "Return" Icon to indicate new line
                    Text("↵", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                // 5. MAIN ENTER (Blue)
                Button(
                    onClick = { onSendCommand("KEYPRESS enter") },
                    modifier = Modifier.width(55.dp).height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    // Use AutoMirrored icon for better support
                    Icon(Icons.AutoMirrored.Filled.KeyboardReturn, null, tint = Color.White)
                }
            }
        }
    }
}

// --- LETTERS ---
@Composable
fun LetterKeyboard(onSend: (String) -> Unit, isCaps: Boolean, onCapsChange: (Boolean) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("q","w","e","r","t","y","u","i","o","p").forEach { PhoneKey(it, isCaps, onSend) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("a","s","d","f","g","h","j","k","l").forEach { PhoneKey(it, isCaps, onSend) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Button(
                onClick = {
                    onCapsChange(!isCaps)
                    onSend("KEYPRESS capslock")
                },
                modifier = Modifier.width(42.dp).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if(isCaps) Color(0xFFD32F2F) else Color(0xFF333333)),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Rounded.KeyboardArrowUp, null, tint = Color.White, modifier = Modifier.size(28.dp))
            }

            listOf("z","x","c","v","b","n","m").forEach { PhoneKey(it, isCaps, onSend) }

            Button(
                onClick = { onSend("KEYPRESS backspace") },
                modifier = Modifier.width(42.dp).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333)),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Default.Backspace, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

// --- SYMBOLS ---
@Composable
fun SymbolKeyboard(onSend: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("1","2","3","4","5","6","7","8","9","0").forEach { PhoneKey(it, false, onSend) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("@","#","$","%","&","-","+","(",")").forEach { PhoneKey(it, false, onSend) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("*","\"","'",":",";","!","?","/").forEach { PhoneKey(it, false, onSend) }
            Button(
                onClick = { onSend("KEYPRESS backspace") },
                modifier = Modifier.width(42.dp).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333)),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Default.Backspace, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

// --- HELPERS ---
@Composable
fun PhoneKey(char: String, isCaps: Boolean, onSend: (String) -> Unit) {
    Button(
        onClick = { onSend("TYPE $char") },
        modifier = Modifier.width(32.dp).height(50.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333)),
        shape = RoundedCornerShape(6.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(if(isCaps) char.uppercase() else char, fontSize = 20.sp, color = Color.White)
    }
}

@Composable
fun FnKey(text: String, modifier: Modifier = Modifier, color: Color = Color(0xFF252525), onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(38.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(6.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
fun MediaKey(icon: ImageVector, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.width(60.dp).height(36.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF212121)),
        shape = RoundedCornerShape(50),
        contentPadding = PaddingValues(0.dp)
    ) {
        Icon(icon, null, tint = Color.Gray, modifier = Modifier.size(18.dp))
    }
}
