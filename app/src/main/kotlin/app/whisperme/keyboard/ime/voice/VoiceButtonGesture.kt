package app.whisperme.keyboard.ime.voice

/** Press ownership survives asynchronous auth/microphone setup; one release produces one action. */
internal class VoiceButtonGesture {
    enum class Release { NONE, LATCH, FINISH, CANCEL }
    var held = false
        private set
    private var started = false
    var finishAfterStart = false
        private set
    fun down(recording: Boolean, busy: Boolean, starting: Boolean = false): Boolean {
        if (held || busy) return false
        // A second tap can stop a latched start while authentication is still running.
        // Never take ownership of a replay or a finish already queued by a hold.
        if (starting && (!started || finishAfterStart)) return false
        held = true
        started = !recording && !starting
        finishAfterStart = false
        return started
    }

    fun up(durationMs: Long, canceled: Boolean): Release {
        if (!held) return Release.NONE
        held = false
        if (canceled) {
            val cancelStart = started
            reset()
            return if (cancelStart) Release.CANCEL else Release.NONE
        }
        if (!started || durationMs >= 1000) {
            finishAfterStart = true
            return Release.FINISH
        }
        return Release.LATCH
    }
    fun consumeFinish(): Boolean = finishAfterStart.also { finishAfterStart = false }
    fun reset() { held = false; started = false; finishAfterStart = false }
}
