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

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.samples.apps.nowinandroid.core.designsystem.theme.NiaTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals

/**
 * Tests for the [AppOnboardingScreen]. They run on the JVM with Robolectric so no emulator is
 * needed.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppOnboardingScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private var completedCount = 0

    @Before
    fun setup() {
        completedCount = 0
        composeTestRule.setContent {
            NiaTheme {
                AppOnboardingScreen(onCompleted = { completedCount++ })
            }
        }
    }

    private fun string(@StringRes id: Int, vararg formatArgs: Any): String =
        composeTestRule.activity.getString(id, *formatArgs)

    private fun pageIndicator(page: Int): String =
        string(R.string.feature_onboarding_impl_page_indicator_description, page, 3)

    private fun clickNext() {
        composeTestRule.onNodeWithText(string(R.string.feature_onboarding_impl_next)).performClick()
        composeTestRule.waitForIdle()
    }

    private fun pressBack() {
        composeTestRule.runOnUiThread {
            composeTestRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun firstPage_showsTitleSkipAndNext_withoutGetStarted() {
        composeTestRule
            .onNodeWithText(string(R.string.feature_onboarding_impl_page_1_title))
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag(SKIP_TEST_TAG).assertIsDisplayed()
        composeTestRule
            .onNodeWithText(string(R.string.feature_onboarding_impl_next))
            .assertIsDisplayed()
        composeTestRule
            .onNodeWithText(string(R.string.feature_onboarding_impl_get_started))
            .assertDoesNotExist()
    }

    @Test
    fun pageTitle_isExposedAsHeading() {
        composeTestRule
            .onNodeWithText(string(R.string.feature_onboarding_impl_page_1_title))
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
    }

    @Test
    fun next_showsSecondPage() {
        clickNext()

        composeTestRule
            .onNodeWithText(string(R.string.feature_onboarding_impl_page_2_title))
            .assertIsDisplayed()
    }

    @Test
    fun pageIndicator_describesCurrentPage() {
        composeTestRule.onNodeWithContentDescription(pageIndicator(1)).assertIsDisplayed()

        clickNext()

        composeTestRule.onNodeWithContentDescription(pageIndicator(2)).assertIsDisplayed()
    }

    @Test
    fun back_onSecondPage_returnsToFirstPage() {
        clickNext()

        pressBack()

        composeTestRule
            .onNodeWithText(string(R.string.feature_onboarding_impl_page_1_title))
            .assertIsDisplayed()
        assertEquals(0, completedCount)
    }

    @Test
    fun lastPage_showsGetStarted_andHidesSkipAndNext() {
        clickNext()
        clickNext()

        composeTestRule
            .onNodeWithText(string(R.string.feature_onboarding_impl_page_3_title))
            .assertIsDisplayed()
        composeTestRule
            .onNodeWithText(string(R.string.feature_onboarding_impl_get_started))
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag(SKIP_TEST_TAG).assertDoesNotExist()
        composeTestRule
            .onNodeWithText(string(R.string.feature_onboarding_impl_next))
            .assertDoesNotExist()
    }

    @Test
    fun skip_onFirstPage_invokesOnCompleted() {
        composeTestRule.onNodeWithTag(SKIP_TEST_TAG).performClick()

        assertEquals(1, completedCount)
    }

    @Test
    fun skip_onSecondPage_invokesOnCompleted() {
        clickNext()

        composeTestRule.onNodeWithTag(SKIP_TEST_TAG).performClick()

        assertEquals(1, completedCount)
    }

    @Test
    fun getStarted_onLastPage_invokesOnCompleted() {
        clickNext()
        clickNext()

        composeTestRule
            .onNodeWithText(string(R.string.feature_onboarding_impl_get_started))
            .performClick()

        assertEquals(1, completedCount)
    }
}
