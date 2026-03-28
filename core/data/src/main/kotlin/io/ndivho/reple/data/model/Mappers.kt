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

package io.ndivho.reple.data.model

import io.ndivho.reple.database.entity.RepleUserEntity
import io.ndivho.reple.model.RepleUser

fun RepleUserEntity.toModel(): RepleUser {
  return RepleUser(
    gender,
    name,
    location,
    email,
    login,
    dateOfBirth,
    registrationDate,
    phone,
    cell,
    picture,
    nationality
  )
}
