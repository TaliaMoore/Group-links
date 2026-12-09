package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.GroupLinkRepository
import com.example.data.local.GroupLinksDatabase
import com.example.ui.GroupLinksScreen
import com.example.ui.GroupLinksViewModel
import com.example.ui.theme.GroupLinksTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var database: GroupLinksDatabase
    private lateinit var repository: GroupLinkRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, GroupLinksDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = GroupLinkRepository(database.groupLinkDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("GroupLinks", appName)
    }

    @Test
    fun `main activity launches cleanly`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        assertNotNull(controller.get())
    }

    @Test
    fun `stores unique link, blocks duplicate, and toggles check and x boxes without deleting`() {
        val viewModel = GroupLinksViewModel(repository)
        composeTestRule.setContent {
            GroupLinksTheme {
                GroupLinksScreen(viewModel = viewModel)
            }
        }
        composeTestRule.waitForIdle()

        // Add first link
        composeTestRule.onNodeWithTag("link_input")
            .performTextInput("https://chat.whatsapp.com/InviteCode123")
        composeTestRule.onNodeWithTag("save_link_button").performClick()

        composeTestRule.waitUntil(timeoutMillis = 5_000L) {
            composeTestRule.onAllNodesWithTag("link_card_1").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithTag("feedback_saved").assertIsDisplayed()
        composeTestRule.onNodeWithTag("links_list").performScrollToNode(hasTestTag("link_card_1"))
        composeTestRule.onNodeWithTag("link_card_1").assertIsDisplayed()

        // Scroll back up to try adding a duplicate variant
        composeTestRule.onNodeWithTag("links_list").performScrollToNode(hasTestTag("link_input"))
        composeTestRule.onNodeWithTag("link_input")
            .performTextInput("chat.whatsapp.com/InviteCode123/")
        composeTestRule.onNodeWithTag("save_link_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000L) {
            composeTestRule.onAllNodesWithTag("feedback_duplicate").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("feedback_duplicate").assertIsDisplayed()

        // Scroll to card and verify neither box is selected initially
        composeTestRule.onNodeWithTag("links_list").performScrollToNode(hasTestTag("link_card_1"))
        composeTestRule.onNodeWithTag("check_box_1").assertIsNotSelected()
        composeTestRule.onNodeWithTag("x_box_1").assertIsNotSelected()

        // Click Check box -> highlighted
        composeTestRule.onNodeWithTag("check_box_1").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000L) {
            runCatching {
                composeTestRule.onNodeWithTag("check_box_1").assertIsSelected()
            }.isSuccess
        }
        composeTestRule.onNodeWithTag("x_box_1").assertIsNotSelected()

        // Click X box -> X highlighted, Check unselected, card still exists in DB!
        composeTestRule.onNodeWithTag("x_box_1").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000L) {
            runCatching {
                composeTestRule.onNodeWithTag("x_box_1").assertIsSelected()
            }.isSuccess
        }
        composeTestRule.onNodeWithTag("check_box_1").assertIsNotSelected()
        composeTestRule.onNodeWithTag("link_card_1").assertIsDisplayed()
    }
}
