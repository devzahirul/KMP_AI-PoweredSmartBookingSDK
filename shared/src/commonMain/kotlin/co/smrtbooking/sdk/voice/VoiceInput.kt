package co.smrtbooking.sdk.voice

/**
 * Platform voice/speech-to-text: speak and get the transcribed text.
 * Use for "voice to text" input (e.g. user says "Book a haircut for tomorrow at 4 PM").
 */
interface VoiceInput {
    /**
     * Start listening; when done, [onResult] is called with the transcribed string or an error.
     */
    fun startListening(onResult: (Result<String>) -> Unit)

    /**
     * Cancel current listening.
     */
    fun cancel()
}
