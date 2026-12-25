package com.liskovsoft.smartyoutubetv2.tv.ui.modern.common;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class ModernMenuIconsTest {
    private final Map<String, Integer> mExact = new HashMap<>();
    private final Map<String[], Integer> mFormats = new LinkedHashMap<>();

    @Before
    public void setUp() {
        mExact.put("Play next", 1);
        mFormats.put(new String[] {"Add to ", ""}, 2);
        mFormats.put(new String[] {"افزودن به «", "»"}, 3);
    }

    @Test
    public void findsTheSameText() {
        assertEquals(1, find("Play next"));
        assertEquals(0, find("Play next video"));
        assertEquals(0, find(null));
        assertEquals(0, find(""));
    }

    @Test
    public void findsTextsWithAName() {
        assertEquals(2, find("Add to Favourites"));
        assertEquals(3, find("افزودن به «موسیقی»"));
        assertEquals(0, find("Add to "));
        assertEquals(0, find("Remove from Favourites"));
    }

    @Test
    public void aTextThatIsOnlyANameMatchesNothing() {
        mFormats.clear();
        mFormats.put(new String[] {"", ""}, 4);
        assertEquals(0, find("Anything"));
    }

    @Test
    public void noIconsWhenTooFewRowsHaveOne() {
        assertNull(ModernMenuIcons.enough(Arrays.asList(5, 0, 0)));
        assertNull(ModernMenuIcons.enough(Arrays.asList(0, 0)));
        assertNull(ModernMenuIcons.enough(Arrays.<Integer>asList()));
        assertArrayEquals(new int[] {5, 6, 0}, ModernMenuIcons.enough(Arrays.asList(5, 6, 0)));
    }

    private int find(String title) {
        return ModernMenuIcons.find(title, mExact, mFormats);
    }
}
