package com.habitra.app.domain.model

import kotlinx.serialization.Serializable
import java.util.UUID

/**
 * Identity domain model representing the person the user aspires to become.
 * Based on Atomic Habits: "Every action you take is a vote for the type of person you wish to become."
 *
 * @property id Unique identifier.
 * @property name Aspirated identity title (e.g. "Pembaca Rutin", "Pribadi Disiplin").
 * @property colorHex Accent color for identity badges.
 * @property totalVotes Cumulative votes collected across all completions.
 */
@Serializable
data class Identity(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val colorHex: String = "#76D6A0",
    val totalVotes: Int = 0
)
