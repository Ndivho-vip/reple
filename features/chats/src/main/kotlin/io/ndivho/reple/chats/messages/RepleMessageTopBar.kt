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

package io.ndivho.reple.chats.messages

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
import io.ndivho.reple.designsystem.component.RepleAvatar
import io.ndivho.reple.designsystem.component.RepleLoadingIndicator
import io.ndivho.reple.designsystem.icon.RepleIcons
import io.ndivho.reple.designsystem.theme.RepleTheme
import io.ndivho.reple.uistate.RepleMessageUiState

@Composable
fun RepleMessageTopBar(
  messageUiState: RepleMessageUiState,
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
        imageVector = RepleIcons.ArrowBack,
        tint = MaterialTheme.colorScheme.onBackground,
        contentDescription = null
      )

      RepleMessageUserInfo(messageUiState = messageUiState)

      Icon(
        modifier = Modifier
          .size(22.dp)
          .clickable {
            navigateToVideoCall(true)
          },
        imageVector = RepleIcons.Video,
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
        imageVector = RepleIcons.Call,
        tint = MaterialTheme.colorScheme.onBackground,
        contentDescription = null
      )

      Spacer(modifier = Modifier.size(16.dp))

      Icon(
        modifier = Modifier.size(22.dp),
        imageVector = RepleIcons.MoreVert,
        tint = MaterialTheme.colorScheme.onBackground,
        contentDescription = null
      )
    }
  }
}

@Composable
private fun RowScope.RepleMessageUserInfo(
  messageUiState: RepleMessageUiState
) {
  when (messageUiState) {
    RepleMessageUiState.Loading -> {
      Row(
        modifier = Modifier
          .weight(1f)
          .padding(start = 12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        RepleLoadingIndicator()
      }
    }

    RepleMessageUiState.Error -> {
      Text(
        modifier = Modifier
          .weight(1f)
          .padding(start = 12.dp),
        text = "",
        style = MaterialTheme.typography.bodyMedium
      )
    }

    is RepleMessageUiState.Success -> {
      Row(
        modifier = Modifier
          .weight(1f)
          .padding(start = 10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        RepleAvatar(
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
private fun RepleTopBarPreview() {
  RepleTheme {
    RepleMessageTopBar(
      messageUiState = RepleMessageUiState.Loading,
      navigateToVideoCall = {},
      onBackClick = {}
    )
  }
}

@Preview
@Composable
private fun RepleTopBarDarkPreview() {
  RepleTheme(darkTheme = true) {
    RepleMessageTopBar(
      messageUiState = RepleMessageUiState.Loading,
      navigateToVideoCall = {},
      onBackClick = {}
    )
  }
}
