package com.shubham.signbridge.ml

import com.google.mediapipe.tasks.components.containers.NormalizedLandmark

// Recognizes a few basic signs by checking which fingers are extended.
object SignClassifier {

    // Landmark indices for fingertips and their lower joints (MediaPipe hand model)
    private val tips = listOf(8, 12, 16, 20)   // index, middle, ring, pinky
    private val pips = listOf(6, 10, 14, 18)   // joint below each tip

    fun classify(landmarks: List<NormalizedLandmark>): String {
        if (landmarks.size < 21) return "..."

        // A finger is "up" if its tip is higher (smaller y) than its joint
        val fingersUp = tips.indices.map { i ->
            landmarks[tips[i]].y() < landmarks[pips[i]].y()
        }
        // Thumb: check x position (extended sideways)
        val thumbUp = landmarks[4].x() < landmarks[3].x()

        val count = fingersUp.count { it } + if (thumbUp) 1 else 0

        return when {
            fingersUp == listOf(false, false, false, false) && !thumbUp -> "A (fist)"
            fingersUp == listOf(true, true, true, true) && thumbUp -> "B (open hand)"
            fingersUp == listOf(true, false, false, false) -> "D (index up)"
            fingersUp == listOf(true, true, false, false) -> "V (peace)"
            count == 0 -> "Fist"
            else -> "Showing $count fingers"
        }
    }
}