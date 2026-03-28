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

package io.getstream.whatsappclone.chats.channels

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.getstream.whatsappclone.chats.R
import io.getstream.whatsappclone.designsystem.component.WhatsAppAvatar
import io.getstream.whatsappclone.designsystem.icon.WhatsAppIcons
import io.getstream.whatsappclone.model.PreviewChat
import io.getstream.whatsappclone.model.WhatsAppPreviewExperience
import io.getstream.whatsappclone.model.WhatsAppUser

private data class ChatsHomeMetrics(
  val screenHorizontalPadding: Dp,
  val headerTopPadding: Dp,
  val titleSize: TextUnit,
  val searchBarHeight: Dp,
  val avatarSize: Dp,
  val rowMinHeight: Dp,
  val rowVerticalPadding: Dp,
  val nameSize: TextUnit,
  val previewSize: TextUnit,
  val timeSize: TextUnit,
  val badgeMinWidth: Dp,
  val listBottomPadding: Dp
)

private fun chatsHomeMetrics(screenWidth: Dp): ChatsHomeMetrics {
  return when {
    screenWidth < 360.dp -> ChatsHomeMetrics(
      screenHorizontalPadding = 18.dp,
      headerTopPadding = 14.dp,
      titleSize = 29.sp,
      searchBarHeight = 48.dp,
      avatarSize = 54.dp,
      rowMinHeight = 74.dp,
      rowVerticalPadding = 10.dp,
      nameSize = 16.sp,
      previewSize = 13.5.sp,
      timeSize = 12.sp,
      badgeMinWidth = 22.dp,
      listBottomPadding = 108.dp
    )

    screenWidth < 600.dp -> ChatsHomeMetrics(
      screenHorizontalPadding = 20.dp,
      headerTopPadding = 16.dp,
      titleSize = 30.sp,
      searchBarHeight = 50.dp,
      avatarSize = 56.dp,
      rowMinHeight = 78.dp,
      rowVerticalPadding = 11.dp,
      nameSize = 16.5.sp,
      previewSize = 14.sp,
      timeSize = 12.sp,
      badgeMinWidth = 22.dp,
      listBottomPadding = 116.dp
    )

    else -> ChatsHomeMetrics(
      screenHorizontalPadding = 24.dp,
      headerTopPadding = 18.dp,
      titleSize = 32.sp,
      searchBarHeight = 52.dp,
      avatarSize = 60.dp,
      rowMinHeight = 82.dp,
      rowVerticalPadding = 12.dp,
      nameSize = 17.sp,
      previewSize = 14.5.sp,
      timeSize = 12.5.sp,
      badgeMinWidth = 24.dp,
      listBottomPadding = 128.dp
    )
  }
}

@Composable
fun WhatsAppChatsHome(
  modifier: Modifier = Modifier,
  onConversationClick: (String) -> Unit
) {
  BoxWithConstraints(
    modifier = modifier.fillMaxSize()
  ) {
    val metrics = chatsHomeMetrics(screenWidth = maxWidth)
    var query by rememberSaveable { mutableStateOf("") }
    val chats = remember(query) {
      WhatsAppPreviewExperience.chats.filter { it.matchesQuery(query) }
    }
    val contacts = remember(query) {
      WhatsAppPreviewExperience.contactsOnWhatsApp.filter { it.matchesQuery(query) }
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background),
      contentPadding = PaddingValues(
        start = metrics.screenHorizontalPadding,
        top = metrics.headerTopPadding,
        end = metrics.screenHorizontalPadding,
        bottom = metrics.listBottomPadding
      )
    ) {
      item {
        ChatsHeader(metrics = metrics)
      }

      item {
        Spacer(modifier = Modifier.height(14.dp))
      }

      item {
        SearchBar(
          modifier = Modifier.fillMaxWidth(),
          text = stringResource(id = R.string.chat_search_placeholder),
          height = metrics.searchBarHeight,
          query = query,
          onQueryChange = { query = it },
          onClearClick = { query = "" }
        )
      }

      item {
        Spacer(modifier = Modifier.height(14.dp))
      }

      if (chats.isEmpty() && contacts.isEmpty()) {
        item {
          EmptyResultsState(
            modifier = Modifier.fillMaxWidth(),
            query = query
          )
        }
      } else {
        itemsIndexed(chats, key = { _, item -> item.id }) { index, item ->
          ChatRow(
            item = item,
            metrics = metrics,
            onClick = { onConversationClick(item.id) }
          )

          if (index != chats.lastIndex || contacts.isNotEmpty()) {
            HorizontalDivider(
              color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
              modifier = Modifier.padding(start = metrics.avatarSize + 14.dp)
            )
          }
        }

        if (contacts.isNotEmpty()) {
          item {
            Spacer(modifier = Modifier.height(18.dp))
            Text(
              text = stringResource(id = R.string.chat_contacts_section),
              style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
              ),
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
          }

          itemsIndexed(contacts, key = { _, user -> user.login }) { index, user ->
            ContactSuggestionRow(
              user = user,
              metrics = metrics,
              onClick = { onConversationClick(user.login) }
            )

            if (index != contacts.lastIndex) {
              HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                modifier = Modifier.padding(start = metrics.avatarSize + 14.dp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ChatsHeader(
  metrics: ChatsHomeMetrics
) {
  Text(
    text = stringResource(id = R.string.chat_title),
    style = MaterialTheme.typography.headlineSmall.copy(
      fontSize = metrics.titleSize,
      fontWeight = FontWeight.SemiBold
    ),
    color = MaterialTheme.colorScheme.primary
  )
}

@Composable
internal fun SearchBar(
  modifier: Modifier = Modifier,
  text: String,
  prefix: String? = null,
  trailingIcon: ImageVector? = null,
  showSearchIcon: Boolean = true,
  height: Dp = 56.dp,
  query: String? = null,
  onQueryChange: ((String) -> Unit)? = null,
  onClearClick: (() -> Unit)? = null
) {
  val shape = RoundedCornerShape(18.dp)
  val inputValue = query.orEmpty()
  val isInteractive = onQueryChange != null
  val contentTextStyle = MaterialTheme.typography.bodyMedium.copy(
    fontSize = 15.sp,
    color = MaterialTheme.colorScheme.onBackground
  )

  Surface(
    modifier = modifier.height(height),
    shape = shape,
    color = MaterialTheme.colorScheme.surfaceVariant
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      if (showSearchIcon) {
        Icon(
          modifier = Modifier.size(18.dp),
          imageVector = WhatsAppIcons.Search,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          contentDescription = null
        )
        Spacer(modifier = Modifier.width(10.dp))
      }

      if (prefix != null) {
        Text(
          text = prefix,
          style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
          color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.width(6.dp))
      }

      Box(modifier = Modifier.weight(1f)) {
        if (isInteractive) {
          BasicTextField(
            value = inputValue,
            onValueChange = { onQueryChange?.invoke(it) },
            singleLine = true,
            textStyle = contentTextStyle,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { innerTextField ->
              if (inputValue.isEmpty()) {
                Text(
                  text = text,
                  style = contentTextStyle.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
              innerTextField()
            }
          )
        } else {
          Text(
            text = text,
            style = contentTextStyle.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      when {
        isInteractive && inputValue.isNotEmpty() -> {
          Spacer(modifier = Modifier.width(8.dp))
          Icon(
            modifier = Modifier
              .size(18.dp)
              .clickable { onClearClick?.invoke() },
            imageVector = WhatsAppIcons.Close,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            contentDescription = stringResource(id = R.string.chat_clear_search)
          )
        }

        trailingIcon != null -> {
          Spacer(modifier = Modifier.width(8.dp))
          Icon(
            modifier = Modifier.size(18.dp),
            imageVector = trailingIcon,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            contentDescription = null
          )
        }
      }
    }
  }
}

@Composable
private fun ChatRow(
  item: PreviewChat,
  metrics: ChatsHomeMetrics,
  onClick: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = metrics.rowMinHeight)
      .clickable(onClick = onClick)
      .padding(vertical = metrics.rowVerticalPadding),
    verticalAlignment = Alignment.CenterVertically
  ) {
    WhatsAppAvatar(
      imageUrl = item.user.picture,
      contentDescription = item.user.name,
      modifier = Modifier.size(metrics.avatarSize)
    )

    Spacer(modifier = Modifier.width(14.dp))

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = item.user.name,
          style = MaterialTheme.typography.titleSmall.copy(
            fontSize = metrics.nameSize,
            fontWeight = if (item.unreadCount > 0) FontWeight.SemiBold else FontWeight.Medium
          ),
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
          text = item.timeLabel,
          style = MaterialTheme.typography.bodySmall.copy(
            fontSize = metrics.timeSize,
            fontWeight = if (item.unreadCount > 0) FontWeight.Medium else FontWeight.Normal
          ),
          color = if (item.unreadCount > 0) {
            MaterialTheme.colorScheme.primary
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          }
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = item.preview,
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = metrics.previewSize),
          color = if (item.accentPreview) {
            MaterialTheme.colorScheme.primary
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          },
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Box(
          modifier = Modifier.widthIn(min = 24.dp),
          contentAlignment = Alignment.CenterEnd
        ) {
          when {
            item.unreadCount > 0 -> {
              UnreadBadge(
                count = item.unreadCount,
                minWidth = metrics.badgeMinWidth
              )
            }

            item.leadingState == "pin" -> {
              Icon(
                imageVector = WhatsAppIcons.Pin,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ContactSuggestionRow(
  user: WhatsAppUser,
  metrics: ChatsHomeMetrics,
  onClick: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = metrics.rowMinHeight)
      .clickable(onClick = onClick)
      .padding(vertical = metrics.rowVerticalPadding),
    verticalAlignment = Alignment.CenterVertically
  ) {
    WhatsAppAvatar(
      imageUrl = user.picture,
      contentDescription = user.name,
      modifier = Modifier.size(metrics.avatarSize)
    )

    Spacer(modifier = Modifier.width(14.dp))

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
      Text(
        text = user.name,
        style = MaterialTheme.typography.titleSmall.copy(
          fontSize = metrics.nameSize,
          fontWeight = FontWeight.Medium
        ),
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Text(
        text = user.location,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = metrics.previewSize),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun UnreadBadge(
  count: Int,
  minWidth: Dp
) {
  Surface(
    modifier = Modifier
      .defaultMinSize(minWidth = minWidth)
      .height(22.dp),
    shape = CircleShape,
    color = MaterialTheme.colorScheme.primary
  ) {
    Box(
      modifier = Modifier
        .fillMaxHeight()
        .padding(horizontal = 7.dp),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = count.toString(),
        style = MaterialTheme.typography.labelMedium.copy(
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold
        ),
        color = MaterialTheme.colorScheme.onPrimary,
        textAlign = TextAlign.Center
      )
    }
  }
}

@Composable
private fun EmptyResultsState(
  modifier: Modifier = Modifier,
  query: String
) {
  Surface(
    modifier = modifier.padding(top = 8.dp),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface
  ) {
    Box(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
      Text(
        text = if (query.isNotBlank()) {
          stringResource(id = R.string.chat_empty_search_body, query)
        } else {
          stringResource(id = R.string.chat_contacts_empty)
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

private fun PreviewChat.matchesQuery(query: String): Boolean {
  if (query.isBlank()) return true

  return user.name.contains(query, ignoreCase = true) ||
    preview.contains(query, ignoreCase = true) ||
    timeLabel.contains(query, ignoreCase = true)
}

private fun WhatsAppUser.matchesQuery(query: String): Boolean {
  if (query.isBlank()) return true

  return name.contains(query, ignoreCase = true) ||
    location.contains(query, ignoreCase = true)
}
