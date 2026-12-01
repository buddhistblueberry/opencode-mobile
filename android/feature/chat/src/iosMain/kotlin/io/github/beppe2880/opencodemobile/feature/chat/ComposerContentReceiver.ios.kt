package io.github.beppe2880.opencodemobile.feature.chat

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.beppe2880.opencodemobile.core.domain.PromptAttachment

@Composable
internal actual fun rememberComposerContentReceiver(onRead: (List<PromptAttachment?>) -> Unit): Modifier = Modifier
