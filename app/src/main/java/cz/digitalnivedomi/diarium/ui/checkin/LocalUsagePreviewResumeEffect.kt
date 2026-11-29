package cz.digitalnivedomi.diarium.ui.checkin

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

/** Rechecks the live-preview gate when returning from Settings. */
@Composable
internal fun LocalUsagePreviewResumeEffect(
    isAllowed: () -> Boolean,
    clearPreview: () -> Unit,
    refresh: () -> Unit,
) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (isAllowed()) refresh() else clearPreview()
    }
}