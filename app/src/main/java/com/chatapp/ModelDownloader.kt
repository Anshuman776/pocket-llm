package com.chatapp

import android.content.Context
import android.os.Environment
import android.os.StatFs
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

object ModelDownloader {

    private const val TAG = "ModelDownloader"

    // Your Hugging Face Token
    private const val HF_TOKEN = "put your acess HF_TOKEN"

    // Gemma3 1B IT (LiteRT .task format)
    private const val MODEL_URL =
        "https://huggingface.co/litert-community/Gemma3-1B-IT/resolve/main/gemma3-1b-it-int4.task"

    private const val MODEL_FILE_NAME = "gemma.task"
    private const val MIN_VALID_BYTES = 350_000_000L

    fun getModelFile(context: Context): File {
        val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: context.filesDir
        val dir = File(baseDir, "models")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, MODEL_FILE_NAME)
    }

    fun isDownloaded(context: Context): Boolean {
        val file = getModelFile(context)
        return file.exists() && file.length() > MIN_VALID_BYTES
    }

    private fun getAvailableStorage(context: Context): Long {
        val dir = getModelFile(context).parentFile ?: File("/data")
        val stat = StatFs(dir.path)
        return stat.availableBlocksLong * stat.blockSizeLong
    }

    fun download(
        context: Context,
        onProgress: (percent: Int, mbDone: Int, mbTotal: Int) -> Unit,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            if (getAvailableStorage(context) < 1_500_000_000L) {
                onError("Not enough storage. Please free up 1.5GB space.")
                return
            }

            val finalFile = getModelFile(context)
            val tempFile = File(finalFile.parentFile, "temp_$MODEL_FILE_NAME")
            if (tempFile.exists()) tempFile.delete()

            val url = URL(MODEL_URL)
            val connection = url.openConnection() as HttpURLConnection

            connection.apply {
                connectTimeout = 30000
                readTimeout = 60000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Mozilla/5.0")

                if (HF_TOKEN.isNotEmpty()) {
                    setRequestProperty("Authorization", "Bearer $HF_TOKEN")
                }
            }

            connection.connect()

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                val errorMsg = when (connection.responseCode) {
                    401 -> "401: Unauthorized. Token invalid."
                    403 -> "403: Forbidden. Accept license at: https://huggingface.co/litert-community/Gemma3-1B-IT"
                    404 -> "404: File not found. Check the URL or branch."
                    else -> "Server error: ${connection.responseCode}"
                }
                onError(errorMsg)
                return
            }

            val totalBytes = connection.contentLengthLong
            val totalMB = (totalBytes / 1_048_576).toInt()

            val inputStream = connection.inputStream
            val outputStream = FileOutputStream(tempFile)

            val buffer = ByteArray(65536)
            var downloaded = 0L
            var bytesRead: Int
            var lastUpdate = 0L

            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                outputStream.write(buffer, 0, bytesRead)
                downloaded += bytesRead

                val currentTime = System.currentTimeMillis()
                if (currentTime - lastUpdate > 1000) {
                    val percent = if (totalBytes > 0) ((downloaded * 100) / totalBytes).toInt() else 0
                    val mbDone = (downloaded / 1_048_576).toInt()
                    onProgress(percent, mbDone, totalMB)
                    lastUpdate = currentTime
                }
            }

            outputStream.flush()
            outputStream.close()
            inputStream.close()
            connection.disconnect()

            if (downloaded < MIN_VALID_BYTES) {
                tempFile.delete()
                onError("Download incomplete or corrupted.")
                return
            }

            if (finalFile.exists()) finalFile.delete()
            if (!tempFile.renameTo(finalFile)) {
                tempFile.delete()
                onError("Failed to save model file.")
                return
            }

            onSuccess()

        } catch (e: Exception) {
            Log.e(TAG, "Download Error", e)
            onError("Network Error: ${e.localizedMessage}")
        }
    }
}
