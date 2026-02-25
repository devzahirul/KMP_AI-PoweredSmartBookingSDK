package co.smrtbooking.sdk.platform

import co.smrtbooking.sdk.voice.VoiceInput

actual fun createVoiceInput(platformContext: Any?): VoiceInput = StubVoiceInput()

private class StubVoiceInput : VoiceInput {
    override fun startListening(onResult: (Result<String>) -> Unit) {
        onResult(Result.failure(UnsupportedOperationException("Voice input: add iOS SFSpeechRecognizer")))
    }
    override fun cancel() {}
}
