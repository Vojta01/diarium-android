package cz.digitalnivedomi.diarium.ui.checkin.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Regression coverage for the real, read-only screen-time preview used by check-in. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScreenTimeSectionRegressionTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `source label and local usage values are rendered`() {
        compose.setContent {
            MaterialTheme {
                ScreenTimeSection(
                    screenTimeMinutes = 83,
                    unlocks = 12,
                    topApps = listOf("Local app" to 3.5),
                    sourceLabel = "This device · local only",
                )
            }
        }

        compose.onNodeWithText("This device · local only").assertIsDisplayed()
        compose.onNodeWithText("1 h 23 min").assertIsDisplayed()
        compose.onNodeWithText("12 odemknutí").assertIsDisplayed()
        compose.onNodeWithText("• Local app — 4 min").assertIsDisplayed()
    }

    @Test
    fun `null and zero readings remain distinct`() {
        compose.setContent {
            MaterialTheme {
                ScreenTimeSection(
                    screenTimeMinutes = 0,
                    unlocks = 0,
                    topApps = emptyList(),
                    sourceLabel = "Local only",
                )
            }
        }

        compose.onNodeWithText("Local only").assertIsDisplayed()
        compose.onNodeWithText("0 min").assertIsDisplayed()
        compose.onNodeWithText("0 odemknutí").assertIsDisplayed()
        compose.onAllNodesWithText("Zatím žádná data o screen timu.").assertCountEquals(0)
    }

    @Test
    fun `empty reading shows the no-data state and can retain source label`() {
        compose.setContent {
            MaterialTheme {
                ScreenTimeSection(
                    screenTimeMinutes = null,
                    unlocks = null,
                    topApps = emptyList(),
                    sourceLabel = "Local only",
                )
            }
        }

        compose.onNodeWithText("Local only").assertIsDisplayed()
        compose.onNodeWithText("Zatím žádná data o screen timu.").assertIsDisplayed()
    }
}
