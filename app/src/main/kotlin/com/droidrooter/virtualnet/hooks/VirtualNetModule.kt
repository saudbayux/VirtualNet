package com.droidrooter.virtualnet.hooks

import android.util.Log
import com.droidrooter.virtualnet.config.Config
import com.droidrooter.virtualnet.hooks.system.SysState
import com.droidrooter.virtualnet.hooks.system.SystemHooks
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam
import io.github.libxposed.api.XposedModuleInterface.SystemServerStartingParam

/** 入口点：见 META-INF/xposed/java_init.list。纯全局模式只在 system_server 内挂载。 */
class VirtualNetModule : XposedModule() {
    override fun onPackageReady(param: PackageReadyParam) {
        // 纯全局模式：应用层与电话进程挂钩已停用，全部由 system_server 处理。
    }

    override fun onSystemServerStarting(param: SystemServerStartingParam) {
        val prefs = runCatching { getRemotePreferences(Config.GROUP) }.getOrNull()
        if (prefs == null) {
            log(Log.WARN, TAG, "system: remote preferences unavailable, system hooks skipped")
            return
        }
        log(Log.INFO, TAG, "system server starting framework=$frameworkName/$frameworkVersion api=$apiVersion")
        val state = SysState(prefs) { what, t -> log(Log.WARN, TAG, what, t) }
        SystemHooks(this, state).install(param.classLoader)
    }

    companion object {
        const val TAG = "VirtualNet"
    }
}
