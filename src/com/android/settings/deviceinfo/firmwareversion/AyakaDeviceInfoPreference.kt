/*
 * Copyright (C) 2026 AyakaUI
 * Licensed under the Apache License, Version 2.0
 */

package com.android.settings.deviceinfo.firmwareversion

import android.app.WallpaperManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemProperties
import android.text.format.Formatter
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
        val ram = holder.findViewById(R.id.ayaka_device_ram) as TextView
        val storage = holder.findViewById(R.id.ayaka_device_storage) as TextView
        val storageFree = holder.findViewById(R.id.ayaka_device_storage_free) as TextView
        val storageTrack = holder.findViewById(R.id.ayaka_storage_track) as View
        val storageFill = holder.findViewById(R.id.ayaka_storage_fill) as View

        deviceName.text = property("ro.ayaka.device.name", Build.MODEL)
        processor.text = property("ro.ayaka.device.processor", context.getString(R.string.unknown))
        battery.text = property("ro.ayaka.device.battery", context.getString(R.string.unknown))
        screen.text = property("ro.ayaka.device.screen", context.getString(R.string.unknown))
        ram.text = property("ro.ayaka.device.ram", context.getString(R.string.unknown))
        updateStorageInfo(context, storage, storageFree, storageTrack, storageFill)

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


    private fun updateStorageInfo(
        context: Context,
        totalView: TextView,
        freeView: TextView,
        track: View,
        fill: View
    ) {
        try {
            // /data reflects the user-accessible internal storage partition.
            val stat = StatFs(Environment.getDataDirectory().absolutePath)
            val totalBytes = stat.totalBytes.coerceAtLeast(0L)
            val freeBytes = stat.availableBytes.coerceIn(0L, totalBytes)
            val usedBytes = (totalBytes - freeBytes).coerceAtLeast(0L)

            totalView.text = Formatter.formatFileSize(context, totalBytes)
            freeView.text = context.getString(
                R.string.ayaka_storage_free,
                Formatter.formatFileSize(context, freeBytes)
            )

            val ratio = if (totalBytes > 0L) usedBytes.toFloat() / totalBytes.toFloat() else 0f
            track.post {
                val trackWidth = track.width
                if (trackWidth > 0) {
                    val params = fill.layoutParams
                    params.width = (trackWidth * ratio.coerceIn(0f, 1f)).toInt()
                    fill.layoutParams = params
                }
            }
        } catch (_: IllegalArgumentException) {
            totalView.text = context.getString(R.string.unknown)
            freeView.text = ""
            fill.layoutParams = fill.layoutParams.apply { width = 0 }
        } catch (_: SecurityException) {
            totalView.text = context.getString(R.string.unknown)
            freeView.text = ""
            fill.layoutParams = fill.layoutParams.apply { width = 0 }
        }
    }

    private fun property(key: String, fallback: String): String =
        SystemProperties.get(key).takeIf { it.isNotBlank() }?.replace('_', ' ') ?: fallback
}
