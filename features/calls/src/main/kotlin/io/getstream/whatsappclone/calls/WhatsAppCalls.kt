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

package io.getstream.whatsappclone.calls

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import io.getstream.whatsappclone.calls.R
import io.getstream.whatsappclone.designsystem.component.WhatsAppAvatar
import io.getstream.whatsappclone.designsystem.icon.WhatsAppIcons
import io.getstream.whatsappclone.model.PreviewCall
import io.getstream.whatsappclone.model.PreviewCallDirection
import io.getstream.whatsappclone.model.WhatsAppPreviewExperience
import io.getstream.whatsappclone.model.WhatsAppUser

@Composable
fun WhatsAppCalls(
  modifier: Modifier = Modifier,
  onHistoryItemClick: (WhatsAppUser) -> Unit = {}
) {
  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(start = 20.dp, top = 14.dp, end = 20.dp, bottom = 92.dp),
    verticalArrangement = Arrangement.spacedBy(0.dp)
  ) {
    item(contentType = "header") {
      Header()
    }

    item(contentType = "header_spacing") {
      Spacer(modifier = Modifier.size(10.dp))
    }

    items(
      items = WhatsAppPreviewExperience.calls,
      key = { it.id },
      contentType = { "call" }
    ) { call ->
      CallRow(call = call, onClick = { onHistoryItemClick(call.user) })
      if (call != WhatsAppPreviewExperience.calls.last()) {
        HorizontalDivider(
          color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
          modifier = Modifier.padding(start = 66.dp)
        )
      }
    }
  }
}

@Composable
private fun Header() {
  Text(
    text = stringResource(id = R.string.calls_title),
    style = MaterialTheme.typography.headlineSmall.copy(
      fontSize = 22.sp,
      fontWeight = FontWeight.SemiBold
    ),
    color = MaterialTheme.colorScheme.onBackground
  )
}

@Composable
private fun CallRow(
  call: PreviewCall,
  onClick: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    WhatsAppAvatar(
      imageUrl = call.user.picture,
      modifier = Modifier.size(52.dp),
      contentDescription = call.user.name
    )

    Column(
      modifier = Modifier
        .weight(1f)
        .padding(start = 12.dp)
    ) {
      Text(
        text = call.user.name,
        style = MaterialTheme.typography.titleSmall,
        color = if (call.direction == PreviewCallDirection.Missed) {
          MaterialTheme.colorScheme.error
        } else {
          MaterialTheme.colorScheme.onBackground
        },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )

      Spacer(modifier = Modifier.size(2.dp))

      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          modifier = Modifier.size(12.dp),
          imageVector = when (call.direction) {
            PreviewCallDirection.Incoming -> WhatsAppIcons.Received
            PreviewCallDirection.Outgoing -> WhatsAppIcons.Sent
            PreviewCallDirection.Missed -> WhatsAppIcons.Received
          },
        tint = when (call.direction) {
          PreviewCallDirection.Missed -> MaterialTheme.colorScheme.error
          else -> MaterialTheme.colorScheme.secondary
        },
        contentDescription = null
      )

        Text(
          modifier = Modifier.padding(start = 6.dp),
          text = call.timeLabel,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }

    androidx.compose.material3.Icon(
      modifier = Modifier
        .padding(start = 12.dp)
        .size(20.dp),
      imageVector = if (call.isVideo) WhatsAppIcons.Video else WhatsAppIcons.Call,
      tint = MaterialTheme.colorScheme.onBackground,
      contentDescription = null
    )
  }
}
