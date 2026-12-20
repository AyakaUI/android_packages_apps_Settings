/*
 * Copyright (C) 2026 AyakaUI
 * Licensed under the Apache License, Version 2.0
 */

package com.android.settings.deviceinfo.firmwareversion

import android.app.WallpaperManager
import android.content.Context
import android.os.Build
import android.os.SystemProperties
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.preference.Preference
import androidx.preference.PreferenceViewHolder
import com.android.settings.R
import com.android.settingslib.metadata.PreferenceMetadata
import com.android.settingslib.metadata.UI_ONLY_PREFERENCE
import com.android.settingslib.preference.PreferenceBinding

/** Device overview shown above the Android version details. */
class AyakaDeviceInfoPreference : PreferenceMetadata, PreferenceBinding {
    override val key: String = KEY
    override val purpose: Int = R.string.ayaka_device_info_header
    override val title: Int = R.string.ayaka_device_info_header
    override val indexable: Boolean = false

    override fun tags(context: Context) = arrayOf(UI_ONLY_PREFERENCE)

    override fun createWidget(context: Context): Preference = DeviceInfoHeaderPreference(context)

    companion object {
        const val KEY = "ayaka_device_info_header"
    }
}

private class DeviceInfoHeaderPreference(context: Context) : Preference(context) {
    init {
        layoutResource = R.layout.ayaka_firmware_version_hero
        isSelectable = false
        isPersistent = false
        order = -100
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)

        // This is a standalone device overview, not a Preference card. Keep the
        // row transparent so the content sits directly on the page background.
        holder.itemView.setBackgroundColor(android.graphics.Color.TRANSPARENT)

        // SettingsPreferenceGroupAdapter reaplica preference_background
        // (materialColorSurfaceContainer / system_surface_container_light) em
        // holder.itemView depois de preference.onBindViewHolder() retornar,
        // sobrescrevendo o fundo transparente definido acima. Adiamos a remoção
        // para uma mensagem posterior do UI thread, de modo que o fundo seja
        // retirado somente desta Preference, sem afetar os demais cards.
        holder.itemView.post { holder.itemView.setBackground(null) }

        val deviceImage = holder.findViewById(R.id.ayaka_device_wallpaper) as ImageView
        val deviceName = holder.findViewById(R.id.ayaka_device_name) as TextView
        val processor = holder.findViewById(R.id.ayaka_device_processor) as TextView
        val battery = holder.findViewById(R.id.ayaka_device_battery) as TextView
        val screen = holder.findViewById(R.id.ayaka_device_screen) as TextView
        val refreshRate = holder.findViewById(R.id.ayaka_device_refresh_rate) as TextView
        val ram = holder.findViewById(R.id.ayaka_device_ram) as TextView
        val storage = holder.findViewById(R.id.ayaka_device_storage) as TextView

        deviceName.text = property("ro.ayaka.device.name", Build.MODEL)
        processor.text = property("ro.ayaka.device.processor", context.getString(R.string.unknown))
        battery.text = property("ro.ayaka.device.battery", context.getString(R.string.unknown))
        screen.text = property("ro.ayaka.device.screen", context.getString(R.string.unknown))
        refreshRate.text = property("ro.ayaka.device.refresh_rate", context.getString(R.string.unknown))
        ram.text = property("ro.ayaka.device.ram", context.getString(R.string.unknown))
        storage.text = property("ro.ayaka.device.storage", context.getString(R.string.unknown))

        // Display the wallpaper currently supplied by WallpaperManager. On a clean install
        // this is the ROM's default wallpaper; user wallpaper changes are reflected as well.
        try {
            deviceImage.setImageDrawable(WallpaperManager.getInstance(context).drawable)
        } catch (_: RuntimeException) {
            deviceImage.setImageDrawable(null)
        }
        deviceImage.clipToOutline = true
        deviceImage.contentDescription = context.getString(R.string.ayaka_device_wallpaper_description)
    }

    private fun property(key: String, fallback: String): String =
        SystemProperties.get(key).takeIf { it.isNotBlank() }?.replace('_', ' ') ?: fallback
}
