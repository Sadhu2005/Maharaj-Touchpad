package com.example.bluetoothtouchpad.input

/**
 * Handles Keyboard presses and Special Shortcuts (Windows shortcuts)
 */
class KeyboardProcessor {

    /**
     * Sends a standard character (a, b, 1, Enter)
     */
    fun processKey(char: String): String {
        return "TYPE $char"
    }

    /**
     * Sends a special shortcut combination.
     * Usage: sendShortcut("ctrl", "c") for Copy
     */
    fun getShortcutCommand(modifier: String, key: String): String {
        return "COMBO $modifier $key"
    }

    // Pre-defined shortcuts for your buttons
    fun getZoomInCommand(): String = "COMBO ctrl +"   // Windows Zoom In
    fun getZoomOutCommand(): String = "COMBO ctrl -"  // Windows Zoom Out
    fun getCopyCommand(): String = "COMBO ctrl c"
    fun getPasteCommand(): String = "COMBO ctrl v"
    fun getTaskViewCommand(): String = "COMBO win tab" // Windows Task View
}