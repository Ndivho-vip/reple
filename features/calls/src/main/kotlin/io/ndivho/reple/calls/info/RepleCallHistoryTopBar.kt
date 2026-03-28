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

package io.ndivho.reple.calls.info

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.ndivho.reple.calls.R
import io.ndivho.reple.designsystem.icon.RepleIcons
import io.ndivho.reple.designsystem.theme.RepleTheme

@Composable
fun RepleCallHistoryTopBar(
  onBackClick: () -> Unit
) {
  Surface(color = MaterialTheme.colorScheme.surface) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        modifier = Modifier
          .size(24.dp)
          .clickable(onClick = onBackClick),
        imageVector = RepleIcons.ArrowBack,
        tint = MaterialTheme.colorScheme.onBackground,
        contentDescription = null
      )

      Text(
        modifier = Modifier.padding(start = 16.dp),
        text = stringResource(id = R.string.call_info),
        color = MaterialTheme.colorScheme.onBackground,
        style = MaterialTheme.typography.titleLarge
      )

      Spacer(modifier = Modifier.weight(1f))

      Icon(
        modifier = Modifier.size(22.dp),
        imageVector = RepleIcons.Message,
        tint = MaterialTheme.colorScheme.onBackground,
        contentDescription = null
      )

      Spacer(modifier = Modifier.size(16.dp))

      Icon(
        modifier = Modifier.size(22.dp),
        imageVector = RepleIcons.MoreVert,
        tint = MaterialTheme.colorScheme.onBackground,
        contentDescription = null
      )
    }
  }
}

@Preview
@Composable
private fun RepleCallHistoryTopBarPreview() {
  RepleTheme {
    RepleCallHistoryTopBar(onBackClick = {})
  }
}

@Preview
@Composable
private fun RepleCallHistoryTopBarDarkPreview() {
  RepleTheme(darkTheme = true) {
    RepleCallHistoryTopBar(
      onBackClick = {}
    )
  }
}
