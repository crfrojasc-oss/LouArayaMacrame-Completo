package com.example.louarayamacrame.ui.components

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.louarayamacrame.data.remote.ApiClient

private val productImageNames = setOf(
    "arco_nupcial",
    "camino_mesa",
    "lampara_colgante",
    "porta_macetero",
    "tapiz_muro"
)

fun getProductImageUrl(imageResourceName: String?): Any? {
    if (imageResourceName.isNullOrBlank()) return null
    if (imageResourceName.startsWith("content://") || imageResourceName.startsWith("file://")) {
        return Uri.parse(imageResourceName)
    }
    if (imageResourceName.startsWith("http://") || imageResourceName.startsWith("https://")) {
        return imageResourceName
    }
    val imageName = imageResourceName.removeSuffix(".jpg")
    return if (imageName in productImageNames) {
        ApiClient.productImageUrl(imageName)
    } else {
        null
    }
}

@Composable
fun ProductImage(
    imageResourceName: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val imageModel = remember(imageResourceName) { getProductImageUrl(imageResourceName) }

    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.ShoppingBag,
            contentDescription = if (imageModel == null) contentDescription ?: "Producto sin imagen" else null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp)
        )
        if (imageModel != null) {
            AsyncImage(
                model = imageModel,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale
            )
        }
    }
}
