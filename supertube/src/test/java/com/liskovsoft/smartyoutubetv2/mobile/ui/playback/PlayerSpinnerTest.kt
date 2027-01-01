package com.liskovsoft.smartyoutubetv2.mobile.ui.playback

import com.google.android.exoplayer2.Player
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The spinner sometimes stayed over a video that was already playing: the shared logic turns it on when it loads a
 * video and never turns it off when the playback starts (on TV the Leanback adapter does it).
 */
class PlayerSpinnerTest {
    private val state = PlayerUiState()

    @Test
    fun spinnerIsShownWhileTheVideoLoads() {
        state.onEngineState(Player.STATE_IDLE, true)
        state.showProgress(true, Player.STATE_IDLE)
        state.onEngineState(Player.STATE_IDLE, true)
        assertTrue("Fetching the video info", state.isSpinnerShown)

        state.onEngineState(Player.STATE_BUFFERING, true)
        assertTrue("Buffering", state.isSpinnerShown)
    }

    @Test
    fun spinnerGoesAwayWhenTheVideoPlays() {
        load()
        state.onEngineState(Player.STATE_READY, true)
        assertFalse(state.isSpinnerShown)
    }

    @Test
    fun spinnerGoesAwayWhenTheVideoLoadsPausedOrEnds() {
        load()
        state.onEngineState(Player.STATE_READY, false)
        assertFalse("Paused", state.isSpinnerShown)

        load()
        state.onEngineState(Player.STATE_ENDED, true)
        assertFalse("Ended", state.isSpinnerShown)
    }

    @Test
    fun loadingSuggestionsDoesNotCoverAPlayingVideo() {
        state.onEngineState(Player.STATE_READY, true)
        state.showProgress(true, Player.STATE_READY)
        assertFalse(state.isSpinnerShown)
    }

    @Test
    fun spinnerComesBackWhenTheVideoIsReloaded() {
        load()
        state.onEngineState(Player.STATE_READY, true)
        load()
        assertTrue(state.isSpinnerShown)
    }

    private fun load() {
        state.showProgress(true, Player.STATE_IDLE)
        state.onEngineState(Player.STATE_IDLE, true)
    }
}
