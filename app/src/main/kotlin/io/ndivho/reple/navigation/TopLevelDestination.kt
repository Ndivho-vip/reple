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

import io.ndivho.reple.R.string.tab_calls
import io.ndivho.reple.R.string.tab_chats
import io.ndivho.reple.R.string.tab_communities
import io.ndivho.reple.R.string.tab_updates
import io.ndivho.reple.designsystem.icon.Icon
import io.ndivho.reple.designsystem.icon.RepleIcons

data class TopLevelDestination(
  val route: String,
  val selectedIcon: Icon? = null,
  val unselectedIcon: Icon? = null,
  val iconTextId: Int? = null
)

val TOP_LEVEL_DESTINATIONS = listOf(

  TopLevelDestination(
    route = ReplePage.Camera.route,
    selectedIcon = Icon.ImageVectorIcon(RepleIcons.Groups),
    unselectedIcon = Icon.ImageVectorIcon(RepleIcons.Groups),
    iconTextId = tab_communities
  ),
  TopLevelDestination(
    route = ReplePage.Chats.route,
    iconTextId = tab_chats
  ),
  TopLevelDestination(
    route = ReplePage.Status.route,
    iconTextId = tab_updates
  ),
  TopLevelDestination(
    route = ReplePage.Calls.route,
    iconTextId = tab_calls
  )
)

sealed class ReplePage(
  val route: String,
  val index: Int
) {
  object Camera : ReplePage("camera", index = 0)
  object Chats : ReplePage("chats", index = 1)
  object Status : ReplePage("status", index = 2)
  object Calls : ReplePage("calls", index = 3)
}
