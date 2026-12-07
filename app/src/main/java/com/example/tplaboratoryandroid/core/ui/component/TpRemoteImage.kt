package com.example.tplaboratoryandroid.core.ui.component

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.tplaboratoryandroid.BuildConfig
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors
import com.example.tplaboratoryandroid.core.designsystem.theme.TpCornerRadius
import com.example.tplaboratoryandroid.core.network.ImageUrlNormalizer

@Composable
fun TpRemoteImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(TpCornerRadius.Card),
    contentScale: ContentScale = ContentScale.Crop
) {
    val normalizedUrl = remember(imageUrl) { ImageUrlNormalizer.normalize(imageUrl) }

    Box(
        modifier = modifier
            .clip(shape)
            .background(TpColors.SurfaceCard),
        contentAlignment = Alignment.Center
    ) {
        if (normalizedUrl == null) {
            Icon(
                imageVector = Icons.Outlined.Image,
                contentDescription = contentDescription,
                tint = TpColors.TextSecondary,
                modifier = Modifier.size(32.dp)
            )
        } else {
            val context = LocalContext.current
            val imageRequest = remember(context, normalizedUrl) {
                ImageRequest.Builder(context)
                    .data(normalizedUrl)
                    .crossfade(true)
                    .build()
            }
            SubcomposeAsyncImage(
                model = imageRequest,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
                onError = { state ->
                    if (BuildConfig.DEBUG) {
                        Log.w("TpRemoteImage", "Failed loading $normalizedUrl: ${state.result.throwable}")
                    }
                },
                loading = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(TpColors.SurfaceCard),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                            color = TpColors.PrimaryBronze,
                            trackColor = TpColors.Cream
                        )
                    }
                },
                error = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(TpColors.SurfaceCard),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BrokenImage,
                            contentDescription = contentDescription,
                            tint = TpColors.TextSecondary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            )
        }
    }
}
