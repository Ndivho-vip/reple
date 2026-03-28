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

package io.getstream.whatsappclone.ui

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.getstream.whatsappclone.R
import io.getstream.whatsappclone.chats.channels.WhatsAppChatsHome
import io.getstream.whatsappclone.status.WhatsAppStatus
import io.getstream.whatsappclone.designsystem.component.WhatsAppAvatar
import io.getstream.whatsappclone.designsystem.icon.WhatsAppIcons
import io.getstream.whatsappclone.model.WhatsAppPreviewExperience
import io.getstream.whatsappclone.model.WhatsAppUser

private enum class HomeSection(
  @StringRes val labelRes: Int,
  val icon: ImageVector
) {
  Chats(R.string.tab_chats, WhatsAppIcons.Message),
  Pulse(R.string.tab_pulse, WhatsAppIcons.Status),
  Settings(R.string.tab_settings, WhatsAppIcons.Settings),
  Profile(R.string.tab_profile, WhatsAppIcons.Person)
}

private data class HomeLayoutMetrics(
  val screenPadding: Dp,
  val bottomBarHeight: Dp,
  val bottomNavIconSize: Dp,
  val bottomNavLabelSize: TextUnit,
  val primaryFabSize: Dp,
  val secondaryFabSize: Dp
)

private data class SettingsEntry(
  val icon: ImageVector,
  val title: String,
  val subtitle: String
)

private fun homeLayoutMetrics(screenWidth: Dp): HomeLayoutMetrics {
  return when {
    screenWidth < 360.dp -> HomeLayoutMetrics(
      screenPadding = 18.dp,
      bottomBarHeight = 66.dp,
      bottomNavIconSize = 21.dp,
      bottomNavLabelSize = 11.sp,
      primaryFabSize = 56.dp,
      secondaryFabSize = 40.dp
    )

    screenWidth < 600.dp -> HomeLayoutMetrics(
      screenPadding = 20.dp,
      bottomBarHeight = 70.dp,
      bottomNavIconSize = 22.dp,
      bottomNavLabelSize = 11.5.sp,
      primaryFabSize = 58.dp,
      secondaryFabSize = 42.dp
    )

    else -> HomeLayoutMetrics(
      screenPadding = 24.dp,
      bottomBarHeight = 74.dp,
      bottomNavIconSize = 24.dp,
      bottomNavLabelSize = 12.sp,
      primaryFabSize = 60.dp,
      secondaryFabSize = 44.dp
    )
  }
}

@Composable
fun WhatsAppHome(
  onConversationClick: (String) -> Unit,
  onNewChatClick: () -> Unit,
  onStatusClick: (String) -> Unit,
  onCreateStatusClick: () -> Unit,
  onCallInfoClick: (WhatsAppUser) -> Unit
) {
  var selectedSection by rememberSaveable { mutableStateOf(HomeSection.Chats) }
  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val metrics = homeLayoutMetrics(screenWidth = maxWidth)

    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      bottomBar = {
        TelegramBottomBar(
          selectedSection = selectedSection,
          metrics = metrics,
          onSectionSelected = { selectedSection = it }
        )
      },
      floatingActionButton = {
        TelegramFabStack(
          section = selectedSection,
          metrics = metrics,
          onPrimaryClick = if (selectedSection == HomeSection.Pulse) {
            onCreateStatusClick
          } else {
            onNewChatClick
          }
        )
      }
    ) { innerPadding ->
      AnimatedContent(
        targetState = selectedSection,
        transitionSpec = { fadeIn().togetherWith(fadeOut()) },
        label = "home_section"
      ) { section ->
        when (section) {
          HomeSection.Chats -> {
            WhatsAppChatsHome(
              modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
              onConversationClick = onConversationClick
            )
          }

          HomeSection.Pulse -> {
            WhatsAppStatus(
              modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
              onStatusClick = onStatusClick,
              onBroadcastClick = onConversationClick,
              onCreateStatusClick = onCreateStatusClick
            )
          }

          HomeSection.Settings -> {
            TelegramSettingsScreen(
              modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
              metrics = metrics,
              onSupportClick = { onCallInfoClick(WhatsAppPreviewExperience.profileUser) }
            )
          }

          HomeSection.Profile -> {
            TelegramProfileScreen(
              modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
              metrics = metrics,
              profile = WhatsAppPreviewExperience.profileUser
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TelegramBottomBar(
  selectedSection: HomeSection,
  metrics: HomeLayoutMetrics,
  onSectionSelected: (HomeSection) -> Unit
) {
  Column {
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.9f))
    NavigationBar(
      modifier = Modifier.height(metrics.bottomBarHeight),
      containerColor = MaterialTheme.colorScheme.surface,
      tonalElevation = 0.dp
    ) {
      HomeSection.entries.forEach { section ->
        val selected = section == selectedSection
        NavigationBarItem(
          selected = selected,
          onClick = { onSectionSelected(section) },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer
          ),
          icon = {
            Icon(
              imageVector = section.icon,
              contentDescription = null,
              modifier = Modifier.size(metrics.bottomNavIconSize)
            )
          },
          label = {
            Text(
              text = stringResource(id = section.labelRes),
              style = MaterialTheme.typography.labelMedium.copy(
                fontSize = metrics.bottomNavLabelSize,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
              )
            )
          },
          alwaysShowLabel = true
        )
      }
    }
  }
}

@Composable
private fun TelegramFabStack(
  section: HomeSection,
  metrics: HomeLayoutMetrics,
  onPrimaryClick: () -> Unit
) {
  if (section == HomeSection.Settings || section == HomeSection.Profile) return

  Column(
    horizontalAlignment = Alignment.End,
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Surface(
      modifier = Modifier
        .size(metrics.secondaryFabSize)
        .clip(CircleShape)
        .clickable(onClick = onPrimaryClick),
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surface,
      shadowElevation = 8.dp
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = WhatsAppIcons.Camera,
          contentDescription = stringResource(id = R.string.home_secondary_action),
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp)
        )
      }
    }

    Surface(
      modifier = Modifier
        .size(metrics.primaryFabSize)
        .clip(CircleShape)
        .clickable(onClick = onPrimaryClick),
      shape = CircleShape,
      color = MaterialTheme.colorScheme.primary,
      shadowElevation = 12.dp
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = if (section == HomeSection.Chats || section == HomeSection.Pulse) {
            WhatsAppIcons.Edit
          } else {
            WhatsAppIcons.NewContact
          },
          contentDescription = stringResource(id = R.string.home_compose_action),
          tint = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.size(22.dp)
        )
      }
    }
  }
}

@Composable
private fun TelegramSettingsScreen(
  modifier: Modifier,
  metrics: HomeLayoutMetrics,
  onSupportClick: () -> Unit
) {
  val settingsEntries = listOf(
    SettingsEntry(
      icon = WhatsAppIcons.NotificationOff,
      title = stringResource(id = R.string.settings_notifications),
      subtitle = stringResource(id = R.string.settings_notifications_subtitle)
    ),
    SettingsEntry(
      icon = WhatsAppIcons.Lock,
      title = stringResource(id = R.string.settings_privacy),
      subtitle = stringResource(id = R.string.settings_privacy_subtitle)
    ),
    SettingsEntry(
      icon = WhatsAppIcons.Info,
      title = stringResource(id = R.string.settings_data),
      subtitle = stringResource(id = R.string.settings_data_subtitle)
    ),
    SettingsEntry(
      icon = WhatsAppIcons.Message,
      title = stringResource(id = R.string.settings_chat),
      subtitle = stringResource(id = R.string.settings_chat_subtitle)
    ),
    SettingsEntry(
      icon = WhatsAppIcons.Person,
      title = stringResource(id = R.string.settings_devices),
      subtitle = stringResource(id = R.string.settings_devices_subtitle)
    ),
    SettingsEntry(
      icon = WhatsAppIcons.Info,
      title = stringResource(id = R.string.settings_help),
      subtitle = stringResource(id = R.string.settings_help_subtitle)
    )
  )

  LazyColumn(
    modifier = modifier.background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(
      start = metrics.screenPadding,
      top = 16.dp,
      end = metrics.screenPadding,
      bottom = 96.dp
    ),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      TelegramScreenHeader(
        title = stringResource(id = R.string.settings_title),
        subtitle = stringResource(id = R.string.settings_subtitle)
      )
    }

    itemsIndexed(settingsEntries, key = { _, entry -> entry.title }) { index, entry ->
      SettingsRow(
        entry = entry,
        onClick = onSupportClick
      )

      if (index != settingsEntries.lastIndex) {
        HorizontalDivider(
          color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
          modifier = Modifier.padding(start = 56.dp)
        )
      }
    }
  }
}

@Composable
private fun TelegramProfileScreen(
  modifier: Modifier,
  metrics: HomeLayoutMetrics,
  profile: WhatsAppUser
) {
  LazyColumn(
    modifier = modifier.background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(
      start = metrics.screenPadding,
      top = 16.dp,
      end = metrics.screenPadding,
      bottom = 96.dp
    ),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      TelegramScreenHeader(
        title = stringResource(id = R.string.profile_title),
        subtitle = null
      )
    }

    item {
      Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          WhatsAppAvatar(
            imageUrl = profile.picture,
            contentDescription = profile.name,
            modifier = Modifier.size(88.dp)
          )
          Text(
            text = profile.name,
            style = MaterialTheme.typography.headlineSmall.copy(
              fontSize = 26.sp,
              fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onBackground
          )
          Text(
            text = stringResource(id = R.string.profile_username),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.primary
          )
          Text(
            text = stringResource(id = R.string.profile_phone),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Text(
            text = stringResource(id = R.string.profile_status),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }
  }
}

@Composable
private fun TelegramScreenHeader(
  title: String,
  subtitle: String?
) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.headlineSmall.copy(
        fontSize = 30.sp,
        fontWeight = FontWeight.SemiBold
      ),
      color = MaterialTheme.colorScheme.primary
    )
    if (subtitle != null) {
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

@Composable
private fun HomeSearchBar(
  query: String,
  placeholder: String,
  onQueryChange: (String) -> Unit
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .height(50.dp),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surfaceVariant
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        imageVector = WhatsAppIcons.Search,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp)
      )
      Spacer(modifier = Modifier.width(10.dp))
      Box(modifier = Modifier.weight(1f)) {
        BasicTextField(
          value = query,
          onValueChange = onQueryChange,
          textStyle = MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.onBackground
          ),
          cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
          decorationBox = { innerTextField ->
            if (query.isBlank()) {
              Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            innerTextField()
          }
        )
      }
      if (query.isNotBlank()) {
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
          imageVector = WhatsAppIcons.Close,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier
            .size(18.dp)
            .clickable { onQueryChange("") }
        )
      }
    }
  }
}

@Composable
private fun ContactRow(
  user: WhatsAppUser,
  onClick: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 72.dp)
      .clip(RoundedCornerShape(22.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    WhatsAppAvatar(
      imageUrl = user.picture,
      contentDescription = user.name,
      modifier = Modifier.size(54.dp)
    )
    Spacer(modifier = Modifier.width(14.dp))
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
      Text(
        text = user.name,
        style = MaterialTheme.typography.titleSmall.copy(
          fontSize = 17.sp,
          fontWeight = FontWeight.Medium
        ),
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Text(
        text = user.location,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun SettingsRow(
  entry: SettingsEntry,
  onClick: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(22.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(40.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.primaryContainer),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = entry.icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp)
      )
    }
    Spacer(modifier = Modifier.width(14.dp))
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      Text(
        text = entry.title,
        style = MaterialTheme.typography.titleSmall.copy(
          fontSize = 16.sp,
          fontWeight = FontWeight.Medium
        ),
        color = MaterialTheme.colorScheme.onBackground
      )
      Text(
        text = entry.subtitle,
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
    Spacer(modifier = Modifier.width(8.dp))
    Icon(
      imageVector = WhatsAppIcons.ChevronRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(20.dp)
    )
  }
}
