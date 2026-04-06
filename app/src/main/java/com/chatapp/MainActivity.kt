package com.chatapp

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.*

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var inputText: EditText
    private lateinit var sendBtn: ImageButton
    private lateinit var adapter: MessageAdapter

    // Download screen views
    private lateinit var downloadLayout: LinearLayout
    private lateinit var chatLayout: ConstraintLayout
    private lateinit var downloadBtn: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var progressText: TextView
    private lateinit var statusText: TextView

    private val messages = mutableListOf<Message>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView   = findViewById(R.id.recyclerView)
        inputText      = findViewById(R.id.inputText)
        sendBtn        = findViewById(R.id.sendBtn)
        downloadLayout = findViewById(R.id.downloadLayout)
        chatLayout     = findViewById(R.id.chatLayout)
        downloadBtn    = findViewById(R.id.downloadBtn)
        progressBar    = findViewById(R.id.progressBar)
        progressText   = findViewById(R.id.progressText)
        statusText     = findViewById(R.id.statusText)

        adapter = MessageAdapter(messages)
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this).apply { stackFromEnd = true }

        if (GemmaEngine.isModelReady(this)) {
            showChatScreen()
            initEngine()
        } else {
            showDownloadScreen()
        }

        downloadBtn.setOnClickListener { startDownload() }
        sendBtn.setOnClickListener { sendMessage() }
        inputText.setOnEditorActionListener { _, _, _ -> sendMessage(); true }
    }

    // ── Download ──────────────────────────────────

    private fun showDownloadScreen() {
        downloadLayout.visibility = View.VISIBLE
        chatLayout.visibility = View.GONE
    }

    private fun showChatScreen() {
        downloadLayout.visibility = View.GONE
        chatLayout.visibility = View.VISIBLE
    }

    private fun startDownload() {
        downloadBtn.isEnabled = false
        progressBar.visibility = View.VISIBLE
        progressText.visibility = View.VISIBLE
        statusText.text = "Starting download..."

        lifecycleScope.launch(Dispatchers.IO) {
            ModelDownloader.download(
                context = this@MainActivity,
                onProgress = { percent, mbDone, mbTotal ->
                    runOnUiThread {
                        progressBar.progress = percent
                        progressText.text = "$mbDone MB / $mbTotal MB  ($percent%)"
                        statusText.text = "Downloading Gemma3-1B model..."
                    }
                },
                onSuccess = {
                    runOnUiThread {
                        statusText.text = "Download complete! Loading model..."
                        progressBar.visibility = View.GONE
                        progressText.visibility = View.GONE
                        initEngine()
                    }
                },
                onError = { error ->
                    runOnUiThread {
                        statusText.text = "❌ $error"
                        downloadBtn.isEnabled = true
                        progressBar.visibility = View.GONE
                        progressText.visibility = View.GONE
                    }
                }
            )
        }
    }

    // ── Engine init ───────────────────────────────

    private fun initEngine() {
        val modelFile = ModelDownloader.getModelFile(this)
        if (!modelFile.exists()) {
            statusText.text = "❌ Model file missing. Please download again."
            downloadBtn.text = "Retry"
            downloadBtn.isEnabled = true
            showDownloadScreen()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val loaded = GemmaEngine.loadModel(this@MainActivity)
            withContext(Dispatchers.Main) {
                if (loaded) {
                    showChatScreen()
                    addBotMessage("Hi! I'm Gemma3-1B running 100% on your device 🤖 Ask me anything!")
                } else {
                    statusText.text = "❌ Failed to load model. Tap retry."
                    downloadBtn.text = "Retry"
                    downloadBtn.isEnabled = true
                    showDownloadScreen()
                }
            }
        }
    }

    // ── Chat ──────────────────────────────────────

    private fun sendMessage() {
        val text = inputText.text.toString().trim()
        if (text.isEmpty()) return

        messages.add(Message(text, MessageType.USER))
        adapter.notifyItemInserted(messages.size - 1)
        recyclerView.scrollToPosition(messages.size - 1)
        inputText.text.clear()
        sendBtn.isEnabled = false

        // Typing indicator
        messages.add(Message("● ● ●", MessageType.BOT))
        val typingIdx = messages.size - 1
        adapter.notifyItemInserted(typingIdx)
        recyclerView.scrollToPosition(typingIdx)

        lifecycleScope.launch(Dispatchers.IO) {
            val reply = GemmaEngine.generate(text)
            withContext(Dispatchers.Main) {
                if (messages.size > typingIdx && messages[typingIdx].text == "● ● ●") {
                    messages.removeAt(typingIdx)
                    adapter.notifyItemRemoved(typingIdx)
                }
                addBotMessage(reply)
                sendBtn.isEnabled = true
            }
        }
    }

    private fun addBotMessage(text: String) {
        messages.add(Message(text, MessageType.BOT))
        adapter.notifyItemInserted(messages.size - 1)
        recyclerView.scrollToPosition(messages.size - 1)
    }

    override fun onDestroy() {
        super.onDestroy()
        GemmaEngine.release()
    }
}
