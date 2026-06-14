package com.example

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MinecraftServerDao {
    @Query("SELECT * FROM minecraft_servers ORDER BY id DESC")
    fun getAllServers(): Flow<List<MinecraftServer>>

    @Query("SELECT * FROM minecraft_servers WHERE id = :id")
    suspend fun getServerById(id: Int): MinecraftServer?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServer(server: MinecraftServer): Long

    @Update
    suspend fun updateServer(server: MinecraftServer)

    @Delete
    suspend fun deleteServer(server: MinecraftServer)

    @Query("DELETE FROM minecraft_servers WHERE id = :id")
    suspend fun deleteServerById(id: Int)
}
