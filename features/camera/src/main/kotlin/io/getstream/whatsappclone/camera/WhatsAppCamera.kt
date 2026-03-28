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

package io.getstream.whatsappclone.camera

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.getstream.whatsappclone.camera.R
import io.getstream.whatsappclone.designsystem.icon.WhatsAppIcons
import androidx.compose.ui.res.stringResource

private data class CommunityCard(
  val title: String,
  val subtitle: String,
  val membersLabel: String
)

private val communityCards = listOf(
  CommunityCard("TSM Pro Tool Community", "Announcements, tips, and client follow-ups.", "1.2K members"),
  CommunityCard("Family Circle", "Events, photos, and daily check-ins.", "48 members"),
  CommunityCard("Side Hustle Builders", "Projects, launches, and wins worth sharing.", "216 members")
)

@Composable
fun WhatsAppCamera() {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(start = 16.dp, top = 10.dp, end = 16.dp, bottom = 108.dp),
    verticalArrangement = Arrangement.spacedBy(0.dp)
  ) {
    item(contentType = "header") {
      Header()
    }

    item(contentType = "hero") {
      Spacer(modifier = Modifier.size(16.dp))
      HeroCard()
    }

    item(contentType = "create") {
      Spacer(modifier = Modifier.size(14.dp))
      CreateCommunityCard()
    }

    items(
      items = communityCards,
      key = { it.title },
      contentType = { "community" }
    ) { card ->
      Spacer(modifier = Modifier.size(14.dp))
      CommunityRow(card = card)
    }
  }
}

@Composable
private fun Header() {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
      text = stringResource(id = R.string.communities_screen_title),
      style = MaterialTheme.typography.headlineSmall,
      color = MaterialTheme.colorScheme.onBackground
    )

    Icon(
      modifier = Modifier.size(21.dp),
      imageVector = WhatsAppIcons.MoreVert,
      tint = MaterialTheme.colorScheme.onBackground,
      contentDescription = null
    )
  }
}

@Composable
private fun HeroCard() {
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surfaceVariant
  ) {
    androidx.compose.foundation.layout.Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer
      ) {
        Box(
          modifier = Modifier.size(58.dp),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            modifier = Modifier.size(28.dp),
            imageVector = WhatsAppIcons.Groups,
            tint = MaterialTheme.colorScheme.primary,
            contentDescription = null
          )
        }
      }

      Text(
        text = stringResource(id = R.string.communities_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground
      )

      Text(
        text = stringResource(id = R.string.communities_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

@Composable
private fun CreateCommunityCard() {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.primaryContainer
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 13.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        imageVector = WhatsAppIcons.Add,
        tint = MaterialTheme.colorScheme.primary,
        contentDescription = null
      )

      Text(
        modifier = Modifier.padding(start = 12.dp),
        text = stringResource(id = R.string.communities_new),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary
      )
    }
  }
}

@Composable
private fun CommunityRow(
  card: CommunityCard
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surfaceVariant
    ) {
      Box(
        modifier = Modifier.size(52.dp),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          modifier = Modifier.size(22.dp),
          imageVector = WhatsAppIcons.Groups,
          tint = MaterialTheme.colorScheme.primary,
          contentDescription = null
        )
      }
    }

    androidx.compose.foundation.layout.Column(
      modifier = Modifier
        .weight(1f)
        .padding(start = 12.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      Text(
        text = card.title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )

      Text(
        text = card.subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )

      Text(
        text = card.membersLabel,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }

    Spacer(modifier = Modifier.width(12.dp))

    Icon(
      imageVector = WhatsAppIcons.KeyboardArrowDown,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      contentDescription = null
    )
  }
}
