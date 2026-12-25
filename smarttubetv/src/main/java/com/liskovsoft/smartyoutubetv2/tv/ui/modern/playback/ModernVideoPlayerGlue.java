package com.liskovsoft.smartyoutubetv2.tv.ui.modern.playback;

import android.content.Context;
import android.text.TextUtils;

import androidx.core.content.ContextCompat;
import androidx.leanback.media.PlayerAdapter;
import androidx.leanback.widget.Action;
import androidx.leanback.widget.ArrayObjectAdapter;
import androidx.leanback.widget.ItemAlignmentFacet;
import androidx.leanback.widget.PlaybackRowPresenter;

import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.UiOptionItem;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.controllers.PlayerUIController;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.AppDialogPresenter;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.PlaybackPresenter;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.playerglue.tooltips.ControlButtonPresenterSelector;
import com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.playerglue.tweaks.PlaybackTransportRowPresenter;
import com.liskovsoft.smartyoutubetv2.tv.ui.playback.other.VideoPlayerGlue;

import java.util.ArrayList;
import java.util.List;

/**
 * Player glue of the modern interface: single controls row with modern layouts.<br/>
 * Only previous, play/pause and next stay in the center. Every other enabled action
 * is moved to the side groups so all SmartTube actions remain available.
 */
public class ModernVideoPlayerGlue extends VideoPlayerGlue {
    // No initializer: filled while the base constructor creates the controls row
    private List<Action> mMovedActions;
    /** Enabled but rarely used actions, see {@link #showMore()} */
    private List<Action> mMoreActions;
    private Action mPendingAction;

    public ModernVideoPlayerGlue(Context context, PlayerAdapter playerAdapter, OnActionClickedListener actionListener) {
        super(context, playerAdapter, actionListener);
    }

    @Override
    protected ControlButtonPresenterSelector onCreateControlButtonPresenterSelector() {
        return new ModernControlButtonPresenterSelector(false);
    }

    @Override
    protected PlaybackRowPresenter onCreateRowPresenter() {
        PlaybackRowPresenter presenter = super.onCreateRowPresenter();

        if (presenter instanceof PlaybackTransportRowPresenter) {
            PlaybackTransportRowPresenter rowPresenter = (PlaybackTransportRowPresenter) presenter;
            rowPresenter.setLayouts(R.layout.modern_playback_transport_row, R.layout.modern_control_bar);
            // The base fragment aligns the controls row by its bottom edge. The modern overlay starts at the top:
            // the rows are aligned at the suggestions position, so this row's alignment point is that far from its top.
            ItemAlignmentFacet facet = new ItemAlignmentFacet();
            ItemAlignmentFacet.ItemAlignmentDef def = new ItemAlignmentFacet.ItemAlignmentDef();
            def.setItemAlignmentOffset(getContext().getResources().getDimensionPixelSize(R.dimen.modern_player_suggestions_top));
            def.setItemAlignmentOffsetPercent(0);
            facet.setAlignmentDefs(new ItemAlignmentFacet.ItemAlignmentDef[] {def});
            rowPresenter.setFacet(ItemAlignmentFacet.class, facet);
            rowPresenter.setProgressColor(ContextCompat.getColor(getContext(), R.color.modern_text_primary));
            rowPresenter.setSecondaryProgressColor(ContextCompat.getColor(getContext(), R.color.modern_white_30));
            // Every enabled player button is in the single row (the center keeps only the transport buttons)
            rowPresenter.setMaxSecondaryControls(Integer.MAX_VALUE);
        }

        return presenter;
    }

    /**
     * Click an action of the controls row by id (used by the shorts panel).
     * @return false if the action isn't in the row (disabled in the player buttons settings)
     */
    public boolean performAction(int actionId) {
        Action action = findAction(actionId);

        if (action == null) {
            return false;
        }

        onActionClicked(action);
        return true;
    }

    public boolean isActionActive(int actionId) {
        Action action = findAction(actionId);
        return action != null && ModernControlButtonPresenterSelector.isActive(action);
    }

    private Action findAction(int actionId) {
        if (getControlsRow() == null) {
            return null;
        }

        for (Object adapter : new Object[] {getControlsRow().getPrimaryActionsAdapter(), getControlsRow().getSecondaryActionsAdapter()}) {
            if (adapter instanceof ArrayObjectAdapter) {
                ArrayObjectAdapter actions = (ArrayObjectAdapter) adapter;
                for (int i = 0; i < actions.size(); i++) {
                    Action action = (Action) actions.get(i);
                    if (action.getId() == actionId) {
                        return action;
                    }
                }
            }
        }

        if (mMoreActions != null) {
            for (Action action : mMoreActions) {
                if (action.getId() == actionId) {
                    return action;
                }
            }
        }

        return null;
    }

    @Override
    public void onActionClicked(Action action) {
        if (action.getId() == R.id.modern_action_more) {
            showMore();
            return;
        }

        super.onActionClicked(action);
    }

    private void showMore() {
        AppDialogPresenter dialog = AppDialogPresenter.instance(getContext());
        PlayerUIController controller = PlaybackPresenter.instance(getContext()).getController(PlayerUIController.class);

        if (controller != null) {
            controller.fitVideoIntoDialog();
        }

        for (Action action : mMoreActions) {
            CharSequence label = !TextUtils.isEmpty(action.getLabel1()) ? action.getLabel1() : action.getLabel2();

            if (action.getId() == R.id.action_repeat) { // its label is the current mode
                label = getContext().getString(R.string.action_repeat_mode);
            }

            dialog.appendSingleButton(UiOptionItem.from(label, item -> {
                int id = (int) action.getId();

                if (id == R.id.action_repeat) {
                    onActionLongClicked(action); // the list of the modes instead of switching blindly
                } else if (id == R.id.action_seek_interval || id == R.id.action_video_zoom
                        || id == R.id.action_share || id == R.id.action_playback_queue) {
                    onActionClicked(action); // opens its own list, Back returns here
                } else {
                    // The rest works on the player itself, e.g. picture in picture needs it in front
                    mPendingAction = action;
                    dialog.closeDialog();
                }
            }));
        }

        dialog.showDialog(getContext().getString(R.string.player_more));
    }

    /**
     * The player is in front again: do what was chosen in the "More" list.
     */
    public void runPendingAction() {
        Action action = mPendingAction;
        mPendingAction = null;

        if (action != null) {
            onActionClicked(action);
        }
    }

    @Override
    protected void onCreatePrimaryActions(ArrayObjectAdapter adapter) {
        super.onCreatePrimaryActions(adapter);

        if (mMovedActions == null) {
            mMovedActions = new ArrayList<>();
        }

        for (int i = adapter.size() - 1; i >= 0; i--) {
            Action action = (Action) adapter.get(i);
            if (!ModernControlButtonPresenterSelector.isTransport(action)) {
                adapter.removeItems(i, 1);
                mMovedActions.add(0, action);
            }
        }
    }

    @Override
    protected void onCreateSecondaryActions(ArrayObjectAdapter adapter) {
        super.onCreateSecondaryActions(adapter);

        if (mMovedActions != null) {
            adapter.addAll(adapter.size(), mMovedActions);
            mMovedActions.clear();
        }

        mMoreActions = new ArrayList<>();

        for (int i = adapter.size() - 1; i >= 0; i--) {
            Action action = (Action) adapter.get(i);
            if (!ModernActionStyle.isOnScreen((int) action.getId())) {
                adapter.removeItems(i, 1);
                // The technical ones at the end of the list
                boolean technical = action.getId() == R.id.action_video_stats || action.getId() == R.id.action_volume_normalization;
                mMoreActions.add(technical ? mMoreActions.size() : 0, action);
            }
        }

        if (!mMoreActions.isEmpty()) {
            adapter.add(new MoreAction(getContext()));
        }
    }
}
