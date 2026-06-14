package com.example

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VoteEventDao {
    @Query("SELECT * FROM vote_events ORDER BY timestamp DESC")
    fun getAllVoteEvents(): Flow<List<VoteEvent>>

    @Query("SELECT * FROM vote_events WHERE serverId = :serverId ORDER BY timestamp DESC")
    fun getVoteEventsForServer(serverId: Int): Flow<List<VoteEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoteEvent(event: VoteEvent): Long

    @Query("DELETE FROM vote_events WHERE serverId = :serverId")
    suspend fun deleteVoteEventsForServer(serverId: Int)

    @Query("DELETE FROM vote_events")
    suspend fun deleteAllVoteEvents()
}
