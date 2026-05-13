package com.kabaddiarena.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.client.generativeai.GenerativeModel
import com.kabaddiarena.data.database.KabaddiDatabase
import com.kabaddiarena.data.entities.Match
import com.kabaddiarena.data.entities.MatchStats
import com.kabaddiarena.data.entities.User
import com.kabaddiarena.data.repository.KabaddiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class KabaddiViewModel(application: Application) : AndroidViewModel(application) {

    private val db = KabaddiDatabase.getDatabase(application)
    private val repository = KabaddiRepository(db.userDao(), db.matchDao(), db.matchStatsDao())

    // Auth state
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    // Match state
    private val _currentMatchId = MutableStateFlow<Int?>(null)
    val currentMatchId: StateFlow<Int?> = _currentMatchId.asStateFlow()

    private val _currentStats = MutableStateFlow<MatchStats?>(null)
    val currentStats: StateFlow<MatchStats?> = _currentStats.asStateFlow()

    // Match history — scoped to the currently logged-in user
    val allMatches: StateFlow<List<Match>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) repository.getAllMatches(user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI summary
    private val _aiSummary = MutableStateFlow<String>("Generating summary...")
    val aiSummary: StateFlow<String> = _aiSummary.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Heatmap points stored as list of JSONObjects
    private val _heatmapPoints = MutableStateFlow<List<Triple<Float, Float, String>>>(emptyList())
    val heatmapPoints: StateFlow<List<Triple<Float, Float, String>>> = _heatmapPoints.asStateFlow()

    fun signUp(name: String, email: String, mobile: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val user = User(name = name, email = email, mobile = mobile, passwordHash = password.hashCode().toString())
                val id = repository.insertUser(user)
                _currentUser.value = user.copy(id = id.toInt())
                _authError.value = null
                onSuccess()
            } catch (e: Exception) {
                _authError.value = "Sign up failed: ${e.message}"
            }
        }
    }

    fun login(emailOrMobile: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val user = repository.getUserByEmailOrMobile(emailOrMobile)
            if (user != null && user.passwordHash == password.hashCode().toString()) {
                _currentUser.value = user
                _authError.value = null
                onSuccess()
            } else {
                _authError.value = "Invalid credentials. Please try again."
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _currentMatchId.value = null
        _currentStats.value = null
    }

    fun startMatch(match: Match, onSuccess: (Int) -> Unit) {
        viewModelScope.launch {
            val userId = _currentUser.value?.id ?: return@launch
            val matchWithUser = match.copy(userId = userId)  // FIX: stamp userId on the match
            val matchId = repository.insertMatch(matchWithUser).toInt()
            val stats = MatchStats(matchId = matchId)
            repository.insertStats(stats)
            _currentMatchId.value = matchId
            _currentStats.value = stats.copy(id = matchId)
            onSuccess(matchId)
        }
    }

    fun loadStats(matchId: Int) {
        viewModelScope.launch {
            val stats = repository.getStatsByMatchId(matchId)
            _currentStats.value = stats
            stats?.heatmapData?.let { json ->
                val points = mutableListOf<Triple<Float, Float, String>>()
                val arr = JSONArray(json)
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    points.add(Triple(obj.getDouble("x").toFloat(), obj.getDouble("y").toFloat(), obj.getString("type")))
                }
                _heatmapPoints.value = points
            }
        }
    }

    fun recordRaidAction(matchId: Int, action: String, x: Float = 0.5f, y: Float = 0.5f) {
        viewModelScope.launch {
            val stats = repository.getStatsByMatchId(matchId) ?: return@launch
            val updated = when (action) {
                "TOUCH_POINT" -> stats.copy(
                    totalRaids = stats.totalRaids + 1,
                    successfulRaids = stats.successfulRaids + 1,
                    raidPoints = stats.raidPoints + 1
                )
                "BONUS_POINT" -> stats.copy(
                    totalRaids = stats.totalRaids + 1,
                    successfulRaids = stats.successfulRaids + 1,
                    bonusPoints = stats.bonusPoints + 1,
                    raidPoints = stats.raidPoints + 1
                )
                "SUPER_RAID" -> stats.copy(
                    totalRaids = stats.totalRaids + 1,
                    successfulRaids = stats.successfulRaids + 1,
                    superRaids = stats.superRaids + 1,
                    raidPoints = stats.raidPoints + 2
                )
                "EMPTY_RAID" -> stats.copy(
                    totalRaids = stats.totalRaids + 1,
                    emptyRaids = stats.emptyRaids + 1
                )
                "FAILED_RAID" -> stats.copy(
                    totalRaids = stats.totalRaids + 1,
                    failedRaids = stats.failedRaids + 1
                )
                else -> stats
            }
            // Add heatmap point
            val heatType = when (action) {
                "TOUCH_POINT", "BONUS_POINT", "SUPER_RAID" -> "success"
                "FAILED_RAID", "EMPTY_RAID" -> "failed"
                else -> "neutral"
            }
            val currentPoints = _heatmapPoints.value.toMutableList()
            currentPoints.add(Triple(x, y, heatType))
            _heatmapPoints.value = currentPoints

            val jsonArr = JSONArray()
            currentPoints.forEach { (px, py, type) ->
                val obj = JSONObject()
                obj.put("x", px); obj.put("y", py); obj.put("type", type)
                jsonArr.put(obj)
            }
            repository.updateStats(updated.copy(heatmapData = jsonArr.toString()))
            _currentStats.value = updated
        }
    }

    fun recordTackleAction(matchId: Int, action: String) {
        viewModelScope.launch {
            val stats = repository.getStatsByMatchId(matchId) ?: return@launch
            val updated = when (action) {
                "SUCCESSFUL_TACKLE" -> stats.copy(
                    totalTackles = stats.totalTackles + 1,
                    successfulTackles = stats.successfulTackles + 1,
                    tacklePoints = stats.tacklePoints + 1
                )
                "FAILED_TACKLE" -> stats.copy(
                    totalTackles = stats.totalTackles + 1,
                    failedTackles = stats.failedTackles + 1
                )
                "SUPER_TACKLE" -> stats.copy(
                    totalTackles = stats.totalTackles + 1,
                    successfulTackles = stats.successfulTackles + 1,
                    superTackles = stats.superTackles + 1,
                    tacklePoints = stats.tacklePoints + 2
                )
                else -> stats
            }
            repository.updateStats(updated)
            _currentStats.value = updated
        }
    }

    fun generateAISummary(matchId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val stats = repository.getStatsByMatchId(matchId)
            if (stats == null) {
                _aiSummary.value = "No stats available for summary."
                _isLoading.value = false
                return@launch
            }
            val raidSuccessRate = if (stats.totalRaids > 0)
                (stats.successfulRaids.toFloat() / stats.totalRaids * 100).toInt() else 0
            val tackleSuccessRate = if (stats.totalTackles > 0)
                (stats.successfulTackles.toFloat() / stats.totalTackles * 100).toInt() else 0

            val prompt = """
                Analyze this Kabaddi player's performance and give a concise professional summary (3-4 sentences):
                Raider Stats: Total Raids=${stats.totalRaids}, Successful=${stats.successfulRaids}, 
                Failed=${stats.failedRaids}, Empty=${stats.emptyRaids}, Super Raids=${stats.superRaids},
                Bonus Points=${stats.bonusPoints}, Total Raid Points=${stats.raidPoints},
                Raid Success Rate=${raidSuccessRate}%
                Defender Stats: Total Tackles=${stats.totalTackles}, Successful=${stats.successfulTackles},
                Failed=${stats.failedTackles}, Super Tackles=${stats.superTackles},
                Tackle Points=${stats.tacklePoints}, Tackle Success Rate=${tackleSuccessRate}%
                Focus on strengths, areas of improvement, and overall performance assessment.
            """.trimIndent()

            try {
                val model = GenerativeModel(
                    modelName = "gemini-1.5-flash",
                    apiKey = "YOUR_GEMINI_API_KEY_HERE"
                )
                val response = model.generateContent(prompt)
                val summary = response.text ?: "Performance analysis unavailable."
                _aiSummary.value = summary
                repository.updateStats(stats.copy(aiSummary = summary))
            } catch (e: Exception) {
                // Fallback summary without AI
                _aiSummary.value = buildFallbackSummary(stats, raidSuccessRate, tackleSuccessRate)
            }
            _isLoading.value = false
        }
    }

    private fun buildFallbackSummary(stats: MatchStats, raidRate: Int, tackleRate: Int): String {
        return "Player completed ${stats.totalRaids} raids with a ${raidRate}% success rate, " +
                "earning ${stats.raidPoints} raid points including ${stats.superRaids} super raids. " +
                "Defensively, ${stats.totalTackles} tackles were attempted with a ${tackleRate}% success rate " +
                "and ${stats.tacklePoints} tackle points. " +
                if (raidRate > 60) "Strong raiding performance shown." else "Room for improvement in raiding technique."
    }


    fun loadLatestHeatmap() {
        viewModelScope.launch {
            try {
                val userId = _currentUser.value?.id ?: return@launch
                val latest = repository.getLatestStats(userId)
                if (latest != null) {
                    _currentStats.value = latest
                    val points = mutableListOf<Triple<Float, Float, String>>()
                    val arr = JSONArray(latest.heatmapData)
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        points.add(Triple(obj.getDouble("x").toFloat(), obj.getDouble("y").toFloat(), obj.getString("type")))
                    }
                    _heatmapPoints.value = points
                } else {
                    _heatmapPoints.value = emptyList()
                    _currentStats.value = null
                }
            } catch (e: Exception) {
                _heatmapPoints.value = emptyList()
            }
        }
    }

    fun deleteMatch(matchId: Int) {
        viewModelScope.launch {
            val match = repository.getMatchById(matchId) ?: return@launch
            repository.deleteStatsByMatchId(matchId)
            repository.deleteMatch(match)
        }
    }
}
