package com.shahrukhassistant.jarvis

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Color
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var responseText: TextView
    private lateinit var commandInput: EditText
    private lateinit var speech: TextToSpeech

    private var speechReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        speech = TextToSpeech(this, this)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(30, 40, 30, 30)
        layout.setBackgroundColor(Color.rgb(8, 15, 30))

        val title = TextView(this)
        title.text = "SHAHRUKH ASSISTANT"
        title.textSize = 27f
        title.setTextColor(Color.CYAN)
        title.gravity = Gravity.CENTER
        title.setPadding(0, 30, 0, 5)

        val subtitle = TextView(this)
        subtitle.text = "POWERED BY JARVIS AI"
        subtitle.textSize = 15f
        subtitle.setTextColor(Color.WHITE)
        subtitle.gravity = Gravity.CENTER

        val status = TextView(this)
        status.text = "\n● JARVIS SYSTEM ONLINE"
        status.textSize = 14f
        status.setTextColor(Color.GREEN)
        status.gravity = Gravity.CENTER

        responseText = TextView(this)
        responseText.text =
            "\nHello Shahrukh!\n\nI am your personal AI assistant.\n\nHow can I help you today?"
        responseText.textSize = 18f
        responseText.setTextColor(Color.WHITE)
        responseText.gravity = Gravity.CENTER
        responseText.setPadding(10, 60, 10, 60)

        commandInput = EditText(this)
        commandInput.hint = "Type your command..."
        commandInput.setHintTextColor(Color.GRAY)
        commandInput.setTextColor(Color.WHITE)
        commandInput.textSize = 16f
        commandInput.setSingleLine(true)

        val speakButton = Button(this)
        speakButton.text = "🎤 SPEAK TO JARVIS"

        val sendButton = Button(this)
        sendButton.text = "SEND COMMAND"

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(status)
        layout.addView(responseText)

        layout.addView(
            commandInput,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        layout.addView(speakButton)
        layout.addView(sendButton)

        setContentView(layout)

        sendButton.setOnClickListener {
            processCommand(commandInput.text.toString())
        }

        speakButton.setOnClickListener {
            startVoiceRecognition()
        }
    }

    private fun processCommand(command: String) {

        if (command.isBlank()) {
            responseText.text = "Please give me a command, Shahrukh."
            return
        }

        responseText.text =
            "JARVIS RECEIVED YOUR COMMAND:\n\n$command\n\nAI connection will be added in future versions."

        speak(responseText.text.toString())

        commandInput.text.clear()
    }

    private fun startVoiceRecognition() {

        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)

            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "ur-PK"
            )

            intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Speak to Shahrukh Assistant"
            )

            startActivityForResult(intent, 100)

        } catch (e: Exception) {
            responseText.text =
                "Voice recognition is not available on this device."
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {

            val results =
                data?.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS
                )

            val spokenText = results?.firstOrNull()

            if (!spokenText.isNullOrBlank()) {
                commandInput.setText(spokenText)
                processCommand(spokenText)
            }
        }
    }

    override fun onInit(status: Int) {

        if (status == TextToSpeech.SUCCESS) {
            val result = speech.setLanguage(Locale("ur", "PK"))

            speechReady =
                result != TextToSpeech.LANG_MISSING_DATA &&
                result != TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    private fun speak(message: String) {

        if (speechReady) {
            speech.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "JARVIS_RESPONSE"
            )
        }
    }

    override fun onDestroy() {
        if (::speech.isInitialized) {
            speech.stop()
            speech.shutdown()
        }
        super.onDestroy()
    }
}
