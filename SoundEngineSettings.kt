package com.halloffame.player.audio

/**
 * Persistable design contract for Hall of Fame's custom DSP engine.
 * Values are intensity percentages, not output-volume multipliers.
 * 0 means bypass/neutral; 500 is the maximum UI intensity.
 *
 * The native DSP processor (M/S stereo matrix, convolution/reverb and
 * parametric EQ) is a separate implementation milestone. Do not interpret
 * these settings as proof that those effects are already active.
 */
data class SoundEngineSettings(
    val wideStereo: Int = 0,
    val concertHall: Int = 0,
    val bass: Int = 0,
    val vocalClarity: Int = 0,
    val treble: Int = 0,
    val outputProtection: Boolean = true
) {
    init {
        require(listOf(wideStereo, concertHall, bass, vocalClarity, treble).all { it in 0..500 })
    }

    companion object {
        const val BASS_FREQUENCY_HZ = 150
        const val VOCAL_CLARITY_FREQUENCY_HZ = 5600
        const val VOCAL_CLARITY_Q = 0.9f
        const val TREBLE_FREQUENCY_HZ = 17000
        const val MAX_HALL_DECAY_SECONDS = 4.8f
    }
}
