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

package io.getstream.whatsappclone.chats.channels

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.getstream.whatsappclone.chats.R
import io.getstream.whatsappclone.designsystem.component.WhatsAppAvatar
import io.getstream.whatsappclone.designsystem.icon.WhatsAppIcons
import io.getstream.whatsappclone.model.WhatsAppPreviewExperience
import io.getstream.whatsappclone.model.WhatsAppUser
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource

@Composable
fun WhatsAppNewChat(
  onBackClick: () -> Unit,
  onContactClick: (String) -> Unit
) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(start = 16.dp, top = 10.dp, end = 16.dp, bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(0.dp)
  ) {
    item(contentType = "top_bar") {
      Row(
        modifier = Modifier.fillMaxWidth(),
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

        Text(
          modifier = Modifier.padding(start = 18.dp),
          text = stringResource(id = R.string.new_chat_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.weight(1f))

        Icon(
          modifier = Modifier.size(22.dp),
          imageVector = WhatsAppIcons.MoreVert,
          tint = MaterialTheme.colorScheme.onBackground,
          contentDescription = null
        )
      }
    }

    item(contentType = "search") {
      Spacer(modifier = Modifier.height(14.dp))
      SearchBar(
        modifier = Modifier.fillMaxWidth(),
        prefix = "To:",
        text = stringResource(id = R.string.new_chat_search),
        showSearchIcon = false
      )
    }

    item(contentType = "action_group") {
      Spacer(modifier = Modifier.height(16.dp))
      ActionRow(
        icon = WhatsAppIcons.GroupAdd,
        title = stringResource(id = R.string.new_chat_group)
      )
    }

    item(contentType = "action_contact") {
      ActionRow(
        icon = WhatsAppIcons.NewContact,
        title = stringResource(id = R.string.new_chat_contact),
        trailingIcon = WhatsAppIcons.QrCode
      )
    }

    item(contentType = "action_community") {
      ActionRow(
        icon = WhatsAppIcons.Groups,
        title = stringResource(id = R.string.new_chat_community)
      )
    }

    item(contentType = "frequent_label") {
      Spacer(modifier = Modifier.height(14.dp))
      Text(
        text = stringResource(id = R.string.new_chat_frequent),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }

    items(
      items = WhatsAppPreviewExperience.frequentContacts,
      key = { it.login },
      contentType = { "contact" }
    ) { contact ->
      ContactRow(
        contact = contact,
        onClick = { onContactClick(contact.login) },
        trailingContent = {
          Surface(
            shape = CircleShape,
            color = Color.Transparent,
            border = androidx.compose.foundation.BorderStroke(
              1.dp,
              MaterialTheme.colorScheme.outline.copy(alpha = 0.85f)
            )
          ) {
            Box(modifier = Modifier.size(20.dp))
          }
        }
      )
    }

    item(contentType = "divider") {
      Spacer(modifier = Modifier.height(6.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
      Spacer(modifier = Modifier.height(12.dp))
    }

    item(contentType = "contacts_label") {
      Text(
        text = stringResource(id = R.string.new_chat_contacts),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }

    items(
      items = WhatsAppPreviewExperience.contactsOnWhatsApp,
      key = { it.login },
      contentType = { "contact" }
    ) { contact ->
      ContactRow(contact = contact, onClick = { onContactClick(contact.login) })
    }
  }
}

@Composable
private fun ActionRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  trailingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = { })
      .padding(vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.primary
    ) {
      Box(
        modifier = Modifier.size(40.dp),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          modifier = Modifier.size(20.dp),
          imageVector = icon,
          tint = MaterialTheme.colorScheme.background,
          contentDescription = null
        )
      }
    }

    Text(
      modifier = Modifier.padding(start = 16.dp),
      text = title,
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onBackground
    )

    Spacer(modifier = Modifier.weight(1f))

    if (trailingIcon != null) {
      Icon(
        imageVector = trailingIcon,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        contentDescription = null
      )
    }
  }
}

@Composable
private fun ContactRow(
  contact: WhatsAppUser,
  onClick: () -> Unit,
  trailingContent: @Composable (() -> Unit)? = null
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    WhatsAppAvatar(
      imageUrl = contact.picture,
      modifier = Modifier.size(50.dp),
      contentDescription = contact.name
    )

    Column(
      modifier = Modifier
        .weight(1f)
        .padding(start = 14.dp),
      verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
      Text(
        text = contact.name,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )

      Text(
        text = contact.location,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }

    if (trailingContent != null) {
      Spacer(modifier = Modifier.size(12.dp))
      trailingContent()
    }
  }
}
