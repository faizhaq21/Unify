package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiAiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun generateContent(prompt: String, systemInstruction: String? = null): Result<String> =
        withContext(Dispatchers.IO) {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isNullOrBlank() || apiKey == "MY_GEMINI_API_KEY") {
                return@withContext Result.failure(IllegalStateException("API key not configured"))
            }

            try {
                val rootJson = JSONObject()
                val contentsArray = JSONArray()
                val contentObj = JSONObject()
                val partsArray = JSONArray()
                val textPart = JSONObject()
                textPart.put("text", prompt)
                partsArray.put(textPart)
                contentObj.put("parts", partsArray)
                contentsArray.put(contentObj)
                rootJson.put("contents", contentsArray)

                if (!systemInstruction.isNullOrBlank()) {
                    val sysObj = JSONObject()
                    val sysParts = JSONArray()
                    val sysPart = JSONObject()
                    sysPart.put("text", systemInstruction)
                    sysParts.put(sysPart)
                    sysObj.put("parts", sysParts)
                    rootJson.put("systemInstruction", sysObj)
                }

                val requestBody = rootJson.toString().toRequestBody(jsonMediaType)
                val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

                val request = Request.Builder()
                    .url(url)
                    .post(requestBody)
                    .build()

                client.newCall(request).execute().use { response ->
                    val bodyString = response.body?.string() ?: ""
                    if (!response.isSuccessful) {
                        Log.e("GeminiAiService", "Error ${response.code}: $bodyString")
                        return@withContext Result.failure(Exception("HTTP ${response.code}: $bodyString"))
                    }

                    val respJson = JSONObject(bodyString)
                    val candidates = respJson.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val firstCandidate = candidates.getJSONObject(0)
                        val content = firstCandidate.optJSONObject("content")
                        val parts = content?.optJSONArray("parts")
                        val text = parts?.optJSONObject(0)?.optString("text")
                        if (!text.isNullOrBlank()) {
                            return@withContext Result.success(text)
                        }
                    }
                    Result.failure(Exception("Boş yanıt alındı"))
                }
            } catch (e: Exception) {
                Log.e("GeminiAiService", "Call failed", e)
                Result.failure(e)
            }
        }
}
