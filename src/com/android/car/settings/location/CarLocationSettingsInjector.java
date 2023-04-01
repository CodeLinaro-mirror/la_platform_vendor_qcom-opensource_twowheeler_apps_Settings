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

import android.content.Context;

import androidx.preference.Preference;

import org.codelinaro.bike.ui.preference.CarUiPreference;
import com.android.settingslib.location.InjectedSetting;
import com.android.settingslib.location.SettingsInjector;

/**
 * Car-specific class to use CarUiPreferences for preferences loaded from {@link SettingsInjector}.
 */
public class CarLocationSettingsInjector extends SettingsInjector {
    public CarLocationSettingsInjector(Context context) {
        super(context);
    }

    @Override
    protected Preference createPreference(Context prefContext, InjectedSetting setting) {
        return new CarUiPreference(prefContext);
    }
}
