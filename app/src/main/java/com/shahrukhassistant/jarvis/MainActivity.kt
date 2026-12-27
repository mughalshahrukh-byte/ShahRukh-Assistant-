
package com.shahrukhassistant.jarvis

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.*
import android.graphics.Color
import android.view.Gravity
import java.util.Locale

class MainActivity : Activity() {

    private var tts: TextToSpeech? = null
    private lateinit var responseText: TextView
    private lateinit var commandInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(5, 12, 25)
        window.navigationBarColor = Color.BLACK

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(28, 35, 28, 35)
        layout.setBackgroundColor(Color.rgb(5, 12, 25))

        val title = TextView(this)
        title.text = "SHAHRUKH ASSISTANT"
        title.textSize = 27f
        title.gravity = Gravity.CENTER
        title.setTextColor(Color.CYAN)

        val subtitle = TextView(this)
        subtitle.text = "J.A.R.V.I.S"
        subtitle.textSize = 20f
        subtitle.gravity = Gravity.CENTER
        subtitle.setTextColor(Color.WHITE)

        responseText = TextView(this)
        responseText.text = "SYSTEM ONLINE\nHow can I help you?"
        responseText.textSize = 18f
        responseText.gravity = Gravity.CENTER
        responseText.setTextColor(Color.CYAN)
        responseText.setPadding(10, 45, 10, 45)

        commandInput = EditText(this)
        commandInput.hint = "Enter your command..."
        commandInput.setHintTextColor(Color.GRAY)
        commandInput.setTextColor(Color.WHITE)
        commandInput.setSingleLine(true)

        val voiceButton = Button(this)
        voiceButton.text = "🎙 TALK TO JARVIS"

        voiceButton.setOnClickListener {
            startListening()
        }

        val sendButton = Button(this)
        sendButton.text = "SEND COMMAND"

        sendButton.setOnClickListener {
            val command = commandInput.text.toString().trim()
            if (command.isNotEmpty()) {
                processCommand(command)
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(responseText)
        layout.addView(commandInput)
        layout.addView(voiceButton)
        layout.addView(sendButton)

        setContentView(layout)
    }

    private fun startListening() {
        try {
            val intent = Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            )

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
                "Speak to JARVIS"
            )

            startActivityForResult(intent, 100)

        } catch (e: Exception) {
            responseText.text =
                "Voice recognition is not available."
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 &&
            resultCode == RESULT_OK) {

            val results = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )

            val command = results?.firstOrNull()

            if (!command.isNullOrEmpty()) {
                commandInput.setText(command)
                processCommand(command)
            }
        }
    }

    private fun processCommand(command: String) {
        responseText.text = "YOU SAID:\n$command"

        val reply = when {
            command.contains("hello", true) ||
            command.contains("salam", true) ->
                "Assalamualaikum. I am JARVIS. How can I help you?"

            command.contains("your name", true) ->
                "I am Shahrukh Assistant, your personal JARVIS."

            command.contains("time", true) ->
                "The time is ${
                    java.text.SimpleDateFormat(
                        "hh:mm a",
                        Locale.getDefault()
                    ).format(java.util.Date())
                }"

            command.contains("help", true) ->
                "I am ready to assist you."

            else ->
                "Command received. AI connection will be added in the next version."
        }

        responseText.text = reply

        tts?.speak(
            reply,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "jarvis_reply"
        )
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
