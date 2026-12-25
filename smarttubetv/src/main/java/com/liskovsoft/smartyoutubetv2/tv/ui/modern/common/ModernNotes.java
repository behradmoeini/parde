package com.liskovsoft.smartyoutubetv2.tv.ui.modern.common;

import android.content.Context;
import android.content.res.Resources;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.BulletSpan;

import androidx.core.content.ContextCompat;

import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.OptionItem;
import com.liskovsoft.smartyoutubetv2.tv.R;

import java.util.List;

/**
 * A list of short texts as one bulleted text.
 */
public final class ModernNotes {
    private ModernNotes() {
    }

    public static CharSequence format(Context context, List<OptionItem> items) {
        Resources res = context.getResources();
        int gap = res.getDimensionPixelSize(R.dimen.modern_notes_bullet_gap);
        int space = res.getDimensionPixelSize(R.dimen.modern_notes_line_space);
        int color = ContextCompat.getColor(context, R.color.modern_text_secondary);
        SpannableStringBuilder result = new SpannableStringBuilder();

        for (OptionItem item : items) {
            if (result.length() > 0) {
                // An empty small line between the texts
                result.append('\n');
                int start = result.length();
                result.append('\n');
                result.setSpan(new AbsoluteSizeSpan(space), start, result.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }

            int start = result.length();
            result.append(item.getTitle());
            result.setSpan(new BulletSpan(gap, color), start, result.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        return result;
    }
}
