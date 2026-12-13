package com.mediaenchancer.ncnn

import android.graphics.Bitmap

object NcnnEnhancer {
    private var loaded = false
    init {
        loaded = try {
            System.loadLibrary("mediaenchancer_ncnn")
            true
        } catch (e: UnsatisfiedLinkError) {
            false
        }
    }

    external fun init(modelPath: String, useVulkan: Boolean): Boolean
    external fun enhance(input: Bitmap, scale: Int, noise: Int, quality: Int, sharpness: Float): Bitmap?

    fun isAvailable(): Boolean = loaded
}