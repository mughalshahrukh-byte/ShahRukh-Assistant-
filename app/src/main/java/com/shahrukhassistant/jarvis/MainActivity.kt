
package com.shahrukhassistant.jarvis

import android.app.Activity
import android.os.Bundle
import android.Manifest
import android.content.pm.PackageManager
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.graphics.Color
import android.widget.*
import android.view.ViewGroup
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var recognizer: SpeechRecognizer? = null

    private lateinit var responseText: TextView
    private lateinit var listenButton: Button
    private lateinit var commandInput: EditText

    private val blue = Color.rgb(0, 190, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(5, 12, 25)
        window.navigationBarColor = Color.BLACK

        tts = TextToSpeech(this, this)

        createInterface()

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO), 100
            )
        }

        say("Assalamualaikum. Shahrukh Assistant is ready.")
    }

    private fun createInterface() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 30, 24, 30)
            setBackgroundColor(Color.rgb(5, 12, 25))
        }

        val title = TextView(this).apply {
            text = "SHAHRUKH ASSISTANT"
            textSize = 27f
            setTextColor(blue)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "J.A.R.V.I.S  •  PERSONAL AI"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val core = TextView(this).apply {
            text = "\n◉\n"
            textSize = 75f
            setTextColor(blue)
            gravity = Gravity.CENTER
        }

        responseText = TextView(this).apply {
            text = "Hello Shahrukh. I am ready."
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(10, 25, 10, 25)
        }

        commandInput = EditText(this).apply {
            hint = "Type your command..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 16f
            setPadding(16, 12, 16, 12)
            setBackgroundColor(Color.rgb(25, 38, 55))
        }

        val sendButton = Button(this).apply {
            text = "SEND COMMAND"
            setOnClickListener {
                processCommand(commandInput.text.toString())
                commandInput.text.clear()
            }
        }

        listenButton = Button(this).apply {
            text = "🎙  TALK TO JARVIS"
            setOnClickListener {
                startListening()
            }
        }

        val status = TextView(this).apply {
            text = "\nSYSTEM STATUS: ONLINE"
            textSize = 13f
            setTextColor(blue)
            gravity = Gravity.CENTER
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(core)
        root.addView(responseText)
        root.addView(commandInput, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        root.addView(sendButton)
        root.addView(listenButton)
        root.addView(status)

        setContentView(root)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("ur", "PK"))

            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.US)
            }
        }
    }

    private fun startListening() {

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            respond("Speech recognition is not available.")
            return
        }

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO), 100
            )
            return
        }

        if (recognizer == null) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this)

            recognizer?.setRecognitionListener(object : RecognitionListener {

                override fun onReadyForSpeech(params: Bundle?) {
                    responseText.text = "Listening..."
                }

                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    listenButton.text = "🎙  TALK TO JARVIS"
                }

                override fun onError(error: Int) {
                    respond("Sorry, please try again.")
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION
                    )

                    matches?.firstOrNull()?.let {
                        processCommand(it)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ur-PK")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

        listenButton.text = "LISTENING..."
        recognizer?.startListening(intent)
    }

    private fun processCommand(command: String) {

        val text = command.lowercase(Locale.ROOT)

        val reply = when {

            text.contains("hello") ||
            text.contains("salam") ||
            text.contains("السلام") ->
                "Wa Alaikum Assalam Shahrukh. How can I help you?"

            text.contains("time") ||
            text.contains("وقت") ->
                "The current time is " +
                SimpleDateFormat("hh:mm a", Locale.getDefault())
                    .format(Date())

            text.contains("date") ||
            text.contains("تاریخ") ->
                SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
                    .format(Date())

            text.contains("help") ||
            text.contains("مدد") ->
                "I am ready to assist you."

            else ->
                "Command received. AI connection will be added in the next phase."
        }

        respond(reply)
    }

    private fun respond(message: String) {
        responseText.text = message
        say(message)
    }

    private fun say(message: String) {
        tts?.speak(
            message,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "jarvis_reply"
        )
    }

    override fun onDestroy() {
        recognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
