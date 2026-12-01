package io.github.beppe2880.opencodemobile.feature.chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import io.github.beppe2880.opencodemobile.core.domain.PromptAttachment
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIPasteboard

/**
 * iOS-specific paste image implementation.
 * Reads images from the system pasteboard, turns each one into a JPEG and adds it as an
 * attachment with the same encoding rules as the photo and file pickers.
 */
@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun rememberPasteImageAction(onAttachments: (List<PromptAttachment?>) -> Unit): (() -> Unit)? {
    val scope = rememberCoroutineScope()

    return remember {
        {
            scope.launch {
                val images = UIPasteboard.generalPasteboard.images ?: return@launch
                if (images.isEmpty()) return@launch

                val attachments: List<PromptAttachment?> = withContext(Dispatchers.IO) {
                    images.mapNotNull { image ->
                        val uiImage = image as? UIImage ?: return@mapNotNull null
                        val jpegData = UIImageJPEGRepresentation(uiImage, 0.9) ?: return@mapNotNull null
                        AttachmentEncoder.encode(jpegData, "image/jpeg", "pasted_image.jpg")
                    }
                }
                if (attachments.isNotEmpty()) onAttachments(attachments)
            }
        }
    }
}
