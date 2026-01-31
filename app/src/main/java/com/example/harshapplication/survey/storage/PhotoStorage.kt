package com.example.harshapplication.survey.storage

import android.content.Context
import java.io.File

object PhotoStorage {

    fun getPhotoFile(context: Context, fileName: String): File {
        val dir = File(context.filesDir, "survey_photos")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, fileName)
    }
}
