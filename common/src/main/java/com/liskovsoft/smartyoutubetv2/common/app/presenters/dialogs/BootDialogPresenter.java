package com.liskovsoft.smartyoutubetv2.common.app.presenters.dialogs;

import android.annotation.SuppressLint;
import android.content.Context;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.base.BasePresenter;
import com.liskovsoft.smartyoutubetv2.common.utils.Utils;

/**
 * Shows boot dialogs one by one.
 */
public class BootDialogPresenter extends BasePresenter<Void> {
    private static final long RETRY_DELAY_MS = 5_000;
    private final Runnable mStartLater = this::start;
    @SuppressLint("StaticFieldLeak")
    private static BootDialogPresenter sInstance;

    public BootDialogPresenter(Context context) {
        super(context);
    }

    public static BootDialogPresenter instance(Context context) {
        if (sInstance == null) {
            sInstance = new BootDialogPresenter(context);
        }

        sInstance.setContext(context);

        return sInstance;
    }

    //public void unhold() {
    //    sInstance = null;
    //}

    public void start() {
        if (getContext() == null) {
            return;
        }

        // Don't disturb a video or another app: wait until they are closed
        if (getViewManager().isPlayerInForeground() || !Utils.isAppInForegroundFixed()) {
            Utils.postDelayed(mStartLater, RETRY_DELAY_MS);
            return;
        }

        // One dialog at a time: an update found now is offered on the next start
        if (new WhatsNewPresenter(getContext()).showIfUpdated()) {
            return;
        }

        startUpdatePresenter();
    }

    private void startUpdatePresenter() {
        AppUpdatePresenter updatePresenter = AppUpdatePresenter.instance(getContext());
        //updatePresenter.setOnDone(this::startBridgePresenter);
        updatePresenter.start(false);
        //updatePresenter.unhold();
    }

}
