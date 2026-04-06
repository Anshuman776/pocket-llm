package com.chatapp

/**
 * Phase 1: Fake AI Engine
 * -------------------------
 * This is a placeholder that returns simple rule-based responses.
 * In Phase 2, this will be replaced with a real local LLM (e.g., TinyLlama via llama.cpp).
 *
 * To upgrade: Replace the body of `respond()` with:
 *   return LlamaEngine.generate(input)
 */
object FakeAIEngine {

    fun respond(input: String): String {
        val lower = input.lowercase().trim()

        return when {
            lower.contains("hello") || lower.contains("hi") ->
                "Hi there! 👋 How can I help you today?"

            lower.contains("how are you") ->
                "I'm running great! Ready to be upgraded with a real AI model soon 🤖"

            lower.contains("your name") || lower.contains("who are you") ->
                "I'm ChatBot — Phase 1 version. A real local AI is coming in Phase 2!"

            lower.contains("what can you do") ->
                "Right now I can only give basic replies. Once Phase 2 is done, I'll run a full local language model on your device!"

            lower.contains("bye") || lower.contains("goodbye") ->
                "Goodbye! See you soon 👋"

            lower.contains("thank") ->
                "You're welcome! 😊"

            lower.contains("help") ->
                "I'm here to help! Try asking me anything — real AI responses are coming in Phase 2."

            lower.length < 5 ->
                "Could you elaborate a bit more? I'm still learning 😊"

            else ->
                "Interesting! I'm currently in Phase 1 (no real AI yet). Soon I'll be powered by a local LLM and give real answers to: \"$input\""
        }
    }
}
