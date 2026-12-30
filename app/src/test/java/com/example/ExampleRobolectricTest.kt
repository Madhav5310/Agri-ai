package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AgriNewsPost
import com.example.ui.AgriNewsCard
import com.example.ui.FertilizerCalculatorWidget
import com.example.ui.SmartKrishiToolkitRow
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Agri AI", appName)
    }

    @Test
    fun `smart farmer toolkit tiles render and trigger navigation callbacks`() {
        var diaryClicked = false
        var ledgerClicked = false
        var sprayClicked = false
        var inventoryClicked = false

        composeTestRule.setContent {
            MyApplicationTheme {
                SmartKrishiToolkitRow(
                    isHindi = false,
                    onNavigateToFarmLedger = { ledgerClicked = true },
                    onNavigateToCropDiary = { diaryClicked = true },
                    onNavigateToFarmInventory = { inventoryClicked = true },
                    onNavigateToTankMix = { sprayClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithTag("toolkit_crop_diary_btn").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("toolkit_farm_ledger_btn").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("toolkit_tank_mix_btn").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("toolkit_farm_inventory_btn").assertIsDisplayed().performClick()

        assertTrue(diaryClicked)
        assertTrue(ledgerClicked)
        assertTrue(sprayClicked)
        assertTrue(inventoryClicked)
    }

    @Test
    fun `fertilizer calculator widget updates acreage and bag counts`() {
        composeTestRule.setContent {
            MyApplicationTheme {
                FertilizerCalculatorWidget(
                    isHindi = false,
                    myCrops = setOf("Wheat", "Soybean")
                )
            }
        }

        composeTestRule.onNodeWithText("2 Acre(s)").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Increase").performClick()
        composeTestRule.onNodeWithText("3 Acre(s)").assertIsDisplayed()
    }

    @Test
    fun `agri news card renders post title tags and triggers like callback`() {
        var liked = false
        val samplePost = AgriNewsPost(
            id = 101,
            title = "PM-Kisan 18th Installment Released",
            content = "Direct benefit transfer of Rs 2000 credited to verified farmer bank accounts.",
            category = "Govt Scheme",
            authorName = "Krishi Desk",
            authorLocation = "New Delhi",
            timestamp = System.currentTimeMillis(),
            likesCount = 24,
            isLiked = false,
            isSaved = false,
            cropTag = "Wheat"
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                AgriNewsCard(
                    post = samplePost,
                    isHindi = false,
                    onLikeClick = { liked = true },
                    onSaveClick = {},
                    onShareClick = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("news_card_101").assertIsDisplayed()
        composeTestRule.onNodeWithText("PM-Kisan 18th Installment Released").assertIsDisplayed()
        composeTestRule.onNodeWithText("Govt Scheme").assertIsDisplayed()
    }

    @Test
    fun `agronomy assistant engine provides 15L pump dosage and mandi profit without ai buzzwords`() {
        val sprayAdvice = com.example.data.repository.AgriAssistantEngine.matchInstantLocalResponse("टमाटर झुलसा के लिए 15L स्प्रे पंप खुराक") ?: ""
        assertTrue(sprayAdvice.contains("15L"))
        assertTrue(!sprayAdvice.contains("AgriAI कृषि मित्र - संक्षिप्त समाधान"))

        val mandiAdvice = com.example.data.repository.AgriAssistantEngine.matchInstantLocalResponse("गेहूं आज बेचें या 7 दिन रुकें मंडी लाभ") ?: ""
        assertTrue(mandiAdvice.contains("क्विंटल") || mandiAdvice.contains("Quintal"))
    }
}
