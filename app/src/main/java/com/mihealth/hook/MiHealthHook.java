// LSPosed Module - Xiaomi Sports Health Watch Face Payment Bypass
// 编译后在LSPosed中激活即可，无需修改原APK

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
        if (!lpparam.packageName.equals(TARGET_PACKAGE)) {
            return;
        }

        XposedBridge.log(TAG + ": loaded in " + lpparam.packageName);

        try {
            hookFaceData(lpparam);
            hookWatchFace(lpparam);
            hookVipInfo(lpparam);
            hookMembershipHelper(lpparam);
            hookVipExpiredFace(lpparam);
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hook error: " + t);
        }
    }

    // Hook FaceData.isPurchaseFace() -> return false (不需要付费)
    private void hookFaceData(LoadPackageParam lpparam) {
        Class<?> faceDataClass = XposedHelpers.findClass(
            "com.xiaomi.fitness.watch.face.export.data.FaceData",
            lpparam.classLoader);

        XposedHelpers.findAndHookMethod(faceDataClass, "isPurchaseFace",
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    param.setResult(false);
                }
            });

        // getPurchase_status() -> return 0 (免费)
        XposedHelpers.findAndHookMethod(faceDataClass, "getPurchase_status",
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    param.setResult(0);
                }
            });

        // getPurchase_type() -> return 0
        XposedHelpers.findAndHookMethod(faceDataClass, "getPurchase_type",
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    param.setResult(0);
                }
            });

        XposedBridge.log(TAG + ": FaceData hooks installed");
    }

    // Hook WatchFace.isPurchaseFace() -> return false
    private void hookWatchFace(LoadPackageParam lpparam) {
        Class<?> watchFaceClass = XposedHelpers.findClass(
            "com.xiaomi.fitness.watch.face.export.data.WatchFace",
            lpparam.classLoader);

        XposedHelpers.findAndHookMethod(watchFaceClass, "isPurchaseFace",
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    param.setResult(false);
                }
            });

        XposedHelpers.findAndHookMethod(watchFaceClass, "getPurchase_status",
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    param.setResult(0);
                }
            });

        XposedHelpers.findAndHookMethod(watchFaceClass, "getPurchase_type",
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    param.setResult(0);
                }
            });

        XposedBridge.log(TAG + ": WatchFace hooks installed");
    }

    // Hook VipInfo.getWatchface() -> return true (VIP表盘权益激活)
    private void hookVipInfo(LoadPackageParam lpparam) {
        Class<?> vipInfoClass = XposedHelpers.findClass(
            "com.xiaomi.fitness.membership.export.data.VipInfo",
            lpparam.classLoader);

        XposedHelpers.findAndHookMethod(vipInfoClass, "getWatchface",
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    param.setResult(true);
                }
            });

        XposedBridge.log(TAG + ": VipInfo hooks installed");
    }

    // Hook MembershipHelperImpl.getVipInfo() -> 强制 watchface=true
    private void hookMembershipHelper(LoadPackageParam lpparam) {
        Class<?> helperClass = XposedHelpers.findClass(
            "com.xiaomi.fitness.membership.impl.MembershipHelperImpl",
            lpparam.classLoader);

        XposedHelpers.findAndHookMethod(helperClass, "getVipInfo",
            boolean.class, Class.forName("kotlin.coroutines.Continuation"),
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Object result = param.getResult();
                        if (result != null && result.getClass().getName()
                                .equals("com.xiaomi.fitness.membership.export.data.VipInfo")) {
                            java.lang.reflect.Field watchfaceField =
                                result.getClass().getDeclaredField("watchface");
                            watchfaceField.setAccessible(true);
                            watchfaceField.set(result, true);
                        }
                    } catch (Throwable t) {
                        XposedBridge.log(TAG + ": getVipInfo hook error: " + t);
                    }
                }
            });

        XposedBridge.log(TAG + ": MembershipHelperImpl hooks installed");
    }

    // Hook VipExpiredFaceData - 阻止VIP过期表盘弹窗
    private void hookVipExpiredFace(LoadPackageParam lpparam) {
        try {
            Class<?> vipExpiredClass = XposedHelpers.findClass(
                "com.xiaomi.fitness.membership.export.data.VipExpiredFaceData",
                lpparam.classLoader);

            // getWatchfaceList() -> return empty list
            XposedHelpers.findAndHookMethod(vipExpiredClass, "getWatchfaceList",
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        param.setResult(new java.util.ArrayList());
                    }
                });

            XposedBridge.log(TAG + ": VipExpiredFaceData hooks installed");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": VipExpiredFaceData hook skipped: " + t);
        }
    }
}
