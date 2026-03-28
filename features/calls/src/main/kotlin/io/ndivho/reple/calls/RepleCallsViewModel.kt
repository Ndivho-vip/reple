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

package io.ndivho.reple.calls

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.ndivho.reple.data.coroutines.WhileSubscribedOrRetained
import io.ndivho.reple.data.repository.CallHistoryRepository
import io.ndivho.reple.model.RepleUser
import io.ndivho.reple.navigation.AppComposeNavigator
import io.ndivho.reple.navigation.RepleScreens
import io.ndivho.reple.uistate.RepleUserExtensive
import io.ndivho.reple.uistate.RepleUserUiState
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class RepleCallsViewModel @Inject constructor(
  callHistoryRepository: CallHistoryRepository,
  private val composeNavigator: AppComposeNavigator
) : ViewModel() {

  val repleUserState: StateFlow<RepleUserUiState> =
    callHistoryRepository.getCallHistoryUsersStream()
      .flatMapLatest {
        if (it.isSuccess) {
          flowOf(
            RepleUserUiState.Success(
              RepleUserExtensive(it.getOrThrow())
            )
          )
        } else {
          flowOf(RepleUserUiState.Error)
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = WhileSubscribedOrRetained,
        initialValue = RepleUserUiState.Loading
      )

  fun navigateToCallInfo(repleUser: RepleUser) {
    composeNavigator.navigate(RepleScreens.CallInfo.createRoute(repleUser = repleUser))
  }
}
