package com.kabaddiarena.data.dao

import androidx.room.*
import com.kabaddiarena.data.entities.Match
import com.kabaddiarena.data.entities.MatchStats
import com.kabaddiarena.data.entities.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Query("SELECT * FROM users WHERE email = :email OR mobile = :email LIMIT 1")
    suspend fun getUserByEmailOrMobile(email: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Int): User?
}

@Dao
interface MatchDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: Match): Long

    @Update
    suspend fun updateMatch(match: Match)

    @Delete
    suspend fun deleteMatch(match: Match)

    @Query("SELECT * FROM matches WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAllMatches(userId: Int): Flow<List<Match>>

    @Query("SELECT * FROM matches WHERE id = :matchId LIMIT 1")
    suspend fun getMatchById(matchId: Int): Match?
}

@Dao
interface MatchStatsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStats(stats: MatchStats): Long

    @Update
    suspend fun updateStats(stats: MatchStats)

    @Query("SELECT * FROM match_stats WHERE matchId = :matchId LIMIT 1")
    suspend fun getStatsByMatchId(matchId: Int): MatchStats?

    @Query("SELECT * FROM match_stats ORDER BY id DESC")
    fun getAllStats(): Flow<List<MatchStats>>

    @Query("SELECT ms.* FROM match_stats ms INNER JOIN matches m ON ms.matchId = m.id WHERE m.userId = :userId ORDER BY ms.id DESC LIMIT 1")
    suspend fun getLatestStats(userId: Int): MatchStats?

    @Query("DELETE FROM match_stats WHERE matchId = :matchId")
    suspend fun deleteStatsByMatchId(matchId: Int)
}
