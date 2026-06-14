package com.example

import kotlinx.coroutines.flow.Flow

class MinecraftServerRepository(
    private val dao: MinecraftServerDao,
    private val voteDao: VoteEventDao
) {
    val allServers: Flow<List<MinecraftServer>> = dao.getAllServers()
    val allVoteEvents: Flow<List<VoteEvent>> = voteDao.getAllVoteEvents()

    suspend fun getServerById(id: Int): MinecraftServer? {
        return dao.getServerById(id)
    }

    suspend fun insertServer(server: MinecraftServer): Long {
        return dao.insertServer(server)
    }

    suspend fun updateServer(server: MinecraftServer) {
        dao.updateServer(server)
    }

    suspend fun deleteServer(server: MinecraftServer) {
        dao.deleteServer(server)
    }

    suspend fun deleteServerById(id: Int) {
        dao.deleteServerById(id)
        voteDao.deleteVoteEventsForServer(id)
    }

    suspend fun insertVoteEvent(event: VoteEvent): Long {
        return voteDao.insertVoteEvent(event)
    }

    suspend fun clearHistory() {
        voteDao.deleteAllVoteEvents()
    }
}
