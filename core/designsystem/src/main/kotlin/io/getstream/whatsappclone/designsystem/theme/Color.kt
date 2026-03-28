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

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val GREEN200 = Color(0xFFD9FDD3)
val GREEN300 = Color(0xFFC4F4C4)
val GREEN400 = Color(0xFF25D366)
val GREEN450 = Color(0xFF21C063)
val GREEN500 = Color(0xFF163C2E)
val GREEN600 = Color(0xFF144D37)
val GREEN700 = Color(0xFF128C7E)

val DARK_GREEN200 = Color(0xFF10181F)
val DARK_GREEN300 = Color(0xFF0B141A)
val DARK_GREEN400 = Color(0xFF1E272E)
val DARK_GREEN500 = Color(0xFF26353D)

val WHITE200 = Color(0xFFE9EDEF)
val BLACK200 = Color(0xFF111B21)
val GRAY100 = Color(0xFF29353D)
val GRAY200 = Color(0xFF8899A2)
val GRAY300 = Color(0xFF667781)
val GRAY400 = Color(0xFFF0F2F5)
val RED300 = Color(0xFFFF6B6B)
val RED400 = Color(0xFFD84B4B)

val META_BLUE = Color(0xFF3A82F7)
val META_PURPLE = Color(0xFFA840D6)
val META_PINK = Color(0xFFF45279)
val META_ORANGE = Color(0xFFFF8C38)

val COMET_PURPLE = Color(0xFF6852F0)
val COMET_PURPLE_DARK = Color(0xFF5A46D1)
val COMET_PURPLE_SOFT = Color(0xFFF1EEFF)
val COMET_SURFACE = Color(0xFFFFFFFF)
val COMET_SURFACE_MUTED = Color(0xFFF5F5F8)
val COMET_BORDER = Color(0xFFE7E7EE)
val COMET_TEXT_SECONDARY = Color(0xFF8B8B97)
val COMET_ONLINE = Color(0xFF34C759)
val COMET_ERROR = Color(0xFFFF5C5C)

val TELEGRAM_BLUE = Color(0xFF3390EC)
val TELEGRAM_BLUE_DARK = Color(0xFF2B7FD4)
val TELEGRAM_BLUE_SOFT = Color(0xFFE8F2FE)
val TELEGRAM_GREEN = Color(0xFF4CB968)
val TELEGRAM_SURFACE = Color(0xFFFFFFFF)
val TELEGRAM_SURFACE_MUTED = Color(0xFFF0F4F8)
val TELEGRAM_BACKGROUND = Color(0xFFF6F9FC)
val TELEGRAM_BORDER = Color(0xFFE2EAF3)
val TELEGRAM_TEXT_PRIMARY = Color(0xFF1B2733)
val TELEGRAM_TEXT_SECONDARY = Color(0xFF7B8A9A)
val TELEGRAM_DARK_BACKGROUND = Color(0xFF101721)
val TELEGRAM_DARK_SURFACE = Color(0xFF17212B)
val TELEGRAM_DARK_MUTED = Color(0xFF223140)
val TELEGRAM_DARK_BORDER = Color(0xFF2C3D4F)

val shimmerHighLight = Color(0xA3C2C2C2)

@Composable
fun getTabPrimaryColor(): Color {
  return MaterialTheme.colorScheme.primary
}

@Composable
fun getTitleColor(): Color {
  return MaterialTheme.colorScheme.onBackground
}
