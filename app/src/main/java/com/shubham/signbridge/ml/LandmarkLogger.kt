package com.shubham.signbridge.ml

import android.content.Context
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import java.io.File

class LandmarkLogger(private val context: Context) {

    private val file: File
        get() = File(context.getExternalFilesDir(null), "sign_data.csv")

    // Saves one row: label,x0,y0,z0,x1,y1,z1,...x20,y20,z20
    fun log(label: String, landmarks: List<NormalizedLandmark>) {
        if (landmarks.size < 21) return
        val row = StringBuilder(label)
        for (lm in landmarks) {
            row.append(",").append(lm.x()).append(",").append(lm.y()).append(",").append(lm.z())
        }
        row.append("\n")
        file.appendText(row.toString())
    }

    fun path(): String = file.absolutePath
}