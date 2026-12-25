package com.liskovsoft.smartyoutubetv2.tv.ui.modern.playback;

import android.content.Context;

import androidx.core.content.ContextCompat;
import androidx.leanback.widget.Action;

import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * Opens the list of the rarely used player actions.
 */
class MoreAction extends Action {
    MoreAction(Context context) {
        super(R.id.modern_action_more);
        setIcon(ContextCompat.getDrawable(context, R.drawable.modern_ic_more_vert));
        setLabel1(context.getString(R.string.player_more));
    }
}
