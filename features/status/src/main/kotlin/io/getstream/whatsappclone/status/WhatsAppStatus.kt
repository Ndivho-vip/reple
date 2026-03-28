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

package io.getstream.whatsappclone.status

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.getstream.whatsappclone.designsystem.component.WhatsAppAvatar
import io.getstream.whatsappclone.designsystem.icon.WhatsAppIcons

private data class PulseMetrics(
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

private fun pulseMetrics(screenWidth: Dp): PulseMetrics {
  return when {
    screenWidth < 360.dp -> PulseMetrics(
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

    screenWidth < 600.dp -> PulseMetrics(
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

    else -> PulseMetrics(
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
fun WhatsAppStatus(
  modifier: Modifier = Modifier,
  onStatusClick: (String) -> Unit = {},
  onBroadcastClick: (String) -> Unit = {},
  onCreateStatusClick: () -> Unit = {}
) {
  BoxWithConstraints(
    modifier = modifier.fillMaxSize()
  ) {
    val metrics = pulseMetrics(screenWidth = maxWidth)
    var query by rememberSaveable { mutableStateOf("") }
    val filteredStories = remember(query) {
      StatusPreviewData.stories.filter { it.matchesPulseQuery(query) }
    }
    val filteredBroadcasts = remember(query) {
      StatusPreviewData.broadcasts.filter { it.matchesPulseQuery(query) }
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
        PulseHeader(metrics = metrics)
      }

      item {
        Spacer(modifier = Modifier.height(14.dp))
      }

      item {
        PulseSearchBar(
          modifier = Modifier.fillMaxWidth(),
          query = query,
          placeholder = stringResource(id = R.string.updates_search),
          height = metrics.searchBarHeight,
          onQueryChange = { query = it },
          onClearClick = { query = "" }
        )
      }

      item {
        Spacer(modifier = Modifier.height(18.dp))
      }

      if (filteredStories.isEmpty() && filteredBroadcasts.isEmpty()) {
        item {
          EmptyPulseState(
            modifier = Modifier.fillMaxWidth(),
            query = query
          )
        }
      } else {
        if (filteredStories.isNotEmpty()) {
          item {
            PulseSectionTitle(
              title = stringResource(id = R.string.updates_section_stories),
              subtitle = stringResource(
                id = R.string.updates_stories_count,
                filteredStories.count { !it.isMine }
              )
            )
          }

          itemsIndexed(filteredStories, key = { _, item -> item.id }) { index, item ->
            PulseStoryRow(
              item = item,
              metrics = metrics,
              onClick = {
                if (item.isMine) {
                  onCreateStatusClick()
                } else {
                  onStatusClick(item.id)
                }
              }
            )

            if (index != filteredStories.lastIndex || filteredBroadcasts.isNotEmpty()) {
              HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                modifier = Modifier.padding(start = metrics.avatarSize + 14.dp)
              )
            }
          }
        }

        if (filteredBroadcasts.isNotEmpty()) {
          item {
            Spacer(modifier = Modifier.height(18.dp))
            PulseSectionTitle(
              title = stringResource(id = R.string.updates_section_broadcasts),
              subtitle = stringResource(
                id = R.string.updates_broadcasts_count,
                filteredBroadcasts.size
              )
            )
          }

          itemsIndexed(filteredBroadcasts, key = { _, item -> item.id }) { index, item ->
            PulseBroadcastRow(
              item = item,
              metrics = metrics,
              onClick = { onBroadcastClick(item.chat.id) }
            )

            if (index != filteredBroadcasts.lastIndex) {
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
private fun PulseHeader(
  metrics: PulseMetrics
) {
  Text(
    text = stringResource(id = R.string.updates_title),
    style = MaterialTheme.typography.headlineSmall.copy(
      fontSize = metrics.titleSize,
      fontWeight = FontWeight.SemiBold
    ),
    color = MaterialTheme.colorScheme.primary
  )
}

@Composable
private fun PulseSearchBar(
  modifier: Modifier = Modifier,
  query: String,
  placeholder: String,
  height: Dp,
  onQueryChange: (String) -> Unit,
  onClearClick: () -> Unit
) {
  Surface(
    modifier = modifier.height(height),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surfaceVariant
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        modifier = Modifier.size(18.dp),
        imageVector = WhatsAppIcons.Search,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        contentDescription = null
      )

      Spacer(modifier = Modifier.width(10.dp))

      Box(modifier = Modifier.weight(1f)) {
        BasicTextField(
          value = query,
          onValueChange = onQueryChange,
          singleLine = true,
          textStyle = MaterialTheme.typography.bodyMedium.copy(
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onBackground
          ),
          cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
          modifier = Modifier.fillMaxWidth(),
          decorationBox = { innerTextField ->
            if (query.isBlank()) {
              Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium.copy(
                  fontSize = 15.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            innerTextField()
          }
        )
      }

      if (query.isNotBlank()) {
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
          modifier = Modifier
            .size(18.dp)
            .clickable(onClick = onClearClick),
          imageVector = WhatsAppIcons.Close,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          contentDescription = null
        )
      }
    }
  }
}

@Composable
private fun PulseSectionTitle(
  title: String,
  subtitle: String
) {
  Column(
    verticalArrangement = Arrangement.spacedBy(2.dp),
    modifier = Modifier.padding(bottom = 8.dp)
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelLarge.copy(
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium
      ),
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
      color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f)
    )
  }
}

@Composable
private fun PulseStoryRow(
  item: StatusStory,
  metrics: PulseMetrics,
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
    Box(contentAlignment = Alignment.BottomEnd) {
      WhatsAppAvatar(
        imageUrl = item.user.picture,
        contentDescription = item.user.name,
        modifier = Modifier.size(metrics.avatarSize),
        ringColor = when {
          item.isMine -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
          item.unseen -> MaterialTheme.colorScheme.primary
          else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        },
        ringWidth = 2.2.dp,
        innerPadding = 2.dp
      )

      if (item.isMine) {
        Surface(
          modifier = Modifier.size(19.dp),
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primary,
          tonalElevation = 0.dp
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = WhatsAppIcons.Add,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(12.dp)
            )
          }
        }
      }
    }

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
          text = if (item.isMine) {
            stringResource(id = R.string.updates_my_story)
          } else {
            item.user.name
          },
          style = MaterialTheme.typography.titleSmall.copy(
            fontSize = metrics.nameSize,
            fontWeight = if (item.unseen) FontWeight.SemiBold else FontWeight.Medium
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
            fontWeight = if (item.unseen) FontWeight.Medium else FontWeight.Normal
          ),
          color = if (item.unseen) {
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
          text = if (item.isMine) {
            stringResource(id = R.string.updates_my_story_subtitle)
          } else {
            item.preview
          },
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = metrics.previewSize),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Box(
          modifier = Modifier.widthIn(min = 24.dp),
          contentAlignment = Alignment.CenterEnd
        ) {
          if (item.unseen) {
            Box(
              modifier = Modifier
                .size(10.dp)
                .background(
                  color = MaterialTheme.colorScheme.primary,
                  shape = CircleShape
                )
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PulseBroadcastRow(
  item: StatusBroadcast,
  metrics: PulseMetrics,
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
      imageUrl = item.chat.user.picture,
      contentDescription = item.chat.user.name,
      modifier = Modifier.size(metrics.avatarSize),
      ringColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
      ringWidth = 2.dp,
      innerPadding = 2.dp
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
          text = item.chat.user.name,
          style = MaterialTheme.typography.titleSmall.copy(
            fontSize = metrics.nameSize,
            fontWeight = if (item.chat.unreadCount > 0) FontWeight.SemiBold else FontWeight.Medium
          ),
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
          text = item.chat.timeLabel,
          style = MaterialTheme.typography.bodySmall.copy(
            fontSize = metrics.timeSize,
            fontWeight = if (item.chat.unreadCount > 0) FontWeight.Medium else FontWeight.Normal
          ),
          color = if (item.chat.unreadCount > 0) {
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
          text = "${item.categoryLabel} - ${item.chat.preview}",
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = metrics.previewSize),
          color = if (item.chat.accentPreview) {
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
            item.chat.unreadCount > 0 -> {
              UnreadBadge(
                count = item.chat.unreadCount,
                minWidth = metrics.badgeMinWidth
              )
            }

            item.chat.leadingState == "pin" -> {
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
private fun EmptyPulseState(
  modifier: Modifier = Modifier,
  query: String
) {
  Surface(
    modifier = modifier.padding(top = 8.dp),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Text(
        text = stringResource(id = R.string.updates_empty_title),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onBackground
      )
      Text(
        text = if (query.isNotBlank()) {
          stringResource(id = R.string.updates_empty_search_body, query)
        } else {
          stringResource(id = R.string.updates_empty_generic_body)
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

private fun StatusStory.matchesPulseQuery(query: String): Boolean {
  if (query.isBlank()) return true

  return user.name.contains(query, ignoreCase = true) ||
    preview.contains(query, ignoreCase = true) ||
    timeLabel.contains(query, ignoreCase = true)
}

private fun StatusBroadcast.matchesPulseQuery(query: String): Boolean {
  if (query.isBlank()) return true

  return chat.user.name.contains(query, ignoreCase = true) ||
    chat.preview.contains(query, ignoreCase = true) ||
    categoryLabel.contains(query, ignoreCase = true) ||
    chat.timeLabel.contains(query, ignoreCase = true)
}
