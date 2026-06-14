package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MinecraftViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MinecraftServerRepository
    val allServers: StateFlow<List<MinecraftServer>>
    val allVoteEvents: StateFlow<List<VoteEvent>>
    
    // A secondary reactive ticking Flow signaling the UI to update the countdowns every second
    private val _ticker = MutableStateFlow(System.currentTimeMillis())
    val ticker: StateFlow<Long> = _ticker.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        val dao = db.minecraftServerDao()
        val voteDao = db.voteEventDao()
        repository = MinecraftServerRepository(dao, voteDao)
        
        allServers = repository.allServers.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allVoteEvents = repository.allVoteEvents.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Continuously refresh the live UI clock in the background
        viewModelScope.launch {
            while (true) {
                delay(1000)
                _ticker.value = System.currentTimeMillis()
            }
        }
    }

    fun addServer(name: String, voteUrl: String, resetIntervalHours: Int) {
        viewModelScope.launch {
            val server = MinecraftServer(
                name = name,
                voteUrl = voteUrl,
                resetIntervalHours = resetIntervalHours
            )
            repository.insertServer(server)
        }
    }

    fun deleteServer(serverId: Int) {
        viewModelScope.launch {
            AlarmScheduler.cancelVoteAlarm(getApplication(), serverId)
            repository.deleteServerById(serverId)
        }
    }

    /**
     * Mark a server as voted, updates the local database timestamp, and schedules a push notification.
     */
    fun markAsVoted(server: MinecraftServer) {
        val now = System.currentTimeMillis()
        val updatedServer = server.copy(
            lastVotedTimestamp = now,
            voteCount = server.voteCount + 1
        )
        viewModelScope.launch {
            repository.updateServer(updatedServer)
            
            // Record the vote history item
            val event = VoteEvent(
                serverId = server.id,
                serverName = server.name,
                timestamp = now
            )
            repository.insertVoteEvent(event)

            if (updatedServer.isNotificationEnabled) {
                AlarmScheduler.scheduleVoteAlarm(getApplication(), updatedServer)
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    /**
     * Toggles alarm reminders for a specific server and automatically synchronizes system alarms.
     */
    fun toggleNotification(server: MinecraftServer, enabled: Boolean) {
        val updatedServer = server.copy(isNotificationEnabled = enabled)
        viewModelScope.launch {
            repository.updateServer(updatedServer)
            if (enabled) {
                if (updatedServer.lastVotedTimestamp != null && !updatedServer.isVoteReady()) {
                    AlarmScheduler.scheduleVoteAlarm(getApplication(), updatedServer)
                }
            } else {
                AlarmScheduler.cancelVoteAlarm(getApplication(), server.id)
            }
        }
    }
}
