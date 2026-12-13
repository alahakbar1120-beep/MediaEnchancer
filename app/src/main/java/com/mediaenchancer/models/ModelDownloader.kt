package com.mediaenchancer.models

import android.content.Context
import java.io.File

object ModelDownloader {
    fun modelsDir(context: Context): File = File(context.filesDir, "models").apply { mkdirs() }

    fun isReady(context: Context): Boolean {
        val dir = modelsDir(context)
        return dir.exists() && (dir.list()?.isNotEmpty() == true)
    }
}