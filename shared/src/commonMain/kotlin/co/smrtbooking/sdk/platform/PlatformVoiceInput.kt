package co.smrtbooking.sdk.platform

import co.smrtbooking.sdk.voice.VoiceInput

/**
 * Expect/actual: pass platform context (e.g. Android Context/Activity) for speech recognition.
 * Can be null on platforms that don't need it.
 */
expect fun createVoiceInput(platformContext: Any?): VoiceInput
