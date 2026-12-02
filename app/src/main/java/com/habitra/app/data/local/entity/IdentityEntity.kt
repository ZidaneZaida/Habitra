package com.habitra.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.habitra.app.domain.model.Identity

/**
 * Room Database entity representing an Identity aspiration.
 */
@Entity(tableName = "identities")
data class IdentityEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val colorHex: String,
    val totalVotes: Int
) {
    /**
     * Converts Database entity to Domain model.
     *
     * The legacy `totalVotes` column is intentionally ignored; votes are derived from
     * completion logs instead of being cached here (PRD §6.8).
     */
    fun toDomain(): Identity = Identity(
        id = id,
        name = name,
        colorHex = colorHex
    )

    companion object {
        /**
         * Creates Database entity from Domain model.
         *
         * `totalVotes` is written as 0 because votes are derived from completion logs;
         * the column is kept only so the existing schema stays migratable.
         */
        fun fromDomain(identity: Identity): IdentityEntity = IdentityEntity(
            id = identity.id,
            name = identity.name,
            colorHex = identity.colorHex,
            totalVotes = 0
        )
    }
}
