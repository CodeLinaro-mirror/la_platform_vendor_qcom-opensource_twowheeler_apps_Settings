/*
 * Copyright (C) 2017 The Android Open Source Project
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
package com.android.car.settings.wifi.details;

import codelinaro.bike.drivingstate.BikeUxRestrictions;
import android.content.Context;
import android.net.wifi.WifiInfo;
import android.text.TextUtils;

import com.android.car.settings.R;
import com.android.car.settings.common.FragmentController;

/**
 * Shows info about Wifi MAC address.
 */
public class WifiMacAddressPreferenceController extends
        WifiDetailsBasePreferenceController<WifiDetailsPreference> {

    public WifiMacAddressPreferenceController(Context context, String preferenceKey,
            FragmentController fragmentController, BikeUxRestrictions uxRestrictions) {
        super(context, preferenceKey, fragmentController, uxRestrictions);
    }

    @Override
    protected Class<WifiDetailsPreference> getPreferenceType() {
        return WifiDetailsPreference.class;
    }

    @Override
    protected void updateState(WifiDetailsPreference preference) {
        String macAddress = getWifiEntry().getMacAddress();
        if (TextUtils.isEmpty(macAddress)) {
            preference.setVisible(false);
            return;
        }

        preference.setVisible(true);

        if (macAddress.equals(WifiInfo.DEFAULT_MAC_ADDRESS)) {
            preference.setDetailText(getContext().getString(R.string.device_info_not_available));
        } else {
            preference.setDetailText(macAddress);
        }
    }
}
