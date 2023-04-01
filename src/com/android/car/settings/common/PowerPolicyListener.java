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

package com.android.car.settings.common;

import codelinaro.bike.Bike;
import codelinaro.bike.hardware.power.BikePowerManager;
import codelinaro.bike.hardware.power.BikePowerPolicy;
import codelinaro.bike.hardware.power.BikePowerPolicyFilter;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.concurrent.Executor;

/**
 * Listens to power policy change and executes the registered handler.
 *
 * <p>{@link android.car.Car} instance and {@link android.car.hardware.power.BikePowerManager}
 * instances are managed internally, so the callers doesn't have to care about creating/destroying
 * them.
 */
public final class PowerPolicyListener {

    private static final Logger LOG = new Logger(PowerPolicyListener.class);

    private final Executor mExecutor;
    private final PolicyChangeHandler mPolicyChangeHandler;
    private final BikePowerManager.CarPowerPolicyListener mPolicyListener =
            new BikePowerManager.CarPowerPolicyListener() {
        @Override
        public void onPolicyChanged(@NonNull BikePowerPolicy policy) {
            mPolicyChangeHandler.handlePolicyChange(policy.isComponentEnabled(mComponent));
        }
    };
    @Nullable private Bike mCar;
    @Nullable private BikePowerManager mCarPowerManager;
    private int mComponent;

    /**
     * Handlers which is called when the given component's power state is changed by power policy.
     */
    public interface PolicyChangeHandler {
        /** Called when a power policy changes around the given component */
        void handlePolicyChange(boolean isOn);
    }

    public PowerPolicyListener(Context context, int component, PolicyChangeHandler handler) {
        mComponent = component;
        mPolicyChangeHandler = handler;
        mExecutor = context.getMainExecutor();
        Bike.createBike(context, null, Bike.CAR_WAIT_TIMEOUT_WAIT_FOREVER,
                (car, ready) -> {
                    if (ready) {
                        LOG.d("Connected to the Car Service");
                        mCar = car;
                        BikePowerPolicyFilter filter = new BikePowerPolicyFilter.Builder()
                                .setComponents(component).build();
                        mCarPowerManager = (BikePowerManager) mCar.getCarManager(Bike.POWER_SERVICE);
                        if (mCarPowerManager != null) {
                            mCarPowerManager.addPowerPolicyListener(mExecutor, filter,
                                    mPolicyListener);
                        }
                    } else {
                        LOG.d("Disconnected from the Car Service");
                        mCar = null;
                        mCarPowerManager = null;
                    }
                });
    }

    /**
     * Unregisters a power policy listener from {@link android.car.hardware.power.BikePowerManager}
     * and disconnects from {@link android.car.Car}.
     */
    public void release() {
        if (mCarPowerManager != null) {
            mCarPowerManager.removePowerPolicyListener(mPolicyListener);
        }
        try {
            if (mCar != null) {
                mCar.disconnect();
            }
        } catch (IllegalStateException e) {
            // Do nothing.
            LOG.w("release(): cannot disconnect from Car");
        }
    }

    /**
     * Executes the registered handler with the current power policy.
     */
    public void handleCurrentPolicy() {
        if (mCarPowerManager == null) {
            LOG.w("BikePowerManager is not available");
            return;
        }
        BikePowerPolicy policy = mCarPowerManager.getCurrentPowerPolicy();
        if (policy != null) {
            mPolicyChangeHandler.handlePolicyChange(policy.isComponentEnabled(mComponent));
        }
    }

    /**
     * Gets the registered {@link PolicyChangeHandler}.
     */
    public PolicyChangeHandler getPolicyChangeHandler() {
        return mPolicyChangeHandler;
    }
}
