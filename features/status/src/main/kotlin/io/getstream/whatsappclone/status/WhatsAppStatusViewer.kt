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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.getstream.whatsappclone.designsystem.component.WhatsAppAvatar
import io.getstream.whatsappclone.designsystem.icon.WhatsAppIcons

@Composable
fun WhatsAppStatusViewer(
  statusId: String,
  onBackClick: () -> Unit,
  onMessageClick: (String) -> Unit
) {
  val story = remember(statusId) { StatusPreviewData.story(statusId) }

  if (story == null) {
    MissingStatusState(onBackClick = onBackClick)
    return
  }

  var currentFrameIndex by rememberSaveable(statusId) { mutableIntStateOf(0) }
  val frame = story.frames[currentFrameIndex.coerceIn(0, story.frames.lastIndex)]
  val palette = statusThemePalette(frame.theme)
  val interactionSource = remember { MutableInteractionSource() }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(palette.gradient)
  ) {
    StatusBackgroundGlow(palette = palette)

    Row(modifier = Modifier.fillMaxSize()) {
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .clickable(
            interactionSource = interactionSource,
            indication = null
          ) {
            if (currentFrameIndex > 0) currentFrameIndex -= 1
          }
      )
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .clickable(
            interactionSource = interactionSource,
            indication = null
          ) {
            if (currentFrameIndex < story.frames.lastIndex) currentFrameIndex += 1
          }
      )
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
      StatusProgressRow(
        currentIndex = currentFrameIndex,
        total = story.frames.size
      )

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable(onClick = onBackClick),
          shape = CircleShape,
          color = Color.White.copy(alpha = 0.18f)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = WhatsAppIcons.ArrowBack,
              contentDescription = stringResource(id = R.string.status_back),
              tint = Color.White,
              modifier = Modifier.size(18.dp)
            )
          }
        }

        Spacer(modifier = Modifier.width(12.dp))

        WhatsAppAvatar(
          imageUrl = story.user.picture,
          contentDescription = story.user.name,
          modifier = Modifier.size(40.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = story.user.name,
            style = MaterialTheme.typography.titleSmall.copy(
              fontWeight = FontWeight.SemiBold,
              fontSize = 16.sp
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = frame.footer,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = Color.White.copy(alpha = 0.82f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Surface(
          modifier = Modifier.size(36.dp),
          shape = CircleShape,
          color = Color.White.copy(alpha = 0.16f)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = WhatsAppIcons.MoreVert,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.weight(1f))

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = Color.White.copy(alpha = 0.14f)
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = palette.accent.copy(alpha = 0.22f)
          ) {
            Text(
              text = stringResource(
                id = R.string.status_story_page_counter,
                currentFrameIndex + 1,
                story.frames.size
              ),
              style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
              ),
              color = Color.White,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            )
          }

          Text(
            text = frame.title,
            style = MaterialTheme.typography.headlineSmall.copy(
              fontSize = 30.sp,
              fontWeight = FontWeight.Bold,
              lineHeight = 34.sp
            ),
            color = Color.White
          )

          Text(
            text = frame.body,
            style = MaterialTheme.typography.bodyLarge.copy(
              fontSize = 17.sp,
              lineHeight = 26.sp
            ),
            color = Color.White.copy(alpha = 0.92f)
          )

          HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

          Text(
            text = stringResource(id = R.string.status_tap_hint),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = Color.White.copy(alpha = 0.76f)
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(999.dp),
          color = Color.White.copy(alpha = 0.16f)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onMessageClick(story.user.login) }
              .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
          ) {
            Icon(
              imageVector = WhatsAppIcons.Message,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = stringResource(id = R.string.status_reply_action),
              style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
              ),
              color = Color.White
            )
          }
        }

        Button(
          onClick = {
            if (currentFrameIndex < story.frames.lastIndex) {
              currentFrameIndex += 1
            }
          },
          enabled = currentFrameIndex < story.frames.lastIndex,
          shape = RoundedCornerShape(999.dp)
        ) {
          Text(
            text = stringResource(id = R.string.status_next_action),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
          )
        }
      }
    }
  }
}

@Composable
private fun StatusProgressRow(
  currentIndex: Int,
  total: Int
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(6.dp)
  ) {
    repeat(total) { index ->
      Box(
        modifier = Modifier
          .weight(1f)
          .height(4.dp)
          .clip(RoundedCornerShape(999.dp))
          .background(
            if (index <= currentIndex) {
              Color.White
            } else {
              Color.White.copy(alpha = 0.28f)
            }
          )
      )
    }
  }
}

@Composable
private fun StatusBackgroundGlow(
  palette: StatusThemePalette
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .padding(top = 140.dp)
  ) {
    Box(
      modifier = Modifier
        .align(Alignment.TopStart)
        .padding(start = 16.dp)
        .size(220.dp)
        .clip(CircleShape)
        .background(palette.surfaceTint)
    )
    Box(
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 4.dp, bottom = 84.dp)
        .size(260.dp)
        .clip(CircleShape)
        .background(Color.White.copy(alpha = 0.08f))
    )
  }
}

@Composable
private fun MissingStatusState(
  onBackClick: () -> Unit
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .padding(24.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      Text(
        text = stringResource(id = R.string.status_missing_title),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center
      )
      Text(
        text = stringResource(id = R.string.status_missing_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
      )
      Button(onClick = onBackClick) {
        Text(text = stringResource(id = R.string.status_back))
      }
    }
  }
}
