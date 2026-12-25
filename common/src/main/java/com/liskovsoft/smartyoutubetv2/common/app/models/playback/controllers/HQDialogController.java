package com.liskovsoft.smartyoutubetv2.common.app.models.playback.controllers;

import com.liskovsoft.sharedutils.helpers.MessageHelpers;
import com.liskovsoft.smartyoutubetv2.common.R;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.BasePlayerController;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.OptionCategory;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.OptionItem;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.UiOptionItem;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.AppDialogPresenter;
import com.liskovsoft.smartyoutubetv2.common.exoplayer.selector.FormatItem;
import com.liskovsoft.smartyoutubetv2.common.exoplayer.selector.VideoQualityList;
import com.liskovsoft.smartyoutubetv2.common.prefs.PlayerData;
import com.liskovsoft.smartyoutubetv2.common.utils.AppDialogUtil;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class HQDialogController extends BasePlayerController {
    private static final String TAG = HQDialogController.class.getSimpleName();
    private static final int VIDEO_FORMATS_ID = 132;
    private static final int AUDIO_FORMATS_ID = 133;
    // NOTE: using map, because same item could be changed time to time
    private final Map<Integer, OptionCategory> mCategories = new LinkedHashMap<>();
    private final Set<Runnable> mHideListeners = new HashSet<>();
    private AppDialogPresenter mAppDialogPresenter;

    @Override
    public void onInit() {
        mAppDialogPresenter = AppDialogPresenter.instance(getContext());
    }

    @Override
    public void onViewResumed() {
        //updateBackgroundPlayback();
    }

    @Override
    public void onButtonClicked(int buttonId, int buttonState) {
        if (buttonId == R.id.lb_control_high_quality) {
            onHighQualityClicked();
        }
    }

    private void onHighQualityClicked() {
        fitVideoIntoDialog();

        addQualityCategory();
        addAudioLanguage();
        addVideoZoomCategory();
        addSleepTimerCategory();
        AppDialogUtil.appendAdvancedButton(getContext(), mAppDialogPresenter, this::addAdvancedCategories);

        mAppDialogPresenter.showDialog(getContext().getString(R.string.playback_settings), this::onDialogHide);
    }

    private void addAdvancedCategories() {
        addFormatCategories();
        addPresetsCategory();
        addNetworkEngine();
        addVideoBufferCategory();
        addAudioDelayCategory();
        addVolumeNormalizationCategories();
        addPitchEffectCategory();
        mAppDialogPresenter.appendCategory(AppDialogUtil.createSleepTimerCloseAppCategory(getContext()));

        for (OptionCategory category : mCategories.values()) {
            mAppDialogPresenter.appendCategory(category);
        }
    }

    /**
     * One plain row per picture size. All the formats are in the advanced options.
     */
    private void addQualityCategory() {
        if (getPlayer() == null) {
            return;
        }

        List<OptionItem> options = new ArrayList<>();

        for (FormatItem format : VideoQualityList.simplify(getPlayer().getVideoFormats())) {
            options.add(UiOptionItem.from(format, VideoQualityList.getTitle(format), this::selectFormatOption));
        }

        if (!options.isEmpty()) {
            mAppDialogPresenter.appendRadioCategory(getContext().getString(R.string.video_quality), options);
        }
    }

    private void addFormatCategories() {
        if (getPlayer() == null) {
            return;
        }

        List<FormatItem> videoFormats = getPlayer().getVideoFormats();
        String videoFormatsTitle = getContext().getString(R.string.title_video_formats);

        List<FormatItem> audioFormats = getPlayer().getAudioFormats();
        String audioFormatsTitle = getContext().getString(R.string.title_audio_formats);

        mAppDialogPresenter.appendCategory(OptionCategory.from(
                VIDEO_FORMATS_ID,
                OptionCategory.TYPE_RADIO_LIST,
                videoFormatsTitle,
                UiOptionItem.from(videoFormats, this::selectFormatOption, getContext().getString(R.string.option_disabled))));
        mAppDialogPresenter.appendCategory(OptionCategory.from(
                AUDIO_FORMATS_ID,
                OptionCategory.TYPE_RADIO_LIST,
                audioFormatsTitle,
                UiOptionItem.from(audioFormats, this::selectFormatOption, getContext().getString(R.string.option_disabled))));
    }

    private void selectFormatOption(OptionItem option) {
        if (getPlayer() == null) {
            return;
        }

        FormatItem formatItem = UiOptionItem.toFormat(option);
        getPlayer().setFormat(formatItem);
        persistFormat(formatItem);

        if (getPlayerData().getFormat(formatItem.getType()).isPreset()) {
            // Preset currently active. Show warning about format reset.
            MessageHelpers.showMessage(getContext(), R.string.video_preset_enabled);
        }

        if (!getPlayer().containsMedia()) {
            getPlayer().reloadPlayback();
        }

        // Make result easily be spotted by the user
        if (formatItem.getType() == FormatItem.TYPE_VIDEO) {
            getPlayer().showOverlay(false);
        }
    }

    private void persistFormat(FormatItem formatItem) {
        if (formatItem.getType() == FormatItem.TYPE_VIDEO) {
            if (!getPlayerData().getFormat(FormatItem.TYPE_VIDEO).isPreset()) {
                getPlayerData().setFormat(formatItem);
            } else {
                getPlayerData().setTempVideoFormat(formatItem);
            }
        } else {
            getPlayerData().setFormat(formatItem);
        }
    }

    private void addVideoBufferCategory() {
        if (getPlayer() == null) {
            return;
        }
        mAppDialogPresenter.appendCategory(AppDialogUtil.createVideoBufferCategory(getContext(),
                () -> getPlayer().restartEngine()));
    }

    private void addAudioDelayCategory() {
        if (getPlayer() == null) {
            return;
        }
        mAppDialogPresenter.appendCategory(AppDialogUtil.createAudioDelayCategory(getContext(),
                () -> getPlayer().restartEngine()));
    }

    private void addPitchEffectCategory() {
        mAppDialogPresenter.appendCategory(AppDialogUtil.createPitchEffectCategory(getContext()));
    }

    private void addVolumeNormalizationCategories() {
        if (getPlayer() == null) {
            return;
        }

        mAppDialogPresenter.appendCategory(AppDialogUtil.createVolumeNormalizationModeCategory(
                getContext(),
                () -> getPlayer().restartEngine()));
        mAppDialogPresenter.appendCategory(AppDialogUtil.createVolumeNormalizationIntensityCategory(
                getContext(),
                () -> getPlayer().refreshVolumeNormalization()));

        if (getPlayerData().getVolumeNormalizationMode() == PlayerData.VOLUME_NORMALIZATION_SELECTED_CHANNELS) {
            OptionCategory channelCategory = AppDialogUtil.createVolumeNormalizationChannelCategory(
                    getContext(),
                    getVideo(),
                    () -> getPlayer().refreshVolumeNormalization());
            if (channelCategory != null) {
                mAppDialogPresenter.appendCategory(channelCategory);
            }
        }
    }

    private void addSleepTimerCategory() {
        mAppDialogPresenter.appendCategory(AppDialogUtil.createSleepTimerCategory(getContext()));
    }

    private void addAudioLanguage() {
        if (getPlayer() == null) {
            return;
        }
        mAppDialogPresenter.appendCategory(AppDialogUtil.createAudioLanguageCategory(getContext(),
                () -> getPlayer().restartEngine()));
    }

    private void addNetworkEngine() {
        if (getPlayer() == null) {
            return;
        }
        mAppDialogPresenter.appendCategory(AppDialogUtil.createNetworkEngineCategory(getContext(),
                () -> getPlayer().restartEngine()));
    }

    private void onDialogHide() {
        //updateBackgroundPlayback();

        for (Runnable listener : mHideListeners) {
            listener.run();
        }

        mHideListeners.clear();
        mCategories.clear();
    }

    //private void updateBackgroundPlayback() {
    //    ViewManager.instance(getContext()).blockTop(null);
    //
    //    if (getPlayer() != null) {
    //        getPlayer().setBackgroundMode(getPlayerData().getBackgroundMode());
    //    }
    //}

    //private void addBackgroundPlaybackCategory() {
    //    OptionCategory category =
    //            AppDialogUtil.createBackgroundPlaybackCategory(getContext(), getPlayerData(), GeneralData.instance(getContext()), this::updateBackgroundPlayback);
    //
    //    mAppDialogPresenter.appendCategory(category);
    //}

    private void addPresetsCategory() {
        // Per channel presets (same as the speed list)
        if (getPlayerData().isFormatPerChannelEnabled() && getPlayer() != null
                && getPlayer().getVideo() != null && getPlayer().getVideo().channelId != null) {
            addPresetsPerChannelCategory();
            return;
        }

        mAppDialogPresenter.appendCategory(AppDialogUtil.createVideoPresetsCategory(
                getContext(), () -> {
                    if (getPlayer() == null) {
                        return;
                    }

                    FormatItem format = getPlayerData().getFormat(FormatItem.TYPE_VIDEO);
                    getPlayer().setFormat(format);

                    if (!getPlayer().containsMedia()) {
                        getPlayer().reloadPlayback();
                    }

                    // Make result easily be spotted by the user
                    getPlayer().showOverlay(false);
                }
        ));
    }

    private void addPresetsPerChannelCategory() {
        mAppDialogPresenter.appendCategory(AppDialogUtil.createVideoPresetsPerChannelCategory(
                getContext(), getPlayer().getVideo().channelId, () -> {
                    if (getPlayer() == null || getPlayer().getVideo() == null) {
                        return;
                    }

                    FormatItem format = getPlayerData().getFormatPerChannel(getPlayer().getVideo().channelId);

                    if (format == null) {
                        format = getPlayerData().getFormat(FormatItem.TYPE_VIDEO);
                    }

                    getPlayer().setFormat(format);

                    if (!getPlayer().containsMedia()) {
                        getPlayer().reloadPlayback();
                    }

                    // Make result easily be spotted by the user
                    getPlayer().showOverlay(false);
                }
        ));
    }

    private void addVideoZoomCategory() {
        if (getPlayer() == null) {
            return;
        }

        mAppDialogPresenter.appendCategory(AppDialogUtil.createVideoZoomCategory(
                getContext(), () -> {
                    getPlayer().setResizeMode(getPlayerData().getResizeMode());
                    getPlayer().setZoomPercents(getPlayerData().getZoomPercents());

                    // Make result easily be spotted by the user
                    getPlayer().showOverlay(false);
                }));
    }

    public void removeCategory(int id) {
        mCategories.remove(id);
    }

    public void addCategory(OptionCategory category) {
        mCategories.put(category.id, category);
    }

    public void addOnDialogHide(Runnable listener) {
        mHideListeners.add(listener);
    }

    public void removeOnDialogHide(Runnable listener) {
        mHideListeners.remove(listener);
    }
}
