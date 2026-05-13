package com.kabaddiarena.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val mobile: String,
    val passwordHash: String,
    val role: String = "player"   // "player", "coach", "analyst"
)

@Entity(tableName = "matches")
data class Match(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int = 0,  // FIX: scope matches to the logged-in user
    val playerName: String,
    val opponentTeam: String,
    val matchDate: String,
    val matchTime: String,
    val matchLocation: String = "",
    val videoUri: String = "",
    val youtubeLink: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "match_stats")
data class MatchStats(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val matchId: Int,
    // Raider stats
    val totalRaids: Int = 0,
    val successfulRaids: Int = 0,
    val failedRaids: Int = 0,
    val emptyRaids: Int = 0,
    val bonusPoints: Int = 0,
    val raidPoints: Int = 0,
    val superRaids: Int = 0,
    // Defender stats
    val totalTackles: Int = 0,
    val successfulTackles: Int = 0,
    val failedTackles: Int = 0,
    val superTackles: Int = 0,
    val tacklePoints: Int = 0,
    // AI Summary
    val aiSummary: String = "",
    // Heatmap data stored as JSON string
    val heatmapData: String = "[]"
)

data class HeatmapPoint(
    val x: Float,
    val y: Float,
    val type: String // "success", "failed", "bonus"
)
