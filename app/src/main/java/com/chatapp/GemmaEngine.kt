package com.chatapp

import android.content.Context
import android.util.Log
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.LlmInference.LlmInferenceOptions

/**
 * LlmEngine — runs Gemma-2B on-device using Google MediaPipe.
 */
object GemmaEngine {

    private const val TAG = "LlmEngine"

    private var llmInference: LlmInference? = null
    private var isLoaded = false

    private val conversationHistory = mutableListOf<Pair<String, String>>()

    fun isModelReady(context: Context): Boolean {
        return ModelDownloader.isDownloaded(context)
    }

    fun loadModel(context: Context): Boolean {
        return try {
            val modelFile = ModelDownloader.getModelFile(context)

            if (!modelFile.exists()) {
                Log.e(TAG, "Model file not found: ${modelFile.absolutePath}")
                return false
            }

            Log.d(TAG, "Loading Gemma from: ${modelFile.absolutePath}")

            val options = LlmInferenceOptions.builder()
                .setModelPath(modelFile.absolutePath)
                .setMaxTokens(1024)
                .build()

            llmInference = LlmInference.createFromOptions(context, options)
            isLoaded = true
            Log.d(TAG, "✅ Gemma model loaded successfully")
            true

        } catch (e: Exception) {
            Log.e(TAG, "Failed to load model: ${e.message}", e)
            isLoaded = false
            false
        }
    }

    fun generate(userMessage: String): String {
        val engine = llmInference ?: return "Model not loaded. Please restart the app."

        return try {
            val prompt = buildGemmaPrompt(userMessage)
            Log.d(TAG, "Generating response...")
            val response = engine.generateResponse(prompt)

            val cleaned = cleanResponse(response)
            conversationHistory.add(Pair(userMessage, cleaned))

            if (conversationHistory.size > 5) {
                conversationHistory.removeAt(0)
            }

            cleaned

        } catch (e: Exception) {
            Log.e(TAG, "Generation error: ${e.message}", e)
            "Sorry, I had trouble generating a response."
        }
    }

    private fun buildGemmaPrompt(userMessage: String): String {
        val sb = StringBuilder()
        for ((prevUser, prevBot) in conversationHistory) {
            sb.append("<start_of_turn>user\n$prevUser<end_of_turn>\n")
            sb.append("<start_of_turn>model\n$prevBot<end_of_turn>\n")
        }
        sb.append("<start_of_turn>user\n$userMessage<end_of_turn>\n")
        sb.append("<start_of_turn>model\n")
        return sb.toString()
    }

    private fun cleanResponse(raw: String): String {
        return raw.replace("<end_of_turn>", "").replace("<start_of_turn>", "").replace("model\n", "").trim()
    }

    fun release() {
        llmInference?.close()
        llmInference = null
        isLoaded = false
    }
}
