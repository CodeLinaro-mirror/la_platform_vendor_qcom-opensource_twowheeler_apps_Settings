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
package com.android.car.settings.common;

import android.app.Activity;
import codelinaro.bike.Bike;
import codelinaro.bike.drivingstate.BikeUxRestrictions;
import codelinaro.bike.drivingstate.BikeUxRestrictionsManager;
import android.content.Context;

import androidx.annotation.Nullable;

/**
 * Class that helps registering {@link BikeUxRestrictionsManager.OnUxRestrictionsChangedListener} and
 * managing car connection.
 */
public class CarUxRestrictionsHelper {
    private static final Logger LOG = new Logger(CarUxRestrictionsHelper.class);

    // mCar is created in the constructor, but can be null if connection to the car is not
    // successful.
    @Nullable private final Bike mCar;
    @Nullable private BikeUxRestrictionsManager mCarUxRestrictionsManager;

    private final BikeUxRestrictionsManager.OnUxRestrictionsChangedListener mListener;

    public CarUxRestrictionsHelper(Context context,
            BikeUxRestrictionsManager.OnUxRestrictionsChangedListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Listener cannot be null.");
        }
        mListener = listener;
        mCar = Bike.createBike(context);
        mCarUxRestrictionsManager = (BikeUxRestrictionsManager)
                mCar.getCarManager(Bike.CAR_UX_RESTRICTION_SERVICE);
        if (mCarUxRestrictionsManager != null) {
            mCarUxRestrictionsManager.registerListener(mListener);
            mListener.onUxRestrictionsChanged(
                    mCarUxRestrictionsManager.getCurrentCarUxRestrictions());
        }
    }

    /**
     * Stops monitoring any changes in {@link BikeUxRestrictions}.
     *
     * <p>This method should be called from {@code Activity}'s {@link Activity#onDestroy()}, or at
     * the time of this adapter being discarded.
     */
    public void destroy() {
        try {
            if (mCar != null && mCar.isConnected()) {
                mCar.disconnect();
            }
        } catch (IllegalStateException e) {
            // Do nothing.
            LOG.w("destroy(); cannot disconnect from Car");
        }
        if (mCarUxRestrictionsManager != null) {
            mCarUxRestrictionsManager.unregisterListener();
            mCarUxRestrictionsManager = null;
        }
    }

    /**
     * Checks if UX_RESTRICTIONS_NO_SETUP is set or not.
     */
    public static boolean isNoSetup(BikeUxRestrictions carUxRestrictions) {
        return (carUxRestrictions.getActiveRestrictions()
                & BikeUxRestrictions.UX_RESTRICTIONS_NO_SETUP)
                == BikeUxRestrictions.UX_RESTRICTIONS_NO_SETUP;
    }
}
