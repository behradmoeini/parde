package com.liskovsoft.smartyoutubetv2.tv.ui.widgets.chat;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ChatItemMessageTest {
    @Test
    public void shortCommentsAreShownWhole() {
        assertFalse(ChatItemMessage.isLong(null));
        assertFalse(ChatItemMessage.isLong("Nice"));
        assertFalse(ChatItemMessage.isLong("1\n2\n3\n4\n5\n6"));
        assertFalse(ChatItemMessage.isLong(text(45 * 6)));
    }

    @Test
    public void longCommentsAreShortened() {
        assertTrue(ChatItemMessage.isLong("1\n2\n3\n4\n5\n6\n7"));
        assertTrue(ChatItemMessage.isLong(text(45 * 6 + 1)));
    }

    private static String text(int length) {
        return new String(new char[length]).replace('\0', 'a');
    }
}
