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

package io.ndivho.reple.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val DarkRepleColorScheme = darkColorScheme(
  primary = REPLE_BLUE,
  onPrimary = Color.White,
  primaryContainer = REPLE_DARK_MUTED,
  onPrimaryContainer = Color(0xFFD7EBFF),
  secondary = REPLE_GREEN,
  secondaryContainer = Color(0xFF1B2D24),
  onSecondaryContainer = Color(0xFFCCF4D5),
  surface = REPLE_DARK_SURFACE,
  surfaceVariant = REPLE_DARK_MUTED,
  background = REPLE_DARK_BACKGROUND,
  tertiary = REPLE_BLUE,
  tertiaryContainer = REPLE_BLUE_DARK,
  onBackground = Color(0xFFF5F8FC),
  onSurface = Color(0xFFF5F8FC),
  onSurfaceVariant = Color(0xFFA0B0C1),
  onTertiary = Color.White,
  onTertiaryContainer = Color.White,
  outline = REPLE_DARK_BORDER,
  error = COMET_ERROR
)

private val LightRepleColorScheme = lightColorScheme(
  primary = REPLE_BLUE,
  onPrimary = Color.White,
  primaryContainer = REPLE_BLUE_SOFT,
  onPrimaryContainer = REPLE_BLUE_DARK,
  secondary = REPLE_GREEN,
  secondaryContainer = Color(0xFFE9F7EC),
  onSecondaryContainer = Color(0xFF1B5A2E),
  surface = REPLE_SURFACE,
  surfaceVariant = REPLE_SURFACE_MUTED,
  background = REPLE_BACKGROUND,
  tertiary = REPLE_BLUE,
  tertiaryContainer = REPLE_BLUE,
  onBackground = REPLE_TEXT_PRIMARY,
  onSurface = REPLE_TEXT_PRIMARY,
  onSurfaceVariant = REPLE_TEXT_SECONDARY,
  onTertiary = Color.White,
  onTertiaryContainer = Color.White,
  outline = REPLE_BORDER,
  error = COMET_ERROR
)

/** Light Android background theme */
private val LightAndroidBackgroundTheme = BackgroundTheme(color = REPLE_BACKGROUND)

/** Dark Android background theme */
private val DarkAndroidBackgroundTheme = BackgroundTheme(color = REPLE_DARK_BACKGROUND)

@Composable
fun RepleTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkRepleColorScheme else LightRepleColorScheme
  val backgroundTheme = if (darkTheme) DarkAndroidBackgroundTheme else LightAndroidBackgroundTheme

  CompositionLocalProvider(
    LocalBackgroundTheme provides backgroundTheme
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content
    )
  }
}
