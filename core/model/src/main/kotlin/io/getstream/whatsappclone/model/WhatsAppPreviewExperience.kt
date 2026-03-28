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

package io.getstream.whatsappclone.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

@Immutable
data class PreviewChat(
  val id: String,
  val user: WhatsAppUser,
  val preview: String,
  val timeLabel: String,
  val unreadCount: Int = 0,
  val leadingState: String? = null,
  val accentPreview: Boolean = false
)

@Immutable
data class PreviewMessage(
  val id: String,
  val isMine: Boolean,
  val kind: PreviewMessageKind,
  val text: String,
  val timeLabel: String,
  val status: PreviewMessageStatus = PreviewMessageStatus.None
)

enum class PreviewMessageKind {
  Text,
  Voice,
  Attachment
}

enum class PreviewMessageStatus {
  None,
  Sent,
  Read
}

@Immutable
data class PreviewConversation(
  val id: String,
  val user: WhatsAppUser,
  val subtitle: String,
  val messages: ImmutableList<PreviewMessage>
)

@Immutable
data class PreviewCall(
  val id: String,
  val user: WhatsAppUser,
  val direction: PreviewCallDirection,
  val timeLabel: String,
  val isVideo: Boolean = false
)

enum class PreviewCallDirection {
  Incoming,
  Outgoing,
  Missed
}

object WhatsAppPreviewExperience {

  private val usersById = WhatsAppPreviewData.users.associateBy { it.login }

  val chats: ImmutableList<PreviewChat> = persistentListOf(
    PreviewChat(
      id = "npc",
      user = user("npc"),
      preview = "I will send the files in the evening.",
      timeLabel = "18:03",
      unreadCount = 2
    ),
    PreviewChat(
      id = "vhazwikolodo",
      user = user("vhazwikolodo"),
      preview = "Send location when you leave home.",
      timeLabel = "17:48"
    ),
    PreviewChat(
      id = "sm_premium_shop",
      user = user("sm_premium_shop"),
      preview = "Your order is ready for collection.",
      timeLabel = "17:06",
      unreadCount = 3
    ),
    PreviewChat(
      id = "samsungtool_news",
      user = user("samsungtool_news"),
      preview = "Fresh release notes just landed for the desktop build.",
      timeLabel = "16:41",
      unreadCount = 15,
      leadingState = "pin"
    ),
    PreviewChat(
      id = "telegram_official",
      user = user("telegram_official"),
      preview = "Your sign-in code is 58291. Keep it private.",
      timeLabel = "Thu",
      unreadCount = 1,
      accentPreview = true
    ),
    PreviewChat(
      id = "saved_messages",
      user = user("saved_messages"),
      preview = "Ripple polish, bottom tabs, and calmer avatar tones.",
      timeLabel = "Wed",
      leadingState = "pin"
    ),
    PreviewChat(
      id = "samsungtool_us",
      user = user("samsungtool_us"),
      preview = "A fresh support update is ready to review.",
      timeLabel = "Tue"
    )
  )

  val frequentContacts: ImmutableList<WhatsAppUser> = persistentListOf(
    user("vhazwikolodo"),
    user("komani"),
    user("amahle"),
    user("khensa")
  )

  val contactsOnWhatsApp: ImmutableList<WhatsAppUser> = persistentListOf(
    user("aunt_kate"),
    user("morgan"),
    user("lindiwe"),
    user("npc")
  )

  val calls: ImmutableList<PreviewCall> = persistentListOf(
    PreviewCall(
      id = "call_npc",
      user = user("npc"),
      direction = PreviewCallDirection.Outgoing,
      timeLabel = "Today, 5:10 PM"
    ),
    PreviewCall(
      id = "call_komani_video",
      user = user("komani"),
      direction = PreviewCallDirection.Incoming,
      timeLabel = "Today, 3:42 PM",
      isVideo = true
    ),
    PreviewCall(
      id = "call_samsungtool",
      user = user("samsungtool_us"),
      direction = PreviewCallDirection.Missed,
      timeLabel = "Yesterday, 8:14 PM"
    )
  )

  val profileUser: WhatsAppUser = user("profile_me")

  private val conversations = persistentListOf(
    PreviewConversation(
      id = "npc",
      user = user("npc"),
      subtitle = "last seen recently",
      messages = persistentListOf(
        PreviewMessage(
          id = "npc_1",
          isMine = false,
          kind = PreviewMessageKind.Text,
          text = "Did you manage to review the latest mockups?",
          timeLabel = "5:52 pm"
        ),
        PreviewMessage(
          id = "npc_2",
          isMine = true,
          kind = PreviewMessageKind.Text,
          text = "Yes. I tightened the spacing and the bottom tabs look cleaner now.",
          timeLabel = "5:54 pm",
          status = PreviewMessageStatus.Read
        ),
        PreviewMessage(
          id = "npc_3",
          isMine = false,
          kind = PreviewMessageKind.Text,
          text = "Nice. I will send the files in the evening.",
          timeLabel = "6:03 pm"
        )
      )
    ),
    PreviewConversation(
      id = "saved_messages",
      user = user("saved_messages"),
      subtitle = "Cloud notes",
      messages = persistentListOf(
        PreviewMessage(
          id = "saved_1",
          isMine = true,
          kind = PreviewMessageKind.Text,
          text = "Reference: Ripple chat list with a calmer title and quieter search.",
          timeLabel = "9:14 am",
          status = PreviewMessageStatus.Sent
        ),
        PreviewMessage(
          id = "saved_2",
          isMine = true,
          kind = PreviewMessageKind.Text,
          text = "Use softer avatars, tighter timestamps, and less noisy floating actions.",
          timeLabel = "9:18 am",
          status = PreviewMessageStatus.Sent
        )
      )
    ),
    PreviewConversation(
      id = "telegram_official",
      user = user("telegram_official"),
      subtitle = "Service updates",
      messages = persistentListOf(
        PreviewMessage(
          id = "telegram_1",
          isMine = false,
          kind = PreviewMessageKind.Text,
          text = "Your sign-in code is 58291. Keep it private.",
          timeLabel = "1:08 pm"
        )
      )
    )
  ).associateBy { it.id }

  fun user(id: String): WhatsAppUser = usersById.getValue(id)

  fun conversation(id: String): PreviewConversation? =
    conversations[id] ?: usersById[id]?.let(::generatedConversation)

  fun chat(id: String): PreviewChat? = chats.firstOrNull { it.id == id }

  private fun generatedConversation(user: WhatsAppUser): PreviewConversation {
    val subtitle = when (user.login) {
      "vhazwikolodo" -> "typing..."
      "sm_premium_shop" -> "Shop account"
      "samsungtool_news" -> "News desk"
      "samsungtool_us" -> "Support team"
      "komani", "amahle", "aunt_kate", "lindiwe" -> "Online"
      else -> user.location
    }

    val messages = when (user.login) {
      "vhazwikolodo" -> listOf(
        PreviewMessage(
          id = "vhazwi_1",
          isMine = false,
          kind = PreviewMessageKind.Text,
          text = "Are you close to town already?",
          timeLabel = "5:37 pm"
        ),
        PreviewMessage(
          id = "vhazwi_2",
          isMine = true,
          kind = PreviewMessageKind.Text,
          text = "Almost there. Send location when you leave home.",
          timeLabel = "5:40 pm",
          status = PreviewMessageStatus.Read
        )
      )

      "sm_premium_shop" -> listOf(
        PreviewMessage(
          id = "shop_1",
          isMine = false,
          kind = PreviewMessageKind.Text,
          text = "Your order is ready for collection.",
          timeLabel = "5:06 pm"
        ),
        PreviewMessage(
          id = "shop_2",
          isMine = true,
          kind = PreviewMessageKind.Text,
          text = "Perfect. I will collect it tomorrow morning.",
          timeLabel = "5:09 pm",
          status = PreviewMessageStatus.Sent
        )
      )

      else -> listOf(
        PreviewMessage(
          id = "${user.login}_1",
          isMine = false,
          kind = PreviewMessageKind.Text,
          text = "Hey, are we still on for later?",
          timeLabel = "9:12 am"
        ),
        PreviewMessage(
          id = "${user.login}_2",
          isMine = true,
          kind = PreviewMessageKind.Text,
          text = "Yes, everything is set. I'll message you when I get there.",
          timeLabel = "9:14 am",
          status = PreviewMessageStatus.Read
        )
      )
    }.toPersistentList()

    return PreviewConversation(
      id = user.login,
      user = user,
      subtitle = subtitle,
      messages = messages
    )
  }
}
