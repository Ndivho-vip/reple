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

package io.getstream.whatsappclone.chats.messages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.getstream.whatsappclone.designsystem.component.WhatsAppAvatar
import io.getstream.whatsappclone.designsystem.component.WhatsAppLoadingIndicator
import io.getstream.whatsappclone.designsystem.icon.WhatsAppIcons
import io.getstream.whatsappclone.designsystem.theme.WhatsAppCloneComposeTheme
import io.getstream.whatsappclone.uistate.WhatsAppMessageUiState

@Composable
fun WhatsAppMessageTopBar(
  messageUiState: WhatsAppMessageUiState,
  navigateToVideoCall: (Boolean) -> Unit,
  onBackClick: () -> Unit
) {
  Surface(color = MaterialTheme.colorScheme.surface) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        modifier = Modifier
          .size(22.dp)
          .clickable(onClick = onBackClick),
        imageVector = WhatsAppIcons.ArrowBack,
        tint = MaterialTheme.colorScheme.onBackground,
        contentDescription = null
      )

      WhatsAppMessageUserInfo(messageUiState = messageUiState)

      Icon(
        modifier = Modifier
          .size(22.dp)
          .clickable {
            navigateToVideoCall(true)
          },
        imageVector = WhatsAppIcons.Video,
        tint = MaterialTheme.colorScheme.onBackground,
        contentDescription = null
      )

      Spacer(modifier = Modifier.size(16.dp))

      Icon(
        modifier = Modifier
          .size(22.dp)
          .clickable {
            navigateToVideoCall(false)
          },
        imageVector = WhatsAppIcons.Call,
        tint = MaterialTheme.colorScheme.onBackground,
        contentDescription = null
      )

      Spacer(modifier = Modifier.size(16.dp))

      Icon(
        modifier = Modifier.size(22.dp),
        imageVector = WhatsAppIcons.MoreVert,
        tint = MaterialTheme.colorScheme.onBackground,
        contentDescription = null
      )
    }
  }
}

@Composable
private fun RowScope.WhatsAppMessageUserInfo(
  messageUiState: WhatsAppMessageUiState
) {
  when (messageUiState) {
    WhatsAppMessageUiState.Loading -> {
      Row(
        modifier = Modifier
          .weight(1f)
          .padding(start = 12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        WhatsAppLoadingIndicator()
      }
    }

    WhatsAppMessageUiState.Error -> {
      Text(
        modifier = Modifier
          .weight(1f)
          .padding(start = 12.dp),
        text = "",
        style = MaterialTheme.typography.bodyMedium
      )
    }

    is WhatsAppMessageUiState.Success -> {
      Row(
        modifier = Modifier
          .weight(1f)
          .padding(start = 10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        WhatsAppAvatar(
          imageUrl = messageUiState.data.image,
          modifier = Modifier.size(36.dp),
          contentDescription = messageUiState.data.name
        )

        Text(
          modifier = Modifier.padding(start = 12.dp),
          text = messageUiState.data.name,
          color = MaterialTheme.colorScheme.onBackground,
          style = MaterialTheme.typography.titleSmall
        )
      }
    }
  }
}

@Preview
@Composable
private fun WhatsAppTopBarPreview() {
  WhatsAppCloneComposeTheme {
    WhatsAppMessageTopBar(
      messageUiState = WhatsAppMessageUiState.Loading,
      navigateToVideoCall = {},
      onBackClick = {}
    )
  }
}

@Preview
@Composable
private fun WhatsAppTopBarDarkPreview() {
  WhatsAppCloneComposeTheme(darkTheme = true) {
    WhatsAppMessageTopBar(
      messageUiState = WhatsAppMessageUiState.Loading,
      navigateToVideoCall = {},
      onBackClick = {}
    )
  }
}
