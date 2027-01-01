package com.h4ny.kernelmanager.ui.diagnostics

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest

/**
 * Presentation-only gate for a single diagnostic screen.
 * Stop forwarding live values while the user is dragging or flinging.
 * StateFlow retains the latest value and replays it immediately at rest.
 *
 * The sampling controller and history buffers are never paused here.
 * Lifecycle-aware collectors still own the lifetime of their subscriptions.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun <T> StateFlow<T>.whileScrollIdle(
    scrollState: ScrollableState
): Flow<T> {
    val source = this
    return snapshotFlow { scrollState.isScrollInProgress }
        .flatMapLatest { scrolling ->
            if (scrolling) emptyFlow<T>() else source
        }
        // Do not queue older snapshots between scroll sessions.
        .buffer(0)
        // Also reject a pending emission if a gesture has just started,
        // before snapshotFlow has delivered the new scroll state.
        .filter { !scrollState.isScrollInProgress }
}
