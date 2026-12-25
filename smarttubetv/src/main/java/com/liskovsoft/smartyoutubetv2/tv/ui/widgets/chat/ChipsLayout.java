package com.liskovsoft.smartyoutubetv2.tv.ui.widgets.chat;

import android.content.Context;
import android.util.AttributeSet;
import android.view.FocusFinder;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import java.util.ArrayList;

/**
 * A row of choices. The focus enters on the selected one, left and right stay in the row.
 */
public class ChipsLayout extends LinearLayout {
    public ChipsLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public void addFocusables(ArrayList<View> views, int direction, int focusableMode) {
        if (!hasFocus()) {
            for (int i = 0; i < getChildCount(); i++) {
                if (getChildAt(i).isSelected()) {
                    getChildAt(i).addFocusables(views, direction, focusableMode);
                    return;
                }
            }
        }

        super.addFocusables(views, direction, focusableMode);
    }

    @Override
    public View focusSearch(View focused, int direction) {
        if (direction == View.FOCUS_LEFT || direction == View.FOCUS_RIGHT) {
            View next = FocusFinder.getInstance().findNextFocus(this, focused, direction);
            return next != null ? next : focused;
        }

        return super.focusSearch(focused, direction);
    }
}
