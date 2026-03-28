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

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

internal data class StatusThemePalette(
  val gradient: Brush,
  val accent: Color,
  val onAccent: Color,
  val surfaceTint: Color
)

internal fun statusThemePalette(theme: StatusTheme): StatusThemePalette {
  return when (theme) {
    StatusTheme.Dawn -> StatusThemePalette(
      gradient = Brush.linearGradient(
        colors = listOf(Color(0xFFFFB36B), Color(0xFFFF7B89))
      ),
      accent = Color(0xFFFFE4CC),
      onAccent = Color(0xFF5A1D1D),
      surfaceTint = Color.White.copy(alpha = 0.18f)
    )

    StatusTheme.Ocean -> StatusThemePalette(
      gradient = Brush.linearGradient(
        colors = listOf(Color(0xFF1C8CFF), Color(0xFF123C9C))
      ),
      accent = Color(0xFFDDF0FF),
      onAccent = Color(0xFF133E74),
      surfaceTint = Color.White.copy(alpha = 0.16f)
    )

    StatusTheme.Mint -> StatusThemePalette(
      gradient = Brush.linearGradient(
        colors = listOf(Color(0xFF34D399), Color(0xFF0F766E))
      ),
      accent = Color(0xFFE3FFF2),
      onAccent = Color(0xFF0B4E48),
      surfaceTint = Color.White.copy(alpha = 0.15f)
    )

    StatusTheme.Plum -> StatusThemePalette(
      gradient = Brush.linearGradient(
        colors = listOf(Color(0xFF7C4DFF), Color(0xFF3E1C78))
      ),
      accent = Color(0xFFF0E8FF),
      onAccent = Color(0xFF41215F),
      surfaceTint = Color.White.copy(alpha = 0.16f)
    )

    StatusTheme.Sunset -> StatusThemePalette(
      gradient = Brush.linearGradient(
        colors = listOf(Color(0xFFFF8A4C), Color(0xFFBD2E6B))
      ),
      accent = Color(0xFFFFE8DF),
      onAccent = Color(0xFF6B2142),
      surfaceTint = Color.White.copy(alpha = 0.17f)
    )
  }
}

internal fun statusThemeLabel(theme: StatusTheme): String {
  return when (theme) {
    StatusTheme.Dawn -> "Dawn"
    StatusTheme.Ocean -> "Ocean"
    StatusTheme.Mint -> "Mint"
    StatusTheme.Plum -> "Plum"
    StatusTheme.Sunset -> "Sunset"
  }
}
