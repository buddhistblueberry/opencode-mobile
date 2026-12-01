package io.github.beppe2880.opencodemobile.feature.chat

import androidx.compose.runtime.Composable
import io.github.beppe2880.opencodemobile.core.domain.PromptAttachment

@Composable
internal actual fun rememberPasteImageAction(onAttachments: (List<PromptAttachment?>) -> Unit): (() -> Unit)? = null
