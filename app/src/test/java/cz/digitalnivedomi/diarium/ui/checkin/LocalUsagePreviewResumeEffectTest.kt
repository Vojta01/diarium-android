package cz.digitalnivedomi.diarium.ui.checkin

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LocalUsagePreviewResumeEffectTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `resume after permission or consent revocation clears preview and allowed resume refreshes`() {
        var allowed = true
        var clears = 0
        var refreshes = 0
        compose.setContent {
            LocalUsagePreviewResumeEffect(
                isAllowed = { allowed },
                clearPreview = { clears++ },
                refresh = { refreshes++ },
            )
        }
        compose.waitForIdle()
        assertEquals(1, refreshes)
        assertEquals(0, clears)

        // Simulate opening Settings, revoking either gate, and returning to the screen.
        compose.runOnUiThread {
            (compose.activity.lifecycle as LifecycleRegistry).handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
            allowed = false
            (compose.activity.lifecycle as LifecycleRegistry).handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }
        compose.waitForIdle()
        assertEquals(1, clears)
        assertEquals(1, refreshes)

        // Granting access again causes a fresh preview request on the next resume.
        compose.runOnUiThread {
            (compose.activity.lifecycle as LifecycleRegistry).handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
            allowed = true
            (compose.activity.lifecycle as LifecycleRegistry).handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }
        compose.waitForIdle()
        assertEquals(1, clears)
        assertEquals(2, refreshes)
    }
}