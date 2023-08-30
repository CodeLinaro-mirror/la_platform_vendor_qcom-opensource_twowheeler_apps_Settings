/*
 * Copyright (C) 2018 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
/*
 * Changes from Qualcomm Innovation Center are provided under the following license:
 *
 * Copyright (c) 2023 Qualcomm Innovation Center, Inc. All rights reserved.
 * SPDX-License-Identifier: BSD-3-Clause-Clear
*/

package com.android.car.settings.sound;

import static android.os.UserManager.DISALLOW_ADJUST_VOLUME;

import static com.android.car.settings.enterprise.EnterpriseUtils.hasUserRestrictionByDpm;
import static com.android.car.settings.enterprise.EnterpriseUtils.hasUserRestrictionByUm;
import static com.android.car.settings.sound.VolumeItemParser.VolumeItem;

import codelinaro.bike.Bike;
import codelinaro.bike.drivingstate.BikeUxRestrictions;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.media.AudioAttributes;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.SparseArray;
import android.util.SparseIntArray;
import android.widget.Toast;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;
import androidx.annotation.VisibleForTesting;
import androidx.annotation.XmlRes;
import androidx.preference.PreferenceGroup;

import com.android.car.settings.R;
import com.android.car.settings.common.FragmentController;
import com.android.car.settings.common.PreferenceController;
import com.android.car.settings.common.SeekBarPreference;

import java.util.ArrayList;
import java.util.List;

public class VolumeSettingsPreferenceController extends PreferenceController<PreferenceGroup> {
    // NOTE: Updated functional changes from AOSP Settings to adapt for Bike.
    private static final String TAG = VolumeSettingsPreferenceController.class.getSimpleName();
    private static final String VOLUME_STREAM_KEY = "volume_stream_key";
    private static final int INVALID_STREAM_TYPE = -1;

    private final Handler mUiHandler;
    private final SparseIntArray mUsageToStreamMap = new SparseIntArray();
    private final List<VolumeSeekBarPreference> mVolumePreferences = new ArrayList<>();
    private final SparseArray<VolumeItem> mVolumeItems;

    private AudioManager mAudioManager;
    private Context mContext;
    private VolumeStateChangeListener mVolumeStateChangeListener;
    private final VolumeSettingsRingtoneManager mRingtoneManager;

    public VolumeSettingsPreferenceController(Context context, String preferenceKey,
            FragmentController fragmentController,BikeUxRestrictions uxRestrictions) {
        this(context, preferenceKey, fragmentController, uxRestrictions,
                new VolumeSettingsRingtoneManager(context));
    }

    @VisibleForTesting
    public VolumeSettingsPreferenceController(Context context, String preferenceKey,
            FragmentController fragmentController, BikeUxRestrictions uxRestrictions,
            VolumeSettingsRingtoneManager ringtoneManager) {
        super(context, preferenceKey, fragmentController, uxRestrictions);

        mAudioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        mContext = context;
        mUiHandler = new Handler(Looper.getMainLooper());
        mVolumeItems = VolumeItemParser.loadAudioUsageItems(context, carVolumeItemsXml());
        mRingtoneManager = ringtoneManager;
        initializeUsageToStreamMap();

        if (mAudioManager != null) {
            cleanUpVolumePreferences();
            for (int i = 0; i < mVolumeItems.size(); i++) {
                int key = mVolumeItems.keyAt(i);
                VolumeItem volumeItem = mVolumeItems.get(key);
                int stream = mUsageToStreamMap.get(volumeItem.getUsage(), INVALID_STREAM_TYPE);
                // select only if stream is present for the usage
                if (stream < 0) continue;
                VolumeSeekBarPreference volumePreference = createVolumeSeekBarPreference(
                        stream, volumeItem.getIcon(),
                        volumeItem.getMuteIcon(), volumeItem.getTitle());
                mVolumePreferences.add(volumePreference);
            }
        }
        // Initialize volume state change receivers.
        initVolumeStateChangeReceivers();
    }

    private void cleanUpVolumePreferences() {
        mRingtoneManager.stopCurrentRingtone();
        mVolumePreferences.clear();
    }

    private void initializeUsageToStreamMap() {
        // Creating a mapping for usage to streams here.
        mUsageToStreamMap.put(AudioAttributes.USAGE_MEDIA, AudioManager.STREAM_MUSIC);
        mUsageToStreamMap.put(AudioAttributes.USAGE_NOTIFICATION, AudioManager.STREAM_NOTIFICATION);
        mUsageToStreamMap.put(AudioAttributes.USAGE_VOICE_COMMUNICATION,
                AudioManager.STREAM_VOICE_CALL);
    }

    private void initVolumeStateChangeReceivers() {
        final IntentFilter filter = new IntentFilter();
        filter.addAction(AudioManager.VOLUME_CHANGED_ACTION);
        filter.addAction(AudioManager.STREAM_MUTE_CHANGED_ACTION);
        mVolumeStateChangeListener = new VolumeStateChangeListener();
        mContext.registerReceiver(mVolumeStateChangeListener, filter);
    }

    @Override
    protected Class<PreferenceGroup> getPreferenceType() {
        return PreferenceGroup.class;
    }

    @Override
    protected void onDestroyInternal() {
        unregisterReceiver();
    }

    private void unregisterReceiver() {
        if (mVolumeStateChangeListener != null) {
            mContext.unregisterReceiver(mVolumeStateChangeListener);
            mVolumeStateChangeListener = null;
        }
    }

    @Override
    protected void updateState(PreferenceGroup preferenceGroup) {
        for (SeekBarPreference preference : mVolumePreferences) {
            preferenceGroup.addPreference(preference);
        }
    }

    @Override
    public int getAvailabilityStatus() {
        if (hasUserRestrictionByUm(getContext(), DISALLOW_ADJUST_VOLUME)
                || hasUserRestrictionByDpm(getContext(), DISALLOW_ADJUST_VOLUME)) {
            return AVAILABLE_FOR_VIEWING;
        }
        return AVAILABLE;
    }

    /**
     * The resource which lists the volume resources.
     */
    @XmlRes
    @VisibleForTesting
    int carVolumeItemsXml() {
        return R.xml.car_volume_items;
    }

    private VolumeSeekBarPreference createVolumeSeekBarPreference(
            int stream, @DrawableRes int primaryIconResId,
            @DrawableRes int secondaryIconResId, @StringRes int titleId) {
        VolumeSeekBarPreference preference = new VolumeSeekBarPreference(getContext());
        preference.setTitle(getContext().getString(titleId));
        preference.setUnMutedIcon(getContext().getDrawable(primaryIconResId));
        preference.getUnMutedIcon().setTintList(
                getContext().getColorStateList(R.color.icon_color_default));
        preference.setMutedIcon(getContext().getDrawable(secondaryIconResId));
        preference.getMutedIcon().setTintList(
                getContext().getColorStateList(R.color.icon_color_default));

        preference.setValue(mAudioManager.getStreamVolume(stream));
        preference.setMin(mAudioManager.getStreamMinVolumeInt(stream));
        preference.setMax(mAudioManager.getStreamMaxVolume(stream));
        preference.setIsMuted(mAudioManager.isStreamMute(stream));

        preference.setContinuousUpdate(true);
        preference.setShowSeekBarValue(false);
        Bundle bundle = preference.getExtras();
        bundle.putInt(VOLUME_STREAM_KEY, stream);
        preference.setOnPreferenceChangeListener((pref, newValue) -> {
            int prefStream = pref.getExtras().getInt(VOLUME_STREAM_KEY);
            int newVolume = (Integer) newValue;
            int currentVolume = mAudioManager.getStreamVolume(stream);
            if (newVolume != currentVolume) {
                mAudioManager.setStreamVolume(prefStream, newVolume, /* flags= */ 0);
            }
            mRingtoneManager.playAudioFeedback(prefStream);
            return true;
        });
        return preference;
    }

    private class VolumeStateChangeListener extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            final String action = intent.getAction();
            if (action.equals(AudioManager.VOLUME_CHANGED_ACTION)
                    || action.equals(AudioManager.STREAM_MUTE_CHANGED_ACTION)) {
                final int stream =
                  intent.getIntExtra(AudioManager.EXTRA_VOLUME_STREAM_TYPE, INVALID_STREAM_TYPE);
                updateVolumeAndMute(stream);
            }
        }
    }

    /**
     * Handles the volume levels and mute/unmute cases of the stream passed.
     */
    private void updateVolumeAndMute(int stream) {
        if (stream == INVALID_STREAM_TYPE) return;

        if (mAudioManager != null) {
            boolean isMuted = mAudioManager.isStreamMute(stream);
            int value = mAudioManager.getStreamVolume(stream);

            for (VolumeSeekBarPreference volumePreference : mVolumePreferences) {
                Bundle extras = volumePreference.getExtras();
                if (extras.getInt(VOLUME_STREAM_KEY) == stream) {
                    if (volumePreference.isMuted() != isMuted
                            || value != volumePreference.getValue()) {
                        mUiHandler.post(() -> {
                            volumePreference.setIsMuted(isMuted);
                            volumePreference.setValue(value);
                        });
                    }
                    break;
                }
            }
        }
    }
}
