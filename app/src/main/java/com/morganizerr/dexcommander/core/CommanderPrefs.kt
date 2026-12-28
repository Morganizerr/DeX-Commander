package com.morganizerr.dexcommander.core

import android.content.Context
import com.morganizerr.dexcommander.model.SortField

class CommanderPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("dex_commander_prefs", Context.MODE_PRIVATE)

    var leftPath: String
        get() = prefs.getString("left_path", "${FileOperations.defaultRootPath}/Download")
            ?: "${FileOperations.defaultRootPath}/Download"
        set(value) = prefs.edit().putString("left_path", value).apply()

    var rightPath: String
        get() = prefs.getString("right_path", FileOperations.defaultRootPath) ?: FileOperations.defaultRootPath
        set(value) = prefs.edit().putString("right_path", value).apply()

    var showHidden: Boolean
        get() = prefs.getBoolean("show_hidden", false)
        set(value) = prefs.edit().putBoolean("show_hidden", value).apply()

    // New default key so existing v1.0.0 installs get the clean single-pane Windows Explorer look by default
    var dualPane: Boolean
        get() = prefs.getBoolean("dual_pane_v2", false)
        set(value) = prefs.edit().putBoolean("dual_pane_v2", value).apply()

    var showPreview: Boolean
        get() = prefs.getBoolean("show_preview", true)
        set(value) = prefs.edit().putBoolean("show_preview", value).apply()

    var sortField: SortField
        get() = runCatching {
            SortField.valueOf(prefs.getString("sort_field", SortField.NAME.name) ?: SortField.NAME.name)
        }.getOrDefault(SortField.NAME)
        set(value) = prefs.edit().putString("sort_field", value.name).apply()

    var sortAscending: Boolean
        get() = prefs.getBoolean("sort_asc", true)
        set(value) = prefs.edit().putBoolean("sort_asc", value).apply()

    var pinnedPaths: Set<String>
        get() = prefs.getStringSet("pinned_paths", emptySet())?.toSet() ?: emptySet()
        set(value) = prefs.edit().putStringSet("pinned_paths", value).apply()
}
