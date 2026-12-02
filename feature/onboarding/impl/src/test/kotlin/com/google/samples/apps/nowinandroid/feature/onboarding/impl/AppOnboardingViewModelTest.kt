/*
 * Copyright 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.samples.apps.nowinandroid.feature.onboarding.impl

import com.google.samples.apps.nowinandroid.core.testing.repository.TestUserDataRepository
import com.google.samples.apps.nowinandroid.core.testing.repository.emptyUserData
import com.google.samples.apps.nowinandroid.core.testing.util.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppOnboardingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val userDataRepository = TestUserDataRepository()

    private lateinit var viewModel: AppOnboardingViewModel

    @Before
    fun setup() {
        userDataRepository.setUserData(emptyUserData)
        viewModel = AppOnboardingViewModel(userDataRepository)
    }

    @Test
    fun hasCompletedAppOnboardingIsFalseUntilCompleted() = runTest {
        assertFalse(userDataRepository.userData.first().hasCompletedAppOnboarding)
    }

    @Test
    fun onCompleted_setsHasCompletedAppOnboarding() = runTest {
        viewModel.onCompleted()

        assertTrue(userDataRepository.userData.first().hasCompletedAppOnboarding)
    }

    @Test
    fun onCompleted_calledTwice_staysCompleted() = runTest {
        viewModel.onCompleted()
        viewModel.onCompleted()

        assertTrue(userDataRepository.userData.first().hasCompletedAppOnboarding)
    }
}
