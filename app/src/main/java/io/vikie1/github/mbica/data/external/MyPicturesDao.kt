package io.vikie1.github.mbica.data.external

import android.util.Base64
import io.vikie1.github.mbica.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDateTime

class MyPicturesDao {
    suspend fun updateList(newData: String) = withContext(Dispatchers.IO) {
        val apiUrl = URL(BuildConfig.PERSONAL_IMAGES_LIST_UPLOAD_REPO)

        // 1. GET the current file's SHA (required to overwrite an existing file)
        val getConn = (apiUrl.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("Authorization", "Bearer ${BuildConfig.GITHUB_TOKEN}")
            setRequestProperty("Accept", "application/vnd.github+json")
        }

        val currentSha = getConn.inputStream.bufferedReader().use { reader ->
            JSONObject(reader.readText()).getString("sha")
        }
        getConn.disconnect()

        // 2. Encode the new JSON to Base64 (NO_WRAP avoids line breaks that break GitHub's API)
        val encodedContent = Base64.encodeToString(
            newData.toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP
        )

        val payload = JSONObject().apply {
            put(
                "message",
                "Update ${BuildConfig.PERSONAL_IMAGES_LIST_FILE} from Android at ${LocalDateTime.now()}"
            )
            put("content", encodedContent)
            put("sha", currentSha)
        }.toString()

        // 3. PUT the updated file back to GitHub
        val putConn = (apiUrl.openConnection() as HttpURLConnection).apply {
            requestMethod = "PUT"
            doOutput = true
            setRequestProperty("Authorization", "Bearer ${BuildConfig.GITHUB_TOKEN}")
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("User-Agent", "mbica-android-app") // Required by GitHub API
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        }

        putConn.outputStream.use { os ->
            os.write(payload.toByteArray(Charsets.UTF_8))
        }

        val responseCode = putConn.responseCode
        putConn.disconnect()

        if (responseCode !in 200..299) {
            throw RuntimeException("GitHub API failed with HTTP $responseCode")
        }
    }

    suspend fun fetchList(): String = withContext(Dispatchers.IO) {
        val apiUrl = URL(BuildConfig.PERSONAL_IMAGES_LIST_UPLOAD_REPO)

        val conn = (apiUrl.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("Authorization", "Bearer ${BuildConfig.GITHUB_TOKEN}")
            setRequestProperty("User-Agent", "mbica-android-app") // Required by GitHub API
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        }

        try {
            if (conn.responseCode !in 200..299) {
                val errorMsg =
                    conn.errorStream?.bufferedReader()?.use { it.readText() } ?: "Unknown error"
                throw RuntimeException("GitHub API failed (${conn.responseCode}): $errorMsg")
            }

            val responseText = conn.inputStream.bufferedReader().use { it.readText() }
            val jsonResponse = JSONObject(responseText)

            // GitHub's API returns Base64 text with '\n' line breaks every 60 chars,
            // so strip newlines or use Base64.DEFAULT before decoding.
            val encodedContent = jsonResponse.getString("content").replace("\n", "")
            val decodedBytes = Base64.decode(encodedContent, Base64.DEFAULT)

            String(decodedBytes, Charsets.UTF_8)
        } finally {
            conn.disconnect()
            JSONArray().toString()
        }
    }
}