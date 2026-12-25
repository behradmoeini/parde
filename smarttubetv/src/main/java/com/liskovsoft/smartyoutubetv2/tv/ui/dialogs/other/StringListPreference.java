package com.liskovsoft.smartyoutubetv2.tv.ui.dialogs.other;

import android.content.Context;
import android.util.AttributeSet;
import androidx.preference.MultiSelectListPreference;

public class StringListPreference extends MultiSelectListPreference {
    private CharSequence mInfo;

    public StringListPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public StringListPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public StringListPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public StringListPreference(Context context) {
        super(context);
    }

    /**
     * A line under the title of a long text, e.g. the channel and the date
     */
    public void setInfo(CharSequence info) {
        mInfo = info;
    }

    public CharSequence getInfo() {
        return mInfo;
    }
}
