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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.getstream.whatsappclone.designsystem.component.WhatsAppAvatar
import io.getstream.whatsappclone.designsystem.icon.WhatsAppIcons
import io.getstream.whatsappclone.model.WhatsAppPreviewExperience

private enum class StatusComposerMode {
  Text,
  Photo,
  Voice
}

@Composable
fun WhatsAppCreateStatus(
  onBackClick: () -> Unit,
  onShareClick: () -> Unit
) {
  var caption by rememberSaveable {
    mutableStateOf("Quiet little upgrade. Pulse is finally feeling like the same app.")
  }
  var selectedTheme by rememberSaveable { mutableStateOf(StatusTheme.Mint) }
  var composerMode by rememberSaveable { mutableStateOf(StatusComposerMode.Text) }
  val palette = statusThemePalette(selectedTheme)

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .statusBarsPadding()
      .navigationBarsPadding(),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(18.dp)
  ) {
    item {
      Row(
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .clickable(onClick = onBackClick),
          shape = CircleShape,
          color = MaterialTheme.colorScheme.surfaceVariant
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = WhatsAppIcons.ArrowBack,
              contentDescription = stringResource(id = R.string.status_back),
              tint = MaterialTheme.colorScheme.onBackground,
              modifier = Modifier.size(18.dp)
            )
          }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(id = R.string.create_status_title),
            style = MaterialTheme.typography.headlineSmall.copy(
              fontSize = 28.sp,
              fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.primary
          )
          Text(
            text = stringResource(id = R.string.create_status_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }

    item {
      Surface(
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(292.dp)
            .background(palette.gradient)
            .padding(20.dp)
        ) {
          Box(
            modifier = Modifier
              .align(Alignment.TopStart)
              .size(120.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.12f))
          )

          Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              WhatsAppAvatar(
                imageUrl = WhatsAppPreviewExperience.profileUser.picture,
                contentDescription = WhatsAppPreviewExperience.profileUser.name,
                modifier = Modifier.size(44.dp)
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = stringResource(id = R.string.updates_my_story),
                  style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                  ),
                  color = Color.White
                )
                Text(
                  text = stringResource(id = R.string.create_status_preview_meta),
                  style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                  color = Color.White.copy(alpha = 0.82f)
                )
              }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.White.copy(alpha = 0.18f)
              ) {
                Text(
                  text = when (composerMode) {
                    StatusComposerMode.Text -> stringResource(id = R.string.create_status_mode_text)
                    StatusComposerMode.Photo -> stringResource(id = R.string.create_status_mode_photo)
                    StatusComposerMode.Voice -> stringResource(id = R.string.create_status_mode_voice)
                  },
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                  style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                  ),
                  color = Color.White
                )
              }

              Text(
                text = caption.ifBlank { stringResource(id = R.string.create_status_placeholder) },
                style = MaterialTheme.typography.headlineSmall.copy(
                  fontSize = 28.sp,
                  fontWeight = FontWeight.Bold,
                  lineHeight = 33.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Start
              )
            }
          }
        }
      }
    }

    item {
      Text(
        text = stringResource(id = R.string.create_status_format_label),
        style = MaterialTheme.typography.titleSmall.copy(
          fontSize = 16.sp,
          fontWeight = FontWeight.SemiBold
        ),
        color = MaterialTheme.colorScheme.onBackground
      )
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ComposerModeChip(
          label = stringResource(id = R.string.create_status_mode_text),
          selected = composerMode == StatusComposerMode.Text,
          onClick = { composerMode = StatusComposerMode.Text }
        )
        ComposerModeChip(
          label = stringResource(id = R.string.create_status_mode_photo),
          selected = composerMode == StatusComposerMode.Photo,
          onClick = { composerMode = StatusComposerMode.Photo }
        )
        ComposerModeChip(
          label = stringResource(id = R.string.create_status_mode_voice),
          selected = composerMode == StatusComposerMode.Voice,
          onClick = { composerMode = StatusComposerMode.Voice }
        )
      }
    }

    item {
      OutlinedTextField(
        value = caption,
        onValueChange = { caption = it },
        modifier = Modifier.fillMaxWidth(),
        minLines = 4,
        maxLines = 6,
        shape = RoundedCornerShape(22.dp),
        placeholder = {
          Text(text = stringResource(id = R.string.create_status_placeholder))
        },
        label = {
          Text(text = stringResource(id = R.string.create_status_caption_label))
        }
      )
    }

    item {
      Text(
        text = stringResource(id = R.string.create_status_theme_label),
        style = MaterialTheme.typography.titleSmall.copy(
          fontSize = 16.sp,
          fontWeight = FontWeight.SemiBold
        ),
        color = MaterialTheme.colorScheme.onBackground
      )
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(StatusPreviewData.templates) { theme ->
          ThemeCard(
            theme = theme,
            selected = selectedTheme == theme,
            onClick = { selectedTheme = theme }
          )
        }
      }
    }

    item {
      StatusSettingCard(
        icon = WhatsAppIcons.Contacts,
        title = stringResource(id = R.string.create_status_audience_title),
        subtitle = stringResource(id = R.string.create_status_audience_body)
      )
    }

    item {
      StatusSettingCard(
        icon = WhatsAppIcons.Calendar,
        title = stringResource(id = R.string.create_status_expiry_title),
        subtitle = stringResource(id = R.string.create_status_expiry_body)
      )
    }

    item {
      Button(
        onClick = onShareClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp)
      ) {
        Icon(
          imageVector = WhatsAppIcons.Send,
          contentDescription = null,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = stringResource(id = R.string.create_status_share_action),
          style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp
          )
        )
      }
    }
  }
}

@Composable
private fun ComposerModeChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit
) {
  FilterChip(
    selected = selected,
    onClick = onClick,
    label = {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium)
      )
    }
  )
}

@Composable
private fun ThemeCard(
  theme: StatusTheme,
  selected: Boolean,
  onClick: () -> Unit
) {
  val palette = statusThemePalette(theme)

  Surface(
    modifier = Modifier
      .width(136.dp)
      .height(108.dp)
      .clip(RoundedCornerShape(24.dp))
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(24.dp),
    border = androidx.compose.foundation.BorderStroke(
      width = if (selected) 2.dp else 1.dp,
      color = if (selected) {
        MaterialTheme.colorScheme.primary
      } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
      }
    )
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(palette.gradient)
        .padding(14.dp)
    ) {
      Text(
        text = statusThemeLabel(theme),
        style = MaterialTheme.typography.titleSmall.copy(
          fontWeight = FontWeight.SemiBold,
          fontSize = 15.sp
        ),
        color = Color.White,
        modifier = Modifier.align(Alignment.BottomStart)
      )
    }
  }
}

@Composable
private fun StatusSettingCard(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String
) {
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 1.dp
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp, vertical = 16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(42.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp)
        )
      }
      Spacer(modifier = Modifier.width(14.dp))
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
          ),
          color = MaterialTheme.colorScheme.onBackground
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}
