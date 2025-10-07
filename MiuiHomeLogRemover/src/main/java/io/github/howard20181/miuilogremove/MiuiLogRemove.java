package io.github.howard20181.miuilogremove;

import android.annotation.SuppressLint;
import android.view.InputEvent;
import android.view.MotionEvent;

import androidx.annotation.NonNull;

import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.annotations.BeforeInvocation;
import io.github.libxposed.api.annotations.XposedHooker;

@SuppressLint({"PrivateApi", "BlockedPrivateApi", "SoonBlockedPrivateApi"})
public class MiuiLogRemove extends XposedModule {
    private static XposedModule module;

    public MiuiLogRemove(XposedInterface base, ModuleLoadedParam param) {
        super(base, param);
        module = this;
    }

    @Override
    public void onPackageLoaded(@NonNull PackageLoadedParam param) {
        if (!param.isFirstPackage()) return;
        var classLoader = param.getClassLoader();
        try {
            hookActivityManagerWrapper(classLoader);
            hookInputEventManagerImpl(classLoader);
            hookPointerLocationViewInjector(classLoader);
        } catch (Throwable t) {
            log("hook failed", t);
        }
    }

    private void hookActivityManagerWrapper(ClassLoader classLoader) {
        try {
            var activityManagerWrapperClazz = classLoader.loadClass("com.android.systemui.shared.recents.system.ActivityManagerWrapper");
            var mGetRecentTasksForceIncludingTaskIdIfValid = activityManagerWrapperClazz.getDeclaredMethod("getRecentTasksForceIncludingTaskIdIfValid", int.class, int.class, int.class, java.util.Set.class, boolean.class);
            hook(mGetRecentTasksForceIncludingTaskIdIfValid, GetRecentTasksForceIncludingTaskIdIfValidHooker.class);
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            module.log("hook ActivityManagerWrapper failed", e);
        }
    }

    private void hookInputEventManagerImpl(ClassLoader classLoader) {
        try {
            var inputEventManagerImplClazz = classLoader.loadClass("android.view.InputEventManagerImpl");
            var method = inputEventManagerImplClazz.getDeclaredMethod("logOnInputEvent", InputEvent.class, String.class);
            hook(method, SkipHooker.class);
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            module.log("hook InputEventManagerImpl failed", e);
        }
    }

    private void hookPointerLocationViewInjector(ClassLoader classLoader) {
        try {
            var pointerLocationViewInjectorClazz = classLoader.loadClass("com.android.internal.widget.PointerLocationViewInjector");
            var method = pointerLocationViewInjectorClazz.getDeclaredMethod("logOnMotionEvent", MotionEvent.class);
            hook(method, SkipHooker.class);
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            module.log("hook PointerLocationViewInjector failed", e);
        }
    }

    @XposedHooker
    private static class GetRecentTasksForceIncludingTaskIdIfValidHooker implements Hooker {
        @BeforeInvocation
        public static void before(@NonNull BeforeHookCallback callback) {
            callback.getArgs()[4] = false;
        }
    }

    @XposedHooker
    private static class SkipHooker implements Hooker {
        @BeforeInvocation
        public static void before(@NonNull BeforeHookCallback callback) {
            callback.returnAndSkip(null);
        }
    }

}
