package com.ficaaiofeedback.ficaaiofeedbacktv.data

import com.ficaaiofeedback.ficaaiofeedbacktv.BuildConfig
import org.json.JSONObject
import java.io.IOException

interface EmbedRepository {
    /** The web player URL for an episode, used by the Embed option. */
    suspend fun getEmbedUrl(seasonId: Int, episodeNumber: Int): String
}

class RemoteEmbedRepository(
    private val baseUrl: String = BuildConfig.API_BASE_URL,
) : EmbedRepository {
    override suspend fun getEmbedUrl(seasonId: Int, episodeNumber: Int): String {
        val url = "$baseUrl/series/$seasonId/episodes/$episodeNumber/get_embed_url"
        return getFromApi(url) { body ->
            val json = JSONObject(body)
            if (json.isNull("url")) throw IOException("No embed URL from $url")
            json.getString("url")
        }
    }
}
