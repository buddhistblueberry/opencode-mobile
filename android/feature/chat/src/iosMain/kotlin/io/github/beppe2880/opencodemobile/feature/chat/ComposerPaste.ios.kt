package io.github.beppe2880.opencodemobile.feature.chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.dataWithContentsOfURL
import platform.Foundation.getBytes
import platform.UIKit.UIImage
import platform.UIKit.UIPasteboard
import platform.UIKit.UIImageJPEGRepresentation
import platform.posix.memcpy

/**
 * iOS-specific paste image implementation.
 * Reads images from the system pasteboard, processes them, and adds as attachments.
 */
@Composable
internal actual fun rememberPasteImageAction(onAttachments: (List<PromptAttachment?>) -> Unit): () -> Unit {
    val scope = rememberCoroutineScope()

    return remember {
        {
            scope.launch {
                val pasteboard = UIPasteboard.generalPasteboard
                val images = pasteboard.images ?: return@launch

                if (images.isEmpty()) return@launch

                val receivedAttachments = mutableListOf<AttachmentReader.Received>()

                for (image in images) {
                    // Convert UIImage to JPEG bytes via NSData
                    val jpegData = UIImageJPEGRepresentation(image, 0.9f)
                    if (jpegData != null) {
                        val bytes = jpegData.toByteArray()
                        receivedAttachments += AttachmentReader.Received(
                            name = "pasted_image.jpg",
                            mime = "image/jpeg",
                            bytes = bytes,
                        )
                    }
                }

                if (receivedAttachments.isNotEmpty()) {
                    val attachments = withContext(Dispatchers.IO) {
                        receivedAttachments.map { AttachmentReader.encode(it) }
                    }
                    onAttachments(attachments.toMutableList<PromptAttachment?>())
                }
            }
        }
    }
}

/** Converts [NSData] to a Kotlin [ByteArray] following the pattern in AttachmentPicker.ios.kt. */
@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray {
    val size = length.toInt()
    if (size == 0) return ByteArray(0)
    return ByteArray(size).apply {
        usePinned {
            memcpy(it.addressOf(0), bytes, length)
        }
    }
}