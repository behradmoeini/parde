package com.liskovsoft.smartyoutubetv2.tv.ui.dialogs.other;

import android.content.Context;
import android.view.View;
import android.widget.TextView;

import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.OptionCategory;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.ui.modern.common.ModernNotes;

/**
 * Text to read inside a dialog: the focus passes over it.
 */
public class NotesPreference extends Preference {
    private final OptionCategory mCategory;

    public NotesPreference(Context context, OptionCategory category) {
        super(context);
        mCategory = category;
        setLayoutResource(R.layout.modern_notes);
        setPersistent(false);
        setSelectable(false);
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);

        TextView title = (TextView) holder.findViewById(R.id.modern_notes_title);
        title.setText(mCategory.title);
        title.setVisibility(mCategory.title != null ? View.VISIBLE : View.GONE);
        ((TextView) holder.findViewById(R.id.modern_notes_text)).setText(ModernNotes.format(getContext(), mCategory.options));
    }
}
