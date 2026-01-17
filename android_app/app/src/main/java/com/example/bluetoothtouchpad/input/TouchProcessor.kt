package com.example.bluetoothtouchpad.input

import androidx.compose.ui.geometry.Offset
import kotlin.math.abs
import kotlin.math.roundToInt

class TouchProcessor {

    private var previousPosition: Offset? = null
    private var isScrolling = false

    // PUBLIC VARIABLES (So Settings Screen can update them)
    var moveSensitivity: Float = 1.5f
    var scrollSensitivity: Float = 0.5f

    // CONSTANTS
    private val MOVE_THRESHOLD = 5f
    // Windows needs big numbers for scrolling.
    // We multiply pixel movement by 15 to match "Mouse Wheel" feeling.
    private val SCROLL_MULTIPLIER = 15f

    fun processMove(currentPosition: Offset, pointerCount: Int): String? {
        if (previousPosition == null) {
            previousPosition = currentPosition
            return null
        }

        val dx = currentPosition.x - previousPosition!!.x
        val dy = currentPosition.y - previousPosition!!.y

        // Jitter Filter
        if (abs(dx) < MOVE_THRESHOLD && abs(dy) < MOVE_THRESHOLD) {
            return null
        }

        previousPosition = currentPosition

        // --- SCROLLING LOGIC ---
        if (pointerCount == 2) {
            isScrolling = true

            // MATH FIX: Multiply by the extra factor for Windows
            val scrollY = (dy * scrollSensitivity * SCROLL_MULTIPLIER).roundToInt()

            // Only send if the value is significant enough to prevent tiny stutter
            if (abs(scrollY) < 1) return null

            return "SCROLL 0 $scrollY"
        }

        // --- MOVEMENT LOGIC ---
        else if (pointerCount == 1) {
            if (isScrolling) return null // Lock cursor if we were just scrolling

            val moveX = (dx * moveSensitivity).roundToInt()
            val moveY = (dy * moveSensitivity).roundToInt()
            return "MOVE $moveX $moveY"
        }

        return null
    }

    fun reset() {
        previousPosition = null
        isScrolling = false
    }

    fun getLeftClickCommand(): String = "LEFT_CLICK"
    fun getRightClickCommand(): String = "RIGHT_CLICK"
}