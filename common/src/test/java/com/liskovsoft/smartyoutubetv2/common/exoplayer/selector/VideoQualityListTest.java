package com.liskovsoft.smartyoutubetv2.common.exoplayer.selector;

import com.google.android.exoplayer2.Format;
import com.google.android.exoplayer2.util.MimeTypes;
import com.liskovsoft.smartyoutubetv2.common.exoplayer.selector.track.MediaTrack;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class VideoQualityListTest {
    @Test
    public void oneItemPerSizeWithThePlayingCodec() {
        FormatItem vp9 = video(1920, 1080, 30, "vp9", false);
        FormatItem avc = video(1920, 1080, 30, "avc1", false);
        FormatItem vp9Low = video(1280, 720, 30, "vp9", false);
        FormatItem avcLow = video(1280, 720, 30, "avc1", true);

        List<FormatItem> result = VideoQualityList.simplify(Arrays.asList(none(), vp9, avc, vp9Low, avcLow));

        assertEquals(Arrays.asList("1080p", "720p"), titles(result));
        assertSame(avc, result.get(0));
        assertSame(avcLow, result.get(1));
    }

    @Test
    public void theBestOneWhenNothingIsPlaying() {
        FormatItem vp9 = video(1920, 1080, 30, "vp9", false);
        FormatItem avc = video(1920, 1080, 30, "avc1", false);

        assertSame(vp9, VideoQualityList.simplify(Arrays.asList(vp9, avc)).get(0));
    }

    @Test
    public void smoothVideoIsASeparateItem() {
        List<FormatItem> result = VideoQualityList.simplify(Arrays.asList(
                video(1920, 1080, 60, "vp9", true), video(1920, 1080, 30, "vp9", false)));

        assertEquals(Arrays.asList("1080p60", "1080p"), titles(result));
    }

    @Test
    public void nothingLoadedYet() {
        assertTrue(VideoQualityList.simplify(null).isEmpty());
        assertTrue(VideoQualityList.simplify(Arrays.asList(none())).isEmpty());
    }

    private static List<String> titles(List<FormatItem> items) {
        List<String> result = new ArrayList<>();
        for (FormatItem item : items) {
            result.add(VideoQualityList.getTitle(item));
        }
        return result;
    }

    private static FormatItem none() {
        return ExoFormatItem.from(MediaTrack.forRendererIndex(TrackSelectorManager.RENDERER_INDEX_VIDEO));
    }

    private static FormatItem video(int width, int height, int fps, String codec, boolean selected) {
        MediaTrack track = MediaTrack.forRendererIndex(TrackSelectorManager.RENDERER_INDEX_VIDEO);
        track.format = Format.createVideoSampleFormat(codec + width + fps, MimeTypes.VIDEO_VP9, codec, 1_000_000, -1,
                width, height, fps, null, null);
        track.isSelected = selected;
        return ExoFormatItem.from(track);
    }
}
