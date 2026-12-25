package com.liskovsoft.smartyoutubetv2.tv.ui.modern.browse;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Space;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.liskovsoft.smartyoutubetv2.common.app.models.data.SettingsGroup;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.SettingsItem;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.VideoGroup;
import com.liskovsoft.smartyoutubetv2.common.prefs.GeneralData;
import com.liskovsoft.smartyoutubetv2.common.utils.SimpleEditDialog;
import com.liskovsoft.smartyoutubetv2.common.utils.Utils;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.ui.modern.common.ModernIcons;
import com.liskovsoft.smartyoutubetv2.tv.ui.modern.common.ModernText;
import com.liskovsoft.smartyoutubetv2.tv.ui.modern.dialogs.ModernDialogActivity;

import java.util.ArrayList;
import java.util.List;

/**
 * Settings page: a card for every category, all of them on one screen.<br/>
 * Opening a category shows its options as a page.
 */
@SuppressLint("ViewConstructor") // created from code with its presenter, never inflated from a layout
public class ModernSettingsView extends FrameLayout implements ModernSection {
    private static final int COLUMNS = 3;
    private final LinearLayout mList;
    private final List<View> mCards = new ArrayList<>();
    private final List<SettingsItem> mItems = new ArrayList<>();
    private final int mOffsetTop;
    private int mLastIndex;

    public ModernSettingsView(Context context, CharSequence title) {
        super(context);
        LayoutInflater.from(context).inflate(R.layout.modern_settings_page, this, true);

        // Content starts below the top bar: compensate the browse content offset
        mOffsetTop = getResources().getDimensionPixelSize(R.dimen.modern_first_shelf_y);
        setTranslationY(-mOffsetTop);

        ((TextView) findViewById(R.id.modern_settings_title)).setText(ModernText.sentenceCase(title));
        mList = findViewById(R.id.modern_settings_list);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // Reach the bottom of the screen despite the translation
        int height = MeasureSpec.getSize(heightMeasureSpec) + mOffsetTop;
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
    }

    public void update(SettingsGroup group) {
        if (group == null || group.getItems() == null) {
            return;
        }

        boolean hadFocus = mList.hasFocus();
        mItems.clear();
        mItems.addAll(group.getItems());
        createCards();

        if (hadFocus) {
            focusContent();
        }
    }

    private void createCards() {
        mList.removeAllViews();
        mCards.clear();
        int gap = getResources().getDimensionPixelSize(R.dimen.modern_settings_card_gap);
        LinearLayout row = null;

        for (int i = 0; i < mItems.size(); i++) {
            if (i % COLUMNS == 0) {
                row = new LinearLayout(getContext());
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
                params.topMargin = i > 0 ? gap : 0;
                mList.addView(row, params);
            } else {
                addSpace(row, gap, 0);
            }

            View card = createCard(row, mItems.get(i), i);
            mCards.add(card);
            row.addView(card);
        }

        // Cards of an incomplete last row are as wide as the others
        for (int i = mItems.size(); row != null && i % COLUMNS != 0; i++) {
            addSpace(row, gap, 0);
            addSpace(row, 0, 1);
        }
    }

    private static void addSpace(LinearLayout row, int width, int weight) {
        row.addView(new Space(row.getContext()), new LinearLayout.LayoutParams(width, 1, weight));
    }

    private View createCard(ViewGroup parent, SettingsItem item, int index) {
        View card = LayoutInflater.from(getContext()).inflate(R.layout.modern_settings_card, parent, false);
        ((TextView) card.findViewById(R.id.modern_settings_card_title)).setText(ModernText.sentenceCase(item.title));

        TextView description = card.findViewById(R.id.modern_settings_card_description);
        description.setText(item.description);
        description.setVisibility(item.description != null ? View.VISIBLE : View.GONE);

        int iconResId = ModernIcons.forSettings(item.imageResId);
        ImageView icon = card.findViewById(R.id.modern_settings_card_icon);
        ImageViewCompat.setImageTintList(icon, ContextCompat.getColorStateList(getContext(), R.color.modern_pill_text));
        icon.setImageResource(iconResId);
        card.findViewById(R.id.modern_settings_card_circle).setVisibility(iconResId > 0 ? View.VISIBLE : View.GONE);

        card.setOnClickListener(v -> {
            if (item.onClick != null) {
                openWithPassword(item);
            }
        });
        card.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                mLastIndex = index;
            }
        });
        return card;
    }

    /**
     * Same protection as the classic settings: the settings password is asked before every category.
     */
    private void openWithPassword(SettingsItem item) {
        String password = GeneralData.instance(getContext()).getSettingsPassword();

        if (password == null) {
            open(item);
            return;
        }

        SimpleEditDialog.showPassword(
                getContext(),
                getContext().getString(R.string.enter_settings_password),
                null,
                newValue -> {
                    if (Utils.passwordMatch(password, newValue)) {
                        open(item);
                        return true;
                    }
                    return false;
                });
    }

    private static void open(SettingsItem item) {
        // Categories open as pages, like the reference
        ModernDialogActivity.requestPage();
        item.onClick.run();
    }

    private int clampIndex(int index) {
        return Math.max(0, Math.min(index, mCards.size() - 1));
    }

    @Override
    public View getView() {
        return this;
    }

    @Override
    public void update(VideoGroup group) {
        // NOP
    }

    @Override
    public void clear() {
        mItems.clear();
        mCards.clear();
        mList.removeAllViews();
    }

    @Override
    public boolean isEmpty() {
        return mItems.isEmpty();
    }

    @Override
    public int getPosition() {
        return mLastIndex;
    }

    @Override
    public void setPosition(int index) {
        mLastIndex = index;
        if (index >= 0 && index < mCards.size()) {
            mCards.get(index).requestFocus();
        }
    }

    @Override
    public void selectItem(Video item) {
        // NOP
    }

    @Override
    public boolean focusContent() {
        // Back to the last opened category, like the reference
        return !mCards.isEmpty() && mCards.get(clampIndex(mLastIndex)).requestFocus();
    }
}
