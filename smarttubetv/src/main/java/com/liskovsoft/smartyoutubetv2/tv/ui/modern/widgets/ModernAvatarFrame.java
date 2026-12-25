package com.liskovsoft.smartyoutubetv2.tv.ui.modern.widgets;

import android.content.Context;
import android.graphics.Outline;
import android.graphics.Rect;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;

import com.liskovsoft.smartyoutubetv2.tv.ui.modern.common.ModernTheme;

/**
 * Circular frame that grows while it has the focus (parent must not clip children).
 */
public class ModernAvatarFrame extends FrameLayout {
    private static final float FOCUSED_SCALE = 1.15f;
    private OnFocusChangeListener mExtraFocusListener;

    public ModernAvatarFrame(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);


        if (Build.VERSION.SDK_INT >= 21) {
            setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setOval(0, 0, view.getWidth(), view.getHeight());
                }
            });
            setClipToOutline(true);
        }
    }

    public void setExtraFocusListener(OnFocusChangeListener listener) {
        mExtraFocusListener = listener;
    }

    @Override
    protected void onFocusChanged(boolean gainFocus, int direction, @Nullable Rect previouslyFocusedRect) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect);
        float scale = gainFocus ? FOCUSED_SCALE : 1;
        animate().scaleX(scale).scaleY(scale).setDuration(ModernTheme.ANIM_FAST_MS).start();
        if (mExtraFocusListener != null) {
            mExtraFocusListener.onFocusChange(this, gainFocus);
        }
    }
}
