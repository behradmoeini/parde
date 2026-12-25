package com.liskovsoft.youtubeapi.playlist

import com.liskovsoft.mediaserviceinterfaces.data.MediaGroup
import com.liskovsoft.mediaserviceinterfaces.data.MediaItem
import com.liskovsoft.sharedutils.prefs.GlobalPreferences
import com.liskovsoft.youtubeapi.service.data.YouTubeMediaGroup
import com.liskovsoft.youtubeapi.service.data.YouTubeMediaItem
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class HiddenPlaylistsTest {
    @Before
    fun setUp() {
        GlobalPreferences.instance(RuntimeEnvironment.application)
        HiddenPlaylists.showAll()
    }

    private fun item(playlist: String?, channel: String? = null) = YouTubeMediaItem().apply {
        playlistId = playlist
        channelId = channel
    }

    private fun group() = YouTubeMediaGroup(MediaGroup.TYPE_USER_PLAYLISTS).apply {
        mNextPageKey = "next"
        mediaItems = mutableListOf<MediaItem>(item("WL"), item("SS"), item(null, "VLLLabcdefgh"), item("PLabcdefghij"))
    }

    private fun ids() = HiddenPlaylists.filter(group())!!.mediaItems!!.map { it.playlistId ?: it.channelId }

    @Test
    fun onlyYouTubesOwnPlaylistsAreBuiltIn() {
        listOf("WL", "LL", "LM", "SS", "LLabcdefgh").forEach { assertTrue(it, HiddenPlaylists.isBuiltIn(it)) }
        listOf("PLabcdefghij", "UUabcdefghij", "", null).forEach { assertFalse("$it", HiddenPlaylists.isBuiltIn(it)) }
    }

    @Test
    fun removedOnesLeaveTheListAndComeBack() {
        assertEquals(4, ids().size)
        HiddenPlaylists.hide("SS")
        assertEquals(listOf("WL", "VLLLabcdefgh", "PLabcdefghij"), ids())
        HiddenPlaylists.hide("LL")
        assertEquals(listOf("WL", "PLabcdefghij"), ids())
        assertTrue(HiddenPlaylists.isHidden("SS") && !HiddenPlaylists.isHidden("WL"))
        assertEquals("next", HiddenPlaylists.filter(group())!!.nextPageKey)
        HiddenPlaylists.showAll()
        assertEquals(4, ids().size)
    }
}
