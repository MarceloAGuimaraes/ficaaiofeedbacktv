package com.ficaaiofeedback.ficaaiofeedbacktv.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.ficaaiofeedback.ficaaiofeedbacktv.BuildConfig
import com.ficaaiofeedback.ficaaiofeedbacktv.data.EmbedRepository
import com.ficaaiofeedback.ficaaiofeedbacktv.data.RemoteEmbedRepository
import com.ficaaiofeedback.ficaaiofeedbacktv.model.Episode
import com.ficaaiofeedback.ficaaiofeedbacktv.model.Series
import java.io.IOException

private const val TAG = "EmbedPlayerScreen"

/**
 * The Embed option, kept apart from [VideoPlayerScreen] so it never affects normal streaming.
 * It fetches the episode's embed URL and opens it in the device's browser.
 */
@Composable
fun EmbedPlayerScreen(
    series: Series,
    episode: Episode,
    modifier: Modifier = Modifier,
    repository: EmbedRepository = remember { RemoteEmbedRepository() },
) {
    val context = LocalContext.current
    var message by remember { mutableStateOf("Carregando…") }

    LaunchedEffect(series.id, episode.number) {
        val embedUrl = try {
            repository.getEmbedUrl(series.id, episode.number)
        } catch (e: IOException) {
            Log.e(TAG, "Failed to load embed URL", e)
            message = "Não foi possível carregar o episódio."
            return@LaunchedEffect
        }
        if (BuildConfig.DEBUG) Log.v(TAG, "Embed URL: $embedUrl")
        // The device's own browser plays the embed page; the app doesn't render it.
        message = try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(embedUrl)))
            "Abrindo no navegador…"
        } catch (e: ActivityNotFoundException) {
            Log.w(TAG, "No browser installed to open the embed URL", e)
            "Nenhum navegador instalado neste aparelho."
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = message, color = Color.White, fontSize = 18.sp)
    }
}
