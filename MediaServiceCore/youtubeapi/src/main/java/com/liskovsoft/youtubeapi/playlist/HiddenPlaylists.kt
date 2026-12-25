package com.liskovsoft.youtubeapi.playlist

import com.liskovsoft.mediaserviceinterfaces.data.MediaGroup
import com.liskovsoft.mediaserviceinterfaces.data.MediaItem
import com.liskovsoft.youtubeapi.common.models.impl.mediagroup.BaseMediaGroup
import com.liskovsoft.youtubeapi.service.data.YouTubeMediaGroup
import com.liskovsoft.youtubeapi.service.internal.MediaServicePrefs

/**
 * YouTube makes some playlists itself (Watch later, Liked videos, Saved Shorts, Liked music) and never deletes them.
 * Removing one of them takes it out of the user's list instead. Its videos stay. Remembered per account.
 */
internal object HiddenPlaylists {
    private const val HIDDEN_PLAYLISTS_DATA = "hidden_playlists_data"
    private const val CHANNEL_PREFIX = "VL"
    private const val LIKED = "LL"

    /** Playlists made by the user have long ids. The liked videos may carry the channel id after the prefix. */
    @JvmStatic
    fun isBuiltIn(playlistId: String?): Boolean =
        !playlistId.isNullOrEmpty() && (playlistId.length < 5 || playlistId.startsWith(LIKED))

    @JvmStatic
    fun hide(playlistId: String) = save(ids() + normalize(playlistId))

    @JvmStatic
    fun showAll() = save(emptySet())

    @JvmStatic
    fun hasAny(): Boolean = ids().isNotEmpty()

    @JvmStatic
    fun isHidden(playlistId: String?): Boolean = isBuiltIn(playlistId) && ids().contains(normalize(playlistId!!))

    @JvmStatic
    fun filter(group: MediaGroup?): MediaGroup? {
        val hidden = ids()
        val items = group?.mediaItems

        if (hidden.isEmpty() || items == null) {
            return group
        }

        // Change the group itself: it also knows how to load the next page
        val visible = items.filterNot { isHidden(it, hidden) }
        when (group) {
            is BaseMediaGroup -> group.setMediaItems(visible.toMutableList())
            is YouTubeMediaGroup -> group.setMediaItems(visible.toMutableList())
        }

        return group
    }

    internal fun isHidden(item: MediaItem?, hidden: Set<String>): Boolean {
        val id = item?.playlistId ?: item?.channelId?.takeIf { it.startsWith(CHANNEL_PREFIX) }?.removePrefix(CHANNEL_PREFIX)
        return isBuiltIn(id) && hidden.contains(normalize(id!!))
    }

    private fun normalize(playlistId: String) = if (playlistId.startsWith(LIKED)) LIKED else playlistId

    private fun ids(): Set<String> =
        MediaServicePrefs.getProfileData(HIDDEN_PLAYLISTS_DATA)?.split(",")?.filter { it.isNotEmpty() }?.toSet() ?: emptySet()

    private fun save(ids: Set<String>) = MediaServicePrefs.setProfileData(HIDDEN_PLAYLISTS_DATA, ids.joinToString(","))
}
