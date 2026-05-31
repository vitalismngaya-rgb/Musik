package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val genre: String,
    val language: String, // "Swahili" or "English"
    val prompt: String,
    val lyrics: String = "",
    val vocalStyle: String = "Male - Bongo Flava", // Voice role selected
    val vocalEmotion: String = "Energetic", // Happy, Sad, Romantic, etc.
    val beatTempo: Int = 120,
    val beatSequenceJson: String = "", // Holds step sequencer beat states
    val isFavorite: Boolean = false,
    val isDraft: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val mp3Url: String = "", // Playback path/simulation
    val eqLow: Float = 0.5f,
    val eqMid: Float = 0.5f,
    val eqHigh: Float = 0.5f,
    val applyReverb: Boolean = false,
    val applyDelay: Boolean = false,
    val applyAutoTune: Boolean = false,
    val isMastered: Boolean = false
) : Serializable
