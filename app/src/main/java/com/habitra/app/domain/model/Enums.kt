package com.habitra.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Routine block classification for habit stacking.
 * Helps users organize habits based on natural daily rhythms.
 */
@Serializable
enum class RoutineBlock(val displayName: String) {
    PAGI("Pagi"),
    SIANG("Siang"),
    SORE("Sore"),
    MALAM("Malam")
}

/**
 * Type of habit completion input.
 */
@Serializable
enum class InputType(val displayName: String) {
    BINARY("Binary (Selesai/Belum)"),
    COUNTER("Counter (Kuantitas)")
}

/**
 * Level of completion achieved for a habit on a specific date.
 * Enforces the two-minute rule: Mini completion holds equal psychological value for identity reinforcement.
 */
@Serializable
enum class CompletionLevel {
    NONE,
    MINI,
    IDEAL
}
