package com.liskovsoft.smartyoutubetv2.tv.ui.modern.widgets;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.Collections;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class ModernVideoCardTest {
    @Test
    public void shelfOfChannelsIsLow() {
        assertTrue(ModernVideoCard.isChannelsOnly(Arrays.asList(channel(), channel())));
    }

    @Test
    public void videoAfterChannelNeedsFullHeight() {
        assertFalse(ModernVideoCard.isChannelsOnly(Arrays.asList(channel(), video())));
        assertFalse(ModernVideoCard.isChannelsOnly(Arrays.asList(video(), channel())));
    }

    @Test
    public void emptyShelfIsNotChannels() {
        assertFalse(ModernVideoCard.isChannelsOnly(Collections.emptyList()));
    }

    private static Video channel() {
        Video video = new Video();
        video.channelId = "UC1";
        return video;
    }

    private static Video video() {
        Video video = new Video();
        video.videoId = "v1";
        video.channelId = "UC1";
        return video;
    }
}
