package mg.aptm.tononkira

import android.os.Handler
import android.os.Looper
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.io.OutputStreamWriter
import java.util.concurrent.Executors

data class SharedSong(
    val id: String,
    val title: String,
    val lyrics: String,
    val choirName: String
)

object SupabaseApi {

    private const val BASE_URL =
        "https://tracxfsuajdeedvycikr.supabase.co"

    private const val API_KEY =
        "sb_publishable_cV5Mq9nqLrFhWdb8QOvNKg_65c8skN1"

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    private fun request(
        method: String,
        path: String,
        body: JSONObject? = null
    ): String {
        val connection = URL("$BASE_URL$path")
            .openConnection() as HttpURLConnection

        try {
            connection.requestMethod = method
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            connection.setRequestProperty("apikey", API_KEY)
            connection.setRequestProperty(
                "Authorization",
                "Bearer $API_KEY"
            )
            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            if (body != null) {
                connection.doOutput = true
                OutputStreamWriter(
                    connection.outputStream,
                    Charsets.UTF_8
                ).use {
                    it.write(body.toString())
                }
            }

            val code = connection.responseCode
            val stream = if (code in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = stream?.bufferedReader()?.use {
                it.readText()
            } ?: ""

            if (code !in 200..299) {
                throw Exception("Erreur serveur ($code): $response")
            }

            return response
        } finally {
            connection.disconnect()
        }
    }

    fun getApprovedSongs(
        callback: (List<SharedSong>?, String?) -> Unit
    ) {
        executor.execute {
            try {
                val response = request(
                    "GET",
                    "/rest/v1/songs?select=id,title,lyrics,choir_name&order=approved_at.desc"
                )

                val array = JSONArray(response)
                val songs = mutableListOf<SharedSong>()

                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)

                    songs.add(
                        SharedSong(
                            id = item.optString("id"),
                            title = item.optString("title"),
                            lyrics = item.optString("lyrics"),
                            choirName = item.optString("choir_name")
                        )
                    )
                }

                mainHandler.post {
                    callback(songs, null)
                }
            } catch (e: Exception) {
                mainHandler.post {
                    callback(null, e.message ?: "Erreur inconnue")
                }
            }
        }
    }

    fun submitSong(
        title: String,
        lyrics: String,
        choirName: String,
        callback: (Boolean, String?) -> Unit
    ) {
        executor.execute {
            try {
                val body = JSONObject().apply {
                    put("title", title)
                    put("lyrics", lyrics)
                    put("choir_name", choirName)
                    put("status", "pending")
                }

                request(
                    "POST",
                    "/rest/v1/song_submissions",
                    body
                )

                mainHandler.post {
                    callback(true, null)
                }
            } catch (e: Exception) {
                mainHandler.post {
                    callback(false, e.message ?: "Erreur inconnue")
                }
            }
        }
    }
}
