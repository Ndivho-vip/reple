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

package io.ndivho.reple.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import io.ndivho.reple.calls.info.RepleCallHistoryInfo
import io.ndivho.reple.chats.channels.RepleNewChat
import io.ndivho.reple.chats.messages.RepleMessages
import io.ndivho.reple.model.RepleUser
import io.ndivho.reple.status.RepleCreateStatus
import io.ndivho.reple.status.RepleStatusViewer
import io.ndivho.reple.ui.RepleHome
import io.ndivho.reple.ui.RepleHomeViewModel
import io.ndivho.reple.video.RepleVideoCall

fun NavGraphBuilder.repleHomeNavigation() {
  composable(route = RepleScreens.Home.name) {
    val homeViewModel: RepleHomeViewModel = hiltViewModel()
    RepleHome(
      onConversationClick = homeViewModel::navigateToMessages,
      onNewChatClick = homeViewModel::navigateToNewChat,
      onStatusClick = homeViewModel::navigateToStatusView,
      onCreateStatusClick = homeViewModel::navigateToCreateStatus,
      onCallInfoClick = homeViewModel::navigateToCallInfo
    )
  }

  composable(route = RepleScreens.NewChat.name) {
    val homeViewModel: RepleHomeViewModel = hiltViewModel()
    RepleNewChat(
      onBackClick = homeViewModel::navigateUp,
      onContactClick = homeViewModel::navigateToMessages
    )
  }

  composable(
    route = RepleScreens.StatusView.name,
    arguments = RepleScreens.StatusView.navArguments
  ) {
    val homeViewModel: RepleHomeViewModel = hiltViewModel()
    val statusId = it.arguments?.getString("statusId") ?: return@composable
    RepleStatusViewer(
      statusId = statusId,
      onBackClick = homeViewModel::navigateUp,
      onMessageClick = homeViewModel::navigateToMessages
    )
  }

  composable(route = RepleScreens.CreateStatus.name) {
    val homeViewModel: RepleHomeViewModel = hiltViewModel()
    RepleCreateStatus(
      onBackClick = homeViewModel::navigateUp,
      onShareClick = homeViewModel::navigateUp
    )
  }

  composable(
    route = RepleScreens.Messages.name,
    arguments = RepleScreens.Messages.navArguments
  ) {
    val channelId = it.arguments?.getString("channelId") ?: return@composable
    RepleMessages(
      channelId = channelId

    )
  }

  composable(
    route = RepleScreens.CallInfo.name,
    arguments = RepleScreens.CallInfo.navArguments
  ) {
    val repleUser = it.arguments?.getParcelable<RepleUser>(RepleScreens.CallInfo.KEY_USER)
      ?: return@composable

    RepleCallHistoryInfo(
      repleUser = repleUser
    )
  }

  composable(
    route = RepleScreens.VideoCall.name,
    arguments = RepleScreens.VideoCall.navArguments
  ) {
    val callId = it.arguments?.getString(RepleScreens.VideoCall.KEY_CALL_ID) ?: return@composable
    val videoCall =
      it.arguments?.getBoolean(RepleScreens.VideoCall.KEY_VIDEO_ID) ?: return@composable

    RepleVideoCall(id = callId, videoCall = videoCall)
  }
}
