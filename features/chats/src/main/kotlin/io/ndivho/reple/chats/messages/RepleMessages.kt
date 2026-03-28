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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.getstream.chat.android.compose.ui.messages.MessagesScreen
import io.getstream.chat.android.compose.viewmodel.messages.MessagesViewModelFactory
import io.ndivho.reple.model.ReplePreviewExperience
import io.ndivho.reple.chats.theme.RepleChatTheme

@Composable
fun RepleMessages(
  channelId: String,
  repleMessagesViewModel: RepleMessagesViewModel = hiltViewModel()
) {
  val previewConversation = ReplePreviewExperience.conversation(channelId)
  val messageUiState by repleMessagesViewModel.messageUiSate.collectAsStateWithLifecycle()

  if (previewConversation != null) {
    ReplePreviewMessages(
      conversation = previewConversation,
      onBackClick = { repleMessagesViewModel.handleEvents(RepleMessageEvent.NavigateUp) },
      onAudioCallClick = {
        repleMessagesViewModel.navigateToVideoCall(channelId, videoCall = false)
      }
    )
    return
  }

  RepleChatTheme {
    Column(Modifier.fillMaxSize()) {
      RepleMessageTopBar(
        messageUiState = messageUiState,
        navigateToVideoCall = {
          repleMessagesViewModel.navigateToVideoCall(channelId, videoCall = it)
        },
        onBackClick = { repleMessagesViewModel.handleEvents(RepleMessageEvent.NavigateUp) }
      )

      MessagesScreen(
        viewModelFactory = MessagesViewModelFactory(
          context = LocalContext.current,
          channelId = channelId,
          messageLimit = 30
        ),
        showHeader = false,
        onBackPressed = { repleMessagesViewModel.handleEvents(RepleMessageEvent.NavigateUp) }
      )
    }
  }
}
