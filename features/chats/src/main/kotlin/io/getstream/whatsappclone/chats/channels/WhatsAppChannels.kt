/*
 * Copyright 2023 Stream.IO, Inc. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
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

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.skydoves.landscapist.glide.GlideImage
import io.getstream.chat.android.compose.ui.channels.ChannelsScreen
import io.getstream.whatsappclone.chats.BuildConfig
import io.getstream.whatsappclone.chats.R
import io.getstream.whatsappclone.chats.theme.WhatsAppChatTheme
import io.getstream.whatsappclone.designsystem.icon.WhatsAppIcons
import io.getstream.whatsappclone.designsystem.theme.GREEN450
import io.getstream.whatsappclone.designsystem.theme.GREEN500
import io.getstream.whatsappclone.designsystem.theme.getTitleColor
import io.getstream.whatsappclone.model.WhatsAppPreviewData
import io.getstream.whatsappclone.model.WhatsAppUser
import io.getstream.whatsappclone.model.isStreamApiKeyConfigured

private data class DemoConversation(
  val user: WhatsAppUser,
  val preview: String,
  val timeLabel: String,
  val unreadCount: Int = 0
)

private val demoConversations = listOf(
  DemoConversation(
    user = WhatsAppPreviewData.users[0],
    preview = "Studio drop is live. Do we want a voice note version too?",
    timeLabel = "09:24",
    unreadCount = 3
  ),
  DemoConversation(
    user = WhatsAppPreviewData.users[1],
    preview = "Locked in for tonight. Send me the final cut when you can.",
    timeLabel = "08:11",
    unreadCount = 1
  ),
  DemoConversation(
    user = WhatsAppPreviewData.users[2],
    preview = "That launch page feels much sharper now.",
    timeLabel = "Yesterday"
  ),
  DemoConversation(
    user = WhatsAppPreviewData.users[3],
    preview = "Call me when you land. I have the deck ready.",
    timeLabel = "Yesterday"
  ),
  DemoConversation(
    user = WhatsAppPreviewData.users[4],
    preview = "This could become a really good story flow.",
    timeLabel = "Mon",
    unreadCount = 2
  )
)

@Composable
fun WhatsAppChannels() {
  WhatsAppChatTheme {
    if (isStreamApiKeyConfigured(BuildConfig.STREAM_API_KEY)) {
      LiveWhatsAppChannels()
    } else {
      DemoWhatsAppChannels()
    }
  }
}

@Composable
private fun LiveWhatsAppChannels(
  whatsChannelsViewModel: WhatsChannelsViewModel = hiltViewModel()
) {
  Box(modifier = Modifier.fillMaxSize()) {
    ChannelsScreen(
      isShowingHeader = false,
      onChannelClick = { channel ->
        whatsChannelsViewModel.navigateToMessages(channel.cid)
      }
    )

    FloatingActionButton(
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(16.dp)
        .size(58.dp),
      containerColor = GREEN500,
      shape = CircleShape,
      onClick = { whatsChannelsViewModel.createChannel() }
    ) {
      Icon(
        imageVector = WhatsAppIcons.Message,
        contentDescription = null,
        tint = Color.White
      )
    }
  }
}

@Composable
private fun DemoWhatsAppChannels() {
  Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 12.dp, top = 12.dp, end = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      item {
        DemoModeBanner()
      }

      items(
        items = demoConversations,
        key = { it.user.cell }
      ) { conversation ->
        DemoConversationRow(conversation = conversation)
      }
    }

    FloatingActionButton(
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(16.dp)
        .size(58.dp),
      containerColor = GREEN500,
      shape = CircleShape,
      onClick = { }
    ) {
      Icon(
        imageVector = WhatsAppIcons.Message,
        contentDescription = null,
        tint = Color.White
      )
    }
  }
}

@Composable
private fun DemoModeBanner() {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(28.dp),
    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
    border = BorderStroke(1.dp, GREEN450.copy(alpha = 0.18f))
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = stringResource(id = R.string.demo_channels_title),
        style = MaterialTheme.typography.titleMedium,
        color = getTitleColor()
      )

      Spacer(modifier = Modifier.size(8.dp))

      Text(
        text = stringResource(id = R.string.demo_channels_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onTertiary
      )
    }
  }
}

@Composable
private fun DemoConversationRow(
  conversation: DemoConversation
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 4.dp, vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    GlideImage(
      modifier = Modifier
        .size(58.dp)
        .clip(CircleShape),
      imageModel = { conversation.user.picture },
      previewPlaceholder = painterResource(
        id = io.getstream.whatsappclone.designsystem.R.drawable.placeholder
      )
    )

    Column(
      modifier = Modifier
        .weight(1f)
        .padding(start = 14.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = conversation.user.name,
          style = MaterialTheme.typography.titleMedium,
          color = getTitleColor()
        )

        Text(
          text = conversation.timeLabel,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onTertiary
        )
      }

      Spacer(modifier = Modifier.size(6.dp))

      Text(
        text = conversation.preview,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onTertiary
      )
    }

    if (conversation.unreadCount > 0) {
      Surface(
        modifier = Modifier.padding(start = 12.dp),
        shape = CircleShape,
        color = GREEN500
      ) {
        Box(
          modifier = Modifier.size(24.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = conversation.unreadCount.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = Color.White
          )
        }
      }
    }
  }
}
