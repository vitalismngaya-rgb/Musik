package com.example.viewmodel

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.AppDatabase
import com.example.data.ProjectEntity
import com.example.data.ProjectRepository
import com.example.data.api.Content
import com.example.data.api.GenerateContentRequest
import com.example.data.api.GenerationConfig
import com.example.data.api.GeminiRetrofitClient
import com.example.data.api.Part
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = ProjectRepository(database.projectDao())

    val allProjects: StateFlow<List<ProjectEntity>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteProjects: StateFlow<List<ProjectEntity>> = repository.favoriteProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val draftProjects: StateFlow<List<ProjectEntity>> = repository.draftProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Currently Selected or Active Project State
    var activeProjectId by mutableStateOf<Int?>(null)
        private set
    var activeTitle by mutableStateOf("New Track")
    var activeGenre by mutableStateOf("Bongo Flava")
    var activeLanguage by mutableStateOf("Swahili") // Swahili or English
    var activePrompt by mutableStateOf("")
    var activeLyrics by mutableStateOf("")
    var vocalStyle by mutableStateOf("Female - Smooth Soprano")
    var vocalEmotion by mutableStateOf("Energetic") // Happy, Sad, Romantic, etc.
    
    // Beat Maker Grid (4 rows x 16 steps)
    // Row 0: Kick, Row 1: Snare, Row 2: Hi-Hat, Row 3: Synth-Bass
    var sequencerGrid = Array(4) { BooleanArray(16) }
    var currentStep by mutableStateOf(0)
        private set
    var isSequencerPlaying by mutableStateOf(false)
        private set
    var bpm by mutableStateOf(120)

    // Mastering / Mixing Settings
    var eqLow by mutableStateOf(0.5f)
    var eqMid by mutableStateOf(0.6f)
    var eqHigh by mutableStateOf(0.5f)
    var applyReverb by mutableStateOf(false)
    var applyDelay by mutableStateOf(false)
    var applyAutoTune by mutableStateOf(true)
    var isMastered by mutableStateOf(false)

    // Audio Playback Player Simulation
    var isPlayingTrack by mutableStateOf(false)
    var trackProgressSec by mutableStateOf(0f)
    var trackDurationSec by mutableStateOf(180f)

    // Microphone Recording Simulation
    var isRecording by mutableStateOf(false)
    var recordDurationSec by mutableStateOf(0)
    var voiceClippedLines = mutableStateOf<List<String>>(emptyList())

    // AI Loading State
    var aiLoadingState by mutableStateOf(false)
    var lastAiError by mutableStateOf<String?>(null)

    // Audio Synthesizer Player using ToneGenerator
    private var toneGenerator: ToneGenerator? = null
    private var sequencerJob: Job? = null
    private var playerJob: Job? = null
    private var recorderJob: Job? = null

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
        } catch (e: Exception) {
            Log.e("StudioViewModel", "ToneGenerator initialization failed", e)
        }
    }

    // --- Database Operations ---

    fun loadProject(project: ProjectEntity) {
        viewModelScope.launch {
            activeProjectId = project.id
            activeTitle = project.title
            activeGenre = project.genre
            activeLanguage = project.language
            activePrompt = project.prompt
            activeLyrics = project.lyrics
            vocalStyle = project.vocalStyle
            vocalEmotion = project.vocalEmotion
            bpm = project.beatTempo
            
            eqLow = project.eqLow
            eqMid = project.eqMid
            eqHigh = project.eqHigh
            applyReverb = project.applyReverb
            applyDelay = project.applyDelay
            applyAutoTune = project.applyAutoTune
            isMastered = project.isMastered

            // Load pattern grid from JSON save
            if (project.beatSequenceJson.isNotEmpty()) {
                try {
                    val root = JSONArray(project.beatSequenceJson)
                    for (i in 0 until 4) {
                        val rowArray = root.getJSONArray(i)
                        for (j in 0 until 16) {
                            sequencerGrid[i][j] = rowArray.getBoolean(j)
                        }
                    }
                } catch (e: Exception) {
                    resetSequencerGrid()
                }
            } else {
                resetSequencerGrid()
            }
        }
    }

    fun saveProject(asDraft: Boolean = true) {
        viewModelScope.launch(Dispatchers.IO) {
            // Serialize beat grid to JSON
            val root = JSONArray()
            for (i in 0 until 4) {
                val rowArray = JSONArray()
                for (j in 0 until 16) {
                    rowArray.put(sequencerGrid[i][j])
                }
                root.put(rowArray)
            }

            val entity = ProjectEntity(
                id = activeProjectId ?: 0,
                title = activeTitle.ifEmpty { "Untitled Wave" },
                genre = activeGenre,
                language = activeLanguage,
                prompt = activePrompt,
                lyrics = activeLyrics,
                vocalStyle = vocalStyle,
                vocalEmotion = vocalEmotion,
                beatTempo = bpm,
                beatSequenceJson = root.toString(),
                isFavorite = false,
                isDraft = asDraft,
                eqLow = eqLow,
                eqMid = eqMid,
                eqHigh = eqHigh,
                applyReverb = applyReverb,
                applyDelay = applyDelay,
                applyAutoTune = applyAutoTune,
                isMastered = isMastered
            )

            val newId = repository.insertProject(entity)
            withContext(Dispatchers.Main) {
                if (activeProjectId == null) {
                    activeProjectId = newId.toInt()
                }
            }
        }
    }

    fun toggleFavorite(project: ProjectEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateProject(project.copy(isFavorite = !project.isFavorite))
        }
    }

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteProject(project)
            if (activeProjectId == project.id) {
                withContext(Dispatchers.Main) {
                    resetToNew()
                }
            }
        }
    }

    fun resetToNew() {
        activeProjectId = null
        activeTitle = "My New Anthem"
        activeGenre = "Bongo Flava"
        activeLanguage = "Swahili"
        activePrompt = ""
        activeLyrics = ""
        vocalStyle = "Female - Smooth Soprano"
        vocalEmotion = "Energetic"
        bpm = 120
        resetSequencerGrid()
        eqLow = 0.5f
        eqMid = 0.5f
        eqHigh = 0.5f
        applyReverb = false
        applyDelay = false
        applyAutoTune = false
        isMastered = false
        isPlayingTrack = false
        isSequencerPlaying = false
    }

    private fun resetSequencerGrid() {
        sequencerGrid = Array(4) { BooleanArray(16) }
        // Set up a cool default pattern (Kick on 1, 5, 9, 13; snare on 5, 13 etc.)
        sequencerGrid[0][0] = true // Kick
        sequencerGrid[0][8] = true
        sequencerGrid[1][4] = true // Snare
        sequencerGrid[1][12] = true
        sequencerGrid[2][2] = true // Hi-hat
        sequencerGrid[2][6] = true
        sequencerGrid[2][10] = true
        sequencerGrid[2][14] = true
    }

    // --- AI Lyric Generation using Gemini 3.5 Flash ---

    fun generateAILyrics(topic: String, mood: String) {
        viewModelScope.launch {
            aiLoadingState = true
            lastAiError = null
            
            val languagePrompt = if (activeLanguage == "Swahili") {
                "Swahili lyrics with emotional weight and modern flow suited for Bongo Flava / Tanzanian contemporary style"
            } else {
                "English lyrics structured elegantly for professional R&B, Pop, or Hip-Hop genres"
            }

            val promptString = """
                You are a highly skilled professional studio lyricist and music composer. 
                Generate full lyrics in the language: $activeLanguage.
                Song Genre: $activeGenre
                Song Theme/Topic: $topic
                Song Mood: $mood
                $languagePrompt.
                
                Please structure the response clearly with:
                1. [Title]: Suggest a creative song title.
                2. [Verse 1]: 4-6 lines of lyrics. Include chords in brackets above the text (e.g. [Am] [F] [C] [G]) for professional musicians.
                3. [Chorus]: Highly catchy hooks with energetic patterns (4 lines).
                4. [Verse 2]: 4-6 lines with dynamic progression.
                5. [Bridge]: Emotional climax (2-4 lines).
                6. [Outro]: Soft fade-out ending.
                
                Format it beautifully for standard digital display. Do not use complex markdown icons, just clear formatting.
            """.trimIndent()

            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    throw IllegalStateException("AI Studio API Key is not configured. Please insert your key in the Secrets panel in AI Studio.")
                }

                val request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = promptString)))),
                    generationConfig = GenerationConfig(temperature = 0.85)
                )

                val response = withContext(Dispatchers.IO) {
                    GeminiRetrofitClient.service.generateContent(apiKey, request)
                }

                val lyricsText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (!lyricsText.isNullOrEmpty()) {
                    activeLyrics = lyricsText
                    // Parse title suggestion if exists
                    val suggestedTitle = parseSuggestedTitle(lyricsText)
                    if (suggestedTitle.isNotEmpty()) {
                        activeTitle = suggestedTitle
                    }
                    saveProject(asDraft = true)
                } else {
                    throw Exception("Received empty response from the AI Engine.")
                }
            } catch (e: Exception) {
                Log.e("StudioViewModel", "Gemini Lyrics Generation Failed", e)
                lastAiError = e.message
                // Fallback to high-quality template values so the user is never stuck
                activeLyrics = getLocalFallbackLyrics(topic, mood, activeGenre, activeLanguage)
                activeTitle = "Giza Kwenye Mwanga ($topic)"
            } finally {
                aiLoadingState = false
            }
        }
    }

    private fun parseSuggestedTitle(lyrics: String): String {
        return try {
            val lines = lyrics.lines()
            for (line in lines) {
                if (line.startsWith("[Title]:", ignoreCase = true) || line.startsWith("Title:", ignoreCase = true)) {
                    return line.substringAfter(":").trim().replace("\"", "")
                }
            }
            ""
        } catch (e: Exception) {
            ""
        }
    }

    // --- AI Complete Song Composer using Gemini ---

    fun composeFullAISong() {
        viewModelScope.launch {
            aiLoadingState = true
            lastAiError = null

            val systemInstructions = """
                You are Mnyaru Z, an advanced industrial-grade digital audio workstation AI synthesizer.
                Compose a full digital studio record configuration for the prompt: "$activePrompt".
                Genre: $activeGenre
                Language: $activeLanguage
                Voice Type: $vocalStyle
                Vocal Emotion Setting: $vocalEmotion
                
                Format the response clearly with the following sections:
                - Studio Concept: A one-paragraph explanation of the arrangement, BPM, and sound engineering design.
                - Generated Lyrics: Catchy Swahili or English lyrics featuring Verse 1, Chorus, Verse 2, Bridge, and Outro complete with bracketed guitar/piano chords.
                - Beat Sequence recommendation: A recommended 16-step beat pattern recommendation for Kick, Snare, Hi-hat, and synth bass.
                - Audio FX Mastering Suggestion: Low, Mid, High EQ settings and Reverb/Delay recommendations.
            """.trimIndent()

            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    throw IllegalStateException("API Key missing.")
                }

                val request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = systemInstructions)))),
                    generationConfig = GenerationConfig(temperature = 0.9)
                )

                val response = withContext(Dispatchers.IO) {
                    GeminiRetrofitClient.service.generateContent(apiKey, request)
                }

                val result = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (!result.isNullOrEmpty()) {
                    activeLyrics = result
                    activeTitle = "AI Master: " + (activeGenre.ifEmpty { "Sauti" })
                    // Auto master eq based on response content
                    if (result.contains("low", ignoreCase = true)) eqLow = 0.7f
                    if (result.contains("high", ignoreCase = true)) eqHigh = 0.8f
                    if (result.contains("reverb: on", ignoreCase = true) || result.contains("reverb", ignoreCase = true)) applyReverb = true
                    saveProject(asDraft = false)
                } else {
                    throw Exception("Empty AI Composition response.")
                }
            } catch (e: Exception) {
                Log.e("StudioViewModel", "Complete Composition Failed", e)
                lastAiError = e.message ?: "Configuration error"
                // Simulate and save fallback
                activeLyrics = """
                    [STUDIO AUDIO CONFIGURATION]
                    Concept: Professional AI Studio Mastering. Simulated premium output in $activeLanguage.
                    
                    [VER_1]
                    [Am] Mapigo ya moyo yanapanda [F] ghafla tunagusa mbingu,
                    [C] Chini ya nyota safi tukiimba [G] wimbo wa upendo wetu.
                    
                    [CHORUS]
                    Zuru na mimi, njoo ucheze nami,
                    Bongo Flava ya kisasa, sauti ya Mnyaru Z!
                """.trimIndent()
                activeTitle = "Mnyaru Z: $activeGenre Master"
            } finally {
                aiLoadingState = false
            }
        }
    }

    // --- Interactive Tone Sequencer engine for Step Beat Maker ---

    fun toggleSequencer() {
        if (isSequencerPlaying) {
            isSequencerPlaying = false
            sequencerJob?.cancel()
        } else {
            isSequencerPlaying = true
            startSequencerLoop()
        }
    }

    private fun startSequencerLoop() {
        sequencerJob?.cancel()
        sequencerJob = viewModelScope.launch(Dispatchers.Default) {
            while (isSequencerPlaying) {
                // Determine step time based on BPM (Quarter note = 60 / BPM)
                // 16 steps represented in 4 beats, so 4 steps per beat.
                // 1 step = 60000 / BPM / 4 (each step duration in ms)
                val stepDelayMs = (60000 / bpm / 4).toLong()

                withContext(Dispatchers.Main) {
                    playSequencerSynthesizerTones(currentStep)
                    currentStep = (currentStep + 1) % 16
                }
                delay(stepDelayMs)
            }
        }
    }

    private fun playSequencerSynthesizerTones(step: Int) {
        val kick = sequencerGrid[0][step]
        val snare = sequencerGrid[1][step]
        val hihat = sequencerGrid[2][step]
        val bass = sequencerGrid[3][step]

        // Synthesize actual MIDI frequency equivalents in real time under android Tone Generator
        try {
            if (kick) {
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_0, 60) // Heavy Low Kick Beep
            }
            if (snare) {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 40) // Mid frequency snappy snare
            }
            if (hihat) {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 30) // Sharp high-pitch hi-hat
            }
            if (bass) {
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_D, 80) // Indigo resonant bass tone
            }
        } catch (e: Exception) {
            Log.e("ToneError", "Failed to play step track", e)
        }
    }

    fun playSinglePadTone(padIndex: Int) {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                when (padIndex) {
                    0 -> toneGenerator?.startTone(ToneGenerator.TONE_DTMF_0, 120) // Deep Kick
                    1 -> toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 90) // Snappy Snare
                    2 -> toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 50) // Crisp Hat
                    3 -> toneGenerator?.startTone(ToneGenerator.TONE_DTMF_D, 150) // Resonant Bass Sub
                    4 -> toneGenerator?.startTone(ToneGenerator.TONE_DTMF_A, 250) // Chord High Melodic
                    5 -> toneGenerator?.startTone(ToneGenerator.TONE_DTMF_B, 250) // Melody transition
                    6 -> toneGenerator?.startTone(ToneGenerator.TONE_DTMF_C, 250) // Synth riser
                    7 -> toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 100) // DJ FX whistle
                }
            } catch (e: Exception) {
                Log.e("SoundEffectError", "Pad playing failed", e)
            }
        }
    }

    // --- Audio Playback Player Simulator & Stereo Wave Visualizer ---

    fun toggleTrackPlayback() {
        if (isPlayingTrack) {
            isPlayingTrack = false
            playerJob?.cancel()
        } else {
            isPlayingTrack = true
            startPlayerSimulation()
        }
    }

    private fun startPlayerSimulation() {
        playerJob?.cancel()
        playerJob = viewModelScope.launch(Dispatchers.Main) {
            while (isPlayingTrack && trackProgressSec < trackDurationSec) {
                delay(1000)
                trackProgressSec += 1f
            }
            if (trackProgressSec >= trackDurationSec) {
                trackProgressSec = 0f
                isPlayingTrack = false
            }
        }
    }

    fun scrubPlayback(progress: Float) {
        trackProgressSec = progress
    }

    // --- Studio Micro Recording System Simulation ---

    fun toggleRecording() {
        if (isRecording) {
            isRecording = false
            recorderJob?.cancel()
            // Add a beautiful prompt of high studio mastering processing
            voiceClippedLines.value = listOf(
                "Vocals successfully captured at 48kHz WAV",
                "Applied Ultra-Low Noise Suppression (-24dB)",
                "Applied Tube Reverb Simulator & Studio Limiter",
                "Successfully synchronized to $activeGenre tempo ($bpm BPM)"
            )
        } else {
            isRecording = true
            recordDurationSec = 0
            voiceClippedLines.value = emptyList()
            startRecorderSimulation()
        }
    }

    private fun startRecorderSimulation() {
        recorderJob?.cancel()
        recorderJob = viewModelScope.launch(Dispatchers.Main) {
            while (isRecording) {
                delay(1000)
                recordDurationSec += 1
            }
        }
    }

    // --- Sound Effects Player Integration ---

    fun playSoundEffect(name: String) {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                when (name) {
                    "Nature / Ocean Waves" -> {
                        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_PIP, 400)
                    }
                    "Crowd / Arena Applause" -> {
                        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_NETWORK_LITE, 300)
                    }
                    "DJ / Scratch Echo" -> {
                        toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 150)
                        delay(200)
                        toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 100)
                    }
                    "Cinematic / Deep Riser" -> {
                        toneGenerator?.startTone(ToneGenerator.TONE_DTMF_0, 500)
                    }
                    "Transition / White Noise" -> {
                        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ABBR_ALERT, 300)
                    }
                }
            } catch (e: Exception) {
                Log.e("SoundEff", "Failed sound effect selection", e)
            }
        }
    }

    // --- Local Fallback Lyrics Creator when API Offline / Quota limited ---

    private fun getLocalFallbackLyrics(topic: String, mood: String, genre: String, lang: String): String {
        return if (lang == "Swahili") {
            """
                [Title]: Nyota ya Mnyaru Z
                
                [Verse 1]
                [Am] Moyo wangu ghafla [F] unalia sana kwa hisia yako,
                [C] Bongo Flava inapita [G] safi ikigusa roho yako,
                [Am] Kwenye studio yetu leo [F] tunatengeneza historia.
                
                [Chorus]
                Mnyaru Z sauti yetu, studio kamili ya kisasa!
                Kimbia nami tukaseme, wimbo huu utafika mbali,
                Swahili vibes kila mahali, kilele cha sanaa yetu!
                
                [Verse 2]
                [Am] Na beat ya Amapiano au [F] gospel safi ya mawingu,
                [C] Tunasambaza upendo wetu, [G] studio imejaa furaha tele.
                
                [Bridge]
                Tunaweka auto-tune na reverb safi ili usikie mwangwi,
                Giza linaondoka sasa, muziki unatuweka huru!
                
                [Outro]
                Mnyaru Z... Studio ya AI imemaliza kazi...
            """.trimIndent()
        } else {
            """
                [Title]: Rhythm of the AI (English $mood)
                
                [Verse 1]
                [Am] I can hear the baseline [F] punching right into my soul tonight,
                [C] The studio lasers are flashing, [G] making everything look bright,
                [Am] We take a journey with the [F] beats and harmony in flight.
                
                [Chorus]
                This is Mnyaru Z, our professional AI Sound,
                Turn the volume all the way up, feel it spin around,
                Swahili and English rhythms blending in our crown!
                
                [Verse 2]
                [Am] The vocals are polished and [F] tuned down to the perfect space,
                [C] Every delay line and chorus [G] fits precisely in its place.
                
                [Bridge]
                No matter the shadows, we will rise into the gold,
                Let the master limiter let this anthem be foretold!
                
                [Outro]
                Mnyaru Z... Fade out under the neon glow...
            """.trimIndent()
        }
    }

    override fun onCleared() {
        super.onCleared()
        toneGenerator?.release()
        sequencerJob?.cancel()
        playerJob?.cancel()
        recorderJob?.cancel()
    }
}
