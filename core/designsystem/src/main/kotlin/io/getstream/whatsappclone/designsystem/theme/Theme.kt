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

package io.getstream.whatsappclone.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val DarkWhatsAppColorScheme = darkColorScheme(
  primary = TELEGRAM_BLUE,
  onPrimary = Color.White,
  primaryContainer = TELEGRAM_DARK_MUTED,
  onPrimaryContainer = Color(0xFFD7EBFF),
  secondary = TELEGRAM_GREEN,
  secondaryContainer = Color(0xFF1B2D24),
  onSecondaryContainer = Color(0xFFCCF4D5),
  surface = TELEGRAM_DARK_SURFACE,
  surfaceVariant = TELEGRAM_DARK_MUTED,
  background = TELEGRAM_DARK_BACKGROUND,
  tertiary = TELEGRAM_BLUE,
  tertiaryContainer = TELEGRAM_BLUE_DARK,
  onBackground = Color(0xFFF5F8FC),
  onSurface = Color(0xFFF5F8FC),
  onSurfaceVariant = Color(0xFFA0B0C1),
  onTertiary = Color.White,
  onTertiaryContainer = Color.White,
  outline = TELEGRAM_DARK_BORDER,
  error = COMET_ERROR
)

private val LightWhatsAppColorScheme = lightColorScheme(
  primary = TELEGRAM_BLUE,
  onPrimary = Color.White,
  primaryContainer = TELEGRAM_BLUE_SOFT,
  onPrimaryContainer = TELEGRAM_BLUE_DARK,
  secondary = TELEGRAM_GREEN,
  secondaryContainer = Color(0xFFE9F7EC),
  onSecondaryContainer = Color(0xFF1B5A2E),
  surface = TELEGRAM_SURFACE,
  surfaceVariant = TELEGRAM_SURFACE_MUTED,
  background = TELEGRAM_BACKGROUND,
  tertiary = TELEGRAM_BLUE,
  tertiaryContainer = TELEGRAM_BLUE,
  onBackground = TELEGRAM_TEXT_PRIMARY,
  onSurface = TELEGRAM_TEXT_PRIMARY,
  onSurfaceVariant = TELEGRAM_TEXT_SECONDARY,
  onTertiary = Color.White,
  onTertiaryContainer = Color.White,
  outline = TELEGRAM_BORDER,
  error = COMET_ERROR
)

/** Light Android background theme */
private val LightAndroidBackgroundTheme = BackgroundTheme(color = TELEGRAM_BACKGROUND)

/** Dark Android background theme */
private val DarkAndroidBackgroundTheme = BackgroundTheme(color = TELEGRAM_DARK_BACKGROUND)

@Composable
fun WhatsAppCloneComposeTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkWhatsAppColorScheme else LightWhatsAppColorScheme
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
