package com.liskovsoft.smartyoutubetv2.common.app.presenters.dialogs;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager.NameNotFoundException;

import com.liskovsoft.sharedutils.mylogger.Log;
import com.liskovsoft.smartyoutubetv2.common.R;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.OptionItem;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.UiOptionItem;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.AppDialogPresenter;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.base.BasePresenter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Says once, on the first start after an update, what the update brought (assets/whats-new.txt).
 * A fresh install shows nothing.
 */
public class WhatsNewPresenter extends BasePresenter<Void> {
    private static final String TAG = WhatsNewPresenter.class.getSimpleName();
    // Own file: it has to stay out of the backups, or a restored one would hide or repeat the list
    private static final String PREFS_NAME = "whats_new";
    private static final String KEY_VERSION = "version_code";
    private static final String NOTES_FILE = "whats-new.txt";

    public WhatsNewPresenter(Context context) {
        super(context);
    }

    /**
     * @return true when the dialog is shown
     */
    public boolean showIfUpdated() {
        if (getContext() == null) {
            return false;
        }

        SharedPreferences prefs = getContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int previous = prefs.getInt(KEY_VERSION, -1);
        int current = getVersionCode();

        if (previous == current) {
            return false;
        }

        prefs.edit().putInt(KEY_VERSION, current).apply();

        if (previous == -1) {
            return false;
        }

        List<OptionItem> notes = new ArrayList<>();

        for (String line : loadNotes(getContext())) {
            notes.add(UiOptionItem.from(line));
        }

        if (notes.isEmpty()) {
            return false;
        }

        AppDialogPresenter dialog = AppDialogPresenter.instance(getContext());
        dialog.appendStringsCategory(getContext().getString(R.string.update_changelog), notes);
        dialog.showDialog(getContext().getString(R.string.update_changelog));

        return true;
    }

    /**
     * Blank lines and those starting with # aren't shown. .github/scripts/notes.sh reads the file the same way.
     */
    public static List<String> loadNotes(Context context) {
        List<String> result = new ArrayList<>();

        try (InputStream stream = context.getAssets().open(NOTES_FILE);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream, "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    result.add(line);
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "No notes: %s", e.getMessage());
        }

        return result;
    }

    private int getVersionCode() {
        try {
            return getContext().getPackageManager().getPackageInfo(getContext().getPackageName(), 0).versionCode;
        } catch (NameNotFoundException e) {
            return -1;
        }
    }
}
