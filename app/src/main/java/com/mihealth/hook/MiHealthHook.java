package com.mihealth.hook;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public class MiHealthHook implements IXposedHookLoadPackage {

    private static final String TAG = "MiHealthFaceHook";
    private static final String TARGET_PACKAGE = "com.mi.health";

    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) {
        if (!lpparam.packageName.equals(TARGET_PACKAGE)) return;
        XposedBridge.log(TAG + ": loaded in " + lpparam.packageName);
        try { hookFaceData(lpparam); } catch (Throwable t) { XposedBridge.log(TAG + ": FaceData error: " + t); }
        try { hookVipInfo(lpparam); } catch (Throwable t) { XposedBridge.log(TAG + ": VipInfo error: " + t); }
        try { hookGetMemberStatus(lpparam); } catch (Throwable t) { XposedBridge.log(TAG + ": getMemberStatus error: " + t); }
        try { hookShowVipDialogs(lpparam); } catch (Throwable t) { XposedBridge.log(TAG + ": showVipDialogs error: " + t); }
        try { hookVipExpiredFace(lpparam); } catch (Throwable t) { XposedBridge.log(TAG + ": VipExpiredFace error: " + t); }
        try { hookGetVipInfo(lpparam); } catch (Throwable t) { XposedBridge.log(TAG + ": getVipInfo error: " + t); }
    }

    private void hookFaceData(LoadPackageParam lpparam) {
        Class<?> c = XposedHelpers.findClass("com.xiaomi.fitness.watch.face.export.data.FaceData", lpparam.classLoader);
        XposedHelpers.findAndHookMethod(c, "isPurchaseFace", new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) { p.setResult(false); }
        });
        XposedHelpers.findAndHookMethod(c, "getPurchase_status", new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) { p.setResult(0); }
        });
        XposedHelpers.findAndHookMethod(c, "getPurchase_type", new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) { p.setResult(0); }
        });
        XposedBridge.log(TAG + ": FaceData hooks installed");
    }

    private void hookVipInfo(LoadPackageParam lpparam) {
        Class<?> c = XposedHelpers.findClass("com.xiaomi.fitness.membership.export.data.VipInfo", lpparam.classLoader);
        XposedHelpers.findAndHookMethod(c, "getWatchface", new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) { p.setResult(true); }
        });
        XposedBridge.log(TAG + ": VipInfo hooks installed");
    }

    private void hookGetMemberStatus(LoadPackageParam lpparam) {
        Class<?> c = XposedHelpers.findClass("com.xiaomi.fitness.membership.impl.MembershipHelperImpl", lpparam.classLoader);
        XposedHelpers.findAndHookMethod(c, "getMemberStatus", new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) { p.setResult("1"); }
        });
        XposedBridge.log(TAG + ": getMemberStatus hooks installed");
    }

    private void hookShowVipDialogs(LoadPackageParam lpparam) {
        Class<?> c = XposedHelpers.findClass("com.xiaomi.fitness.membership.impl.MembershipHelperImpl", lpparam.classLoader);
        // showVipExpiredFaceDialog(Function0) -> do nothing
        Class<?> func0 = XposedHelpers.findClass("kotlin.jvm.functions.Function0", lpparam.classLoader);
        XposedHelpers.findAndHookMethod(c, "showVipExpiredFaceDialog", func0, new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) { p.setResult(null); }
        });
        // showVipPurchaseDialog(String, String, Function2) -> do nothing
        Class<?> func2 = XposedHelpers.findClass("kotlin.jvm.functions.Function2", lpparam.classLoader);
        XposedHelpers.findAndHookMethod(c, "showVipPurchaseDialog", String.class, String.class, func2, new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) { p.setResult(null); }
        });
        XposedBridge.log(TAG + ": showVipDialogs hooks installed");
    }

    private void hookVipExpiredFace(LoadPackageParam lpparam) {
        Class<?> c = XposedHelpers.findClass("com.xiaomi.fitness.membership.export.data.VipExpiredFaceData", lpparam.classLoader);
        XposedHelpers.findAndHookMethod(c, "getWatchfaceList", new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) { p.setResult(new java.util.ArrayList()); }
        });
        XposedBridge.log(TAG + ": VipExpiredFaceData hooks installed");
    }

    private void hookGetVipInfo(LoadPackageParam lpparam) {
        Class<?> c = XposedHelpers.findClass("com.xiaomi.fitness.membership.impl.MembershipHelperImpl", lpparam.classLoader);
        Class<?> cont = XposedHelpers.findClass("kotlin.coroutines.Continuation", lpparam.classLoader);
        XposedHelpers.findAndHookMethod(c, "getVipInfo", boolean.class, cont, new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam p) {
                try {
                    Object r = p.getResult();
                    if (r != null && r.getClass().getName().equals("com.xiaomi.fitness.membership.export.data.VipInfo")) {
                        java.lang.reflect.Field f = r.getClass().getDeclaredField("watchface");
                        f.setAccessible(true);
                        f.set(r, true);
                    }
                } catch (Throwable t) { XposedBridge.log(TAG + ": getVipInfo field error: " + t); }
            }
        });
        XposedBridge.log(TAG + ": getVipInfo hooks installed");
    }
}
