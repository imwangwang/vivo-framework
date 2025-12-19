package com.vivo.common.widget;

import android.app.ActivityThread;
import android.appwidget.IVivoAppWidgetContext;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/* loaded from: classes.dex */
public final class AppWidgetContextImpl implements IVivoAppWidgetContext {
    private static IVivoAppWidgetContext mInstance = null;
    private final String TAG = "FtAppWidgetContext";
    private List<String> mWidgetsList = Collections.synchronizedList(new ArrayList());
    private List<String> mUpgradeWidgetsList = Collections.synchronizedList(new ArrayList());
    private Set<String> mCustomerWidgetsList = Collections.synchronizedSet(new HashSet());
    private Set<String> mCustomerUpgradeWidgetsList = Collections.synchronizedSet(new HashSet());

    private AppWidgetContextImpl() {
        this.mWidgetsList.add("com.vivo.magic.clockweathermusic");
        this.mWidgetsList.add("com.vivo.magic.note");
        this.mWidgetsList.add("com.vivo.magic.manager");
        this.mWidgetsList.add("com.vivo.dream.clock");
        this.mWidgetsList.add("com.vivo.dream.music");
        this.mWidgetsList.add("com.vivo.dream.weather");
        this.mWidgetsList.add("com.vivo.dream.note");
        this.mWidgetsList.add("com.vivo.dream.manager");
        this.mWidgetsList.add("com.vivo.simpleclock");
        this.mWidgetsList.add("com.vivo.simplemusic");
        this.mWidgetsList.add("com.vivo.simpleweather");
        this.mWidgetsList.add("com.android.contacts.contactsstaredwidget");
        this.mWidgetsList.add("com.android.providers.calendar");
        this.mWidgetsList.add("com.bbk.photoframewidget");
        this.mWidgetsList.add("com.vivo.browser");
        this.mWidgetsList.add("com.iqoo.secure");
        this.mWidgetsList.add("com.vivo.simpleweather.mix");
        this.mWidgetsList.add("com.vivo.magic.clock");
        this.mWidgetsList.add("com.vivo.magic.music");
        this.mWidgetsList.add("com.vivo.widget.calendar");
        this.mWidgetsList.add("com.vivo.doubletimezoneclock");
        this.mWidgetsList.add("com.vivo.puresearch");
        this.mWidgetsList.add("com.vivo.musicwidgetmix");
        this.mWidgetsList.add("com.vivo.timerwidget");
        this.mWidgetsList.add("com.vivo.widgetweather");
        this.mWidgetsList.add("com.vivo.widget.timemanager");
        this.mWidgetsList.add("com.vivo.widget.gallery");
        this.mWidgetsList.add("com.vivo.widget.cleanspeed");
        this.mWidgetsList.add("com.vivo.devicepower");
        this.mWidgetsList.add("com.vivo.desktopstickers");
        this.mWidgetsList.add("com.vivo.recorderwidget");
        this.mWidgetsList.add("com.sina.news.vivo.widget");
        this.mWidgetsList.add("com.vivo.widget.vhome");
        this.mWidgetsList.add("com.vivo.videowidgetmix");
        this.mWidgetsList.add("com.vivo.healthwidget");
        this.mWidgetsList.add("com.vivo.familycare.widget");
        this.mWidgetsList.add("com.vivo.countdownwidget");
        this.mWidgetsList.add("com.vivo.browser.novel.widget");
        this.mWidgetsList.add("cn.com.omronhealthcare.omronplus.vivo");
        this.mWidgetsList.add("com.android.notes");
        this.mWidgetsList.add("com.vivo.game.card");
        this.mWidgetsList.add("com.vivo.game.tgp");
        this.mWidgetsList.add("com.vivo.launchercopilot");
        this.mWidgetsList.add("com.vivo.cardstore");
        this.mUpgradeWidgetsList.add("com.iqoo.secure");
        this.mUpgradeWidgetsList.add("com.vivo.browser");
        this.mUpgradeWidgetsList.add("com.vivo.doubletimezoneclock");
        this.mUpgradeWidgetsList.add("com.vivo.puresearch");
        this.mUpgradeWidgetsList.add("com.vivo.desktopstickers");
        this.mUpgradeWidgetsList.add("cn.com.omronhealthcare.omronplus.vivo");
    }

    public static synchronized IVivoAppWidgetContext getInstance() {
        if (mInstance == null) {
            mInstance = new AppWidgetContextImpl();
        }
        return mInstance;
    }

    public Context newWidgetContext(Context context, ApplicationInfo application) {
        try {
            if (!this.mWidgetsList.contains(application.packageName) && !this.mCustomerWidgetsList.contains(application.packageName)) {
                return context;
            }
            VLog.v("FtAppWidgetContext", "Appwidget has custom view, package name: " + application.packageName);
            return new AppWidgetContextWrapper(context, context.createApplicationContext(application, 3));
        } catch (PackageManager.NameNotFoundException e) {
            VLog.e("FtAppWidgetContext", "Appwidget Package name " + application.packageName + " not found");
            return context;
        }
    }

    public boolean isUpgradeApp(String packageName) {
        if (this.mUpgradeWidgetsList.contains(packageName) || this.mCustomerUpgradeWidgetsList.contains(packageName)) {
            return true;
        }
        return false;
    }

    public void addUpgradeApp(String packageName) {
        if (!this.mUpgradeWidgetsList.contains(packageName)) {
            this.mUpgradeWidgetsList.add(packageName);
        }
    }

    public void removeUpgradeApp(String packageName) {
        if (this.mUpgradeWidgetsList.contains(packageName)) {
            this.mUpgradeWidgetsList.remove(packageName);
        }
        if (this.mCustomerUpgradeWidgetsList.contains(packageName)) {
            this.mCustomerUpgradeWidgetsList.remove(packageName);
        }
    }

    public void addCustomViewApp(String packageName) {
        if (!this.mWidgetsList.contains(packageName)) {
            this.mWidgetsList.add(packageName);
        }
    }

    public void removeCustomViewApp(String packageName) {
        if (this.mWidgetsList.contains(packageName)) {
            VLog.i("FtAppWidgetContext", " removeCustomViewApp: " + packageName);
            this.mWidgetsList.remove(packageName);
        }
        if (this.mCustomerWidgetsList.contains(packageName)) {
            this.mCustomerWidgetsList.remove(packageName);
        }
    }

    public void onUpdateVivoWidgetCustomerWhiteList(Set<String> customerWhiteList, boolean addOrRemove) {
        if (customerWhiteList != null && !customerWhiteList.isEmpty()) {
            if (addOrRemove) {
                this.mCustomerWidgetsList.addAll(customerWhiteList);
            } else {
                this.mCustomerWidgetsList.removeAll(customerWhiteList);
            }
        }
    }

    public void onUpdateVivoWidgetCustomerUpgradeWhiteList(Set<String> customerUpgradeWhiteList, boolean addOrRemove) {
        if (customerUpgradeWhiteList != null && !customerUpgradeWhiteList.isEmpty()) {
            if (addOrRemove) {
                this.mCustomerUpgradeWidgetsList.addAll(customerUpgradeWhiteList);
            } else {
                this.mCustomerUpgradeWidgetsList.removeAll(customerUpgradeWhiteList);
            }
        }
    }

    private static class AppWidgetContextWrapper extends ContextWrapper {
        private final Context mBaseContext;

        public AppWidgetContextWrapper(Context context, Context resourceContext) {
            super(resourceContext);
            this.mBaseContext = context;
        }

        @Override // android.content.ContextWrapper, android.content.Context
        public Context getApplicationContext() {
            Context applicationCtx = this.mBaseContext.getApplicationContext();
            return applicationCtx == null ? ActivityThread.currentApplication() : applicationCtx;
        }
    }

    public boolean isCustomContextWidget(String pkg) {
        if (pkg == null) {
            return false;
        }
        return this.mWidgetsList.contains(pkg) || this.mCustomerWidgetsList.contains(pkg);
    }
}
