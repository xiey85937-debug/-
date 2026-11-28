package com.lishihan.lunahook

import android.app.Application
import android.content.Context
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

const val TAG = "[LunaHook]"
const val PKG = "com.luna.biz"

class MainHook : IXposedHookLoadPackage {

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != PKG) return
        XposedBridge.log("$TAG boot pkg=${lpparam.packageName} proc=${lpparam.processName}")

        val cl = lpparam.classLoader

        // 1) 装类加载监听（覆盖后续加载的所有类）
        ClassWatcher.install(cl)

        // 2) Application.attach 后装全局 hook
        try {
            XposedHelpers.findAndHookMethod(
                Application::class.java, "attach", Context::class.java,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        try {
                            RcBypass.install(cl)
                            ConfigSpoof.install(cl)
                            XposedBridge.log("$TAG global hooks installed")
                        } catch (t: Throwable) {
                            XposedBridge.log("$TAG global hook fail: $t")
                        }
                    }
                }
            )
        } catch (t: Throwable) {
            XposedBridge.log("$TAG attach hook fail: $t")
        }
    }
}
