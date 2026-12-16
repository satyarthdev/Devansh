package com.satyarthdev.devansh

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

object SupabaseRepository {
    private const val PROJECT_URL = "https://esetkoqctpiqjgauhkxr.supabase.co"
    // Publishable key is intended for use in client apps. Row Level Security protects the data.
    private const val PUBLISHABLE_KEY = "sb_publishable_aQ79JFOImSBdyVha3okVng_TOhxJE0S"

    suspend fun fetchRows(table: String, select: String): List<org.json.JSONObject> = withContext(Dispatchers.IO) {
        require(table in setOf("tournaments", "matches", "teams", "announcements", "results"))
        val connection = (URL("$PROJECT_URL/rest/v1/$table?select=$select&order=created_at.desc").openConnection() as HttpURLConnection)
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.setRequestProperty("apikey", PUBLISHABLE_KEY)
            val code = connection.responseCode
            if (code !in 200..299) throw IllegalStateException("Supabase request failed: HTTP $code")
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val array = JSONArray(body)
            (0 until array.length()).map { array.getJSONObject(it) }
        } finally { connection.disconnect() }
    }

    suspend fun fetchTournamentCount(): Int = withContext(Dispatchers.IO) {
        val connection = (URL("$PROJECT_URL/rest/v1/tournaments?select=id&status=neq.draft").openConnection() as HttpURLConnection)
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.setRequestProperty("apikey", PUBLISHABLE_KEY)
            val code = connection.responseCode
            if (code !in 200..299) throw IllegalStateException("Supabase request failed: HTTP $code")
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            JSONArray(body).length()
        } finally {
            connection.disconnect()
        }
    }
}
