package com.liskovsoft.smartyoutubetv2.tv.ui.modern.common;

import android.content.Context;

import com.liskovsoft.smartyoutubetv2.tv.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Icons of the menu rows (Material Symbols Rounded), found by the text of the row.<br/>
 * The menus are built in many places that only know texts, so the icons are kept together here.
 */
public final class ModernMenuIcons {
    private static final Map<Integer, Integer> ICONS = new LinkedHashMap<>();

    static {
        put(R.string.add_video_to_watch_later, R.drawable.modern_ic_schedule);
        put(R.string.remove_video_to_watch_later, R.drawable.modern_ic_schedule);
        put(R.string.dialog_add_to_playlist, R.drawable.modern_ic_playlist_add);
        put(R.string.add_video_to_new_playlist, R.drawable.modern_ic_add);
        put(R.string.create_playlist, R.drawable.modern_ic_add);
        put(R.string.new_folder, R.drawable.modern_ic_folder);
        put(R.string.add_playlist_to_playlist, R.drawable.modern_ic_playlist_add);
        put(R.string.add_channel_to_playlist, R.drawable.modern_ic_playlist_add);
        put(R.string.dialog_add_to, R.drawable.modern_ic_playlist_add_check);
        put(R.string.dialog_remove_from, R.drawable.modern_ic_playlist_remove);
        put(R.string.action_playlist_remove, R.drawable.modern_ic_playlist_remove);
        put(R.string.not_interested, R.drawable.modern_ic_visibility_off);
        put(R.string.not_recommend_channel, R.drawable.modern_ic_person_off);
        put(R.string.dialog_block_channel, R.drawable.modern_ic_block);
        put(R.string.dialog_unblock_channel, R.drawable.modern_ic_block);
        put(R.string.remove_from_subscriptions, R.drawable.modern_ic_visibility_off);
        put(R.string.remove_from_history, R.drawable.modern_ic_delete);
        put(R.string.remove_several_from_history, R.drawable.modern_ic_delete);
        put(R.string.clear_history, R.drawable.modern_ic_delete);
        put(R.string.pause_history, R.drawable.modern_ic_history);
        put(R.string.resume_history, R.drawable.modern_ic_history);
        put(R.string.keep_out_of_history, R.drawable.modern_ic_visibility_off);
        put(R.string.add_to_history_again, R.drawable.modern_ic_history);
        put(R.string.play_video, R.drawable.modern_ic_play_circle);
        put(R.string.play_video_incognito, R.drawable.modern_ic_visibility_off);
        put(R.string.play_from_start, R.drawable.modern_ic_skip_previous_filled);
        put(R.string.play_playlist_in_reverse, R.drawable.modern_ic_swap_vert);
        put(R.string.play_next, R.drawable.modern_ic_skip_next_filled);
        put(R.string.add_to_playback_queue, R.drawable.modern_ic_queue);
        put(R.string.remove_from_playback_queue, R.drawable.modern_ic_playlist_remove);
        put(R.string.action_playback_queue, R.drawable.modern_ic_queue_music);
        put(R.string.return_to_background_video, R.drawable.modern_ic_play_circle);
        put(R.string.open_channel, R.drawable.modern_ic_account_circle);
        put(R.string.open_channel_uploads, R.drawable.modern_ic_video_library);
        put(R.string.open_playlist, R.drawable.modern_ic_playlist_play);
        put(R.string.subscribe_to_channel, R.drawable.modern_ic_person_add);
        put(R.string.unsubscribe_from_channel, R.drawable.modern_ic_person_off);
        put(R.string.subscribe_unsubscribe_from_channel, R.drawable.modern_ic_person_add);
        put(R.string.add_to_subscriptions_group, R.drawable.modern_ic_subscriptions);
        put(R.string.new_subscriptions_group, R.drawable.modern_ic_add);
        put(R.string.pin_channel, R.drawable.modern_ic_push_pin);
        put(R.string.pin_playlist, R.drawable.modern_ic_push_pin);
        put(R.string.pin_unpin_from_sidebar, R.drawable.modern_ic_push_pin);
        put(R.string.unpin_from_sidebar, R.drawable.modern_ic_push_pin_filled);
        put(R.string.unpin_group_from_sidebar, R.drawable.modern_ic_push_pin_filled);
        put(R.string.save_playlist, R.drawable.modern_ic_bookmark_add);
        put(R.string.remove_playlist, R.drawable.modern_ic_delete);
        put(R.string.rename_playlist, R.drawable.modern_ic_edit);
        put(R.string.rename_section, R.drawable.modern_ic_edit);
        put(R.string.rename_group, R.drawable.modern_ic_edit);
        put(R.string.playlist_order, R.drawable.modern_ic_sort);
        put(R.string.sort_folder_items, R.drawable.modern_ic_sort);
        put(R.string.start_mix, R.drawable.modern_ic_radio);
        put(R.string.shuffle_playlist, R.drawable.modern_ic_shuffle);
        put(R.string.shuffle_channel, R.drawable.modern_ic_shuffle);
        put(R.string.set_stream_reminder, R.drawable.modern_ic_notifications);
        put(R.string.unset_stream_reminder, R.drawable.modern_ic_notifications_active_filled);
        put(R.string.mark_as_watched, R.drawable.modern_ic_visibility);
        put(R.string.mark_channel_as_watched, R.drawable.modern_ic_visibility);
        put(R.string.mark_all_channels_watched, R.drawable.modern_ic_visibility);
        put(R.string.action_video_info, R.drawable.modern_ic_description);
        put(R.string.open_comments, R.drawable.modern_ic_comment);
        put(R.string.share_link, R.drawable.modern_ic_share);
        put(R.string.share_qr_link, R.drawable.modern_ic_qr_code_2);
        put(R.string.share_embed_link, R.drawable.modern_ic_code);
        put(R.string.check_for_updates, R.drawable.modern_ic_refresh);
        put(R.string.dialog_account_list, R.drawable.modern_ic_account_circle);
        put(R.string.refresh_section, R.drawable.modern_ic_refresh);
        put(R.string.move_section_up, R.drawable.modern_ic_arrow_upward);
        put(R.string.move_section_down, R.drawable.modern_ic_arrow_downward);
        put(R.string.move_to_folder, R.drawable.modern_ic_folder);
        put(R.string.choose_folder_items, R.drawable.modern_ic_folder);
        put(R.string.remove_folder, R.drawable.modern_ic_delete);
        put(R.string.action_repeat_mode, R.drawable.modern_ic_repeat);
        put(R.string.run_in_background, R.drawable.modern_ic_picture_in_picture);
        put(R.string.screen_dimming, R.drawable.modern_ic_dark_mode);
        put(R.string.action_search, R.drawable.modern_ic_search);
        put(R.string.action_video_stats, R.drawable.modern_ic_bar_chart);
        put(R.string.volume_normalization_enable, R.drawable.modern_ic_graphic_eq);
        put(R.string.volume_normalization_disable, R.drawable.modern_ic_graphic_eq);
        put(R.string.video_rotate, R.drawable.modern_ic_screen_rotation);
        put(R.string.video_flip, R.drawable.modern_ic_flip);
        put(R.string.action_sound_off, R.drawable.modern_ic_volume_off);
        put(R.string.seek_interval, R.drawable.modern_ic_timer);
        put(R.string.video_aspect, R.drawable.modern_ic_aspect_ratio);
        put(R.string.content_block_provider, R.drawable.modern_ic_block);
        put(R.string.auto_frame_rate, R.drawable.modern_ic_60fps_select);
        put(R.string.action_playlist_add, R.drawable.modern_ic_playlist_add);
        put(R.string.action_channel, R.drawable.modern_ic_account_circle);
        put(R.string.open_chat, R.drawable.modern_ic_chat);
        put(R.string.action_video_speed, R.drawable.modern_ic_speed);
        put(R.string.action_subtitles, R.drawable.modern_ic_closed_caption);
        put(R.string.action_like, R.drawable.modern_ic_thumb_up);
        put(R.string.action_dislike, R.drawable.modern_ic_thumb_down);
        put(R.string.playback_settings, R.drawable.modern_ic_settings);
        put(R.string.video_quality, R.drawable.modern_ic_hd);
        put(R.string.audio_language, R.drawable.modern_ic_translate);
        put(R.string.action_video_zoom, R.drawable.modern_ic_aspect_ratio);
        put(R.string.video_zoom, R.drawable.modern_ic_aspect_ratio);
        put(R.string.player_sleep_timer, R.drawable.modern_ic_timer);
        put(R.string.settings_advanced, R.drawable.modern_ic_tune);
        put(R.string.subtitle_language, R.drawable.modern_ic_subtitles);
        put(R.string.subtitle_category_title, R.drawable.modern_ic_subtitles);
        put(R.string.subtitle_style, R.drawable.modern_ic_palette);
        put(R.string.subtitle_scale, R.drawable.modern_ic_format_size);
        put(R.string.subtitle_position, R.drawable.modern_ic_swap_vert);
    }

    private ModernMenuIcons() {
    }

    /**
     * @return an icon for every title (0 when it has none), or null when too few rows have one:
     * a menu with an icon here and there looks broken
     */
    public static int[] forTitles(Context context, List<CharSequence> titles) {
        Map<String, Integer> exact = new HashMap<>();
        Map<String[], Integer> formats = new LinkedHashMap<>();

        for (Map.Entry<Integer, Integer> entry : ICONS.entrySet()) {
            String text = context.getString(entry.getKey());
            int name = text.indexOf("%s");

            if (name == -1) {
                exact.put(text, entry.getValue());
            } else { // e.g. the name of a playlist
                formats.put(new String[] {text.substring(0, name), text.substring(name + 2)}, entry.getValue());
            }
        }

        // Same text as in the subtitles panel (PlayerUIController)
        exact.put(context.getString(R.string.subtitle_category_title) + " (" + context.getString(R.string.autogenerated) + ")",
                R.drawable.modern_ic_subtitles);

        List<Integer> icons = new ArrayList<>();

        for (CharSequence title : titles) {
            icons.add(find(title, exact, formats));
        }

        return enough(icons);
    }

    static int find(CharSequence title, Map<String, Integer> exact, Map<String[], Integer> formats) {
        if (title == null || title.length() == 0) {
            return 0;
        }

        String text = title.toString();
        Integer icon = exact.get(text);

        if (icon != null) {
            return icon;
        }

        for (Map.Entry<String[], Integer> format : formats.entrySet()) {
            String start = format.getKey()[0];
            String end = format.getKey()[1];

            if (text.length() > start.length() + end.length() && text.startsWith(start) && text.endsWith(end)
                    && start.length() + end.length() > 0) {
                return format.getValue();
            }
        }

        return 0;
    }

    static int[] enough(List<Integer> icons) {
        int[] result = new int[icons.size()];
        int found = 0;

        for (int i = 0; i < result.length; i++) {
            result[i] = icons.get(i);
            found += result[i] != 0 ? 1 : 0;
        }

        return found > 0 && found * 3 >= result.length * 2 ? result : null;
    }

    private static void put(int titleResId, int iconResId) {
        ICONS.put(titleResId, iconResId);
    }
}
