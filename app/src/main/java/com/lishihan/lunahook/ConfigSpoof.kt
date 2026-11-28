package com.lishihan.lunahook

import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers

object ConfigSpoof {

    private val AD_KEY = Regex(
        "(?i)(ad_?switch|enable_?ad|show_?ad|ad_?free|splash_?ad|" +
            "feed_?ad|ad_?config|ad_?enable|open_?ad|ad_?enabled|is_?ad_?open)"
    )

    fun install(cl: ClassLoader) {
        try {
            XposedHelpers.findAndHookMethod(
                "org.json.JSONObject", cl,
                "optBoolean", String::class.java, java.lang.Boolean.TYPE,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val k = param.args[0] as? String ?: return
                        if (AD_KEY.containsMatchIn(k)) {
                            param.result = false
                            XposedBridge.log("$TAG cfg bool off: $k")
                        }
                    }
                })
        } catch (_: Throwable) {}

        try {
            XposedHelpers.findAndHookMethod(
                "org.json.JSONObject", cl,
                "optInt", String::class.java, Integer.TYPE,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val k = param.args[0] as? String ?: return
                        if (AD_KEY.containsMatchIn(k)) {
                            param.result = 0
                            XposedBridge.log("$TAG cfg int off: $k")
                        }
                    }
                })
        } catch (_: Throwable) {}
    }
}
