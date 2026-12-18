package io.github.deanalvero.nutshop

import android.view.WindowManager
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.deanalvero.nutshop.data.auth.AuthRepository
import io.github.deanalvero.nutshop.data.favorites.FavoritesDataSource
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

@RunWith(AndroidJUnit4::class)
class NutshopFlowTest {
    @get:Rule
    val composeRule: AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity> =
        createAndroidComposeRule<MainActivity>()

    @Before
    fun signOutAndForgetTestUsers() {
        val koin = GlobalContext.get()
        runBlocking {
            koin.get<AuthRepository>().logout()
            TEST_USERS.forEach { username -> koin.get<FavoritesDataSource>().clear(username) }
        }
    }

    @Test
    fun favoriteRemoveAndLogOut() {
        signIn(FLOW_USER)
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasContentDescription("Add Pecan to favorites"))
        composeRule.onNodeWithContentDescription("Add Pecan to favorites").performClick()
        waitFor(hasContentDescription("Remove Pecan from favorites"))
        composeRule.onNodeWithText("Favorites").performClick()
        waitFor(hasText("Pecan"))
        composeRule.onNodeWithContentDescription("Remove Pecan from favorites").performClick()
        waitFor(hasText(EMPTY_FAVORITES))
        composeRule.onNodeWithText("More").performClick()
        composeRule.onNodeWithText("Log out").performClick()
        waitFor(hasText("Log in"))
    }

    @Test
    fun deleteMyDataSignsOutAndForgetsFavorites() {
        signIn(DELETE_USER)
        composeRule.onNodeWithContentDescription("Add Almond to favorites").performClick()
        waitFor(hasContentDescription("Remove Almond from favorites"))
        composeRule.onNodeWithText("More").performClick()
        composeRule.onNodeWithText("Delete my data").performClick()
        composeRule.onNodeWithText("Delete").performClick()
        waitFor(hasText("Log in"))
        signIn(DELETE_USER)
        composeRule.onNodeWithText("Favorites").performClick()
        waitFor(hasText(EMPTY_FAVORITES))
    }

    @Test
    fun screenshotsAreBlockedOnlyWhileSignedOut() {
        waitFor(hasText("Log in"))
        assertTrue(isSecure())
        signIn(SECURE_USER)
        composeRule.waitUntil(TIMEOUT_MILLIS) { !isSecure() }
        assertFalse(isSecure())
        composeRule.onNodeWithText("More").performClick()
        composeRule.onNodeWithText("Log out").performClick()
        waitFor(hasText("Log in"))
        composeRule.waitUntil(TIMEOUT_MILLIS) { isSecure() }
    }

    private fun signIn(username: String) {
        waitFor(hasText("Log in"))
        composeRule.onNodeWithText("Username").performTextReplacement(username)
        composeRule.onNodeWithText("Password").performTextReplacement("correct horse")
        composeRule.onNodeWithText("Log in").performClick()
        waitFor(hasText("Nuts"))
    }

    private fun waitFor(matcher: SemanticsMatcher) {
        composeRule.waitUntil(TIMEOUT_MILLIS) { composeRule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun isSecure(): Boolean =
        composeRule.runOnUiThread { (composeRule.activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE) != 0 }

    private companion object {
        const val TIMEOUT_MILLIS = 10_000L
        const val FLOW_USER = "flow.tester"
        const val DELETE_USER = "delete.tester"
        const val SECURE_USER = "secure.tester"
        const val EMPTY_FAVORITES = "No favorites yet. Tap the heart next to a nut to add it here."
        val TEST_USERS = listOf(FLOW_USER, DELETE_USER, SECURE_USER)
    }
}
