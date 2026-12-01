package io.github.beppe2880.opencodemobile.feature.chat

import android.net.Uri
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.content.MediaType
import androidx.compose.foundation.content.consume
import androidx.compose.foundation.content.contentReceiver
import androidx.compose.foundation.content.hasMediaType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import io.github.beppe2880.opencodemobile.core.domain.PromptAttachment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal actual fun rememberComposerContentReceiver(onRead: (List<PromptAttachment?>) -> Unit): Modifier {
    val resolver = LocalContext.current.contentResolver
    val scope = rememberCoroutineScope()
    val currentOnRead by rememberUpdatedState(onRead)
    return remember(resolver, scope) {
        Modifier.contentReceiver { content ->
            // Text and anything else keep their default handling.
            if (!content.hasMediaType(MediaType.Image)) return@contentReceiver content
            val uris = mutableListOf<Uri>()
            val remaining = content.consume { item ->
                val uri = item.uri ?: return@consume false
                val type = resolver.getType(uri) ?: return@consume false
                if (!type.startsWith("image/")) return@consume false
                uris += uri
                true
            }
            if (uris.isNotEmpty()) {
                // Kept referenced while reading: the IME grants the URI permission to this content.
                @Suppress("UNUSED_VARIABLE")
                val held = content
                scope.launch {
                    currentOnRead(withContext(Dispatchers.IO) { uris.map { AttachmentReader.read(resolver, it) } })
                }
            }
            remaining
        }
    }
}
