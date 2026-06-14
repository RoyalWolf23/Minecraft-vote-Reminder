package com.example

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "minecraft_servers")
data class MinecraftServer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val voteUrl: String,
    val resetIntervalHours: Int, // Reset interval in hours
    val lastVotedTimestamp: Long? = null, // epoch millis when the user last clicked "Vote"
    val isNotificationEnabled: Boolean = true,
    val voteCount: Int = 0
) {
    /**
     * Checks if the voting interval has expired.
     */
    fun isVoteReady(): Boolean {
        if (lastVotedTimestamp == null) return true
        val resetIntervalMillis = resetIntervalHours * 60 * 60 * 1000L
        val timePassed = System.currentTimeMillis() - lastVotedTimestamp
        return timePassed >= resetIntervalMillis
    }

    /**
     * Calculates the remaining time before the next vote is available, in milliseconds.
     */
    fun timeRemainingMillis(): Long {
        if (lastVotedTimestamp == null) return 0L
        val resetIntervalMillis = resetIntervalHours * 60 * 60 * 1000L
        val timePassed = System.currentTimeMillis() - lastVotedTimestamp
        val remaining = resetIntervalMillis - timePassed
        return if (remaining > 0) remaining else 0L
    }
}
