package com.vivo.framework.wifiview;

/* loaded from: classes.dex */
public class VivoWifiViewUtil {
    public static final int CONTROL_ALL = Integer.MAX_VALUE;
    public static final int CONTROL_NONE = 0;
    public static final String KEY_ACTIVITY_RESUME_TIME = "actResumeTs";
    public static final String KEY_ALIAS_ACTIVITY = "aliasActivity";
    public static final String KEY_APP_INIT_TIME = "appInitTs";
    public static final String KEY_CONTROL_ACTIVITY = "ctlActivity";
    public static final String KEY_MONITOR_APP = "monitorApp";
    public static final String KEY_TARGET_ACTIVITY = "targetActivity";
    public static final String KEY_VIEW = "view";
    public static final String KEY_VIEWINFO = "viewInfo";
    public static final String KEY_VISIBILITY = "visibility";

    public static class COMMONAPP {
        public static final String LAYOUT_FRAME = "android.widget.FrameLayout";
        public static final String LAYOUT_LINEAR = "android.widget.LinearLayout";
        public static final String LAYOUT_RELATIVE = "android.widget.RelativeLayout";
        public static final String VIEW_APPCOMPAT_TEXTVIEW = "androidx.appcompat.widget.AppCompatTextView";
        public static final String VIEW_IMAGEVIEW = "android.widget.ImageView";
        public static final String VIEW_TEXTVIEW = "android.widget.TextView";
        public static final String VIEW_VIEW = "android.view.View";
    }

    public static class DOUYIN {
        public static final String ACTIVITY_DOUYIN_CHATROOM = "com.ss.android.ugc.aweme.detail.ui.DetailActivity";
        public static final String ACTIVITY_DOUYIN_LIVE = "com.ss.android.ugc.aweme.live.LivePlayActivity";
        public static final String ACTIVITY_DOUYIN_MAIN = "com.ss.android.ugc.aweme.main.MainActivity";
        public static final String ACTIVITY_DOUYIN_SHORTVIDEO = "com.ss.android.ugc.aweme.splash.SplashActivity";
        public static final int DOUYIN_CONTROL_LIVE_DOUBLEBALL = 4;
        public static final int DOUYIN_CONTROL_NETBAD = 8;
        public static final int DOUYIN_CONTROL_SHORTVIDEO_DOUBLEBALL = 2;
        public static final int DOUYIN_CONTROL_TWINKLE = 1;
        public static final String PKG_DOUYIN = "com.ss.android.ugc.aweme";
        public static final String VIEW_DY_TEXTTIP_SIMPLE = ".DmtDefaultView";
        public static final String VIEW_LIVE_DOUBLEBALL = "com.bytedance.android.livesdk.chatroom.ui.LiveDoubleColorBallAnimationView";
        public static final String VIEW_LIVE_DOUBLEBALL_SIMPLE = ".LiveDoubleColorBallAnimationView";
        public static final String VIEW_SV_DOUBLEBALL = "com.bytedance.dux.drawable.DoubleColorBallAnimationView";
        public static final String VIEW_SV_DOUBLEBALL_PARENT = "com.bytedance.ies.dmt.ui.widget.DoubleColorBallAnimationView";
        public static final String VIEW_SV_DOUBLEBALL_SIMPLE = ".DoubleColorBallAnimationView";
        public static final String VIEW_SV_PROGRESS = "feed.ui.seekbar.CustomizedUISeekBar";
        public static final String VIEW_SV_WHITELINE = "com.ss.android.ugc.aweme.feed.widget.LineProgressBar";
        public static final String VIEW_SV_WHITELINE_SIMPLE = ".LineProgressBar";
        public static final String VIEW_TIP_CHECK_PARENT = "com.bytedance.ies.dmt.ui.widget.DmtStatusView";
        public static final String VIEW_TIP_NETERR = "com.bytedance.ies.dmt.ui.widget.DmtDefaultView";
        public static String errNet = "";
        public static String refreshNet = "";
    }

    public static class HUYA {
        public static final String ACTIVITY_LIVEROOM = "com.duowan.kiwi.liveroom.ChannelPage";
        public static final int HUYA_CONTROL_SLOW = 1;
        public static final String PKG_HUYA = "com.duowan.kiwi";
        public static final String VIEW_HUYA_LIVE_SLOW = "com.duowan.kiwi.status.impl.widget.AlertProgressSlow";
    }

    public static class JINRITOUTIAO {
        public static final String ACTIVITY_MAIN = "com.ss.android.article.news.activity.MainActivity";
        public static final String PKG_JINRITOUTIAO = "com.ss.android.article.news";
        public static final int TOUTIAO_CONTROL_HARDLOADING_BOTTOM = 4;
        public static final int TOUTIAO_CONTROL_HARDLOADING_MID = 2;
        public static final int TOUTIAO_CONTROL_PULLDOWNLOADING = 1;
        public static final String VIEW_TOUTIAO_HARDLOADING = "com.bytedance.article.common.ui.loading.TTFlashLoadingViewV2";
        public static final String VIEW_TOUTIAO_HARDLOADING_BTM = "com.bytedance.platform.raster.viewpool.cache.compat.MeasureOnceRelativeLayout2";
        public static final String VIEW_TOUTIAO_PULLDOWNLOADING = "com.ss.android.article.base.ui.SSAdLoadingLayout";
        public static String hardLoading = "";
    }

    public static class KUAISHOU {
        public static final String ACTIVITY_KUAISHOU_MAIN = "com.yxcorp.gifshow.HomeActivity";
        public static final int KUAISHOU_CONTROL_TWINKLE = 1;
        public static final String PKG_KUAISHOU = "com.smile.gifmaker";
        public static final String VIEW_KUAISHOU_TWINKLE = "com.yxcorp.gifshow.detail.view.SlidePlayVideoLoadingProgressBarV2";
        public static final String VIEW_KUAISHOU_TWINKLE_PARENT = "com.yxcorp.gifshow.detail.slideplay.TouchDelegateFrameLayout";
    }

    public static class PINDUODUO {
        public static final String ACTIVITY_COMMODITY_DETAIL = "com.xunmeng.pinduoduo.activity.NewPageActivity";
        public static final String ACTIVITY_HOME = "com.xunmeng.pinduoduo.ui.activity.HomeActivity";
        public static final int PDD_CONTROL_PULLDOWN_REFRESH = 1;
        public static final String PKG_PINDUODUO = "com.xunmeng.pinduoduo";
        public static final String VIEW_PDD_PULLDOWN_REFRESH = "com.xunmeng.pinduoduo.app_base_ui.widget.LoadingHeader";
        public static final String VIEW_PDD_PULLDOWN_REFRESH_PARENT = "com.xunmeng.pinduoduo.app_base_ui.widget.ProductListView";
    }

    public static class TXMEET {
        public static final String ACTIVITY_MEETING = "com.tencent.wemeet.sdk.meeting.inmeeting.InMeetingActivity";
        public static final String LAYOUT_TOAST = "com.tencent.wemeet.sdk.uikit.toast.ToastLayout";
        public static final String PKG_TENGXUNFUIYI = "com.tencent.wemeet.app";
        public static final int TXMEET_CONTROL_NETBAD_MID = 4;
        public static final int TXMEET_CONTROL_NETBAD_TOP = 1;
        public static final int TXMEET_CONTROL_NETNOSTABLE = 2;
        public static final String VIEW_MEETING = "com.tencent.wemeet.sdk.meeting.inmeeting.InMeetingView";
        public static final String VIEW_NETWORKTIP = "com.tencent.wemeet.sdk.meeting.inmeeting.view.InMeetingNetworkTipsView";
        public static final String VIEW_NETWORK_NOSTABLE = "com.tencent.wemeet.sdk.meeting.inmeeting.view.DriveModeView";
        public static String netstatepoor = "";
        public static String netnostable = "";
    }

    public static class TXSHIPIN {
        public static final String ACTIVITY_MAIN = "com.tencent.qqlive.ona.activity.SplashHomeActivity";
        public static final String ACTIVITY_TXSHIPIN_VIDEOPLAY = "com.tencent.qqlive.ona.activity.VideoDetailActivity";
        public static final String LAYOUT_TXSHIPIN_VIDEOPLAY_SLOW = "androidx.constraintlayout.widget.ConstraintLayout";
        public static final String LAYOUT_TXSHIPIN_VIDEOPLAY_SLOW_MISS = "com.tencent.qqlive.modules.vb.vmtplayer.impl.view.VMTPlayerLayout";
        public static final String PKG_TENXUNSHIPIN = "com.tencent.qqlive";
        public static final int TXSHIPIN_CONTROL_DETAIL_LOADING = 2;
        public static final int TXSHIPIN_CONTROL_PLAYWAIT = 1;
        public static final String VIEW_DETAIL_LOADING = "com.tencent.qqlive.views.LoadingView";
        public static final String VIEW_INFOLIST_REFRESH = "com.tencent.qqlive.views.swipetoload.RefreshFooterView";
        public static final String VIEW_TXSHIPIN_VIDEOPLAY_SLOW_SHOW = "com.tencent.qqlive.modules.vb.qmtpluginkit.impl.plugin.tipsmanager.statetip.QMTDefaultLoadingTipView";
    }

    public static class WEIXIN {
        public static final String ACTIVITY_WEIXIN_CHAT = "com.tencent.mm.ui.chatting.ChattingUI";
        public static final String ACTIVITY_WEIXIN_FRIEDNZONE_ONLINEVIDEO = "com.tencent.mm.plugin.sns.ui.SnsOnlineVideoActivity";
        public static final String ACTIVITY_WEIXIN_FRIEDNZONE_VIDEO = "com.tencent.mm.plugin.sns.ui.flexible.SnsFlexibleVideoActivity";
        public static final String ACTIVITY_WEIXIN_FRIENDZONE = "com.tencent.mm.plugin.sns.ui.improve.ImproveSnsTimelineUI";
        public static final String ACTIVITY_WEIXIN_LIVE = "com.tencent.mm.plugin.finder.feed.ui.FinderLiveVisitorWithoutAffinityUI";
        public static final String ACTIVITY_WEIXIN_LIVELIST = "com.tencent.mm.plugin.finder.nearby.newlivesquare.FinderLiveSquareNewEntranceUI";
        public static final String ACTIVITY_WEIXIN_MSG = "com.tencent.mm.ui.LauncherUI";
        public static final String ACTIVITY_WEIXIN_VIDEO = "com.tencent.mm.plugin.finder.ui.FinderHomeAffinityUI";
        public static final String ACTIVITY_WEIXIN_VOIP = "com.tencent.mm.plugin.voip.ui.VideoActivity";
        public static final String PKG_WEIXIN = "com.tencent.mm";
        public static final String VIEWID_WEIXIIN_SENDMSG_WAIT = "app:id/ott";
        public static final String VIEW_SENDMSGWAIT = "android.widget.ProgressBar";
        public static final String VIEW_VIDEO_CIRCLE = "com.tencent.mm.ui.widget.MMProcessBar";
        public static final String VIEW_VIDEO_CIRCLE_1 = "com.tencent.mm.view.RefreshLoadMoreLayout";
        public static final String VIEW_VIDEO_CIRCLE_PARENT = "com.tencent.mm.view.RefreshLoadMoreLayout$StickTopLoadingLayout";
        public static final String VIEW_VIDEO_TWINKLE = "com.tencent.mm.plugin.finder.video.ForceInterceptFrameLayout";
        public static final String VIEW_WEIXIN_FRIENDZONE_VIDEO = "com.tencent.mm.plugin.sns.ui.improve.view.flexible.FlexibleVideoView";
        public static final int WEIXIN_CONTROL_CALL_NETPOOR = 1;
        public static final int WEIXIN_CONTROL_CHAT_NETNOTAVAILABLE = 2;
        public static final int WEIXIN_CONTROL_CHAT_SENTMESSAGE_WAIT = 4;
        public static final int WEIXIN_CONTROL_FRIENDZONE_VIDEO_CIRCLE = 8;
        public static final int WEIXIN_CONTROL_VIDEO_CIRCLE = 16;
        public static final int WEIXIN_CONTROL_VIDEO_TWINKLE = 32;
        public static String poorNet = "";
        public static String unableNet = "";
        public static String unavailableNet = "";
    }

    public static class XIAOHONGSHU {
        public static final String ACTIVITY_DETAIL_PICTURE = "com.xingin.matrix.notedetail.NoteDetailActivity";
        public static final String ACTIVITY_DETAIL_VIDEO = "com.xingin.matrix.detail.activity.DetailFeedActivity";
        public static final String ACTIVITY_FOUND = "com.xingin.xhs.index.v2.IndexActivityV2";
        public static final String LAYOUT_XHS_REFRESH = "androidx.swiperefreshlayout.widget.SwipeRefreshLayout";
        public static final String PKG_XIAOHONGSHU = "com.xingin.xhs";
        public static final String VIEW_XHS_REFRESH = "androidx.swiperefreshlayout.widget.CircleImageView";
        public static final String VIEW_XHS_TWINKLE = ".b";
        public static final String VIEW_XHS_TWINKLE_PARENT = "com.xingin.matrix.detail.item.video.VideoFeedItemView";
        public static final int XHS_CONTROL_REFRESH = 1;
        public static final int XHS_CONTROL_TWINKLE = 2;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:37:0x0073  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static java.lang.String convertControlType2String(java.lang.String r4, int r5) {
        /*
            Method dump skipped, instructions count: 658
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.framework.wifiview.VivoWifiViewUtil.convertControlType2String(java.lang.String, int):java.lang.String");
    }
}
