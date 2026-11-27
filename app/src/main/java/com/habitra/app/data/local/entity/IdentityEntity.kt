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
     */
    fun toDomain(): Identity = Identity(
        id = id,
        name = name,
        colorHex = colorHex,
        totalVotes = totalVotes
    )

    companion object {
        /**
         * Creates Database entity from Domain model.
         */
        fun fromDomain(identity: Identity): IdentityEntity = IdentityEntity(
            id = identity.id,
            name = identity.name,
            colorHex = identity.colorHex,
            totalVotes = identity.totalVotes
        )
    }
}
