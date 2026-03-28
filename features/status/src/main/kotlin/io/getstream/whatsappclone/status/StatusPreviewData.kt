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

import androidx.compose.runtime.Immutable
import io.getstream.whatsappclone.model.PreviewChat
import io.getstream.whatsappclone.model.WhatsAppPreviewExperience
import io.getstream.whatsappclone.model.WhatsAppUser

internal enum class StatusTheme {
  Dawn,
  Ocean,
  Mint,
  Plum,
  Sunset
}

@Immutable
internal data class StatusStoryFrame(
  val id: String,
  val title: String,
  val body: String,
  val footer: String,
  val theme: StatusTheme
)

@Immutable
internal data class StatusStory(
  val id: String,
  val user: WhatsAppUser,
  val preview: String,
  val timeLabel: String,
  val unseen: Boolean = false,
  val isMine: Boolean = false,
  val frames: List<StatusStoryFrame>
)

@Immutable
internal data class StatusBroadcast(
  val id: String,
  val chat: PreviewChat,
  val categoryLabel: String
)

internal object StatusPreviewData {

  val stories: List<StatusStory> = listOf(
    StatusStory(
      id = "my_story",
      user = WhatsAppPreviewExperience.profileUser,
      preview = "Share a photo, voice note, or quick thought.",
      timeLabel = "Add now",
      isMine = true,
      frames = listOf(
        StatusStoryFrame(
          id = "my_story_frame",
          title = "Your next update",
          body = "Capture a quick moment, write a note, or share a mood with Pulse.",
          footer = "Visible for 24 hours",
          theme = StatusTheme.Dawn
        )
      )
    ),
    StatusStory(
      id = "story_komani",
      user = WhatsAppPreviewExperience.user("komani"),
      preview = "Shared a new story",
      timeLabel = "14m",
      unseen = true,
      frames = listOf(
        StatusStoryFrame(
          id = "komani_1",
          title = "Town run done",
          body = "Just wrapped up the errands. The light outside is too clean not to post.",
          footer = "Seen by close friends",
          theme = StatusTheme.Ocean
        ),
        StatusStoryFrame(
          id = "komani_2",
          title = "Still around later",
          body = "If you need anything from town, message me before I head back.",
          footer = "14 minutes ago",
          theme = StatusTheme.Mint
        )
      )
    ),
    StatusStory(
      id = "story_amahle",
      user = WhatsAppPreviewExperience.user("amahle"),
      preview = "Posted an update from town",
      timeLabel = "52m",
      unseen = true,
      frames = listOf(
        StatusStoryFrame(
          id = "amahle_1",
          title = "Coffee stop",
          body = "Quiet corner, good playlist, and finally a minute to breathe.",
          footer = "52 minutes ago",
          theme = StatusTheme.Plum
        ),
        StatusStoryFrame(
          id = "amahle_2",
          title = "Design notes",
          body = "Lighter cards, smaller titles, tighter spacing. This one feels right.",
          footer = "Pulse update",
          theme = StatusTheme.Sunset
        )
      )
    ),
    StatusStory(
      id = "story_aunt_kate",
      user = WhatsAppPreviewExperience.user("aunt_kate"),
      preview = "Shared a voice clip",
      timeLabel = "2h",
      frames = listOf(
        StatusStoryFrame(
          id = "kate_1",
          title = "Family voice note",
          body = "Call me when you are free. I found the old photos and you need to see them.",
          footer = "2 hours ago",
          theme = StatusTheme.Dawn
        )
      )
    ),
    StatusStory(
      id = "story_lindiwe",
      user = WhatsAppPreviewExperience.user("lindiwe"),
      preview = "Posted a new photo",
      timeLabel = "Yesterday",
      frames = listOf(
        StatusStoryFrame(
          id = "lindiwe_1",
          title = "Golden hour",
          body = "This sky was doing too much. I had to keep it.",
          footer = "Yesterday",
          theme = StatusTheme.Sunset
        )
      )
    )
  )

  val broadcasts: List<StatusBroadcast> = listOf(
    StatusBroadcast(
      id = "broadcast_news",
      chat = WhatsAppPreviewExperience.chat("samsungtool_news") ?: error("Missing broadcast chat"),
      categoryLabel = "Tech bulletin"
    ),
    StatusBroadcast(
      id = "broadcast_telegram",
      chat = WhatsAppPreviewExperience.chat("telegram_official") ?: error("Missing broadcast chat"),
      categoryLabel = "Service update"
    ),
    StatusBroadcast(
      id = "broadcast_support",
      chat = WhatsAppPreviewExperience.chat("samsungtool_us") ?: error("Missing broadcast chat"),
      categoryLabel = "Support stream"
    )
  )

  val templates: List<StatusTheme> = listOf(
    StatusTheme.Dawn,
    StatusTheme.Ocean,
    StatusTheme.Mint,
    StatusTheme.Plum,
    StatusTheme.Sunset
  )

  fun story(id: String): StatusStory? = stories.firstOrNull { it.id == id }
}
