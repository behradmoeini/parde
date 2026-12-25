package com.liskovsoft.smartyoutubetv2.common.exoplayer.selector;

import com.google.android.exoplayer2.Format;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The video formats as people know them: one item per picture size, without bitrates and codecs
 */
public class VideoQualityList {
    private static final int HIGH_FRAME_RATE = 40;

    /**
     * Keeps one format for every size: the playing one, else one with the codec that is playing now
     * (the device is known to handle it), else the best one
     */
    public static List<FormatItem> simplify(List<FormatItem> formats) {
        Map<String, FormatItem> result = new LinkedHashMap<>();

        if (formats == null) {
            return new ArrayList<>();
        }

        String codec = null;

        for (FormatItem item : formats) {
            if (item.isSelected() && getFormat(item) != null) {
                codec = getCodec(item);
            }
        }

        for (FormatItem item : formats) {
            if (item.isDefault() || getFormat(item) == null) {
                continue;
            }

            String title = getTitle(item);
            FormatItem current = result.get(title);

            if (current == null || item.isSelected() ||
                    (!current.isSelected() && codec != null && !codec.equals(getCodec(current)) && codec.equals(getCodec(item)))) {
                result.put(title, item); // the first position is kept
            }
        }

        return new ArrayList<>(result.values());
    }

    /**
     * E.g. 1080p, 1080p60, 1080p60 HDR
     */
    public static String getTitle(FormatItem item) {
        Format format = getFormat(item);
        String label = TrackSelectorUtil.getResolutionLabel(format);

        if (label == null) {
            return String.valueOf(item.getTitle());
        }

        String fps = format.frameRate > HIGH_FRAME_RATE ? String.valueOf(Math.round(format.frameRate)) : "";
        String hdr = TrackSelectorUtil.isHdrFormat(format) ? " HDR" : "";

        return label + fps + hdr;
    }

    private static String getCodec(FormatItem item) {
        return TrackSelectorUtil.extractCodec(getFormat(item));
    }

    private static Format getFormat(FormatItem item) {
        return item.getTrack() != null ? item.getTrack().format : null;
    }
}
