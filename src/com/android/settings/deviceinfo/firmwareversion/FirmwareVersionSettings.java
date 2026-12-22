/*
 * Copyright (C) 2019 The Android Open Source Project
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

package com.android.settings.deviceinfo.firmwareversion;

import android.app.settings.SettingsEnums;
import android.content.Context;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.recyclerview.widget.RecyclerView;

import com.android.settings.R;
import com.android.settings.dashboard.DashboardFragment;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settingslib.search.SearchIndexable;

@SearchIndexable
public class FirmwareVersionSettings extends DashboardFragment {

    @Override
    public @Nullable String getPreferenceScreenBindingKey(@NonNull Context context) {
        return FirmwareVersionScreen.KEY;
    }

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.firmware_version;
    }

    @Override
    public void onCreate(android.os.Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Use the AyakaUI rounded-card treatment only on this screen. The
        // custom row keeps the standard title/summary IDs so Preference
        // binding, copying and click handling continue to work normally.
        String[] detailKeys = {
                "ayaka_version",
                "os_firmware_version",
                "ayaka_maintainer",
                "security_key",
                "module_version",
                "base_band",
                "kernel_version",
                "os_build_date",
                "os_build_number"
        };
        for (String key : detailKeys) {
            Preference preference = findPreference(key);
            if (preference != null) {
                preference.setLayoutResource(R.layout.ayaka_firmware_detail_preference);
            }
        }
    }

    @Override
    public void onViewCreated(@NonNull android.view.View view,
            @Nullable android.os.Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // The Settings preference adapter applies its default rectangular
        // preference background after binding, overriding the rounded card
        // background declared by ayaka_firmware_detail_preference.xml. Restore
        // the custom drawable after each row is attached. The first row is the
        // transparent device overview; all following rows are firmware cards.
        RecyclerView list = getListView();
        RecyclerView.OnChildAttachStateChangeListener cardBackgrounds =
                new RecyclerView.OnChildAttachStateChangeListener() {
                    @Override
                    public void onChildViewAttachedToWindow(@NonNull View child) {
                        child.post(() -> {
                            int position = list.getChildAdapterPosition(child);
                            if (position == 0) {
                                child.setBackground(null);
                            } else if (position > 0) {
                                child.setBackgroundResource(R.drawable.ayaka_firmware_detail_card);
                            }
                        });
                    }

                    @Override
                    public void onChildViewDetachedFromWindow(@NonNull View child) { }
                };
        list.addOnChildAttachStateChangeListener(cardBackgrounds);
        for (int i = 0; i < list.getChildCount(); i++) {
            cardBackgrounds.onChildViewAttachedToWindow(list.getChildAt(i));
        }
    }

    @Override
    protected String getLogTag() {
        return "FirmwareVersionSettings";
    }

    @Override
    public int getMetricsCategory() {
        return SettingsEnums.DIALOG_FIRMWARE_VERSION;
    }

    public static final BaseSearchIndexProvider SEARCH_INDEX_DATA_PROVIDER =
            new BaseSearchIndexProvider(0);
}
