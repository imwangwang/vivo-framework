package com.vivo.sensor.SDC.common;

import com.vivo.framework.wifiview.VivoWifiViewUtil;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class AppList {
    public static final int CAMERA = 4;
    public static final int GAME_TOP = 2;
    public static final int MAP = 3;
    public static final int NORMAL_TOP = 1;
    public static final int THIRD = 5;
    public static final String[] NORMALTOPLIST = {VivoWifiViewUtil.WEIXIN.PKG_WEIXIN, "com.bbk.launcher2", VivoWifiViewUtil.DOUYIN.PKG_DOUYIN, "com.tencent.mobileqq", VivoWifiViewUtil.KUAISHOU.PKG_KUAISHOU, "tv.danmaku.bili", "com.android.settings", "com.vivo.browser", "com.dragon.read", "com.ss.android.ugc.aweme.lite", "com.vivo.gallery", "com.tencent.mtt", "com.kuaishou.nebula", "com.taobao.taobao", "com.UCMobile", "com.sina.weibo", "com.baidu.searchbox", "com.sup.android.superb", VivoWifiViewUtil.JINRITOUTIAO.PKG_JINRITOUTIAO, "com.quark.browser", "com.vivo.easyshare", VivoWifiViewUtil.TXSHIPIN.PKG_TENXUNSHIPIN, "com.eg.android.AlipayGphone", "com.bbk.appstore", VivoWifiViewUtil.PINDUODUO.PKG_PINDUODUO, "com.baidu.tieba", "com.tanwan.yscqycxwjb", VivoWifiViewUtil.HUYA.PKG_HUYA, "com.vivo.globalsearch", "com.soft.blued", "com.jingdong.app.mall", "com.kmxs.reader", "cn.xiaochuankeji.tieba", VivoWifiViewUtil.XIAOHONGSHU.PKG_XIAOHONGSHU, "com.taobao.idlefish", "com.netease.cloudmusic", "cn.xiaochuankeji.zuiyouLite", "com.tencent.qqmusic", "com.ss.android.article.lite", "com.android.dialer", "com.zhihu.android", "com.vivo.hybrid:Game", "com.faloo.BookReader4Android", "com.android.chrome", "com.kugou.android", "com.android.systemui", "com.sankuai.meituan", "com.mihoyo.hyperion", "com.miHoYo.ys.bilibili", "com.alibaba.android.rimet", "com.android.mms", "com.autonavi.minimap", "com.bbk.theme", "com.netease.onmyoji", "com.android.incallui", "com.xunlei.downloadprovider", "com.qidian.QDReader", "cn.soulapp.android", "com.android.BBKClock", "air.tv.douyu.android", "com.vivo.space", "com.ss.android.article.video", "com.coolapk.market", "com.baidu.netdisk", "com.youku.phone", "com.immomo.momo", "com.supercell.boombeach.vivo", "com.iqoo.secure", "com.qiyi.video", "com.ifreetalk.ftalk", "com.android.packageinstaller", "com.netease.dwrg", "com.bbk.updater", "com.netease.dwrg5.vivo", "com.zhfx.wmyzfgw", "cn.xuexi.android", "com.hupu.games", "com.netease.my", "com.chaozh.iReader", "com.excean.gspace", "com.miHoYo.enterprise.NGHSoD", "com.qq.reader", "io.legado.app.release", "com.yuetu.shentu.manhuangst6", "com.baidu.BaiduMap"};
    public static final String[] GAMETOPLIST = {"com.tencent.tmgp.sgame", "com.tencent.tmgp.pubgmhd", "com.miHoYo.Yuanshen", "com.tencent.lolm", "com.tencent.jkchess", "com.tencent.tmgp.cf", "com.tencent.KiHan", "com.tencent.tmgp.cod", "com.tencent.tmgp.speedmobile", "com.tencent.tmgp.djsy", "com.happyelements.AndroidAnimal", "com.ztgame.bob", "com.tencent.tmgp.supercell.clashofclans", "com.qqgame.hlddz"};
    public static final String[] MAPLIST = {"com.baidu.BaiduMap", "com.autonavi.minimap", "com.tencent.map", "com.vivo.compass", "com.google.android.stardroid"};
    public static final String[] CAMERALIST = {"com.android.camera", "com.meitu.meiyancamera", "com.gorgeous.lite", "com.benqu.wuta", "com.mt.mtxx.mtxx"};
    public static final String[] CURVElIST = {"default", "game", "com.tencent.tmgp.sgame", "com.tencent.tmgp.pubgm"};
    public static final String[] CHANGEBRIGHTNESSLIST = {"com.vivo.childrenmode", VivoThemeZipFile.PKG_ANDROID, "com.android.systemui", "com.android.settings"};
    public static final String[] OTHERLIST = {"com.vivo.childrenmode", "com.android.camera"};

    public static boolean appListContainsPkg(String pkg, int type) {
        String[] appList = null;
        switch (type) {
            case 1:
                appList = NORMALTOPLIST;
                break;
            case 2:
                appList = GAMETOPLIST;
                break;
            case 3:
                appList = MAPLIST;
                break;
            case 4:
                appList = CAMERALIST;
                break;
            case 5:
                appList = CHANGEBRIGHTNESSLIST;
                break;
        }
        if (appList == null) {
            return false;
        }
        for (String name : appList) {
            if (pkg.equals(name)) {
                return true;
            }
        }
        return false;
    }

    public static String getPkgIndex(String pkg) {
        if ("unknown".equals(pkg)) {
            return "0";
        }
        int i = 0;
        while (i < NORMALTOPLIST.length) {
            if (!pkg.equals(NORMALTOPLIST[i])) {
                i++;
            } else {
                return "" + (i + 1);
            }
        }
        int j = 0;
        while (j < GAMETOPLIST.length) {
            if (!pkg.equals(GAMETOPLIST[j])) {
                j++;
            } else {
                return "" + (i + j + 1);
            }
        }
        for (int k = 0; k < OTHERLIST.length; k++) {
            if (pkg.equals(OTHERLIST[k])) {
                return "" + (i + j + k + 1);
            }
        }
        return pkg;
    }
}
