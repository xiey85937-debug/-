package com.lishihan.lunahook

import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import java.util.Collections
import java.util.concurrent.atomic.AtomicBoolean

object ClassWatcher {

    private val done = Collections.synchronizedSet(HashSet<String>())
    private val installed = AtomicBoolean(false)

    private val VIP_CLS = Regex("(?i)(vip|member|privilege)")
    private val RC_CLS = Regex("(?i)(security|integrity|signature|rootcheck|xposed|antihack|riskcontrol|metasec|protect)")

    fun install(cl: ClassLoader) {
        if (!installed.compareAndSet(false, true)) return
        try {
            XposedHelpers.findAndHookMethod(
                ClassLoader::class.java, "loadClass",
                String::class.java, Boolean::class.javaPrimitiveType,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val c = param.result as? Class<*> ?: return
                        dispatch(c)
                    }
                })
            XposedBridge.log("$TAG class watcher ready")
        } catch (t: Throwable) {
            XposedBridge.log("$TAG watcher fail: $t")
        }
    }

    private fun dispatch(c: Class<*>) {
        val n = c.name
        if (n.isEmpty() || n[0] == '[') return
        if (!done.add(n)) return

        when {
            n.startsWith("com.bytedance.sdk.openadsdk") -> AdBlocker.hookClass(c)
            n.startsWith("com.luna") && VIP_CLS.containsMatchIn(n) -> VipSpoofer.hookClass(c)
            RC_CLS.containsMatchIn(n) -> RcBypass.hookClass(c)
        }
    }
}
