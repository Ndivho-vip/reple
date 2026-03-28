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

package io.getstream.whatsappclone.designsystem.icon

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallMade
import androidx.compose.material.icons.filled.CallReceived
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.ui.graphics.vector.ImageVector

object WhatsAppIcons {
  val ArrowBack = Icons.Rounded.ArrowBack
  val Add = Icons.Filled.Add
  val AddComment = Icons.Filled.AddComment
  val AttachFile = Icons.Filled.AttachFile
  val Calendar = Icons.Filled.CalendarMonth
  val Camera = Icons.Default.CameraAlt
  val ChevronRight = Icons.Filled.ChevronRight
  val Circle = Icons.Filled.FiberManualRecord
  val Close = Icons.Filled.Close
  val Contacts = Icons.Filled.Contacts
  val Dialpad = Icons.Filled.Dialpad
  val DoneAll = Icons.Filled.DoneAll
  val Edit = Icons.Filled.Edit
  val Emoji = Icons.Filled.EmojiEmotions
  val FavoriteBorder = Icons.Filled.FavoriteBorder
  val GroupAdd = Icons.Filled.GroupAdd
  val Groups = Icons.Filled.Groups
  val Info = Icons.Filled.Info
  val KeyboardArrowDown = Icons.Filled.KeyboardArrowDown
  val Lock = Icons.Filled.Lock
  val NewContact = Icons.Filled.PersonAddAlt1
  val NotificationOff = Icons.Filled.NotificationsOff
  val Photo = Icons.Filled.PhotoCamera
  val Person = Icons.Filled.Person
  val Pin = Icons.Filled.PushPin
  val Play = Icons.Filled.PlayArrow
  val QrCode = Icons.Filled.QrCode
  val Received = Icons.Filled.CallReceived
  val Reply = Icons.Filled.Reply
  val Sent = Icons.Filled.CallMade
  val Message = Icons.Filled.Message
  val Search = Icons.Default.Search
  val MoreVert = Icons.Default.MoreVert
  val Settings = Icons.Filled.Settings
  val Call = Icons.Filled.Call
  val Send = Icons.Filled.Send
  val Status = Icons.Filled.DonutLarge
  val Video = Icons.Filled.Videocam
  val Mic = Icons.Filled.Mic
}

/**
 * A sealed class to make dealing with [ImageVector] and [DrawableRes] icons easier.
 */
sealed class Icon {
  data class ImageVectorIcon(val imageVector: ImageVector) : Icon()
  data class DrawableResourceIcon(@DrawableRes val id: Int) : Icon()
}
