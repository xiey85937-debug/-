package com.lishihan.lunahook

import de.robv.android.xposed.XC_MethodReplacement
import de.robv.android.xposed.XposedBridge

object VipSpoofer {

    private val TRUE_M = Regex(
        "^(isVip|isVIP|isMember|isSvip|isSVip|isVipValid|isVipActive|" +
            "isMemberValid|isMemberActive|hasVip|hasMember|hasPrivilege|" +
            "isPrivilegeValid|isAdFree|isNoAd|isVipUser|isMemberUser|" +
            "vipValid|memberValid|getVipValid|getMemberValid)$",
        RegexOption.IGNORE_CASE
    )

    private val FALSE_M = Regex(
        "^(isVipExpired|isMemberExpired|isExpired|isVipTimeout|" +
            "isMemberTimeout|isVipInvalid|isMemberInvalid)$",
        RegexOption.IGNORE_CASE
    )

    private val NUM_M = Regex(
        "^(getVipType|getVipLevel|getMemberLevel|getVipStatus|getMemberStatus|" +
            "getPrivilegeLevel|getVipExpireTime|getVipExpire|getMemberExpireTime|" +
            "getVipEndTime|getMemberEndTime|getVipExpireAt|getMemberExpireAt)$",
        RegexOption.IGNORE_CASE
    )

    fun hookClass(c: Class<*>) {
        c.declaredMethods.forEach { m ->
            if (m.parameterCount != 0) return@forEach
            val n = m.name
            try {
                when {
                    TRUE_M.matches(n) && m.returnType == java.lang.Boolean.TYPE -> {
                        XposedBridge.hookMethod(m, object : XC_MethodReplacement() {
                            override fun replaceHookedMethod(param: MethodHookParam) = true
                        })
                        XposedBridge.log("$TAG VIP→true  ${c.name}#$n")
                    }
                    FALSE_M.matches(n) && m.returnType == java.lang.Boolean.TYPE -> {
                        XposedBridge.hookMethod(m, object : XC_MethodReplacement() {
                            override fun replaceHookedMethod(param: MethodHookParam) = false
                        })
                        XposedBridge.log("$TAG VIP→false ${c.name}#$n")
                    }
                    NUM_M.matches(n) -> {
                        val isTime = n.contains("Time", true) ||
                            n.contains("Expire", true) ||
                            n.contains("End", true)
                        val v: Any = when {
                            isTime -> System.currentTimeMillis() + 365L * 24 * 3600 * 1000
                            m.returnType == java.lang.Long.TYPE -> 999L
                            else -> 999
                        }
                        XposedBridge.hookMethod(m, object : XC_MethodReplacement() {
                            override fun replaceHookedMethod(param: MethodHookParam) = v
                        })
                        XposedBridge.log("$TAG VIP→num   ${c.name}#$n = $v")
                    }
                }
            } catch (_: Throwable) {
            }
        }
    }
}
