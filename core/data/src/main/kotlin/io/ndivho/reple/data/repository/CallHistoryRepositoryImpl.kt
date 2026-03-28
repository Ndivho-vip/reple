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

package io.ndivho.reple.data.repository

import io.ndivho.reple.data.model.toModel
import io.ndivho.reple.database.dao.RepleUserDao
import io.ndivho.reple.database.entity.asEntity
import io.ndivho.reple.model.RepleUser
import io.ndivho.reple.model.ReplePreviewData
import io.ndivho.reple.network.Dispatcher
import io.ndivho.reple.network.RepleDispatchers
import io.ndivho.reple.network.service.RepleUserService
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

internal class CallHistoryRepositoryImpl @Inject constructor(
  @Dispatcher(RepleDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
  private val repleUserService: RepleUserService,
  private val repleUserDao: RepleUserDao
) : CallHistoryRepository {

  override fun getCallHistoryUsersStream(): Flow<Result<List<RepleUser>>> = flow {
    val offlineCallHistory = repleUserDao.getRepleUser()
    if (offlineCallHistory.isEmpty()) {
      val result = runCatching { repleUserService.fetchRepleUsers() }
        .getOrElse { Result.failure(it) }
      if (result.isSuccess && !result.getOrNull().isNullOrEmpty()) {
        updateCallCallHistoryUsers(result)
        emit(result)
      } else {
        emit(Result.success(ReplePreviewData.users))
      }
    } else {
      emit(Result.success(offlineCallHistory.map { it.toModel() }))
    }
  }.flowOn(ioDispatcher)

  override suspend fun updateCallCallHistoryUsers(repleUsers: Result<List<RepleUser>>) {
    val entities = repleUsers.getOrNull()?.map { it.asEntity() } ?: return
    repleUserDao.insertRepleUsers(entities)
  }
}
