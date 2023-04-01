/*
 * Copyright (C) 2021 The Android Open Source Project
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

package com.android.car.settings.location;

import codelinaro.bike.drivingstate.BikeUxRestrictions;
import android.content.Context;

import com.android.car.settings.common.FragmentController;
import com.android.car.settings.common.PreferenceController;
import org.codelinaro.bike.ui.preference.CarUiTwoActionTextPreference;

/**
 * The preference on Driver assistance page for enabling or disabling ADAS GNSS bypass.
 */
public class AdasLocationSwitchSubMenuPreferenceController extends
        PreferenceController<CarUiTwoActionTextPreference> {

    public AdasLocationSwitchSubMenuPreferenceController(Context context,
            String preferenceKey,
            FragmentController fragmentController,
            BikeUxRestrictions uxRestrictions) {
        super(context, preferenceKey, fragmentController, uxRestrictions);
    }

    @Override
    protected Class<CarUiTwoActionTextPreference> getPreferenceType() {
        return CarUiTwoActionTextPreference.class;
    }

    @Override
    protected void onCreateInternal() {
        getPreference().setOnSecondaryActionClickListener(() -> {
            getFragmentController().goBack();
        });
    }
}
