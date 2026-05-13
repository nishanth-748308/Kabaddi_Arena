package com.kabaddiarena.data.repository

import com.kabaddiarena.data.dao.MatchDao
import com.kabaddiarena.data.dao.MatchStatsDao
import com.kabaddiarena.data.dao.UserDao
import com.kabaddiarena.data.entities.Match
import com.kabaddiarena.data.entities.MatchStats
import com.kabaddiarena.data.entities.User
import kotlinx.coroutines.flow.Flow

class KabaddiRepository(
    private val userDao: UserDao,
    private val matchDao: MatchDao,
    private val matchStatsDao: MatchStatsDao
) {
    // User operations
    suspend fun insertUser(user: User): Long = userDao.insertUser(user)
    suspend fun getUserByEmailOrMobile(email: String): User? = userDao.getUserByEmailOrMobile(email)
    suspend fun getUserById(id: Int): User? = userDao.getUserById(id)

    // Match operations
    suspend fun insertMatch(match: Match): Long = matchDao.insertMatch(match)
    suspend fun updateMatch(match: Match) = matchDao.updateMatch(match)
    suspend fun deleteMatch(match: Match) = matchDao.deleteMatch(match)
    fun getAllMatches(userId: Int): Flow<List<Match>> = matchDao.getAllMatches(userId)
    suspend fun getMatchById(id: Int): Match? = matchDao.getMatchById(id)

    // Stats operations
    suspend fun insertStats(stats: MatchStats): Long = matchStatsDao.insertStats(stats)
    suspend fun updateStats(stats: MatchStats) = matchStatsDao.updateStats(stats)
    suspend fun getStatsByMatchId(matchId: Int): MatchStats? = matchStatsDao.getStatsByMatchId(matchId)
    fun getAllStats(): Flow<List<MatchStats>> = matchStatsDao.getAllStats()
    suspend fun getLatestStats(userId: Int): MatchStats? = matchStatsDao.getLatestStats(userId)
    suspend fun deleteStatsByMatchId(matchId: Int) = matchStatsDao.deleteStatsByMatchId(matchId)
}
