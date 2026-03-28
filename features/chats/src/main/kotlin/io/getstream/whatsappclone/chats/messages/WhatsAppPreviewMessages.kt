/*
 * Copyright 2023 Stream.IO, Inc. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

@file:OptIn(ExperimentalFoundationApi::class)

package io.getstream.whatsappclone.chats.messages

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.splineBasedDecay
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.getstream.whatsappclone.chats.R
import io.getstream.whatsappclone.designsystem.component.WhatsAppAvatar
import io.getstream.whatsappclone.designsystem.icon.WhatsAppIcons
import io.getstream.whatsappclone.designsystem.theme.GREEN400
import io.getstream.whatsappclone.model.PreviewConversation
import io.getstream.whatsappclone.model.PreviewMessage
import io.getstream.whatsappclone.model.PreviewMessageKind
import io.getstream.whatsappclone.model.PreviewMessageStatus
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class ReplySwipeValue {
  Rest,
  Reply
}

private enum class VoiceComposerState {
  Idle,
  RecordingHeld,
  RecordingLocked,
  Cancelling
}

private data class PresenceUi(
  val isOnline: Boolean,
  val label: String
)

private data class ChatMetrics(
  val screenPadding: Dp,
  val rowGap: Dp,
  val topAvatarSize: Dp,
  val inlineAvatarSize: Dp,
  val avatarGap: Dp,
  val textBubbleMaxWidth: Dp,
  val mediaBubbleMaxWidth: Dp,
  val mediaBubbleHeight: Dp,
  val voiceBubbleMinWidth: Dp,
  val voiceBubbleMaxWidth: Dp,
  val composerMinHeight: Dp,
  val composerActionSize: Dp,
  val composerCorner: Dp,
  val actionIconSize: Dp
)

private sealed interface ConversationRowItem {
  val id: String

  data class Separator(
    override val id: String,
    val label: String
  ) : ConversationRowItem

  data class Message(
    override val id: String,
    val message: PreviewMessage,
    val showAvatar: Boolean
  ) : ConversationRowItem
}

private val ReactionOptions = listOf(
  "\uD83D\uDC4D",
  "\u2764\uFE0F",
  "\uD83D\uDE02",
  "\uD83D\uDE2E",
  "\uD83D\uDE22",
  "\uD83D\uDE4F"
)

@Composable
fun WhatsAppPreviewMessages(
  conversation: PreviewConversation,
  onBackClick: () -> Unit,
  onAudioCallClick: () -> Unit
) {
  val conversationMessages = remember(conversation.id) {
    conversation.messages.toMutableStateList()
  }
  var reactionPickerMessageId by remember { mutableStateOf<String?>(null) }
  val reactions = remember { mutableStateMapOf<String, String>() }
  var replyingToMessageId by remember { mutableStateOf<String?>(null) }
  var draftMessage by rememberSaveable(conversation.id) { mutableStateOf("") }
  val listState = rememberLazyListState()
  val coroutineScope = rememberCoroutineScope()
  var hasScrolledToBottom by remember(conversation.id) { mutableStateOf(false) }
  val replyingToMessage = remember(conversationMessages, replyingToMessageId) {
    conversationMessages.firstOrNull { it.id == replyingToMessageId }
  }
  val rows = buildConversationRows(conversationMessages)

  LaunchedEffect(conversation.id, rows.size) {
    if (rows.isEmpty()) return@LaunchedEffect

    if (hasScrolledToBottom) {
      listState.animateScrollToItem(rows.lastIndex)
    } else {
      listState.scrollToItem(rows.lastIndex)
      hasScrolledToBottom = true
    }
  }

  fun appendLocalMessage(kind: PreviewMessageKind, text: String) {
    val messageId = "${conversation.id}_local_${System.currentTimeMillis()}"
    conversationMessages.add(
      PreviewMessage(
        id = messageId,
        isMine = true,
        kind = kind,
        text = text,
        timeLabel = currentMessageTimeLabel(),
        status = PreviewMessageStatus.Sent
      )
    )
    coroutineScope.launch {
      delay(900)
      val index = conversationMessages.indexOfFirst { it.id == messageId }
      if (index >= 0) {
        conversationMessages[index] = conversationMessages[index].copy(
          status = PreviewMessageStatus.Read
        )
      }
    }
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    val metrics = remember(maxWidth) { metricsFor(maxWidth) }

    Box(modifier = Modifier.fillMaxSize()) {
      ChatWallpaper(modifier = Modifier.matchParentSize())

      androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxSize()) {
        PreviewTopBar(
          conversation = conversation,
          metrics = metrics,
          onBackClick = onBackClick,
          onAudioCallClick = onAudioCallClick
        )

        LazyColumn(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          state = listState,
          contentPadding = PaddingValues(
            start = metrics.screenPadding,
            end = metrics.screenPadding,
            top = 12.dp,
            bottom = 18.dp
          ),
          verticalArrangement = Arrangement.spacedBy(metrics.rowGap)
        ) {
          items(
            items = rows,
            key = { item -> item.id },
            contentType = { item ->
              when (item) {
                is ConversationRowItem.Message -> item.message.kind
                is ConversationRowItem.Separator -> "separator"
              }
            }
          ) { item ->
            when (item) {
              is ConversationRowItem.Separator -> DateSeparator(label = item.label)
              is ConversationRowItem.Message -> {
                MessageBubble(
                  row = item,
                  avatarUrl = conversation.user.picture,
                  metrics = metrics,
                  reaction = reactions[item.message.id],
                  reactionPickerVisible = reactionPickerMessageId == item.message.id,
                  onDismissReactionPicker = {
                    if (reactionPickerMessageId == item.message.id) {
                      reactionPickerMessageId = null
                    }
                  },
                  onLongPress = {
                    reactionPickerMessageId = item.message.id
                  },
                  onDoubleTap = {
                    reactions[item.message.id] = "\u2764\uFE0F"
                    reactionPickerMessageId = null
                  },
                  onReactionSelected = { reaction ->
                    reactions[item.message.id] = reaction
                    reactionPickerMessageId = null
                  },
                  onReplyTriggered = {
                    replyingToMessageId = it.id
                    reactionPickerMessageId = null
                  }
                )
              }
            }
          }
        }

        ComposerBar(
          draftMessage = draftMessage,
          onDraftChange = { draftMessage = it },
          replyingToMessage = replyingToMessage,
          metrics = metrics,
          onDismissReply = { replyingToMessageId = null },
          onSendTextMessage = { messageText ->
            appendLocalMessage(
              kind = PreviewMessageKind.Text,
              text = messageText
            )
            replyingToMessageId = null
          },
          onSendVoiceMessage = { durationLabel ->
            appendLocalMessage(
              kind = PreviewMessageKind.Voice,
              text = durationLabel
            )
            replyingToMessageId = null
          }
        )
      }
    }
  }
}

private fun metricsFor(width: Dp): ChatMetrics {
  return when {
    width < 360.dp -> ChatMetrics(
      screenPadding = 12.dp,
      rowGap = 8.dp,
      topAvatarSize = 34.dp,
      inlineAvatarSize = 0.dp,
      avatarGap = 0.dp,
      textBubbleMaxWidth = width * 0.78f,
      mediaBubbleMaxWidth = width * 0.74f,
      mediaBubbleHeight = 184.dp,
      voiceBubbleMinWidth = 214.dp,
      voiceBubbleMaxWidth = width * 0.76f,
      composerMinHeight = 50.dp,
      composerActionSize = 44.dp,
      composerCorner = 18.dp,
      actionIconSize = 18.dp
    )
    width < 600.dp -> ChatMetrics(
      screenPadding = 14.dp,
      rowGap = 10.dp,
      topAvatarSize = 36.dp,
      inlineAvatarSize = 0.dp,
      avatarGap = 0.dp,
      textBubbleMaxWidth = width * 0.76f,
      mediaBubbleMaxWidth = width * 0.76f,
      mediaBubbleHeight = 204.dp,
      voiceBubbleMinWidth = 232.dp,
      voiceBubbleMaxWidth = width * 0.74f,
      composerMinHeight = 52.dp,
      composerActionSize = 46.dp,
      composerCorner = 18.dp,
      actionIconSize = 19.dp
    )
    else -> ChatMetrics(
      screenPadding = 16.dp,
      rowGap = 12.dp,
      topAvatarSize = 40.dp,
      inlineAvatarSize = 0.dp,
      avatarGap = 0.dp,
      textBubbleMaxWidth = width * 0.58f,
      mediaBubbleMaxWidth = width * 0.58f,
      mediaBubbleHeight = 240.dp,
      voiceBubbleMinWidth = 280.dp,
      voiceBubbleMaxWidth = width * 0.58f,
      composerMinHeight = 54.dp,
      composerActionSize = 48.dp,
      composerCorner = 20.dp,
      actionIconSize = 20.dp
    )
  }
}

private fun buildConversationRows(messages: List<PreviewMessage>): List<ConversationRowItem> {
  if (messages.isEmpty()) return emptyList()

  val rows = mutableListOf<ConversationRowItem>(
    ConversationRowItem.Separator(
      id = "separator_start",
      label = "Today"
    )
  )
  var previousTimeValue: Int? = null

  messages.forEachIndexed { index, message ->
    val currentTimeValue = parseTimeValue(message.timeLabel)
    if (
      previousTimeValue != null &&
      currentTimeValue != null &&
      currentTimeValue < previousTimeValue
    ) {
      rows += ConversationRowItem.Separator(
        id = "separator_${message.id}",
        label = "Today"
      )
    }

    val previousMessage = messages.getOrNull(index - 1)
    rows += ConversationRowItem.Message(
      id = message.id,
      message = message,
      showAvatar = !message.isMine && (previousMessage == null || previousMessage.isMine)
    )
    previousTimeValue = currentTimeValue ?: previousTimeValue
  }

  return rows
}

private fun parseTimeValue(timeLabel: String): Int? {
  val normalized = timeLabel.trim().lowercase(Locale.getDefault())
  val match = Regex("^(\\d{1,2}):(\\d{2})(?:\\s*([ap]m))?$").matchEntire(normalized) ?: return null
  var hours = match.groupValues[1].toIntOrNull() ?: return null
  val minutes = match.groupValues[2].toIntOrNull() ?: return null
  val meridiem = match.groupValues.getOrNull(3).orEmpty()
  if (meridiem == "pm" && hours < 12) hours += 12
  if (meridiem == "am" && hours == 12) hours = 0
  return hours * 60 + minutes
}

private fun PreviewConversation.presenceUi(): PresenceUi {
  val subtitleLabel = subtitle.ifBlank { "last seen recently" }
  val isOnline = subtitleLabel.contains("active", ignoreCase = true) ||
    subtitleLabel.contains("online", ignoreCase = true)
  return PresenceUi(isOnline = isOnline, label = subtitleLabel)
}

@Composable
private fun PreviewTopBar(
  conversation: PreviewConversation,
  metrics: ChatMetrics,
  onBackClick: () -> Unit,
  onAudioCallClick: () -> Unit
) {
  val presence = remember(conversation.id, conversation.subtitle) { conversation.presenceUi() }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 0.dp
  ) {
    androidx.compose.foundation.layout.Column {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 6.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        ConversationActionButton(
          icon = WhatsAppIcons.ArrowBack,
          contentDescription = "Back",
          onClick = onBackClick
        )

        WhatsAppAvatar(
          imageUrl = conversation.user.picture,
          modifier = Modifier
            .padding(start = 4.dp, end = 10.dp)
            .size(metrics.topAvatarSize),
          contentDescription = conversation.user.name
        )

        androidx.compose.foundation.layout.Column(
          modifier = Modifier
            .weight(1f)
            .padding(end = 8.dp)
        ) {
          Text(
            text = conversation.user.name,
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )

          Text(
            modifier = Modifier.padding(top = 1.dp),
            text = presence.label,
            style = MaterialTheme.typography.bodySmall,
            color = if (presence.isOnline) {
              MaterialTheme.colorScheme.secondary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            }
          )
        }

        ConversationActionButton(
          icon = WhatsAppIcons.Video,
          contentDescription = "Video call",
          onClick = {}
        )
        ConversationActionButton(
          icon = WhatsAppIcons.Call,
          contentDescription = "Voice call",
          onClick = onAudioCallClick
        )
        ConversationActionButton(
          icon = WhatsAppIcons.Info,
          contentDescription = "Conversation info",
          onClick = {}
        )
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    }
  }
}

@Composable
private fun ConversationActionButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  contentDescription: String,
  onClick: () -> Unit
) {
  Box(
    modifier = Modifier
      .size(34.dp)
      .combinedClickable(onClick = onClick),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      modifier = Modifier.size(19.dp),
      imageVector = icon,
      tint = MaterialTheme.colorScheme.onBackground,
      contentDescription = contentDescription
    )
  }
}

@Composable
private fun DateSeparator(
  label: String
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    contentAlignment = Alignment.Center
  ) {
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = Color(0xFFF3F4F8)
    ) {
      Text(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

@Composable
private fun MessageBubble(
  row: ConversationRowItem.Message,
  avatarUrl: String,
  metrics: ChatMetrics,
  reaction: String?,
  reactionPickerVisible: Boolean,
  onDismissReactionPicker: () -> Unit,
  onLongPress: () -> Unit,
  onDoubleTap: () -> Unit,
  onReactionSelected: (String) -> Unit,
  onReplyTriggered: (PreviewMessage) -> Unit
) {
  val message = row.message
  val density = LocalDensity.current
  val hapticFeedback = LocalHapticFeedback.current
  val replyAnchor = with(density) { 72.dp.toPx() }
  val decayAnimationSpec = remember(density) { splineBasedDecay<Float>(density) }
  val anchors = remember(replyAnchor) {
    DraggableAnchors {
      ReplySwipeValue.Rest at 0f
      ReplySwipeValue.Reply at replyAnchor
    }
  }
  val draggableState = remember(density, decayAnimationSpec) {
    AnchoredDraggableState(
      initialValue = ReplySwipeValue.Rest,
      positionalThreshold = { distance: Float -> distance * 0.5f },
      velocityThreshold = { with(density) { 120.dp.toPx() } },
      snapAnimationSpec = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
      ),
      decayAnimationSpec = decayAnimationSpec
    )
  }
  var replyFeedbackTriggered by remember { mutableStateOf(false) }

  LaunchedEffect(anchors, draggableState) {
    draggableState.updateAnchors(anchors)
  }

  LaunchedEffect(draggableState, hapticFeedback) {
    snapshotFlow { draggableState.targetValue }.collect { targetValue ->
      if (targetValue == ReplySwipeValue.Reply && !replyFeedbackTriggered) {
        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
        replyFeedbackTriggered = true
      } else if (targetValue == ReplySwipeValue.Rest) {
        replyFeedbackTriggered = false
      }
    }
  }

  LaunchedEffect(draggableState, message.id) {
    snapshotFlow { draggableState.settledValue }.collect { settledValue ->
      if (settledValue == ReplySwipeValue.Reply) {
        onReplyTriggered(message)
        draggableState.animateTo(ReplySwipeValue.Rest)
      }
    }
  }

  val offsetX = draggableState.offset.takeIf { !it.isNaN() } ?: 0f
  val replyProgress = (offsetX / replyAnchor).coerceIn(0f, 1f)

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (message.isMine) Arrangement.End else Arrangement.Start,
    verticalAlignment = Alignment.Bottom
  ) {
    Box(
      modifier = Modifier.width((18 * replyProgress).dp),
      contentAlignment = Alignment.Center
    ) {
      ReplyIndicator(progress = replyProgress)
    }

    Spacer(modifier = Modifier.width((4 * replyProgress).dp))

    androidx.compose.foundation.layout.Column(
      horizontalAlignment = if (message.isMine) Alignment.End else Alignment.Start,
      modifier = Modifier.offset { IntOffset(offsetX.roundToInt(), 0) }
    ) {
      AnimatedVisibility(
        visible = reactionPickerVisible,
        enter = fadeIn(animationSpec = tween(180)) + expandVertically() + scaleIn(initialScale = 0.9f),
        exit = fadeOut(animationSpec = tween(120)) + shrinkVertically() + scaleOut(targetScale = 0.9f)
      ) {
        ReactionPicker(
          onReactionSelected = onReactionSelected,
          modifier = Modifier.padding(bottom = 6.dp)
        )
      }

      Surface(
        modifier = Modifier
          .animateContentSize(
            animationSpec = spring(
              dampingRatio = Spring.DampingRatioNoBouncy,
              stiffness = Spring.StiffnessMediumLow
            )
          )
          .combinedClickable(
            onClick = onDismissReactionPicker,
            onDoubleClick = onDoubleTap,
            onLongClick = {
              hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
              onLongPress()
            }
          )
          .anchoredDraggable(
            state = draggableState,
            orientation = Orientation.Horizontal,
            enabled = !reactionPickerVisible
          ),
        shape = bubbleShape(isMine = message.isMine),
        color = bubbleColor(isMine = message.isMine)
      ) {
        when (message.kind) {
          PreviewMessageKind.Text -> {
            TextMessageBubble(
              message = message,
              metrics = metrics
            )
          }
          PreviewMessageKind.Attachment -> {
            AttachmentMessageBubble(
              message = message,
              metrics = metrics
            )
          }
          PreviewMessageKind.Voice -> {
            VoiceMessageBubble(
              message = message,
              metrics = metrics
            )
          }
        }
      }

      AnimatedVisibility(
        visible = reaction != null,
        enter = fadeIn(animationSpec = tween(120)) + scaleIn(initialScale = 0.8f),
        exit = fadeOut(animationSpec = tween(120)) + scaleOut(targetScale = 0.8f)
      ) {
        ReactionBadge(
          reaction = reaction.orEmpty(),
          modifier = Modifier.padding(top = 6.dp, end = if (message.isMine) 6.dp else 0.dp)
        )
      }
    }
  }
}

@Composable
private fun TextMessageBubble(
  message: PreviewMessage,
  metrics: ChatMetrics
) {
  androidx.compose.foundation.layout.Column(
    modifier = Modifier
      .widthIn(max = metrics.textBubbleMaxWidth)
      .padding(horizontal = 13.dp, vertical = 9.dp)
  ) {
    Text(
      text = message.text,
      style = MaterialTheme.typography.bodyLarge.copy(
        fontWeight = FontWeight.Normal
      ),
      color = bubbleContentColor(isMine = message.isMine)
    )

    BubbleMeta(
      message = message,
      modifier = Modifier.padding(top = 5.dp)
    )
  }
}

@Composable
private fun AttachmentMessageBubble(
  message: PreviewMessage,
  metrics: ChatMetrics
) {
  androidx.compose.foundation.layout.Column(
    modifier = Modifier
      .widthIn(max = metrics.mediaBubbleMaxWidth)
      .padding(6.dp)
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(metrics.mediaBubbleHeight)
        .clip(RoundedCornerShape(18.dp))
        .background(
          brush = Brush.verticalGradient(
            colors = listOf(
              Color(0xFF523431),
              Color(0xFF2E2327),
              Color(0xFF141B22)
            )
          )
        )
    ) {
      Surface(
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(start = 12.dp, top = 10.dp),
        shape = RoundedCornerShape(999.dp),
        color = Color.Black.copy(alpha = 0.34f)
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(7.dp)
              .clip(CircleShape)
              .background(Color(0xFFFF4B4B))
          )
          Text(
            modifier = Modifier.padding(start = 6.dp),
            text = "YouTube",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White
          )
        }
      }

      Box(
        modifier = Modifier
          .align(Alignment.CenterStart)
          .padding(start = 14.dp)
          .size(width = 82.dp, height = 132.dp)
          .clip(RoundedCornerShape(20.dp))
          .background(Color.White.copy(alpha = 0.06f))
      )

      Box(
        modifier = Modifier
          .align(Alignment.CenterEnd)
          .padding(end = 18.dp)
          .size(width = 98.dp, height = 140.dp)
          .clip(RoundedCornerShape(22.dp))
          .background(Color.Black.copy(alpha = 0.22f))
      )

      Surface(
        modifier = Modifier.align(Alignment.Center),
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.42f)
      ) {
        Box(
          modifier = Modifier.size(56.dp),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            modifier = Modifier.size(26.dp),
            imageVector = WhatsAppIcons.Play,
            tint = Color.White,
            contentDescription = null
          )
        }
      }
    }

    Text(
      modifier = Modifier.padding(start = 8.dp, top = 9.dp, end = 8.dp),
      text = message.text,
      style = MaterialTheme.typography.bodyMedium,
      color = bubbleContentColor(isMine = message.isMine)
    )

    BubbleMeta(
      message = message,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
    )
  }
}

@Composable
private fun VoiceMessageBubble(
  message: PreviewMessage,
  metrics: ChatMetrics
) {
  Row(
    modifier = Modifier
      .widthIn(min = metrics.voiceBubbleMinWidth, max = metrics.voiceBubbleMaxWidth)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Surface(
      shape = CircleShape,
      color = if (message.isMine) {
        Color.White.copy(alpha = 0.55f)
      } else {
        MaterialTheme.colorScheme.surface
      }
    ) {
      Box(
        modifier = Modifier.size(38.dp),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          modifier = Modifier.size(18.dp),
          imageVector = WhatsAppIcons.Play,
          tint = bubbleContentColor(isMine = message.isMine),
          contentDescription = null
        )
      }
    }

    Spacer(modifier = Modifier.width(10.dp))

    androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Waveform(
          modifier = Modifier
            .weight(1f)
            .height(34.dp),
          isMine = message.isMine
        )
        Text(
          modifier = Modifier.padding(start = 10.dp),
          text = message.text,
          style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.SemiBold
          ),
          color = bubbleContentColor(isMine = message.isMine)
        )
      }

      BubbleMeta(
        message = message,
        modifier = Modifier.padding(top = 5.dp)
      )
    }
  }
}

@Composable
private fun ReplyIndicator(
  progress: Float
) {
  Icon(
    modifier = Modifier
      .size(18.dp)
      .alpha(progress),
    imageVector = WhatsAppIcons.Reply,
    tint = MaterialTheme.colorScheme.primary,
    contentDescription = null
  )
}

@Composable
private fun ReactionPicker(
  onReactionSelected: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  var reveal by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    reveal = true
  }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 6.dp,
    shadowElevation = 8.dp
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      ReactionOptions.forEachIndexed { index, reaction ->
        val scale by animateFloatAsState(
          targetValue = if (reveal) 1f else 0.2f,
          animationSpec = tween(durationMillis = 220, delayMillis = index * 50),
          label = "reaction_scale_$index"
        )

        Text(
          modifier = Modifier
            .graphicsLayer {
              scaleX = scale
              scaleY = scale
            }
            .combinedClickable(onClick = { onReactionSelected(reaction) }),
          text = reaction,
          style = MaterialTheme.typography.titleMedium
        )
      }
    }
  }
}

@Composable
private fun ReactionBadge(
  reaction: String,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(999.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp
  ) {
    Text(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      text = reaction,
      style = MaterialTheme.typography.bodySmall
    )
  }
}

@Composable
private fun Waveform(
  modifier: Modifier = Modifier,
  isMine: Boolean
) {
  val activeColor = if (isMine) GREEN400 else MaterialTheme.colorScheme.primary
  val passiveColor = bubbleContentColor(isMine = isMine).copy(alpha = 0.32f)
  val waveformHeights = listOf(8, 12, 16, 22, 14, 24, 18, 12, 10, 16, 22, 14, 10, 8)

  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(3.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    waveformHeights.forEachIndexed { index, height ->
      Box(
        modifier = Modifier
          .width(3.dp)
          .height(height.dp)
          .clip(RoundedCornerShape(999.dp))
          .background(if (index <= 8) activeColor else passiveColor)
      )
    }
  }
}

@Composable
private fun BubbleMeta(
  message: PreviewMessage,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
      text = message.timeLabel,
      style = MaterialTheme.typography.labelSmall,
      color = bubbleMetaColor(isMine = message.isMine)
    )

    if (message.status != PreviewMessageStatus.None) {
      Spacer(modifier = Modifier.width(4.dp))
      Icon(
        modifier = Modifier.size(13.dp),
        imageVector = WhatsAppIcons.DoneAll,
        tint = if (message.status == PreviewMessageStatus.Read) {
          GREEN400
        } else {
          bubbleMetaColor(isMine = message.isMine)
        },
        contentDescription = null
      )
    }
  }
}

@Composable
private fun ComposerBar(
  draftMessage: String,
  onDraftChange: (String) -> Unit,
  replyingToMessage: PreviewMessage?,
  metrics: ChatMetrics,
  onDismissReply: () -> Unit,
  onSendTextMessage: (String) -> Unit,
  onSendVoiceMessage: (String) -> Unit
) {
  val hapticFeedback = LocalHapticFeedback.current
  val density = LocalDensity.current
  var voiceState by remember { mutableStateOf(VoiceComposerState.Idle) }
  var dragOffsetX by remember { mutableStateOf(0f) }
  var dragOffsetY by remember { mutableStateOf(0f) }
  var recordingStartedAtMillis by remember { mutableStateOf<Long?>(null) }
  var recordingDurationMillis by remember { mutableStateOf(0L) }
  val cancelThresholdPx = with(density) { 88.dp.toPx() }
  val lockThresholdPx = with(density) { 72.dp.toPx() }
  val isRecordingActive = voiceState == VoiceComposerState.RecordingHeld ||
    voiceState == VoiceComposerState.RecordingLocked ||
    voiceState == VoiceComposerState.Cancelling
  val showSendAction = draftMessage.isNotBlank() && voiceState == VoiceComposerState.Idle
  val recordingSlideProgress = (-dragOffsetX / cancelThresholdPx).coerceIn(0f, 1f)
  val recordingLockProgress = (-dragOffsetY / lockThresholdPx).coerceIn(0f, 1f)

  fun updateVoiceState(newState: VoiceComposerState) {
    if (voiceState == newState) return

    if (
      newState == VoiceComposerState.RecordingHeld ||
      newState == VoiceComposerState.RecordingLocked ||
      newState == VoiceComposerState.Cancelling
    ) {
      hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    voiceState = newState
  }

  fun resetVoiceComposer() {
    dragOffsetX = 0f
    dragOffsetY = 0f
    recordingStartedAtMillis = null
    recordingDurationMillis = 0L
    voiceState = VoiceComposerState.Idle
  }

  fun startVoiceRecording() {
    if (draftMessage.isNotBlank()) return

    dragOffsetX = 0f
    dragOffsetY = 0f
    recordingStartedAtMillis = System.currentTimeMillis()
    recordingDurationMillis = 0L
    updateVoiceState(VoiceComposerState.RecordingHeld)
  }

  fun finishVoiceRecording() {
    val durationLabel = formatVoiceNoteDuration(
      durationMillis = recordingDurationMillis.coerceAtLeast(1000L)
    )
    onSendVoiceMessage(durationLabel)
    onDismissReply()
    resetVoiceComposer()
  }

  fun cancelVoiceRecording() {
    resetVoiceComposer()
  }

  fun sendTextMessage() {
    val messageText = draftMessage.trim()
    if (messageText.isEmpty()) return
    onSendTextMessage(messageText)
    onDraftChange("")
    voiceState = VoiceComposerState.Idle
  }

  fun updateVoiceStateFromGesture() {
    when {
      dragOffsetY <= -lockThresholdPx -> {
        dragOffsetY = -lockThresholdPx
        dragOffsetX = 0f
        updateVoiceState(VoiceComposerState.RecordingLocked)
      }

      dragOffsetX <= -cancelThresholdPx -> {
        dragOffsetX = -cancelThresholdPx
        updateVoiceState(VoiceComposerState.Cancelling)
      }

      else -> updateVoiceState(VoiceComposerState.RecordingHeld)
    }
  }

  LaunchedEffect(voiceState, recordingStartedAtMillis) {
    val startedAt = recordingStartedAtMillis ?: return@LaunchedEffect
    while (
      voiceState == VoiceComposerState.RecordingHeld ||
      voiceState == VoiceComposerState.RecordingLocked ||
      voiceState == VoiceComposerState.Cancelling
    ) {
      recordingDurationMillis = System.currentTimeMillis() - startedAt
      delay(100)
    }
  }

  val actionScale by animateFloatAsState(
    targetValue = if (
      voiceState == VoiceComposerState.RecordingHeld ||
      voiceState == VoiceComposerState.RecordingLocked ||
      voiceState == VoiceComposerState.Cancelling
    ) {
      1.08f
    } else {
      1f
    },
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMediumLow
    ),
    label = "voice_action_scale"
  )
  val actionContainerColor = when {
    voiceState == VoiceComposerState.Cancelling -> MaterialTheme.colorScheme.error
    else -> MaterialTheme.colorScheme.primary
  }
  val actionContentColor = when {
    voiceState == VoiceComposerState.Cancelling -> MaterialTheme.colorScheme.onError
    else -> MaterialTheme.colorScheme.onPrimary
  }
  val actionClickModifier = when {
    showSendAction -> {
      Modifier.combinedClickable(onClick = { sendTextMessage() })
    }
    voiceState == VoiceComposerState.RecordingLocked -> {
      Modifier.combinedClickable(onClick = { finishVoiceRecording() })
    }
    voiceState == VoiceComposerState.Cancelling -> {
      Modifier.combinedClickable(onClick = { cancelVoiceRecording() })
    }
    else -> Modifier
  }

  androidx.compose.foundation.layout.Column(
    modifier = Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
  ) {
    AnimatedVisibility(
      visible = replyingToMessage != null || voiceState != VoiceComposerState.Idle,
      enter = fadeIn(animationSpec = tween(160)) + expandVertically(),
      exit = fadeOut(animationSpec = tween(120)) + shrinkVertically()
    ) {
      ComposerInfoCard(
        replyingToMessage = replyingToMessage,
        voiceState = voiceState,
        recordingDurationMillis = recordingDurationMillis,
        recordingSlideProgress = recordingSlideProgress,
        recordingLockProgress = recordingLockProgress,
        onDismissReply = onDismissReply
      )
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.Bottom
    ) {
      Surface(
        modifier = Modifier.weight(1f),
        shape = RoundedCornerShape(metrics.composerCorner),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = metrics.composerMinHeight)
            .padding(horizontal = 14.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            modifier = Modifier.size(metrics.actionIconSize),
            imageVector = WhatsAppIcons.Add,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            contentDescription = null
          )

          BasicTextField(
            value = draftMessage,
            onValueChange = {
              if (isRecordingActive) return@BasicTextField
              onDraftChange(it)
            },
            modifier = Modifier
              .weight(1f)
              .padding(start = 10.dp),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
              color = MaterialTheme.colorScheme.onBackground
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            singleLine = true,
            enabled = !isRecordingActive,
            decorationBox = { innerTextField ->
              Box(contentAlignment = Alignment.CenterStart) {
                if (draftMessage.isEmpty() && !isRecordingActive) {
                  Text(
                    text = stringResource(id = R.string.message_hint),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
                innerTextField()
              }
            }
          )

          AnimatedVisibility(
            visible = !isRecordingActive,
            enter = fadeIn(animationSpec = tween(160)) + scaleIn(initialScale = 0.92f),
            exit = fadeOut(animationSpec = tween(120)) + scaleOut(targetScale = 0.92f)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                modifier = Modifier.size(metrics.actionIconSize),
                imageVector = WhatsAppIcons.Emoji,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                contentDescription = null
              )

              Spacer(modifier = Modifier.width(12.dp))

              Icon(
                modifier = Modifier.size(metrics.actionIconSize),
                imageVector = WhatsAppIcons.AttachFile,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                contentDescription = null
              )

              Spacer(modifier = Modifier.width(12.dp))

              Icon(
                modifier = Modifier.size(metrics.actionIconSize),
                imageVector = WhatsAppIcons.FavoriteBorder,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                contentDescription = null
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.width(8.dp))

      Surface(
        modifier = Modifier.graphicsLayer {
          scaleX = actionScale
          scaleY = actionScale
          translationX = dragOffsetX * 0.14f
          translationY = dragOffsetY * 0.14f
        },
        shape = CircleShape,
        color = actionContainerColor
      ) {
        Box(
          modifier = Modifier
            .size(metrics.composerActionSize)
            .then(actionClickModifier)
            .pointerInput(showSendAction, voiceState) {
              if (!showSendAction && voiceState != VoiceComposerState.RecordingLocked) {
                detectDragGesturesAfterLongPress(
                  onDragStart = {
                    startVoiceRecording()
                  },
                  onDrag = { change, dragAmount ->
                    change.consume()
                    dragOffsetX += dragAmount.x
                    dragOffsetY += dragAmount.y
                    updateVoiceStateFromGesture()
                  },
                  onDragEnd = {
                    when (voiceState) {
                      VoiceComposerState.RecordingHeld -> finishVoiceRecording()
                      VoiceComposerState.Cancelling -> cancelVoiceRecording()
                      VoiceComposerState.RecordingLocked -> {
                        dragOffsetX = 0f
                        dragOffsetY = 0f
                      }
                      else -> Unit
                    }
                  },
                  onDragCancel = {
                    when (voiceState) {
                      VoiceComposerState.RecordingHeld,
                      VoiceComposerState.Cancelling -> cancelVoiceRecording()
                      VoiceComposerState.RecordingLocked -> {
                        dragOffsetX = 0f
                        dragOffsetY = 0f
                      }
                      else -> Unit
                    }
                  }
                )
              }
            },
          contentAlignment = Alignment.Center
        ) {
          AnimatedContent(
            targetState = when {
              showSendAction || voiceState == VoiceComposerState.RecordingLocked -> "send"
              else -> "mic"
            },
            label = "composer_action_icon"
          ) { state ->
            Icon(
              imageVector = if (state == "send") WhatsAppIcons.Send else WhatsAppIcons.Mic,
              tint = actionContentColor,
              contentDescription = null
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ComposerInfoCard(
  replyingToMessage: PreviewMessage?,
  voiceState: VoiceComposerState,
  recordingDurationMillis: Long,
  recordingSlideProgress: Float,
  recordingLockProgress: Float,
  onDismissReply: () -> Unit
) {
  val infoText = when (voiceState) {
    VoiceComposerState.Idle -> null
    VoiceComposerState.RecordingHeld -> stringResource(id = R.string.message_recording)
    VoiceComposerState.RecordingLocked -> stringResource(id = R.string.message_recording_locked)
    VoiceComposerState.Cancelling -> stringResource(id = R.string.message_recording_cancelling)
  }

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 10.dp),
    shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 10.dp, bottomEnd = 10.dp),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.985f),
    tonalElevation = 2.dp
  ) {
    androidx.compose.foundation.layout.Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      if (replyingToMessage != null) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .width(3.dp)
              .height(34.dp)
              .clip(RoundedCornerShape(999.dp))
              .background(MaterialTheme.colorScheme.primary)
          )

          androidx.compose.foundation.layout.Column(
            modifier = Modifier
              .weight(1f)
              .padding(start = 10.dp)
          ) {
            Text(
              text = stringResource(id = R.string.message_replying_to),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary
            )

            Text(
              text = replyingToMessage.text,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }

          Icon(
            modifier = Modifier
              .size(18.dp)
              .combinedClickable(onClick = onDismissReply),
            imageVector = WhatsAppIcons.Close,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            contentDescription = null
          )
        }
      }

      if (voiceState != VoiceComposerState.Idle) {
        RecordingStatusBlock(
          voiceState = voiceState,
          recordingDurationMillis = recordingDurationMillis,
          recordingSlideProgress = recordingSlideProgress,
          recordingLockProgress = recordingLockProgress
        )
      }

      if (infoText != null) {
        Text(
          text = infoText,
          style = MaterialTheme.typography.bodySmall,
          color = if (voiceState == VoiceComposerState.Cancelling) {
            MaterialTheme.colorScheme.error
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          }
        )
      }
    }
  }
}

@Composable
private fun RecordingStatusBlock(
  voiceState: VoiceComposerState,
  recordingDurationMillis: Long,
  recordingSlideProgress: Float,
  recordingLockProgress: Float
) {
  androidx.compose.foundation.layout.Column(
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
    ) {
      PulsingRecordingDot(
        color = if (voiceState == VoiceComposerState.Cancelling) {
          MaterialTheme.colorScheme.error
        } else {
          MaterialTheme.colorScheme.primary
        }
      )

      Text(
        modifier = Modifier.padding(start = 10.dp),
        text = formatVoiceNoteDuration(recordingDurationMillis.coerceAtLeast(400L)),
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onBackground
      )

      Waveform(
        modifier = Modifier
          .weight(1f)
          .padding(start = 14.dp)
          .height(18.dp),
        isMine = false
      )
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      RecordingGuideChip(
        icon = WhatsAppIcons.Close,
        label = stringResource(id = R.string.message_recording_cancel_label),
        accentProgress = recordingSlideProgress,
        active = voiceState == VoiceComposerState.Cancelling,
        accentColor = MaterialTheme.colorScheme.error
      )
      RecordingGuideChip(
        icon = WhatsAppIcons.Lock,
        label = if (voiceState == VoiceComposerState.RecordingLocked) {
          stringResource(id = R.string.message_recording_locked_label)
        } else {
          stringResource(id = R.string.message_recording_lock_label)
        },
        accentProgress = if (voiceState == VoiceComposerState.RecordingLocked) 1f else recordingLockProgress,
        active = voiceState == VoiceComposerState.RecordingLocked,
        accentColor = MaterialTheme.colorScheme.primary
      )
    }
  }
}

@Composable
private fun RecordingGuideChip(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  accentProgress: Float,
  active: Boolean,
  accentColor: Color
) {
  val emphasis by animateFloatAsState(
    targetValue = if (active) 1f else accentProgress,
    animationSpec = tween(durationMillis = 180),
    label = "recording_chip_emphasis"
  )
  val containerColor = if (active) {
    accentColor.copy(alpha = 0.16f)
  } else {
    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f + (emphasis * 0.18f))
  }
  val contentColor = if (active || emphasis > 0.3f) {
    accentColor
  } else {
    MaterialTheme.colorScheme.onSurfaceVariant
  }

  Surface(
    shape = RoundedCornerShape(999.dp),
    color = containerColor
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        modifier = Modifier.size(14.dp),
        imageVector = icon,
        tint = contentColor,
        contentDescription = null
      )
      Text(
        modifier = Modifier.padding(start = 6.dp),
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = contentColor
      )
    }
  }
}

@Composable
private fun PulsingRecordingDot(
  color: Color,
  modifier: Modifier = Modifier
) {
  val pulse = rememberInfiniteTransition(label = "recording_pulse")
  val alpha by pulse.animateFloat(
    initialValue = 0.45f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 700),
      repeatMode = RepeatMode.Reverse
    ),
    label = "recording_pulse_alpha"
  )

  Box(
    modifier = modifier
      .size(10.dp)
      .clip(CircleShape)
      .background(color.copy(alpha = alpha))
  )
}

@Composable
private fun bubbleColor(isMine: Boolean): Color {
  return if (isMine) {
    MaterialTheme.colorScheme.tertiaryContainer
  } else if (MaterialTheme.colorScheme.background.luminance() > 0.5f) {
    Color(0xFFF3F4F8)
  } else {
    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
  }
}

@Composable
private fun bubbleContentColor(isMine: Boolean): Color {
  return if (isMine) {
    MaterialTheme.colorScheme.onTertiaryContainer
  } else {
    MaterialTheme.colorScheme.onBackground
  }
}

@Composable
private fun bubbleMetaColor(isMine: Boolean): Color {
  return if (isMine) {
    MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.62f)
  } else {
    MaterialTheme.colorScheme.onSurfaceVariant
  }
}

private fun bubbleShape(isMine: Boolean): RoundedCornerShape {
  return RoundedCornerShape(
    topStart = 18.dp,
    topEnd = 18.dp,
    bottomStart = if (isMine) 18.dp else 8.dp,
    bottomEnd = if (isMine) 8.dp else 18.dp
  )
}

@Composable
private fun ChatWallpaper(
  modifier: Modifier = Modifier
) {
  if (MaterialTheme.colorScheme.background.luminance() > 0.5f) {
    return
  }

  val outlineColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.028f)
  val dotColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.014f)

  Canvas(modifier = modifier) {
    val step = 96.dp.toPx()
    val stroke = Stroke(width = 1.3.dp.toPx())
    var row = 0
    var y = -step
    while (y < size.height + step) {
      var column = 0
      var x = if (row % 2 == 0) -step * 0.15f else step * 0.35f
      while (x < size.width + step) {
        when ((row + column) % 5) {
          0 -> drawCircle(
            color = outlineColor,
            radius = step * 0.18f,
            center = Offset(x + step * 0.38f, y + step * 0.38f),
            style = stroke
          )
          1 -> drawRoundRect(
            color = outlineColor,
            topLeft = Offset(x + step * 0.08f, y + step * 0.14f),
            size = Size(step * 0.34f, step * 0.24f),
            cornerRadius = CornerRadius(step * 0.1f, step * 0.1f),
            style = stroke
          )
          2 -> drawArc(
            color = outlineColor,
            startAngle = 10f,
            sweepAngle = 320f,
            useCenter = false,
            topLeft = Offset(x + step * 0.12f, y + step * 0.12f),
            size = Size(step * 0.34f, step * 0.34f),
            style = stroke
          )
          3 -> {
            drawLine(
              color = outlineColor,
              start = Offset(x + step * 0.1f, y + step * 0.22f),
              end = Offset(x + step * 0.34f, y + step * 0.22f),
              strokeWidth = 1.3.dp.toPx()
            )
            drawCircle(
              color = dotColor,
              radius = step * 0.045f,
              center = Offset(x + step * 0.22f, y + step * 0.32f)
            )
          }
          else -> {
            drawRoundRect(
              color = outlineColor,
              topLeft = Offset(x + step * 0.16f, y + step * 0.12f),
              size = Size(step * 0.16f, step * 0.24f),
              cornerRadius = CornerRadius(step * 0.08f, step * 0.08f),
              style = stroke
            )
            drawCircle(
              color = dotColor,
              radius = step * 0.04f,
              center = Offset(x + step * 0.34f, y + step * 0.18f)
            )
          }
        }
        x += step
        column++
      }
      y += step
      row++
    }
  }
}

private fun currentMessageTimeLabel(): String {
  return LocalTime.now()
    .format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
    .lowercase(Locale.getDefault())
}

private fun formatVoiceNoteDuration(durationMillis: Long): String {
  val totalSeconds = (durationMillis / 1000L).coerceAtLeast(1L)
  val minutes = totalSeconds / 60L
  val seconds = totalSeconds % 60L
  return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
}
