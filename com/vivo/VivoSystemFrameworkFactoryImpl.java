package com.vivo;

import android.animation.Animator;
import android.animation.IVivoAnimator;
import android.animation.VivoAnimatorImpl;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.ActivityThread;
import android.app.ApplicationErrorReport;
import android.app.Dialog;
import android.app.IVivoActivity;
import android.app.IVivoActivityManager;
import android.app.IVivoActivityThread;
import android.app.IVivoAlertDialogBuilder;
import android.app.IVivoAppBindData;
import android.app.IVivoApplicationContentResolver;
import android.app.IVivoArgsSuffix;
import android.app.IVivoBaseCanvas;
import android.app.IVivoBaseRecordingCanvas;
import android.app.IVivoContextImpl;
import android.app.IVivoCrashInfo;
import android.app.IVivoDialog;
import android.app.IVivoNotificationManager;
import android.app.IVivoResourcesManager;
import android.app.IVivoStatusBarManager;
import android.app.IVivoWallpaperManager;
import android.app.StatusBarManager;
import android.app.VivoActivityImpl;
import android.app.VivoActivityManagerImpl;
import android.app.VivoActivityThreadImpl;
import android.app.VivoAlertDialogBuilderImpl;
import android.app.VivoAppBindDataImpl;
import android.app.VivoApplicationContentResolverImpl;
import android.app.VivoArgsImpl;
import android.app.VivoBaseCanvasImpl;
import android.app.VivoBaseRecordingCanvasImpl;
import android.app.VivoContextImplImpl;
import android.app.VivoCrashInfoImpl;
import android.app.VivoDialogImpl;
import android.app.VivoNotificationManagerImpl;
import android.app.VivoResourcesManagerImpl;
import android.app.VivoStatusBarManagerImpl;
import android.app.VivoWallpaperManagerImpl;
import android.app.admin.IDevicePolicyManager;
import android.app.admin.IVivoCustomDevicePolicyManager;
import android.app.admin.VivoCustomDevicePolicyManagerImpl;
import android.app.backup.IVivoBackupAgent;
import android.app.backup.IVivoFullBackup;
import android.app.backup.VivoBackupAgentImpl;
import android.app.backup.VivoFullBackupImpl;
import android.appwidget.IVivoAppWidgetContext;
import android.content.ComponentName;
import android.content.Context;
import android.content.IVivoClipboardManager;
import android.content.IVivoContentProvider;
import android.content.IVivoIntent;
import android.content.VivoClipboardManagerImpl;
import android.content.VivoContentProviderImpl;
import android.content.VivoIntentImpl;
import android.content.pm.IVivoPackageItemInfo;
import android.content.pm.VivoPackageItemInfoImpl;
import android.content.res.IVivoConfiguration;
import android.content.res.IVivoNightModeConfiguration;
import android.content.res.IVivoResources;
import android.content.res.IVivoResourcesImpl;
import android.content.res.Resources;
import android.content.res.ResourcesImpl;
import android.content.res.VivoConfigurationImpl;
import android.content.res.VivoNightModeConfigurationImpl;
import android.content.res.VivoResourcesImpl;
import android.content.res.VivoResourcesImplImpl;
import android.graphics.Bitmap;
import android.graphics.IVivoBitmap;
import android.graphics.VivoBitmapImpl;
import android.graphics.drawable.IVivoDrawableInflater;
import android.graphics.drawable.VivoDrawableInflaterImpl;
import android.graphics.text.fontsymbol.FontSymbolSetting;
import android.hardware.IVivoSensorEventQueue;
import android.hardware.IVivoSystemSensorManager;
import android.hardware.VivoSensorEventQueueImpl;
import android.hardware.VivoSystemSensorManagerImpl;
import android.hardware.input.IInputManager;
import android.hardware.input.IVivoInputManager;
import android.hardware.input.IVivoInputManagerGlobal;
import android.hardware.input.IVivoInputManagerImpl;
import android.hardware.input.VivoInputManagerGlobalImpl;
import android.location.IVivoLocation;
import android.location.VivoLocationImpl;
import android.media.IVivoAudioRecord;
import android.media.IVivoMediaPlayer;
import android.media.MediaPlayer;
import android.media.VivoAudioRecordImpl;
import android.media.VivoMediaPlayerImpl;
import android.os.IVivoLooper;
import android.os.VivoLooperImpl;
import android.os.storage.IVivoStorageManager;
import android.os.storage.VivoStorageManagerImpl;
import android.preference.DialogPreference;
import android.preference.IVivoDialogPreference;
import android.preference.IVivoEditTextPreference;
import android.preference.IVivoPreference;
import android.preference.IVivoPreferenceScreen;
import android.preference.Preference;
import android.preference.PreferenceScreen;
import android.preference.VivoDialogPreferenceImpl;
import android.preference.VivoEditTextPreferenceImpl;
import android.preference.VivoPreferenceImpl;
import android.preference.VivoPreferenceScreenImpl;
import android.provider.IVivoSettings;
import android.provider.VivoSettingsImpl;
import android.service.notification.IVivoZenModeConfig;
import android.service.notification.VivoZenModeConfigImpl;
import android.util.IVivoApkSignatureVerifier;
import android.util.IVivoDomainHelper;
import android.util.IVivoNtpTrustedTime;
import android.util.Log;
import android.util.NtpTrustedTime;
import android.util.VivoApkSignatureVerifierImpl;
import android.util.VivoDomainHelperImpl;
import android.util.VivoNtpTrustedTimeImpl;
import android.view.Choreographer;
import android.view.IVivoChoreographer;
import android.view.IVivoInputEventReceiver;
import android.view.IVivoInsetsController;
import android.view.IVivoLayoutParams;
import android.view.IVivoSurfaceView;
import android.view.IVivoVelocityTracker;
import android.view.IVivoView;
import android.view.IVivoViewGroup;
import android.view.IVivoViewRootImpl;
import android.view.IVivoViewTreeObserver;
import android.view.IVivoWindowLayout;
import android.view.InputChannel;
import android.view.SurfaceView;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewRootImpl;
import android.view.ViewTreeObserver;
import android.view.VivoChoreographerImpl;
import android.view.VivoInputEventReceiverImpl;
import android.view.VivoInsetsControllerImpl;
import android.view.VivoLayoutParamsImpl;
import android.view.VivoSurfaceViewImpl;
import android.view.VivoVelocityTrackerImpl;
import android.view.VivoViewGroupImpl;
import android.view.VivoViewImpl;
import android.view.VivoViewRootImplImpl;
import android.view.VivoViewTreeObserverImpl;
import android.view.VivoWindowLayout;
import android.view.WindowLayout;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.IVivoAnimation;
import android.view.animation.IVivoAnimationUtils;
import android.view.animation.VivoAnimationImpl;
import android.view.animation.VivoAnimationUtilsImpl;
import android.view.inputmethod.IVivoInputMethodManager;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.VivoInputMethodManagerImpl;
import android.view.textclassifier.IVivoTextClassification;
import android.view.textclassifier.VivoTextClassificationImpl;
import android.widget.Editor;
import android.widget.IFontSymbol;
import android.widget.IVivoAbsListView;
import android.widget.IVivoEditor;
import android.widget.IVivoMagnifier;
import android.widget.IVivoScrollView;
import android.widget.IVivoTextView;
import android.widget.IVivoTextViewOnReceiveContentListener;
import android.widget.TextView;
import android.widget.VivoAbsListViewImpl;
import android.widget.VivoEditorImpl;
import android.widget.VivoMagnifierImpl;
import android.widget.VivoScrollViewImpl;
import android.widget.VivoTextViewImpl;
import android.widget.VivoTextViewOnReceiveContentListenerImpl;
import com.android.internal.accessibility.IVivoAccessibilityShortcutController;
import com.android.internal.accessibility.VivoAccessibilityShortcutControllerImpl;
import com.android.internal.app.IVivoAlertController;
import com.android.internal.app.IVivoSuggestedLocaleAdapter;
import com.android.internal.app.VivoAlertControllerImpl;
import com.android.internal.app.VivoSuggestedLocaleAdapterImpl;
import com.android.internal.os.IVivoRuntimeInit;
import com.android.internal.os.IVivoStats;
import com.android.internal.os.IVivoZygoteInit;
import com.android.internal.os.VivoRuntimeInitImpl;
import com.android.internal.os.VivoZygoteInitImpl;
import com.android.internal.policy.DecorView;
import com.android.internal.policy.IVivoDecorView;
import com.android.internal.policy.IVivoPhoneWindow;
import com.android.internal.policy.PhoneWindow;
import com.android.internal.policy.VivoDecorViewImpl;
import com.android.internal.policy.VivoPhoneWindowImpl;
import com.android.internal.widget.IVivoFloatingToolbar;
import com.android.internal.widget.VivoFloatingToolbarImpl;
import com.android.internal.widget.floatingtoolbar.FloatingToolbarPopup;
import com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup;
import com.android.server.IVivoBootReceiver;
import com.android.server.IVivoSystemConfig;
import com.android.server.VivoBootReceiverImpl;
import com.android.server.VivoSystemConfigImpl;
import com.vivo.camera.IVivoCameraAction;
import com.vivo.camera.VivoCameraActionCreator;
import com.vivo.clipboard.VivoSupClipboardServiceImpl;
import com.vivo.common.widget.AppWidgetContextImpl;
import com.vivo.framework.pem.VivoStatsImpl;
import com.vivo.perf.bigdata.IVivoPerfBigdata;
import com.vivo.perf.bigdata.VivoPerfBigdataImpl;
import com.vivo.softopt.ISoftFPSAnimationMnger;
import com.vivo.softopt.ISoftFPSGlobal;
import com.vivo.softopt.ISoftFPSManager;
import com.vivo.softopt.ISoftFPSViewSelfManager;
import com.vivo.superprocess.IVivoSpManagerApp;
import com.vivo.superprocess.SpManagerApp;
import com.vivo.vspa.promotion.PromotionManager;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import vivo.app.clipboard.IVivoSupClipboardService;

/* loaded from: classes.dex */
public class VivoSystemFrameworkFactoryImpl extends VivoSystemFrameworkFactory {
    private static ISoftFPSAnimationMnger mSoftFPSAniMngerStatic;
    private static ISoftFPSGlobal mSoftFPSGlobalStatic;

    public IVivoViewGroup createVivoViewGroup(ViewGroup viewGroup) {
        IVivoViewGroup vivoViewGroup = new VivoViewGroupImpl(viewGroup);
        return vivoViewGroup;
    }

    public IVivoPerfBigdata createVivoPerfBigdata() {
        return VivoPerfBigdataImpl.getInstance();
    }

    public IVivoAnimationUtils createVivoAnimationUtils() {
        IVivoAnimationUtils vivoAnimationUtils = new VivoAnimationUtilsImpl();
        return vivoAnimationUtils;
    }

    public IVivoResources createVivoResources(Resources resources) {
        IVivoResources vivoResources = new VivoResourcesImpl(resources);
        return vivoResources;
    }

    public IVivoResourcesImpl createVivoResourcesImpl(ResourcesImpl resourcesImpl) {
        IVivoResourcesImpl vivoResourcesImpl = new VivoResourcesImplImpl(resourcesImpl);
        return vivoResourcesImpl;
    }

    public IVivoConfiguration createVivoConfiguration() {
        IVivoConfiguration vivoConfiguration = new VivoConfigurationImpl();
        return vivoConfiguration;
    }

    public IVivoResourcesManager createVivoResourcesManager() {
        IVivoResourcesManager vivoResourcesManager = new VivoResourcesManagerImpl();
        return vivoResourcesManager;
    }

    public IVivoPackageItemInfo createVivoPackageItemInfo() {
        IVivoPackageItemInfo vivoPackageItemInfo = new VivoPackageItemInfoImpl();
        return vivoPackageItemInfo;
    }

    public IVivoViewRootImpl createVivoViewRootImpl(ViewRootImpl viewRootImpl) {
        IVivoViewRootImpl vivoViewRootImpl = new VivoViewRootImplImpl(viewRootImpl);
        return vivoViewRootImpl;
    }

    public IVivoMediaPlayer createVivoMediaPlayer(MediaPlayer mp) {
        IVivoMediaPlayer vivomp = new VivoMediaPlayerImpl(mp);
        return vivomp;
    }

    public IVivoAudioRecord createVivoAudioRecordImpl() {
        IVivoAudioRecord vivoAudioRecord = new VivoAudioRecordImpl();
        return vivoAudioRecord;
    }

    public IVivoSuggestedLocaleAdapter createVivoSuggestedLocaleAdapter() {
        IVivoSuggestedLocaleAdapter vivoSuggestedLocaleAdapter = new VivoSuggestedLocaleAdapterImpl();
        return vivoSuggestedLocaleAdapter;
    }

    public IVivoAlertDialogBuilder createVivoAlertDialogBuilder() {
        IVivoAlertDialogBuilder vivoAlertDialogBuilder = new VivoAlertDialogBuilderImpl();
        return vivoAlertDialogBuilder;
    }

    public IVivoDialog createVivoDialog(Dialog dialog) {
        IVivoDialog vivoDialog = new VivoDialogImpl(dialog);
        return vivoDialog;
    }

    public IVivoEditTextPreference createVivoEditTextPreference(Context context) {
        IVivoEditTextPreference vivoEditTextPreference = new VivoEditTextPreferenceImpl(context);
        return vivoEditTextPreference;
    }

    public IVivoDialogPreference createVivoDialogPreference(DialogPreference dialogPreference, Context context) {
        IVivoDialogPreference vivoDialogPreference = new VivoDialogPreferenceImpl(dialogPreference, context);
        return vivoDialogPreference;
    }

    public IVivoPreference createVivoPreference(Preference preference) {
        IVivoPreference vivoPreference = new VivoPreferenceImpl(preference);
        return vivoPreference;
    }

    public IVivoPreferenceScreen createVivoPreferenceScreen(PreferenceScreen preferenceScreen, Context context) {
        IVivoPreferenceScreen vivoPreferenceScreen = new VivoPreferenceScreenImpl(preferenceScreen, context);
        return vivoPreferenceScreen;
    }

    public IVivoView createVivoView(View view) {
        IVivoView vivoView = new VivoViewImpl(view);
        return vivoView;
    }

    public IVivoAbsListView createVivoAbsListView() {
        IVivoAbsListView vivoAbsListView = new VivoAbsListViewImpl();
        return vivoAbsListView;
    }

    public List<IVivoCameraAction> createVivoCameraActionList(Context context) {
        return VivoCameraActionCreator.createVivoCameraActionList(context);
    }

    public IVivoAnimation createVivoAnimation(Animation animation) {
        IVivoAnimation vivoAnimation = new VivoAnimationImpl(animation);
        return vivoAnimation;
    }

    public IVivoBitmap createVivoBitmap(Bitmap bitmap) {
        IVivoBitmap vivoBitmap = new VivoBitmapImpl(bitmap);
        return vivoBitmap;
    }

    public IVivoNightModeConfiguration createVivoNightModeConfiguration() {
        IVivoNightModeConfiguration vivoNightModeConfig = new VivoNightModeConfigurationImpl();
        return vivoNightModeConfig;
    }

    public IVivoBaseCanvas createVivoBaseCanvas() {
        IVivoBaseCanvas vivoBaseCanvas = new VivoBaseCanvasImpl();
        return vivoBaseCanvas;
    }

    public IVivoBaseRecordingCanvas createVivoBaseRecordingCanvas() {
        IVivoBaseRecordingCanvas vivoBaseRecordingCanvas = new VivoBaseRecordingCanvasImpl();
        return vivoBaseRecordingCanvas;
    }

    public IVivoRuntimeInit createVivoRuntimeInit() {
        IVivoRuntimeInit vivoRuntimeInit = new VivoRuntimeInitImpl();
        return vivoRuntimeInit;
    }

    public IVivoTextView createVivoTextView(TextView textView) {
        IVivoTextView vivoTextView = new VivoTextViewImpl(textView);
        return vivoTextView;
    }

    public IVivoEditor createVivoEditor(Editor editor, TextView textView) {
        IVivoEditor vivoEditor = new VivoEditorImpl(editor, textView);
        return vivoEditor;
    }

    public IVivoSettings createVivoSettings() {
        IVivoSettings vivoSettings = new VivoSettingsImpl();
        return vivoSettings;
    }

    public IVivoLocation createVivoLocation() {
        IVivoLocation vivoLocation = new VivoLocationImpl();
        return vivoLocation;
    }

    public IVivoPhoneWindow createVivoPhoneWindow(PhoneWindow phoneWindow, ComponentName componentName) {
        IVivoPhoneWindow vivoPhoneWindow = new VivoPhoneWindowImpl(phoneWindow, componentName);
        return vivoPhoneWindow;
    }

    public IVivoStatusBarManager createVivoStatusBarManager(StatusBarManager statusBarManager) {
        IVivoStatusBarManager vivoStatusBarManager = new VivoStatusBarManagerImpl(statusBarManager);
        return vivoStatusBarManager;
    }

    public IVivoLayoutParams createVivoLayoutParams(WindowManager.LayoutParams layoutParams) {
        IVivoLayoutParams vivoLayoutParams = new VivoLayoutParamsImpl(layoutParams);
        return vivoLayoutParams;
    }

    public IVivoSensorEventQueue createVivoSensorEventQueueImpl() {
        IVivoSensorEventQueue vivoSensorEventQueue = new VivoSensorEventQueueImpl();
        return vivoSensorEventQueue;
    }

    public IVivoSystemSensorManager createVivoSystemSensorManagerImpl() {
        IVivoSystemSensorManager vivoSystemSensorManager = new VivoSystemSensorManagerImpl();
        return vivoSystemSensorManager;
    }

    public IVivoDecorView createVivoDecorView(DecorView decorView) {
        IVivoDecorView vivoDecorView = new VivoDecorViewImpl(decorView);
        return vivoDecorView;
    }

    public IVivoAnimator createVivoAnimator(Animator animator) {
        IVivoAnimator vivoAnimator = new VivoAnimatorImpl(animator);
        return vivoAnimator;
    }

    public PromotionManager createPromotionManager() {
        return PromotionManager.getInstance();
    }

    public IVivoSurfaceView createVivoSurfaceView(SurfaceView surfaceView) {
        IVivoSurfaceView vivoSurfaceView = new VivoSurfaceViewImpl(surfaceView);
        return vivoSurfaceView;
    }

    public IVivoFloatingToolbar createVivoFloatingToolbar() {
        IVivoFloatingToolbar vivoFloatingToolbar = new VivoFloatingToolbarImpl();
        return vivoFloatingToolbar;
    }

    public IVivoTextClassification createVivoTextClassification() {
        IVivoTextClassification vivoTextClassification = new VivoTextClassificationImpl();
        return vivoTextClassification;
    }

    public IVivoAlertController createVivoAlertController() {
        return new VivoAlertControllerImpl();
    }

    public IVivoZygoteInit createVivoZygoteInit() {
        IVivoZygoteInit vivoZygoteInit = new VivoZygoteInitImpl();
        return vivoZygoteInit;
    }

    public IVivoContextImpl createVivoContextImpl() {
        IVivoContextImpl vivoContextImplImpl = new VivoContextImplImpl();
        return vivoContextImplImpl;
    }

    public IVivoAppBindData createVivoAppBindDataImpl() {
        IVivoAppBindData vivoAppBindDataImpl = new VivoAppBindDataImpl();
        return vivoAppBindDataImpl;
    }

    public IVivoApplicationContentResolver createVivoApplicationContentResolverImpl() {
        IVivoApplicationContentResolver vivoApplicationContentResolverImpl = new VivoApplicationContentResolverImpl();
        return vivoApplicationContentResolverImpl;
    }

    public IVivoAppWidgetContext createAppWidgetContext() {
        return AppWidgetContextImpl.getInstance();
    }

    public FloatingToolbarPopup createVivoLocalFloatingToolbarPopup(Context context, View parent) {
        return new VivoLocalFloatingToolbarPopup(context, parent);
    }

    public IVivoDrawableInflater createVivoDrawableInflater() {
        IVivoDrawableInflater vivoDrawableInflater = new VivoDrawableInflaterImpl();
        return vivoDrawableInflater;
    }

    public IVivoSupClipboardService createVivoSupClipboardService() {
        return new VivoSupClipboardServiceImpl();
    }

    public IVivoSpManagerApp createVivoSpManagerApp() {
        return SpManagerApp.getInstance();
    }

    public IVivoCrashInfo createVivoCrashInfo(ApplicationErrorReport.CrashInfo crashInfo) {
        return new VivoCrashInfoImpl(crashInfo);
    }

    public IVivoActivityThread createVivoActivityThreadImpl(ActivityThread thread) {
        IVivoActivityThread vivoActivityThreadImpl = new VivoActivityThreadImpl(thread);
        return vivoActivityThreadImpl;
    }

    public IVivoBackupAgent createVivoBackupAgent() {
        IVivoBackupAgent vivoBackupAgent = new VivoBackupAgentImpl();
        return vivoBackupAgent;
    }

    public IVivoFullBackup createVivoFullBackup() {
        IVivoFullBackup vivoFullBackup = new VivoFullBackupImpl();
        return vivoFullBackup;
    }

    public IVivoIntent createVivoIntentImpl() {
        IVivoIntent vivoIntentImpl = new VivoIntentImpl();
        return vivoIntentImpl;
    }

    public IVivoSystemConfig createVivoSystemConfig() {
        IVivoSystemConfig vivoSystemConfig = new VivoSystemConfigImpl();
        return vivoSystemConfig;
    }

    public IVivoContentProvider createVivoContentProvider() {
        IVivoContentProvider vivoContentProvider = new VivoContentProviderImpl();
        return vivoContentProvider;
    }

    public IVivoActivity createVivoActivity(Activity activity) {
        IVivoActivity vivoActivity = new VivoActivityImpl(activity);
        return vivoActivity;
    }

    public IVivoInputEventReceiver createVivoInputEventReceiver(InputChannel inputChannel) {
        IVivoInputEventReceiver vivoInputEventReceiver = new VivoInputEventReceiverImpl(inputChannel);
        return vivoInputEventReceiver;
    }

    public IVivoInputManager createVivoInputManager(IInputManager im) {
        return new IVivoInputManagerImpl(im);
    }

    public IVivoInputManagerGlobal createVivoInputManagerGlobal(IInputManager im) {
        return new VivoInputManagerGlobalImpl(im);
    }

    public IVivoArgsSuffix createVivoArgs() {
        return new VivoArgsImpl();
    }

    public IVivoNotificationManager createVivoNotificationManager() {
        return new VivoNotificationManagerImpl();
    }

    public IVivoZenModeConfig createVivoZenModeConfig() {
        return new VivoZenModeConfigImpl();
    }

    public IVivoStats createVivoStats() {
        IVivoStats vivoStats = VivoStatsImpl.getInstance();
        return vivoStats;
    }

    public IVivoWallpaperManager createVivoWallpaperManager() {
        IVivoWallpaperManager vivoWallpaperManager = new VivoWallpaperManagerImpl();
        return vivoWallpaperManager;
    }

    public IVivoViewTreeObserver createVivoViewTreeObserver(ViewTreeObserver viewTreeObserver) {
        IVivoViewTreeObserver vivoViewTreeObserver = new VivoViewTreeObserverImpl(viewTreeObserver);
        return vivoViewTreeObserver;
    }

    public IVivoMagnifier createVivoMagnifier() {
        IVivoMagnifier vivoMagnifier = new VivoMagnifierImpl();
        return vivoMagnifier;
    }

    public IVivoTextViewOnReceiveContentListener createVivoTextViewOnReceiveContentListener() {
        IVivoTextViewOnReceiveContentListener vivoContentListener = new VivoTextViewOnReceiveContentListenerImpl();
        return vivoContentListener;
    }

    public IVivoNtpTrustedTime createVivoNtpTrustedTime(Context context, NtpTrustedTime ntpTime) {
        IVivoNtpTrustedTime vivoNtpTrustedTime = new VivoNtpTrustedTimeImpl(context, ntpTime);
        return vivoNtpTrustedTime;
    }

    public IVivoDomainHelper createVivoDomainHelper() {
        IVivoDomainHelper vivoDomainHelper = VivoDomainHelperImpl.getInstance();
        return vivoDomainHelper;
    }

    public IVivoInputMethodManager createVivoInputMethodManager(InputMethodManager manager) {
        IVivoInputMethodManager vivoInputMethodManager = new VivoInputMethodManagerImpl(manager);
        return vivoInputMethodManager;
    }

    public IVivoWindowLayout createVivoWindowLayout(WindowLayout windowLayout) {
        IVivoWindowLayout vivoWindowLayout = new VivoWindowLayout(windowLayout);
        return vivoWindowLayout;
    }

    public IVivoActivityManager createVivoActivityManager(ActivityManager activityManager) {
        IVivoActivityManager vivoActivityManager = new VivoActivityManagerImpl(activityManager);
        return vivoActivityManager;
    }

    public IVivoVelocityTracker createVivoVelocityTrakcer(VelocityTracker velocityTracker) {
        return new VivoVelocityTrackerImpl(velocityTracker);
    }

    public IVivoLooper createVivoLooper() {
        return new VivoLooperImpl();
    }

    public IVivoBootReceiver createVivoBootReceiver() {
        IVivoBootReceiver vivoBootReceiver = new VivoBootReceiverImpl();
        return vivoBootReceiver;
    }

    public IVivoAccessibilityShortcutController createVivoAccessibilityShortcutController(Context context) {
        IVivoAccessibilityShortcutController vivoAccessibilityShortcutController = new VivoAccessibilityShortcutControllerImpl(context);
        return vivoAccessibilityShortcutController;
    }

    public IVivoStorageManager createVivoStorageManagerImpl() {
        IVivoStorageManager vivoStorageManager = new VivoStorageManagerImpl();
        return vivoStorageManager;
    }

    public IVivoApkSignatureVerifier createVivoApkSignatureVerifier() {
        IVivoApkSignatureVerifier vivoApkSignatureVerifier = new VivoApkSignatureVerifierImpl();
        return vivoApkSignatureVerifier;
    }

    public IVivoScrollView createVivoScrollView(Context mContext) {
        IVivoScrollView vivoScrollView = new VivoScrollViewImpl(mContext);
        return vivoScrollView;
    }

    public IVivoInsetsController createVivoInsetsController() {
        IVivoInsetsController vivoInsetsController = new VivoInsetsControllerImpl();
        return vivoInsetsController;
    }

    public IVivoCustomDevicePolicyManager createVivoCustomDevicePolicyManagerImpl(Context context, IDevicePolicyManager dpm) {
        IVivoCustomDevicePolicyManager vivoCustomDevicePolicyManager = new VivoCustomDevicePolicyManagerImpl(context, dpm);
        return vivoCustomDevicePolicyManager;
    }

    public IVivoChoreographer createVivoChoreographer(Choreographer choreographer) {
        return new VivoChoreographerImpl(choreographer);
    }

    public IVivoClipboardManager createVivoClipboardManager() {
        return new VivoClipboardManagerImpl();
    }

    public ISoftFPSManager createVivoSoftFPSManager(ClassLoader loader) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        try {
            Class<?> clazz = loader.loadClass("com.vivo.softopt.SoftFPSManagerImpl");
            Constructor<?> constructor = clazz.getDeclaredConstructor(new Class[0]);
            ISoftFPSManager instance = (ISoftFPSManager) constructor.newInstance(new Object[0]);
            return instance;
        } catch (Error ex) {
            Log.w("VivoSystemFrameworkFactory", "createVivoSoftFPSManager loader: " + loader);
            Log.w("VivoSystemFrameworkFactory", "ex: " + ex.getCause());
            return null;
        } catch (Exception e) {
            Log.w("VivoSystemFrameworkFactory", "createVivoSoftFPSManager loader: " + loader);
            Log.w("VivoSystemFrameworkFactory", "ex: " + e.getCause());
            return null;
        }
    }

    public ISoftFPSGlobal createVivoSoftFPSGlobal(ClassLoader loader) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        if (mSoftFPSGlobalStatic != null) {
            return mSoftFPSGlobalStatic;
        }
        try {
            Class<?> clazz = loader.loadClass("com.vivo.softopt.SoftFPSGlobalImpl");
            Method declaredMethod = clazz.getDeclaredMethod("getInstance", new Class[0]);
            declaredMethod.setAccessible(true);
            mSoftFPSGlobalStatic = (ISoftFPSGlobal) declaredMethod.invoke(null, null);
        } catch (Error ex) {
            Log.w("VivoSystemFrameworkFactory", "createVivoSoftFPSGlobal loader: " + loader);
            Log.w("VivoSystemFrameworkFactory", "ex: " + ex.getCause());
        } catch (Exception e) {
            Log.w("VivoSystemFrameworkFactory", "createVivoSoftFPSGlobal loader: " + loader);
            Log.w("VivoSystemFrameworkFactory", "ex: " + e);
        }
        return mSoftFPSGlobalStatic;
    }

    public ISoftFPSViewSelfManager createViewSoftManager(ClassLoader loader) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        try {
            Class<?> clazz = loader.loadClass("com.vivo.softopt.SoftFPSViewSelfManager");
            Constructor<?> constructor = clazz.getDeclaredConstructor(new Class[0]);
            ISoftFPSViewSelfManager instance = (ISoftFPSViewSelfManager) constructor.newInstance(new Object[0]);
            return instance;
        } catch (Error ex) {
            Log.w("VivoSystemFrameworkFactory", "createViewSoftManager loader: " + loader);
            Log.w("VivoSystemFrameworkFactory", "ex: " + ex.getCause());
            return null;
        } catch (Exception e) {
            Log.w("VivoSystemFrameworkFactory", "createViewSoftManager loader: " + loader);
            Log.w("VivoSystemFrameworkFactory", "ex: " + e.getCause());
            return null;
        }
    }

    public ISoftFPSAnimationMnger createVivoSoftAniManager(ClassLoader loader) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        if (mSoftFPSAniMngerStatic != null) {
            return mSoftFPSAniMngerStatic;
        }
        try {
            Class<?> clazz = loader.loadClass("com.vivo.softopt.SoftFPSAniMngerImpl");
            Method declaredMethod = clazz.getDeclaredMethod("getInstance", new Class[0]);
            declaredMethod.setAccessible(true);
            mSoftFPSAniMngerStatic = (ISoftFPSAnimationMnger) declaredMethod.invoke(null, null);
        } catch (Error ex) {
            Log.w("VivoSystemFrameworkFactory", "createVivoSoftAniManager loader: " + loader);
            Log.w("VivoSystemFrameworkFactory", "ex: " + ex.getCause());
        } catch (Exception e) {
            Log.w("VivoSystemFrameworkFactory", "createVivoSoftAniManager loader: " + loader);
            Log.w("VivoSystemFrameworkFactory", "ex: " + e);
        }
        return mSoftFPSAniMngerStatic;
    }

    public IFontSymbol createFontSymbol() {
        IFontSymbol symbolSetting = FontSymbolSetting.getInstance();
        return symbolSetting;
    }
}
