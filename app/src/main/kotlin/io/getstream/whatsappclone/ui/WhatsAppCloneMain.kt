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

import android.app.Activity
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.navigation.compose.rememberNavController
import androidx.core.view.WindowCompat
import io.getstream.whatsappclone.designsystem.component.WhatsAppCloneBackground
import io.getstream.whatsappclone.designsystem.theme.WhatsAppCloneComposeTheme
import io.getstream.whatsappclone.navigation.AppComposeNavigator
import io.getstream.whatsappclone.navigation.WhatsAppNavHost

@Composable
fun WhatsAppCloneMain(
  composeNavigator: AppComposeNavigator
) {
  WhatsAppCloneComposeTheme(darkTheme = false) {
    SyncSystemBars()
    val navHostController = rememberNavController()

    LaunchedEffect(Unit) {
      composeNavigator.handleNavigationCommands(navHostController)
    }

    WhatsAppCloneBackground {
      WhatsAppNavHost(
        navHostController = navHostController
      )
    }
  }
}

@Composable
private fun SyncSystemBars() {
  val view = LocalView.current
  val background = MaterialTheme.colorScheme.background
  val backgroundColor = background.toArgb()
  val useDarkIcons = background.luminance() > 0.5f

  if (view.isInEditMode) return

  SideEffect {
    val window = (view.context as Activity).window
    window.statusBarColor = backgroundColor
    window.navigationBarColor = backgroundColor

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      window.isNavigationBarContrastEnforced = false
    }

    WindowCompat.getInsetsController(window, view).apply {
      isAppearanceLightStatusBars = useDarkIcons
      isAppearanceLightNavigationBars = useDarkIcons
    }
  }
}
