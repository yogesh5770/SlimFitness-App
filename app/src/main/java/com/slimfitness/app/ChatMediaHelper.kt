package com.slimfitness.app

import android.content.Context
import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback

object ChatMediaHelper {

    // Initialize Cloudinary
    fun init(context: Context) {
        try {
            val config = mapOf(
                "cloud_name" to "219489869851439", // Using the ID provided
                "unsigned_upload" to true
            )
            MediaManager.init(context, config)
        } catch (e: Exception) {
            // Already initialized
        }
    }

    fun uploadMedia(uri: Uri, type: String, onComplete: (String?) -> Unit) {
        val requestId = MediaManager.get().upload(uri)
            .unsigned("ml_default") // Standard unsigned preset name
            .option("resource_type", if (type == "VIDEO") "video" else "image")
            .callback(object : UploadCallback {
                override fun onStart(requestId: String) {}
                override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}
                override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                    val url = resultData["secure_url"] as? String
                    onComplete(url)
                }
                override fun onError(requestId: String, error: ErrorInfo) {
                    onComplete(null)
                }
                override fun onReschedule(requestId: String, error: ErrorInfo) {}
            })
            .dispatch()
    }
}
