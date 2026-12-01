package io.github.beppe2880.opencodemobile.feature.chat

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.beppe2880.opencodemobile.core.domain.PromptAttachment

/**
 * A [Modifier] that turns images pasted into the composer, or inserted by the keyboard, into
 * [PromptAttachment]s. Android reads them; iOS returns [Modifier] unchanged.
 *
 * [onRead] gets one entry per received file, null for one that could not be read or is too large.
 */
@Composable
internal expect fun rememberComposerContentReceiver(onRead: (List<PromptAttachment?>) -> Unit): Modifier
