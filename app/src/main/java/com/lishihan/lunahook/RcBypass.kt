package com.lishihan.lunahook

import de.robv.android.xposed.XC_MethodReplacement
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers

object RcBypass {

    private val FALSE_M = Regex(
        "^(isRooted|isRoot|checkRoot|detectRoot|isXposed|hasXposed|checkXposed|" +
            "detectXposed|isHooked|isDebug|isDebuggerConnected|isEmulator|" +
            "isVirtualApp|isTampered|isModified|isRepackaged|checkHook|" +
            "isFridaRunning|isFridaDetected|isRunningInVirtualApp)$",
        RegexOption.IGNORE_CASE
    )

    private val TRUE_M = Regex(
        "^(checkIntegrity|verifySign|checkSignature|checkSign|isSignatureValid|" +
            "isOfficial|verifySignature|checkPackageIntegrity|integrityCheck)$",
        RegexOption.IGNORE_CASE
    )

    fun install(cl: ClassLoader) {
        // 全局：Debug 检测
        try {
            XposedHelpers.findAndHookMethod(
                "android.os.Debug", cl, "isDebuggerConnected",
                object : XC_MethodReplacement() {
                    override fun replaceHookedMethod(param: MethodHookParam) = false
                })
        } catch (_: Throwable) {}
    }

    fun hookClass(c: Class<*>) {
        c.declaredMethods.forEach { m ->
            if (m.parameterCount > 1) return@forEach
            val n = m.name
            try {
                when {
                    FALSE_M.matches(n) && m.returnType == java.lang.Boolean.TYPE -> {
                        XposedBridge.hookMethod(m, object : XC_MethodReplacement() {
                            override fun replaceHookedMethod(param: MethodHookParam) = false
                        })
                        XposedBridge.log("$TAG RC→false ${c.name}#$n")
                    }
                    TRUE_M.matches(n) && m.returnType == java.lang.Boolean.TYPE -> {
                        XposedBridge.hookMethod(m, object : XC_MethodReplacement() {
                            override fun replaceHookedMethod(param: MethodHookParam) = true
                        })
                        XposedBridge.log("$TAG RC→true  ${c.name}#$n")
                    }
                }
            } catch (_: Throwable) {
            }
        }
    }
}
