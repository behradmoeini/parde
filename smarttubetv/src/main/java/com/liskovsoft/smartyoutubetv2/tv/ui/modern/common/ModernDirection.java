package com.liskovsoft.smartyoutubetv2.tv.ui.modern.common;

import android.view.KeyEvent;
import android.view.View;

import androidx.core.view.ViewCompat;

/**
 * Keys by their meaning: in the right-to-left languages the screen is mirrored, so the start is on the right.
 */
public final class ModernDirection {
    private ModernDirection() {
    }

    public static boolean isRtl(View view) {
        return ViewCompat.getLayoutDirection(view) == ViewCompat.LAYOUT_DIRECTION_RTL;
    }

    public static boolean isStartKey(View view, int keyCode) {
        return keyCode == startKey(isRtl(view));
    }

    public static boolean isEndKey(View view, int keyCode) {
        return keyCode == startKey(!isRtl(view));
    }

    public static int focusStart(View view) {
        return isRtl(view) ? View.FOCUS_RIGHT : View.FOCUS_LEFT;
    }

    static int startKey(boolean rtl) {
        return rtl ? KeyEvent.KEYCODE_DPAD_RIGHT : KeyEvent.KEYCODE_DPAD_LEFT;
    }
}
