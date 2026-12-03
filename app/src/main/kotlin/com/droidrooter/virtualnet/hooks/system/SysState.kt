package com.droidrooter.virtualnet.hooks.system

import android.content.SharedPreferences
import com.droidrooter.virtualnet.config.Config
import com.droidrooter.virtualnet.config.Mode
import com.droidrooter.virtualnet.config.Profile

/**
 * system_server 视角的模块设置。纯全局模式：单个总开关决定所有调用方看到 Wi-Fi 还是原样。
 */
internal class SysState(private val prefs: SharedPreferences, private val log: (String, Throwable?) -> Unit) {
    @Volatile private var profileCache: Profile? = null
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> profileCache = null }

    init {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun profile(): Profile = profileCache ?: Config.resolvedProfile(prefs).also { profileCache = it }

    /** 总开关开启时，普通应用看到 Wi-Fi；系统进程（uid<10000）与关闭时保持原样。 */
    fun mode(uid: Int): Mode {
        val appId = uid % 100000
        if (appId < 10000) return Mode.OFF
        return if (Config.globalEnabled(prefs)) Mode.WIFI else Mode.OFF
    }
}
