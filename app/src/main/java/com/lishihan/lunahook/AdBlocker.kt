package com.lishihan.lunahook

import de.robv.android.xposed.XC_MethodReplacement
import de.robv.android.xposed.XposedBridge

object AdBlocker {

    /** 只拦「成功回调」，让 onError 正常走 → App 自动隐藏广告位，不崩 */
    private val BLOCK = Regex(
        "^on(" +
            "AdLoaded|AdLoad|FeedAdLoad|SplashAdLoad|SplashAdLoaded|" +
            "RewardAdLoad|RewardAdLoaded|NativeAdLoad|NativeAdLoaded|" +
            "FullScreenVideoAdLoad|FullScreenVideoAdLoaded|ExpressAdLoad|" +
            "ExpressAdRenderSuccess|AdRenderSuccess|RenderSuccess|" +
            "AdShow|SplashAdShow|AdSuccess|RewardVerify|RewardArrived" +
            ")$",
        RegexOption.IGNORE_CASE
    )

    fun hookClass(c: Class<*>) {
        c.declaredMethods.forEach { m ->
            if (!BLOCK.matches(m.name)) return@forEach
            if (m.isAccessible) { /* noop */ }
            try {
                m.isAccessible = true
                XposedBridge.hookMethod(m, object : XC_MethodReplacement() {
                    override fun replaceHookedMethod(param: MethodHookParam): Any? {
                        XposedBridge.log("$TAG AD blocked: ${c.name}#${m.name}")
                        return defaultOf(m.returnType)
                    }
                })
            } catch (_: Throwable) {
            }
        }
    }

    private fun defaultOf(t: Class<*>): Any? = when (t) {
        Void.TYPE -> null
        java.lang.Boolean.TYPE -> false
        Integer.TYPE -> 0
        java.lang.Long.TYPE -> 0L
        java.lang.Float.TYPE -> 0f
        java.lang.Double.TYPE -> 0.0
        java.lang.Short.TYPE -> 0.toShort()
        java.lang.Byte.TYPE -> 0.toByte()
        java.lang.Character.TYPE -> '\u0000'
        else -> null
    }
}
