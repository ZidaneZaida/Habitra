package com.habitra.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.habitra.app.data.local.entity.IdentityEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Identity database operations.
 */
@Dao
interface IdentityDao {

    /**
     * Observes all identities ordered by total accumulated votes.
     */
    @Query("SELECT * FROM identities ORDER BY totalVotes DESC")
    fun getAllIdentities(): Flow<List<IdentityEntity>>

    /**
     * Inserts or replaces an identity.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIdentity(identity: IdentityEntity)

    /**
     * Increments the vote counter for a specific identity.
     */
    @Query("UPDATE identities SET totalVotes = totalVotes + :voteIncrement WHERE id = :id")
    suspend fun incrementVotes(id: String, voteIncrement: Int = 1)
}
