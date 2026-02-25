package co.smrtbooking.sdk.platform

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import co.smrtbooking.sdk.voice.VoiceInput
import java.util.Locale

actual fun createVoiceInput(platformContext: Any?): VoiceInput {
    val context = platformContext as? Context
        ?: return StubVoiceInput()
    return AndroidVoiceInput(context)
}

private class StubVoiceInput : VoiceInput {
    override fun startListening(onResult: (Result<String>) -> Unit) {
        onResult(Result.failure(IllegalStateException("Context required for voice input")))
    }
    override fun cancel() {}
}

private class AndroidVoiceInput(private val context: Context) : VoiceInput {

    private var speechRecognizer: SpeechRecognizer? = null
    private var callback: ((Result<String>) -> Unit)? = null

    override fun startListening(onResult: (Result<String>) -> Unit) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onResult(Result.failure(IllegalStateException("Speech recognition not available")))
            return
        }
        cancel()
        callback = onResult
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onError(error: Int) {
                    val message = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Audio error"
                        SpeechRecognizer.ERROR_CLIENT -> "Client error"
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permission denied"
                        SpeechRecognizer.ERROR_NETWORK -> "Network error"
                        SpeechRecognizer.ERROR_NO_MATCH -> "No speech match"
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy"
                        SpeechRecognizer.ERROR_SERVER -> "Server error"
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Speech timeout"
                        else -> "Error $error"
                    }
                    callback?.invoke(Result.failure(Exception(message)))
                    callback = null
                }
                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull()?.trim()
                    if (!text.isNullOrEmpty()) {
                        callback?.invoke(Result.success(text))
                    } else {
                        callback?.invoke(Result.failure(Exception("No speech recognized")))
                    }
                    callback = null
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Say your booking, e.g. Book a haircut for tomorrow at 4 PM")
        }
        speechRecognizer?.startListening(intent)
    }

    override fun cancel() {
        speechRecognizer?.destroy()
        speechRecognizer = null
        callback = null
    }
}
