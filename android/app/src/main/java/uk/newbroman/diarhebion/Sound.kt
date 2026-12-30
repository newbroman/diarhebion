package uk.newbroman.diarhebion

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Handler
import android.os.Looper
import java.util.Locale
import kotlin.math.abs

/** Plays the recorded proverbs and the learner's own voice, one at a time. For the main thread. */
interface Sound {
    /** Plays a proverb. [done] is told whether it could be played, once it is over; it is not told if stopped. */
    fun proverb(i: Int, slow: Boolean, done: (Boolean) -> Unit)
    fun own(voice: ShortArray, done: (Boolean) -> Unit)
    /** Records for up to ten seconds, in memory only. [done] gets the voice, or null if nothing was heard. */
    fun record(done: (ShortArray?) -> Unit)
    fun endRecording()
    fun stop()
}

class PhoneSound(private val context: Context) : Sound {
    private val main = Handler(Looper.getMainLooper())
    private val manager = context.getSystemService(AudioManager::class.java)
    private val speech = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()
    private val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        .setAudioAttributes(speech).setOnAudioFocusChangeListener { if (it == AudioManager.AUDIOFOCUS_LOSS) stop() }.build()
    private var player: MediaPlayer? = null
    private var track: AudioTrack? = null
    private var recording: Recording? = null

    /** Grows with each new sound and each stop, so that what an older one still reports is ignored. */
    private var turn = 0

    override fun proverb(i: Int, slow: Boolean, done: (Boolean) -> Unit) {
        stop()
        val mine = turn
        val p = MediaPlayer()
        player = p
        val over = { ok: Boolean -> if (mine == turn) { stop(); done(ok) } }
        try {
            val name = String.format(Locale.ROOT, "audio/%02d%s.mp3", i + 1, if (slow) "s" else "")
            context.assets.openFd(name).use { p.setDataSource(it.fileDescriptor, it.startOffset, it.length) }
            p.setAudioAttributes(speech)
            p.setOnCompletionListener { over(true) }
            p.setOnErrorListener { _, _, _ -> over(false); true }
            p.prepare()
            manager.requestAudioFocus(focus)
            p.start()
        } catch (e: Exception) { over(false) }
    }

    override fun own(voice: ShortArray, done: (Boolean) -> Unit) {
        stop()
        val mine = turn
        try {
            val format = AudioFormat.Builder().setSampleRate(RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()
            val t = AudioTrack(speech, format, voice.size * 2, AudioTrack.MODE_STATIC, AudioManager.AUDIO_SESSION_ID_GENERATE)
            track = t
            t.write(voice, 0, voice.size)
            manager.requestAudioFocus(focus)
            t.play()
            main.postDelayed({ if (mine == turn) { stop(); done(true) } }, voice.size * 1000L / RATE + 150)
        } catch (e: Exception) { if (mine == turn) { stop(); done(false) } }
    }

    override fun record(done: (ShortArray?) -> Unit) {
        stop()
        val mine = turn
        manager.requestAudioFocus(focus)
        recording = Recording { voice -> main.post { if (mine == turn) { stop(); done(voice) } } }.also { it.start() }
    }

    override fun endRecording() { recording?.finish() }

    override fun stop() {
        turn++
        player?.release(); player = null
        track?.release(); track = null
        recording?.finish(); recording = null
        manager.abandonAudioFocusRequest(focus)
    }

    /** The microphone, on a thread of its own. The permission has been given by the time this is made. */
    private class Recording(private val done: (ShortArray?) -> Unit) : Thread("microphone") {
        @Volatile private var going = true
        fun finish() { going = false }

        @SuppressLint("MissingPermission")
        override fun run() {
            val all = ShortArray(RATE * SECONDS)
            var n = 0
            try {
                val room = AudioRecord.getMinBufferSize(RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
                val mic = AudioRecord(
                    MediaRecorder.AudioSource.VOICE_RECOGNITION, RATE, AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT, maxOf(room, RATE)
                )
                try {
                    mic.startRecording()
                    while (going && n < all.size) {
                        val got = mic.read(all, n, minOf(1600, all.size - n))
                        if (got <= 0) break
                        n += got
                    }
                    mic.stop()
                } finally { mic.release() }
            } catch (e: Exception) { n = 0 }
            done(tidy(all.copyOf(n)))
        }
    }

    companion object {
        const val RATE = 16000
        const val SECONDS = 10

        /** Cuts the quiet before and after the voice and makes it as loud as the app's own. Null if there is no voice. */
        fun tidy(sound: ShortArray): ShortArray? {
            val block = RATE / 50
            val loud = List(sound.size / block) { b -> (b * block until (b + 1) * block).maxOf { abs(sound[it].toInt()) } }
            val peak = loud.maxOrNull() ?: return null
            if (peak < 500) return null
            val voice = maxOf(300, peak / 12)
            val from = maxOf(0, loud.indexOfFirst { it >= voice } - 8) * block
            val to = minOf(loud.size, loud.indexOfLast { it >= voice } + 13) * block
            val gain = minOf(12f, 28000f / peak)
            return ShortArray(to - from) { (sound[from + it] * gain).toInt().coerceIn(-32768, 32767).toShort() }
        }
    }
}
