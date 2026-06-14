package com.example

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(tableName = "vote_events")
data class VoteEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val serverId: Int,
    val serverName: String,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun getFormattedDateTime(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
