package com.example.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log

/**
 * Switches the real Android home-screen launcher icon using <activity-alias> entries
 * in AndroidManifest.xml without killing the running app.
 */
object LauncherIconManager {

    private const val TAG = "LauncherIconManager"

    // Maps CosmeticsCatalog.appIcons[].id -> Manifest activity-alias class name
    private val aliasMap: Map<String, String> = mapOf(
        "classic" to "com.example.LauncherIconClassic",
        "scholar_owl" to "com.example.LauncherIconOwl",
        "crystal_ai" to "com.example.LauncherIconCrystal",
        "arena_gold" to "com.example.LauncherIconArena",
        "sky_world" to "com.example.LauncherIconSky",
        "royal_trophy" to "com.example.LauncherIconTrophy"
    )

    fun applyLauncherIcon(context: Context, iconId: String): Boolean {
        val targetAlias = aliasMap[iconId] ?: aliasMap["classic"] ?: return false
        val pm = context.applicationContext.packageManager
        val pkg = context.applicationContext.packageName
        return try {
            // Enable the desired alias first so the launcher always has an active entry point.
            pm.setComponentEnabledSetting(
                ComponentName(pkg, targetAlias),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
            aliasMap.values.forEach { alias ->
                if (alias != targetAlias) {
                    val comp = ComponentName(pkg, alias)
                    if (pm.getComponentEnabledSetting(comp) != PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
                        pm.setComponentEnabledSetting(
                            comp,
                            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                            PackageManager.DONT_KILL_APP
                        )
                    }
                }
            }
            true
        } catch (e: Exception) {
            Log.w(TAG, "Unable to switch launcher icon to $iconId: ${e.message}")
            false
        }
    }
}
