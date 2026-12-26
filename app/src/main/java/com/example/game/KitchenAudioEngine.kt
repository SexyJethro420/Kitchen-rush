package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Timbre families used across the cohesive Kitchen Rush menu soundtrack.
 * All themes share the same core 4-bar melodic contour so they feel unified
 * while sounding distinct to each character's world and emotional arc.
 */
enum class LeadTimbre {
    FELT_PIANO,
    LOFI_EP,
    PIZZICATO,
    GRAND_PIANO,
    RETRO_SYNTH,
    CELESTA_PIANO,
    DARK_CLOCK_SYNTH,
    PLAYFUL_PLUCK,
    ARCANE_FLUTE_SYNTH,
    OVERDRIVE_ROCK_GUITAR,
    POP_RAP_SYNTH_PLUCK
}

enum class AmbienceKind {
    GARDEN_BIRDS,
    RAINY_ALLEY,
    BISTRO_CHIMES,
    HEARTH_FIRE,
    APOCALYPSE_WIND,
    MORNING_KETTLE,
    CLOCKTOWER_STORM,
    MEADOW_BOUNCE,
    CAULDRON_CASTLE,
    ROCK_BACKSTAGE,
    ROOFTOP_POP_RAP
}

data class MenuMusicTheme(
    val id: String,
    val label: String,
    val rootMidi: Int,
    /** 7-note scale intervals in semitones relative to rootMidi. */
    val scaleIntervals: List<Int>,
    val bpm: Double,
    val timbre: LeadTimbre,
    val ambience: AmbienceKind,
    /** Shared Kitchen Rush motif degrees with tiny per-skin twists. */
    val melodyDegrees: List<Int>,
    /** 4-bar chord root degrees (one per bar). */
    val chordRoots: List<Int>,
    val filterCutoff: Float,
    val ambienceGain: Float,
    val synthPulseGain: Float
)

object KitchenAudioThemes {

    /**
     * All 9 unique skins have distinct scales, tempos, timbres, and ambience,
     * yet share the recognizable Kitchen Rush 8-step melodic contour
     * (rise -> step back -> lift -> settle) so every menu feels like one soundtrack.
     */
    val allThemes: Map<String, MenuMusicTheme> = mapOf(
        "act1_picnic" to MenuMusicTheme(
            id = "act1_picnic",
            label = "Sunny Meadow",
            rootMidi = 65, // F4
            scaleIntervals = listOf(0, 2, 4, 5, 7, 9, 11), // Major
            bpm = 84.0,
            timbre = LeadTimbre.FELT_PIANO,
            ambience = AmbienceKind.GARDEN_BIRDS,
            melodyDegrees = listOf(0, 2, 4, 2, 5, 4, 2, 1),
            chordRoots = listOf(0, 5, 3, 4),
            filterCutoff = 0.36f,
            ambienceGain = 0.24f,
            synthPulseGain = 0.0f
        ),
        "act2_dishie" to MenuMusicTheme(
            id = "act2_dishie",
            label = "Rainy Alley",
            rootMidi = 62, // D4
            scaleIntervals = listOf(0, 2, 3, 5, 7, 9, 10), // Dorian
            bpm = 68.0,
            timbre = LeadTimbre.LOFI_EP,
            ambience = AmbienceKind.RAINY_ALLEY,
            melodyDegrees = listOf(0, 2, 3, 2, 4, 3, 1, 0),
            chordRoots = listOf(0, 5, 3, 4),
            filterCutoff = 0.22f,
            ambienceGain = 0.28f,
            synthPulseGain = 0.0f
        ),
        "act3_server" to MenuMusicTheme(
            id = "act3_server",
            label = "Candlelit Bistro",
            rootMidi = 67, // G4
            scaleIntervals = listOf(0, 2, 4, 6, 7, 9, 11), // Lydian
            bpm = 92.0,
            timbre = LeadTimbre.PIZZICATO,
            ambience = AmbienceKind.BISTRO_CHIMES,
            melodyDegrees = listOf(0, 2, 4, 3, 5, 4, 2, 4),
            chordRoots = listOf(0, 4, 5, 3),
            filterCutoff = 0.40f,
            ambienceGain = 0.16f,
            synthPulseGain = 0.0f
        ),
        "act4_head_chef" to MenuMusicTheme(
            id = "act4_head_chef",
            label = "Golden Hearth",
            rootMidi = 60, // C4
            scaleIntervals = listOf(0, 2, 4, 5, 7, 9, 11), // Major
            bpm = 96.0,
            timbre = LeadTimbre.GRAND_PIANO,
            ambience = AmbienceKind.HEARTH_FIRE,
            melodyDegrees = listOf(0, 2, 4, 5, 7, 4, 2, 0),
            chordRoots = listOf(0, 3, 4, 0),
            filterCutoff = 0.34f,
            ambienceGain = 0.18f,
            synthPulseGain = 0.0f
        ),
        "act5_dark_wizard" to MenuMusicTheme(
            id = "act5_dark_wizard",
            label = "Dark Culinary Synth",
            rootMidi = 57, // A3
            scaleIntervals = listOf(0, 2, 3, 5, 7, 8, 11), // Harmonic Minor
            bpm = 72.0,
            timbre = LeadTimbre.RETRO_SYNTH,
            ambience = AmbienceKind.APOCALYPSE_WIND,
            melodyDegrees = listOf(0, 2, 3, 2, 5, 4, 3, 6),
            chordRoots = listOf(0, 5, 3, 4),
            filterCutoff = 0.19f,
            ambienceGain = 0.25f,
            synthPulseGain = 0.26f
        ),
        "post_sue_sous" to MenuMusicTheme(
            id = "post_sue_sous",
            label = "Morning Pantry",
            rootMidi = 69, // A4
            scaleIntervals = listOf(0, 2, 4, 5, 7, 9, 11), // Major
            bpm = 80.0,
            timbre = LeadTimbre.CELESTA_PIANO,
            ambience = AmbienceKind.MORNING_KETTLE,
            melodyDegrees = listOf(0, 2, 4, 2, 6, 4, 2, 1),
            chordRoots = listOf(0, 3, 5, 4),
            filterCutoff = 0.38f,
            ambienceGain = 0.18f,
            synthPulseGain = 0.0f
        ),
        "post_sue_evil" to MenuMusicTheme(
            id = "post_sue_evil",
            label = "Clocktower Sovereign",
            rootMidi = 61, // C#4
            scaleIntervals = listOf(0, 1, 3, 5, 7, 8, 10), // Phrygian
            bpm = 88.0,
            timbre = LeadTimbre.DARK_CLOCK_SYNTH,
            ambience = AmbienceKind.CLOCKTOWER_STORM,
            melodyDegrees = listOf(0, 1, 3, 2, 5, 4, 1, 0),
            chordRoots = listOf(0, 1, 5, 4),
            filterCutoff = 0.22f,
            ambienceGain = 0.22f,
            synthPulseGain = 0.28f
        ),
        "rat_sue" to MenuMusicTheme(
            id = "rat_sue",
            label = "Jam Jar Meadow",
            rootMidi = 70, // Bb4
            scaleIntervals = listOf(0, 2, 4, 5, 7, 9, 11), // Major
            bpm = 90.0,
            timbre = LeadTimbre.PLAYFUL_PLUCK,
            ambience = AmbienceKind.MEADOW_BOUNCE,
            melodyDegrees = listOf(0, 2, 4, 2, 5, 2, 4, 0),
            chordRoots = listOf(0, 4, 3, 5),
            filterCutoff = 0.42f,
            ambienceGain = 0.19f,
            synthPulseGain = 0.0f
        ),
        "rat_wizard_king" to MenuMusicTheme(
            id = "rat_wizard_king",
            label = "Arcane Cauldron",
            rootMidi = 64, // E4
            scaleIntervals = listOf(0, 2, 3, 5, 7, 8, 10), // Natural Minor
            bpm = 82.0,
            timbre = LeadTimbre.ARCANE_FLUTE_SYNTH,
            ambience = AmbienceKind.CAULDRON_CASTLE,
            melodyDegrees = listOf(0, 2, 3, 4, 5, 3, 2, 1),
            chordRoots = listOf(0, 5, 6, 4),
            filterCutoff = 0.25f,
            ambienceGain = 0.22f,
            synthPulseGain = 0.20f
        ),
        "jethro_1" to MenuMusicTheme(
            id = "jethro_1",
            label = "Chaotic Rock Lounge",
            rootMidi = 64, // E4
            scaleIntervals = listOf(0, 2, 3, 5, 7, 8, 10), // Natural Minor / Rock
            bpm = 128.0,
            timbre = LeadTimbre.OVERDRIVE_ROCK_GUITAR,
            ambience = AmbienceKind.ROCK_BACKSTAGE,
            melodyDegrees = listOf(0, 2, 4, 2, 5, 3, 7, 6),
            chordRoots = listOf(0, 5, 3, 4),
            filterCutoff = 0.44f,
            ambienceGain = 0.26f,
            synthPulseGain = 0.34f
        ),
        "jethro_2" to MenuMusicTheme(
            id = "jethro_2",
            label = "Rooftop Pop-Rap",
            rootMidi = 66, // F#4
            scaleIntervals = listOf(0, 2, 3, 5, 7, 8, 10), // Minor pop-rap bounce
            bpm = 104.0,
            timbre = LeadTimbre.POP_RAP_SYNTH_PLUCK,
            ambience = AmbienceKind.ROOFTOP_POP_RAP,
            melodyDegrees = listOf(0, 2, 4, 2, 5, 4, 2, 0),
            chordRoots = listOf(0, 5, 3, 6),
            filterCutoff = 0.42f,
            ambienceGain = 0.25f,
            synthPulseGain = 0.24f
        )
    )

    fun themeForSkin(skinId: String): MenuMusicTheme = when (skinId) {
        "golden_baker" -> allThemes.getValue("act4_head_chef")
        "shadow_ramen" -> allThemes.getValue("act5_dark_wizard")
        "classic_toque" -> allThemes.getValue("act4_head_chef")
        else -> allThemes[skinId] ?: allThemes.getValue("act1_picnic")
    }
}

object KitchenAudioSynth {
    const val SAMPLE_RATE = 22050
    private const val TWO_PI = 2.0 * PI

    fun midiToHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    fun scaleNoteHz(theme: MenuMusicTheme, degree: Int, octaveShift: Int = 0): Double {
        val n = theme.scaleIntervals.size
        val wrapped = ((degree % n) + n) % n
        val oct = (if (degree >= 0) degree / n else (degree - n + 1) / n) + octaveShift
        return midiToHz(theme.rootMidi + theme.scaleIntervals[wrapped] + oct * 12)
    }

    /**
     * Synthesizes a subtle, warm soft-medium wood / mechanical-key tap (~42ms).
     * Combines a brief damped fingertip noise transient with two mellow woody body resonances.
     */
    fun renderClickSample(variant: Int = 0): ShortArray {
        val length = (SAMPLE_RATE * 0.044).toInt()
        val out = ShortArray(length)
        val rng = Random(1337 + variant * 73)
        val pitchScale = when (variant % 3) {
            0 -> 1.00
            1 -> 1.06
            else -> 0.94
        }
        val bodyFreq1 = 295.0 * pitchScale
        val bodyFreq2 = 710.0 * pitchScale
        var lpNoise = 0.0
        var hpPrev = 0.0

        for (i in 0 until length) {
            val t = i.toDouble() / SAMPLE_RATE
            // Soft 0.7ms attack so there is zero harsh pop
            val attack = (t / 0.0007).coerceAtMost(1.0)
            // Short fingertip key-cap transient
            val rawNoise = rng.nextDouble(-1.0, 1.0)
            lpNoise = lpNoise * 0.58 + rawNoise * 0.42
            val bpNoise = lpNoise - hpPrev
            hpPrev = lpNoise * 0.65
            val transient = bpNoise * exp(-t * 520.0) * 0.42

            // Warm hollow wood knock body
            val wood1 = sin(TWO_PI * bodyFreq1 * t) * exp(-t * 145.0) * 0.68
            val wood2 = sin(TWO_PI * bodyFreq2 * t) * exp(-t * 280.0) * 0.24

            // Subtle master amplitude so rapid UI clicks stay calm & tactile
            val sample = (transient + wood1 + wood2) * attack * 0.26
            out[i] = (sample.coerceIn(-0.98, 0.98) * 32767.0).toInt().toShort()
        }
        return out
    }

    /** Stateful streaming renderer for a single ambient menu soundtrack theme. */
    class MusicRenderer(private var theme: MenuMusicTheme) {
        private var sampleCursor: Long = 0
        private var leadPhase = 0.0
        private var leadPhase2 = 0.0
        private var bassPhase = 0.0
        private var padPhaseA = 0.0
        private var padPhaseB = 0.0
        private var padPhaseC = 0.0
        private var synthPulsePhase = 0.0
        private var birdPhase = 0.0
        private var birdActive = false
        private var birdStart = 0.0
        private var birdDur = 0.24
        private var birdFreqA = 1900.0
        private var birdFreqB = 2600.0
        private var chimePhase = 0.0
        private var chimeEnv = 0.0
        private var bloopPhase = 0.0
        private var bloopFreq = 260.0
        private var bloopEnv = 0.0
        private var crackleEnv = 0.0
        private var lpNoise = 0.0
        private var lpNoise2 = 0.0
        private var lpMaster = 0.0
        private var currentGain = 0.0f
        private var targetGain = 1.0f
        private val rng = Random(4207)

        fun setTheme(next: MenuMusicTheme) {
            if (next.id != theme.id) {
                theme = next
            }
        }

        fun setTargetGain(gain: Float) {
            targetGain = gain.coerceIn(0f, 1f)
        }

        fun renderBlock(out: ShortArray) {
            val sr = SAMPLE_RATE.toDouble()
            val secPerBeat = 60.0 / theme.bpm
            val secPerStep = secPerBeat * 2.0 // Gentle half-note pacing for ambient calm
            val secPerBar = secPerBeat * 4.0
            val motifSteps = theme.melodyDegrees.size
            val totalBars = theme.chordRoots.size
            val invSr = 1.0 / sr
            val cutoff = theme.filterCutoff.toDouble()

            for (i in out.indices) {
                val t = sampleCursor * invSr
                sampleCursor++

                // Smooth fade in/out ramp (~0.35s)
                currentGain += (targetGain - currentGain) * 0.00018f

                // Step & bar tracking for simple ambient melody and basic rhythm
                val stepIdx = ((t / secPerStep).toInt()) % motifSteps
                val stepLocal = t % secPerStep
                val barIdx = ((t / secPerBar).toInt()) % totalBars
                val beatInBar = (t % secPerBar) / secPerBeat
                val beatFrac = t % secPerBeat

                // 1) Lead melody (simple gentle Kitchen Rush motif)
                val melDeg = theme.melodyDegrees[stepIdx]
                val leadFreq = scaleNoteHz(theme, melDeg, octaveShift = 0)
                leadPhase = (leadPhase + leadFreq * invSr) % 1.0
                leadPhase2 = (leadPhase2 + leadFreq * 2.0 * invSr) % 1.0

                val leadSample = synthesizeLead(theme.timbre, leadPhase, leadPhase2, stepLocal, secPerStep, t)

                // 2) Warm chord pad (shared ambient glue across every skin)
                val rootDeg = theme.chordRoots[barIdx]
                val padFreqA = scaleNoteHz(theme, rootDeg, octaveShift = -1)
                val padFreqB = scaleNoteHz(theme, rootDeg + 2, octaveShift = -1)
                val padFreqC = scaleNoteHz(theme, rootDeg + 4, octaveShift = -1)
                padPhaseA = (padPhaseA + padFreqA * invSr) % 1.0
                padPhaseB = (padPhaseB + padFreqB * invSr) % 1.0
                padPhaseC = (padPhaseC + padFreqC * invSr) % 1.0
                val barFrac = (t % secPerBar) / secPerBar
                val padEnv = 0.55 + 0.45 * sin(barFrac * PI)
                val padRaw = (
                    sin(TWO_PI * padPhaseA) +
                        sin(TWO_PI * padPhaseB) * 0.65 +
                        sin(TWO_PI * padPhaseC) * 0.55
                    ) * 0.055 * padEnv

                // 3) Basic soft bass / rhythm pulse
                val bassFreq = scaleNoteHz(theme, rootDeg, octaveShift = -2)
                bassPhase = (bassPhase + bassFreq * invSr) % 1.0
                val bassEnv = exp(-beatFrac * 3.2)
                val bassBasic = sin(TWO_PI * bassPhase) * bassEnv * (if (beatInBar < 2.0) 0.14 else 0.08)

                // Optional subtle retro synth bass pulse for Dark Wizard / Evil Sue / Rat Wizard King
                var synthArp = 0.0
                if (theme.synthPulseGain > 0f) {
                    val eighthIdx = (t / (secPerBeat * 0.5)).toInt() % 4
                    val arpOffset = when (eighthIdx) { 0 -> 0; 1 -> 4; 2 -> 2; else -> 4 }
                    val arpFreq = scaleNoteHz(theme, rootDeg + arpOffset, octaveShift = -1)
                    synthPulsePhase = (synthPulsePhase + arpFreq * invSr) % 1.0
                    val saw = (synthPulsePhase * 2.0 - 1.0)
                    val arpEnv = exp(-(t % (secPerBeat * 0.5)) * 7.5)
                    synthArp = saw * arpEnv * theme.synthPulseGain * 0.22
                }

                // Soft basic rhythm accent (gentle brushed wood tick, clock tick, rock kit, or pop-rap 808/hats)
                val rhythmTick = when (theme.ambience) {
                    AmbienceKind.CLOCKTOWER_STORM -> {
                        val tickHz = if ((beatInBar.toInt() % 2) == 0) 920.0 else 740.0
                        sin(TWO_PI * tickHz * beatFrac) * exp(-beatFrac * 95.0) * 0.055
                    }
                    AmbienceKind.MEADOW_BOUNCE -> {
                        sin(TWO_PI * 520.0 * beatFrac) * exp(-beatFrac * 110.0) * 0.032
                    }
                    AmbienceKind.ROCK_BACKSTAGE -> {
                        val b = beatInBar.toInt()
                        val kick = if (b == 0 || b == 2) {
                            sin(TWO_PI * (52.0 + 95.0 * exp(-beatFrac * 30.0)) * beatFrac) * exp(-beatFrac * 14.0) * 0.34
                        } else 0.0
                        val offKick = if (beatFrac > secPerBeat * 0.5 && b == 2) {
                            val kf = beatFrac - secPerBeat * 0.5
                            sin(TWO_PI * (55.0 + 85.0 * exp(-kf * 30.0)) * kf) * exp(-kf * 15.0) * 0.26
                        } else 0.0
                        val snare = if (b == 1 || b == 3) {
                            lpNoise2 * exp(-beatFrac * 24.0) * 0.28 + sin(TWO_PI * 190.0 * beatFrac) * exp(-beatFrac * 35.0) * 0.12
                        } else 0.0
                        val hatFrac = t % (secPerBeat * 0.5)
                        val hat = (lpNoise2 - lpNoise) * exp(-hatFrac * 68.0) * 0.11
                        kick + offKick + snare + hat
                    }
                    AmbienceKind.ROOFTOP_POP_RAP -> {
                        val b = beatInBar.toInt()
                        // Deep bouncy 808 kick + sub glide on 1 and syncopated 3.5
                        val kick808 = if (b == 0) {
                            sin(TWO_PI * (44.0 + 70.0 * exp(-beatFrac * 20.0)) * beatFrac) * exp(-beatFrac * 5.2) * 0.38
                        } else if (b == 2 && beatFrac >= secPerBeat * 0.5) {
                            val kf = beatFrac - secPerBeat * 0.5
                            sin(TWO_PI * (46.0 + 68.0 * exp(-kf * 22.0)) * kf) * exp(-kf * 5.6) * 0.34
                        } else 0.0
                        // Crisp pop-rap clap/rim on beats 2 & 4
                        val clap = if (b == 1 || b == 3) {
                            (lpNoise2 - lpNoise * 0.4) * exp(-beatFrac * 40.0) * 0.24 +
                                sin(TWO_PI * 620.0 * beatFrac) * exp(-beatFrac * 90.0) * 0.06
                        } else 0.0
                        // Modern rolling trap-lite hi-hats (fast 16th roll on bar end)
                        val hatPeriod = if (b == 3 && beatFrac > secPerBeat * 0.5) secPerBeat * 0.125 else secPerBeat * 0.5
                        val hf = t % hatPeriod
                        val hiHat = (lpNoise2 - lpNoise) * exp(-hf * 95.0) * 0.095
                        kick808 + clap + hiHat
                    }
                    else -> 0.0
                }

                // 4) Character-matched ambient soundscape layer
                val rawNoise = rng.nextDouble(-1.0, 1.0)
                lpNoise = lpNoise * 0.94 + rawNoise * 0.06
                lpNoise2 = lpNoise2 * 0.72 + rawNoise * 0.28
                val ambience = synthesizeAmbience(theme.ambience, t, invSr, lpNoise, lpNoise2, rawNoise) *
                    theme.ambienceGain

                // Combine & softly low-pass filter so every track feels warm, cozy & non-fatiguing
                val mix = (leadSample * 0.30 + padRaw + bassBasic + synthArp + rhythmTick + ambience) * 0.72
                lpMaster = lpMaster + (mix - lpMaster) * cutoff
                val outVal = (lpMaster * currentGain).coerceIn(-0.92, 0.92)
                out[i] = (outVal * 32767.0).toInt().toShort()
            }
        }

        private fun synthesizeLead(
            timbre: LeadTimbre,
            p1: Double,
            p2: Double,
            local: Double,
            stepDur: Double,
            totalTime: Double
        ): Double {
            val attack = (local / 0.018).coerceAtMost(1.0)
            val norm = (local / stepDur).coerceIn(0.0, 1.0)
            return when (timbre) {
                LeadTimbre.FELT_PIANO -> {
                    val env = attack * exp(-local * 2.1) * (1.0 - norm * 0.2)
                    (sin(TWO_PI * p1) * 0.78 + sin(TWO_PI * p2) * 0.18) * env
                }
                LeadTimbre.GRAND_PIANO -> {
                    val env = attack * exp(-local * 1.8)
                    (sin(TWO_PI * p1) * 0.72 + sin(TWO_PI * p2) * 0.24 + sin(TWO_PI * p1 * 3.0) * 0.06) * env
                }
                LeadTimbre.LOFI_EP -> {
                    val wobble = 1.0 + sin(TWO_PI * 1.7 * totalTime) * 0.004
                    val env = attack * exp(-local * 1.65)
                    (sin(TWO_PI * p1 * wobble) * 0.85 + sin(TWO_PI * p2) * 0.12) * env
                }
                LeadTimbre.PIZZICATO, LeadTimbre.PLAYFUL_PLUCK -> {
                    val decay = if (timbre == LeadTimbre.PLAYFUL_PLUCK) 5.2 else 4.2
                    val env = (local / 0.006).coerceAtMost(1.0) * exp(-local * decay)
                    (sin(TWO_PI * p1) * 0.76 + (if (p1 < 0.5) 0.12 else -0.12)) * env
                }
                LeadTimbre.CELESTA_PIANO -> {
                    val env = (local / 0.008).coerceAtMost(1.0) * exp(-local * 2.7)
                    (sin(TWO_PI * p1) * 0.72 + sin(TWO_PI * p2) * 0.28 + sin(TWO_PI * p1 * 3.0) * 0.12) * env
                }
                LeadTimbre.RETRO_SYNTH -> {
                    val vib = sin(TWO_PI * 4.5 * totalTime) * 0.006
                    val saw = ((p1 + vib) % 1.0) * 2.0 - 1.0
                    val sq = if (p1 < 0.5) 0.35 else -0.35
                    val env = (local / 0.045).coerceAtMost(1.0) * exp(-local * 1.1)
                    (saw * 0.52 + sq * 0.24 + sin(TWO_PI * p1) * 0.24) * env
                }
                LeadTimbre.DARK_CLOCK_SYNTH -> {
                    val sq = if (p1 < 0.38) 0.55 else -0.55
                    val saw = p2 * 2.0 - 1.0
                    val env = (local / 0.025).coerceAtMost(1.0) * exp(-local * 1.8)
                    (sq * 0.45 + saw * 0.22 + sin(TWO_PI * p1) * 0.33) * env
                }
                LeadTimbre.ARCANE_FLUTE_SYNTH -> {
                    val vib = sin(TWO_PI * 5.0 * totalTime) * 0.005
                    val tri = 1.0 - 4.0 * abs(((p1 + vib) % 1.0) - 0.5)
                    val env = (local / 0.06).coerceAtMost(1.0) * (1.0 - norm * 0.55)
                    (tri * 0.55 + sin(TWO_PI * p1) * 0.45) * env
                }
                LeadTimbre.OVERDRIVE_ROCK_GUITAR -> {
                    // Chaotic gritty power-chord saw + fifth with soft tube overdrive clipping
                    val bend = sin(TWO_PI * 6.5 * totalTime) * 0.009
                    val sawRoot = ((p1 + bend) % 1.0) * 2.0 - 1.0
                    val pFifth = ((p1 * 1.498 + bend) % 1.0) * 2.0 - 1.0
                    val raw = (sawRoot * 0.65 + pFifth * 0.48 + sin(TWO_PI * p2) * 0.22) * 2.1
                    val driven = raw / (1.0 + abs(raw) * 0.9)
                    val env = (local / 0.01).coerceAtMost(1.0) * exp(-local * 2.4)
                    driven * env
                }
                LeadTimbre.POP_RAP_SYNTH_PLUCK -> {
                    // Glossy bouncy modern pop-rap bell-pluck with crisp harmonic shimmer
                    val env = (local / 0.007).coerceAtMost(1.0) * exp(-local * 4.8)
                    val bell = sin(TWO_PI * p1) * 0.62 + sin(TWO_PI * p2) * 0.26 + sin(TWO_PI * p1 * 3.0) * 0.12
                    val punch = (if (p1 < 0.25) 0.14 else -0.05) * exp(-local * 18.0)
                    (bell + punch) * env
                }
            }
        }

        private fun synthesizeAmbience(
            kind: AmbienceKind,
            t: Double,
            invSr: Double,
            slowNoise: Double,
            fastNoise: Double,
            rawNoise: Double
        ): Double = when (kind) {
            AmbienceKind.GARDEN_BIRDS, AmbienceKind.MEADOW_BOUNCE -> {
                val breeze = slowNoise * (0.20 + 0.14 * sin(t * 0.55))
                if (!birdActive && rng.nextDouble() < 0.000085) {
                    birdActive = true
                    birdStart = t
                    birdDur = 0.16 + rng.nextDouble(0.0, 0.22)
                    birdFreqA = if (kind == AmbienceKind.MEADOW_BOUNCE) 2100.0 + rng.nextDouble(0.0, 700.0) else 1750.0 + rng.nextDouble(0.0, 950.0)
                    birdFreqB = birdFreqA + (if (rng.nextBoolean()) 520.0 else -380.0)
                }
                var chirp = 0.0
                if (birdActive) {
                    val dt = t - birdStart
                    if (dt >= birdDur) {
                        birdActive = false
                    } else {
                        val u = dt / birdDur
                        val f = birdFreqA + (birdFreqB - birdFreqA) * u + sin(u * PI * 4.0) * 180.0
                        birdPhase = (birdPhase + f * invSr) % 1.0
                        chirp = sin(TWO_PI * birdPhase) * sin(u * PI) * 0.18
                    }
                }
                breeze + chirp
            }
            AmbienceKind.RAINY_ALLEY -> {
                val rain = fastNoise * 0.48 + slowNoise * 0.28
                if (rng.nextDouble() < 0.00025) {
                    bloopFreq = 580.0 + rng.nextDouble(0.0, 420.0)
                    bloopEnv = 0.08
                }
                bloopEnv *= 0.996
                bloopPhase = (bloopPhase + bloopFreq * invSr) % 1.0
                rain + sin(TWO_PI * bloopPhase) * bloopEnv
            }
            AmbienceKind.BISTRO_CHIMES -> {
                val murmur = slowNoise * 0.22
                if (rng.nextDouble() < 0.00006) {
                    chimeEnv = 0.11
                }
                chimeEnv *= 0.9992
                chimePhase = (chimePhase + 2349.0 * invSr) % 1.0
                murmur + sin(TWO_PI * chimePhase) * chimeEnv
            }
            AmbienceKind.HEARTH_FIRE, AmbienceKind.MORNING_KETTLE -> {
                val warmth = slowNoise * (if (kind == AmbienceKind.MORNING_KETTLE) 0.16 else 0.24)
                if (rng.nextDouble() < 0.0009) {
                    crackleEnv = 0.18 + rng.nextDouble(0.0, 0.25)
                }
                crackleEnv *= 0.975
                warmth + rawNoise * crackleEnv * 0.35
            }
            AmbienceKind.APOCALYPSE_WIND, AmbienceKind.CLOCKTOWER_STORM -> {
                val howl = slowNoise * (0.38 + 0.24 * sin(t * 0.35))
                val lowDrone = sin(TWO_PI * 55.0 * t) * 0.14
                howl + lowDrone
            }
            AmbienceKind.CAULDRON_CASTLE -> {
                val wind = slowNoise * 0.25
                if (rng.nextDouble() < 0.00018) {
                    bloopFreq = 220.0 + rng.nextDouble(0.0, 140.0)
                    bloopEnv = 0.14
                }
                bloopEnv *= 0.9985
                bloopFreq += 0.04
                bloopPhase = (bloopPhase + bloopFreq * invSr) % 1.0
                wind + sin(TWO_PI * bloopPhase) * bloopEnv
            }
            AmbienceKind.ROCK_BACKSTAGE -> {
                // Warm smoky lounge hum + chaotic faint amp feedback swell
                val haze = slowNoise * 0.26
                val ampHum = sin(TWO_PI * 82.41 * t) * 0.16 + sin(TWO_PI * 123.47 * t) * 0.08
                if (rng.nextDouble() < 0.00014) {
                    chimeEnv = 0.09
                }
                chimeEnv *= 0.999
                chimePhase = (chimePhase + 659.25 * invSr) % 1.0
                haze + ampHum + sin(TWO_PI * chimePhase) * chimeEnv * 0.55
            }
            AmbienceKind.ROOFTOP_POP_RAP -> {
                // Airy neon night rooftop breeze + subtle shimmering synth air
                val nightBreeze = slowNoise * (0.20 + 0.10 * sin(t * 0.42))
                val subAir = sin(TWO_PI * 46.25 * t) * 0.11
                nightBreeze + subAir
            }
        }
    }
}

/**
 * Runtime audio controller managing subtle wooden UI clicks and the adaptive
 * ambient menu soundtrack. Safe on emulators and headless JVM tests.
 */
class KitchenAudioEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val clickVariants: List<ShortArray> = List(3) { KitchenAudioSynth.renderClickSample(it) }
    private var clickCounter = 0

    private val clickTracks: Array<AudioTrack?> = arrayOfNulls(3)

    @Volatile
    private var musicTrack: AudioTrack? = null

    @Volatile
    private var musicJob: Job? = null

    @Volatile
    private var currentTheme: MenuMusicTheme = KitchenAudioThemes.themeForSkin("act1_picnic")

    @Volatile
    private var activeRenderer: KitchenAudioSynth.MusicRenderer? = null

    @Volatile
    private var isMuted: Boolean = false

    @Volatile
    private var shouldPlayMusic: Boolean = false

    @Volatile
    private var released: Boolean = false

    fun playClick() {
        if (released || isMuted) return
        val slot = clickCounter % clickVariants.size
        clickCounter++
        val sample = clickVariants[slot]
        scope.launch {
            runCatching {
                val track = clickTracks[slot] ?: AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(KitchenAudioSynth.SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes((sample.size * 2).coerceAtLeast(1024))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                    .also { created ->
                        created.write(sample, 0, sample.size)
                        clickTracks[slot] = created
                    }

                track.stop()
                track.reloadStaticData()
                track.play()
            }
        }
    }

    fun updateState(skinId: String, inMenu: Boolean, muted: Boolean) {
        if (released) return
        isMuted = muted
        currentTheme = KitchenAudioThemes.themeForSkin(skinId)
        shouldPlayMusic = inMenu && !muted

        activeRenderer?.let {
            it.setTheme(currentTheme)
            it.setTargetGain(if (shouldPlayMusic) 1f else 0f)
        }

        if (shouldPlayMusic && musicJob?.isActive != true) {
            startMusicLoop()
        }
    }

    fun pauseAll() {
        shouldPlayMusic = false
        activeRenderer?.setTargetGain(0f)
        runCatching { musicTrack?.pause() }
    }

    private fun startMusicLoop() {
        musicJob?.cancel()
        musicJob = scope.launch {
            runCatching {
                val chunkFrames = 2048
                val minBuf = AudioTrack.getMinBufferSize(
                    KitchenAudioSynth.SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(chunkFrames * 2)

                val track = musicTrack ?: AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(KitchenAudioSynth.SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                    .also { musicTrack = it }

                val renderer = activeRenderer ?: KitchenAudioSynth.MusicRenderer(currentTheme).also {
                    activeRenderer = it
                }
                renderer.setTheme(currentTheme)
                renderer.setTargetGain(if (shouldPlayMusic) 1f else 0f)
                track.play()

                val pcm = ShortArray(chunkFrames)
                var silentFrames = 0
                while (isActive && !released) {
                    renderer.setTheme(currentTheme)
                    renderer.setTargetGain(if (shouldPlayMusic) 1f else 0f)
                    renderer.renderBlock(pcm)
                    track.write(pcm, 0, pcm.size)

                    if (!shouldPlayMusic) {
                        silentFrames += chunkFrames
                        if (silentFrames > KitchenAudioSynth.SAMPLE_RATE) {
                            track.pause()
                            break
                        }
                    } else {
                        silentFrames = 0
                    }
                }
            }
        }
    }

    fun release() {
        released = true
        musicJob?.cancel()
        runCatching {
            musicTrack?.stop()
            musicTrack?.release()
        }
        clickTracks.indices.forEach { i ->
            runCatching {
                clickTracks[i]?.stop()
                clickTracks[i]?.release()
            }
            clickTracks[i] = null
        }
        musicTrack = null
        scope.cancel()
    }
}
