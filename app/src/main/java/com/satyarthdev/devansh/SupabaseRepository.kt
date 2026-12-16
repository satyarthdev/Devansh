package com.satyarthdev.devansh

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AuthSession(val accessToken: String, val userId: String, val isAdmin: Boolean)

object SupabaseRepository {
    private const val PROJECT_URL = "https://esetkoqctpiqjgauhkxr.supabase.co"
    private const val PUBLISHABLE_KEY = "sb_publishable_aQ79JFOImSBdyVha3okVng_TOhxJE0S"

    private fun request(path: String, method: String = "GET", body: JSONObject? = null, token: String? = null, prefer: String? = null): String {
        val connection = (URL("$PROJECT_URL/$path").openConnection() as HttpURLConnection)
        try {
            connection.requestMethod = method
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.setRequestProperty("apikey", PUBLISHABLE_KEY)
            connection.setRequestProperty("Accept", "application/json")
            if (token != null) connection.setRequestProperty("Authorization", "Bearer $token")
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                if (prefer != null) connection.setRequestProperty("Prefer", prefer)
                connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader()?.use { it.readText() } ?: ""
            if (code !in 200..299) {
                val message = runCatching { JSONObject(response).optString("msg").ifBlank { JSONObject(response).optString("message") } }.getOrDefault("")
                throw IllegalStateException(message.ifBlank { "Server request failed (HTTP $code)" })
            }
            return response
        } finally { connection.disconnect() }
    }

    suspend fun register(username: String, uid: String, password: String): String = withContext(Dispatchers.IO) {
        val body = JSONObject().put("username", username).put("player_uid", uid).put("password", password)
        val response = request("functions/v1/devansh-register", "POST", body)
        JSONObject(response).optString("message", "Account created")
    }

    suspend fun signIn(username: String, uid: String, password: String): AuthSession = withContext(Dispatchers.IO) {
        val email = "${username.trim().lowercase()}.${uid.trim()}@users.devansh.invalid"
        val body = JSONObject().put("email", email).put("password", password)
        val response = JSONObject(request("auth/v1/token?grant_type=password", "POST", body))
        val user = response.getJSONObject("user")
        val metadata = user.optJSONObject("app_metadata") ?: JSONObject()
        AuthSession(response.getString("access_token"), user.getString("id"), metadata.optString("role") == "admin")
    }

    suspend fun fetchRows(table: String, select: String): List<JSONObject> = withContext(Dispatchers.IO) {
        require(table in setOf("tournaments", "matches", "teams", "announcements", "results"))
        val body = request("rest/v1/$table?select=$select&order=created_at.desc")
        val array = JSONArray(body)
        (0 until array.length()).map { array.getJSONObject(it) }
    }

    suspend fun createTournament(token: String, title: String, game: String, description: String): Unit = withContext(Dispatchers.IO) {
        val row = JSONObject()
            .put("title", title.trim())
            .put("game", game.trim())
            .put("description", description.trim())
            .put("entry_fee", 0)
            .put("prize_pool", 0)
            .put("status", "upcoming")
        request("rest/v1/tournaments", "POST", row, token, "return=minimal")
    }

    suspend fun createMatch(token: String, tournamentId: String, title: String, mapName: String, startsAt: String): Unit = withContext(Dispatchers.IO) {
        val row = JSONObject().put("tournament_id", tournamentId.trim()).put("title", title.trim()).put("map_name", mapName.trim()).put("status", "scheduled")
        if (startsAt.isNotBlank()) row.put("starts_at", startsAt.trim())
        request("rest/v1/matches", "POST", row, token, "return=minimal")
    }

    suspend fun createAnnouncement(token: String, title: String, body: String): Unit = withContext(Dispatchers.IO) {
        val row = JSONObject().put("title", title.trim()).put("body", body.trim()).put("published", true)
        request("rest/v1/announcements", "POST", row, token, "return=minimal")
    }

    suspend fun saveMatchPrivateDetails(token: String, matchId: String, roomId: String, roomPassword: String): Unit = withContext(Dispatchers.IO) {
        val row = JSONObject().put("match_id", matchId.trim()).put("room_id", roomId.trim()).put("room_password", roomPassword.trim())
        request("rest/v1/match_private_details?on_conflict=match_id", "POST", row, token, "resolution=merge-duplicates,return=minimal")
    }

    suspend fun fetchPrivateMatchDetails(token: String, matchId: String): JSONObject? = withContext(Dispatchers.IO) {
        val encoded = java.net.URLEncoder.encode(matchId, "UTF-8")
        val body = request("rest/v1/match_private_details?select=room_id,room_password&match_id=eq.$encoded", token = token)
        val rows = JSONArray(body)
        if (rows.length() == 0) null else rows.getJSONObject(0)
    }

    suspend fun createResult(token: String, matchId: String, teamId: String, placement: Int, points: Double, kills: Int): Unit = withContext(Dispatchers.IO) {
        val row = JSONObject().put("match_id", matchId.trim()).put("team_id", teamId.trim())
            .put("placement", placement).put("points", points).put("kills", kills)
        request("rest/v1/results", "POST", row, token, "return=minimal")
    }

    suspend fun fetchTournamentCount(): Int = withContext(Dispatchers.IO) {
        val body = request("rest/v1/tournaments?select=id&status=neq.draft")
        JSONArray(body).length()
    }
}