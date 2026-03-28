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

package io.getstream.whatsappclone.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skydoves.landscapist.glide.GlideImage
import io.getstream.whatsappclone.designsystem.R
import io.getstream.whatsappclone.designsystem.theme.META_BLUE
import io.getstream.whatsappclone.designsystem.theme.META_ORANGE
import io.getstream.whatsappclone.designsystem.theme.META_PINK
import io.getstream.whatsappclone.designsystem.theme.META_PURPLE
import kotlin.math.absoluteValue

@Composable
fun WhatsAppAvatar(
  imageUrl: String,
  modifier: Modifier = Modifier,
  contentDescription: String? = null,
  ringColor: Color? = null,
  ringBrush: Brush? = null,
  ringWidth: Dp = 2.dp,
  innerPadding: Dp = 2.dp
) {
  val hasRing = ringColor != null || ringBrush != null
  val fallbackName = contentDescription.orEmpty().trim()
  val showImage = imageUrl.isNotBlank()
  val fallbackLabel = fallbackName
    .split(" ")
    .filter { it.isNotBlank() }
    .take(2)
    .joinToString(separator = "") { it.take(1).uppercase() }
    .ifBlank { "?" }
  val fallbackPalette = listOf(
    Color(0xFF5B8DEF),
    Color(0xFF44B5C6),
    Color(0xFFF39C5A),
    Color(0xFF8C6AE6),
    Color(0xFFE86E84),
    Color(0xFF59B16D)
  )
  val fallbackBackground = when {
    fallbackName.contains("Uber", ignoreCase = true) -> Color(0xFF111111)
    fallbackName.contains("Scott Franklin", ignoreCase = true) -> Color(0xFFA89BF2)
    fallbackName.contains("Epic", ignoreCase = true) -> Color(0xFF5A6FD8)
    fallbackName.contains("Ripple Desk", ignoreCase = true) -> Color(0xFF3390EC)
    fallbackName.contains("Notes to Self", ignoreCase = true) -> Color(0xFF4D9BFF)
    fallbackName.contains("Orbit", ignoreCase = true) -> Color(0xFF5A6FD8)
    fallbackName.contains("Northside", ignoreCase = true) -> Color(0xFFF39C5A)
    else -> fallbackPalette[fallbackName.hashCode().absoluteValue % fallbackPalette.size]
  }

  Box(
    modifier = modifier,
    contentAlignment = Alignment.Center
  ) {
    if (hasRing) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val strokeWidth = ringWidth.toPx()
        ringBrush?.let { brush ->
          drawCircle(
            brush = brush,
            style = Stroke(width = strokeWidth)
          )
        } ?: ringColor?.let { color ->
          drawCircle(
            color = color,
            style = Stroke(width = strokeWidth)
          )
        }
      }
    }

    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(if (hasRing) ringWidth + innerPadding else 0.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
      if (showImage) {
        GlideImage(
          modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape),
          imageModel = { imageUrl },
          previewPlaceholder = painterResource(id = R.drawable.placeholder)
        )
      } else {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(fallbackBackground),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = fallbackLabel,
            style = MaterialTheme.typography.titleSmall.copy(
              fontWeight = FontWeight.SemiBold,
              fontSize = 15.sp
            ),
            color = Color.White
          )
        }
      }
    }
  }
}

@Composable
fun WhatsAppMetaAiChip(
  text: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit = {}
) {
  val shape = RoundedCornerShape(24.dp)

  Surface(
    modifier = modifier
      .defaultMinSize(minHeight = 48.dp)
      .clickable(onClick = onClick),
    shape = shape,
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 6.dp,
    tonalElevation = 1.dp
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      MetaAiOrb(modifier = Modifier.size(20.dp))
      Text(
        modifier = Modifier.padding(start = 8.dp),
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold
        ),
        color = MaterialTheme.colorScheme.onBackground
      )
    }
  }
}

@Composable
fun MetaAiOrb(
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier,
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawCircle(
        brush = Brush.sweepGradient(
          colors = listOf(
            META_BLUE,
            META_PURPLE,
            META_PINK,
            META_ORANGE,
            META_BLUE
          )
        ),
        style = Stroke(width = size.minDimension * 0.18f)
      )
    }

    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(4.dp)
        .clip(CircleShape)
        .background(
          brush = Brush.radialGradient(
            colors = listOf(
              Color(0xFF263A5C),
              Color(0xFF121A26)
            )
          )
        )
    )

    Box(
      modifier = Modifier
        .defaultMinSize(minWidth = 7.dp, minHeight = 7.dp)
        .clip(CircleShape)
        .background(Color.White.copy(alpha = 0.14f))
    )
  }
}
