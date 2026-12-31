package com.deron.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

object ApiConfig {
    const val BASE_URL: String = BuildConfig.API_BASE_URL
}

class DeronApi(private val context: Context) {
    private val prefs = context.getSharedPreferences("deron_session", Context.MODE_PRIVATE)

    fun saveToken(token: String) { prefs.edit().putString("token", token).apply() }
    fun token(): String? = prefs.getString("token", null)
    fun logout() { prefs.edit().remove("token").apply() }
    fun baseUrl(): String = prefs.getString("base_url", ApiConfig.BASE_URL)?.trim()?.trimEnd('/') ?: ApiConfig.BASE_URL.trimEnd('/')
    fun saveBaseUrl(value: String) { prefs.edit().putString("base_url", value.trim().trimEnd('/')).apply() }

    private fun request(method: String, path: String, data: JSONObject? = null, auth: Boolean = true): JSONObject {
        val base = baseUrl().trimEnd('/')
        require(base.startsWith("http://") || base.startsWith("https://")) { "Server URL must start with http:// or https://" }
        val conn = (URL(base + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 10000
            readTimeout = 15000
            setRequestProperty("Accept", "application/json")
            if (auth) token()?.let { setRequestProperty("Authorization", "Bearer $it") }
            if (data != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }
        try {
            if (data != null) conn.outputStream.use { it.write(data.toString().toByteArray(StandardCharsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            val result = if (text.isBlank()) JSONObject() else JSONObject(text)
            if (code !in 200..299) throw IllegalStateException(result.optString("error", "Server error ($code)"))
            return result
        } finally { conn.disconnect() }
    }

    fun health() = request("GET", "/api/health", auth = false)
    fun login(email: String, password: String): JSONObject = request("POST", "/api/login", JSONObject().put("email", email).put("password", password), false)
    fun register(username: String, email: String, password: String): JSONObject = request("POST", "/api/register", JSONObject().put("username", username).put("email", email).put("password", password), false)
    fun me(): JSONObject = request("GET", "/api/me").optJSONObject("user") ?: JSONObject()
    fun communities(): JSONArray = request("GET", "/api/communities", auth = false).optJSONArray("communities") ?: JSONArray()
    fun posts(): JSONArray = request("GET", "/api/posts", auth = false).optJSONArray("posts") ?: JSONArray()
    fun friends(): JSONArray = request("GET", "/api/friends").optJSONArray("requests") ?: JSONArray()
    fun messages(): JSONArray = request("GET", "/api/messages").optJSONArray("messages") ?: JSONArray()
    fun sendPost(body: String, communityId: String? = null) {
        val d = JSONObject().put("body", body)
        if (!communityId.isNullOrBlank()) d.put("community_id", communityId)
        request("POST", "/api/posts", d)
    }
    fun sendMessage(receiverId: String, body: String) { request("POST", "/api/chat/send", JSONObject().put("receiver_id", receiverId).put("body", body)) }
    fun sendFriendRequest(userId: String) { request("POST", "/api/friends/request", JSONObject().put("user_id", userId)) }
}
