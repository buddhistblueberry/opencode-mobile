package io.github.beppe2880.opencodemobile.feature.chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import io.github.beppe2880.opencodemobile.core.domain.PromptAttachment
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIPasteboard

/**
 * iOS-specific paste image implementation.
 * Reads images from the system pasteboard, turns each one into a JPEG and adds it as an
 * attachment with the same encoding rules as the photo and file pickers. An image that cannot
 * be decoded or is too large becomes a null entry, so the composer reports the failure.
 */
@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun rememberPasteImageAction(onAttachments: (List<PromptAttachment?>) -> Unit): (() -> Unit)? {
    val scope = rememberCoroutineScope()
    val currentOnAttachments by rememberUpdatedState(onAttachments)
    val mutex = remember { Mutex() }

    return remember(scope, mutex) {
        {
            scope.launch {
                if (!mutex.tryLock()) return@launch
                try {
                    val images = UIPasteboard.generalPasteboard.images ?: return@launch
                    if (images.isEmpty()) return@launch

                    val attachments: List<PromptAttachment?> =
                        withContext(Dispatchers.IO) {
                            images.map { image ->
                                val uiImage = image as? UIImage ?: return@map null
                                val jpegData =
                                    UIImageJPEGRepresentation(
                                        uiImage,
                                        AttachmentLimits.JPEG_QUALITY / 100.0,
                                    )
                                        ?: return@map null
                                AttachmentEncoder.encode(jpegData, "image/jpeg", "pasted_image.jpg")
                            }
                        }
                    currentOnAttachments(attachments)
                } finally {
                    mutex.unlock()
                }
            }
        }
    }
}
