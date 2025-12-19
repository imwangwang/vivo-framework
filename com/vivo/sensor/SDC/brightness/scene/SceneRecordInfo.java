package com.vivo.sensor.SDC.brightness.scene;

import com.vivo.sensor.SDC.common.CommonInfo;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/* loaded from: classes.dex */
public class SceneRecordInfo {
    public AdjustStatusInfo adjustStatus;
    public AmbientLightInfo ambientLight;
    public AppInfo app;
    public String autoMode;
    public CloseStatusInfo closeStatus;
    public DeviceStatusInfo deviceStatus;
    public int displayState;
    public DragStatusInfo dragStatus;
    public ModeInfo mode;
    public OpenStatusInfo openStatus;
    public int place;
    public ProgressBarInfo progressBar;
    public int reason;
    public ScreenBrightnessInfo screenBrightness;
    public int screenOnReason;
    public ScreenStatusInfo screenStatus;
    public int semanticTime;
    public TimeInfo time;
    public int windowBrightness;

    public SceneRecordInfo() {
        this.reason = -1;
        this.autoMode = "-1";
        this.windowBrightness = -1;
        this.displayState = 0;
        this.screenOnReason = -1;
        this.semanticTime = 0;
        this.place = 0;
        reset();
    }

    public SceneRecordInfo(String value) {
        this.reason = -1;
        this.autoMode = "-1";
        this.windowBrightness = -1;
        this.displayState = 0;
        this.screenOnReason = -1;
        this.semanticTime = 0;
        this.place = 0;
        try {
            String[] values = value.split("_");
            this.reason = Integer.parseInt(values[0]);
            this.autoMode = values[1];
            this.windowBrightness = Integer.parseInt(values[2]);
            this.displayState = Integer.parseInt(values[3]);
            this.time = new TimeInfo(values[4]);
            this.app = new AppInfo(values[5]);
            this.mode = new ModeInfo(values[6]);
            this.ambientLight = new AmbientLightInfo(values[7]);
            this.screenBrightness = new ScreenBrightnessInfo(values[8]);
            this.deviceStatus = new DeviceStatusInfo(values[9]);
            this.screenStatus = new ScreenStatusInfo(values[10]);
            this.screenOnReason = Integer.parseInt(values[11]);
            this.progressBar = new ProgressBarInfo(values[12]);
            if (values.length == 18) {
                this.openStatus = new OpenStatusInfo(values[13]);
                this.closeStatus = new CloseStatusInfo(values[14]);
                this.dragStatus = new DragStatusInfo(values[15]);
                this.semanticTime = Integer.parseInt(values[16]);
                this.place = Integer.parseInt(values[17]);
            } else if (values.length == 16) {
                this.adjustStatus = new AdjustStatusInfo(values[13]);
                this.semanticTime = Integer.parseInt(values[14]);
                this.place = Integer.parseInt(values[15]);
            } else if (values.length == 15) {
                this.semanticTime = Integer.parseInt(values[13]);
                this.place = Integer.parseInt(values[14]);
            }
        } catch (Exception e) {
            reset();
        }
    }

    public void reset() {
        this.reason = -1;
        this.autoMode = "-1";
        this.windowBrightness = -1;
        this.displayState = 0;
        this.time = new TimeInfo();
        this.app = new AppInfo();
        this.mode = new ModeInfo();
        this.ambientLight = new AmbientLightInfo();
        this.screenBrightness = new ScreenBrightnessInfo();
        this.deviceStatus = new DeviceStatusInfo();
        this.screenStatus = new ScreenStatusInfo();
        this.screenOnReason = -1;
        this.progressBar = new ProgressBarInfo();
        this.openStatus = new OpenStatusInfo();
        this.closeStatus = new CloseStatusInfo();
        this.dragStatus = new DragStatusInfo();
        this.adjustStatus = new AdjustStatusInfo();
        this.semanticTime = 0;
        this.place = 0;
    }

    public class TimeInfo {
        public long appChange;
        public long autoAdjust;
        public long dragDuration;
        public long luxChange;
        public long openAutoMode;
        public long screenOn;
        public long tigger;

        public TimeInfo() {
            this.tigger = -1L;
            this.screenOn = -1L;
            this.openAutoMode = -1L;
            this.autoAdjust = -1L;
            this.luxChange = -1L;
            this.appChange = -1L;
            this.dragDuration = -1L;
            reset();
        }

        public TimeInfo(String value) {
            this.tigger = -1L;
            this.screenOn = -1L;
            this.openAutoMode = -1L;
            this.autoAdjust = -1L;
            this.luxChange = -1L;
            this.appChange = -1L;
            this.dragDuration = -1L;
            try {
                String[] values = value.split("\\*");
                this.tigger = values[0].contains(":") ? dateToSeconds(values[0]) : Long.parseLong(values[0]);
                this.screenOn = Long.parseLong(values[1]);
                this.openAutoMode = Long.parseLong(values[2]);
                this.autoAdjust = Long.parseLong(values[3]);
                this.luxChange = Long.parseLong(values[4]);
                this.appChange = Long.parseLong(values[5]);
                if (values.length >= 7) {
                    this.dragDuration = Long.parseLong(values[6]);
                }
            } catch (Exception e) {
                reset();
            }
        }

        private long dateToSeconds(String dateStr) throws ParseException {
            try {
                DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Date date = df.parse(dateStr);
                long dateTime = date.getTime() / 1000;
                return dateTime;
            } catch (Exception e) {
                return -1L;
            }
        }

        public void reset() {
            this.tigger = -1L;
            this.screenOn = -1L;
            this.openAutoMode = -1L;
            this.autoAdjust = -1L;
            this.luxChange = -1L;
            this.appChange = -1L;
            this.dragDuration = -1L;
        }

        public String toString() {
            String time = CommonInfo.getCurrentSystemTime(this.tigger * 1000) + "*" + this.screenOn + "*" + this.openAutoMode + "*" + this.autoAdjust + "*" + this.luxChange + "*" + this.appChange + "*" + this.dragDuration;
            return time;
        }
    }

    public class AppInfo {
        public String apptype;
        public String lastPkg;
        public String pkg;
        public String subtype;

        public AppInfo() {
            this.pkg = "0";
            this.lastPkg = "0";
            this.apptype = "-1";
            this.subtype = "-1";
            reset();
        }

        public AppInfo(String value) {
            this.pkg = "0";
            this.lastPkg = "0";
            this.apptype = "-1";
            this.subtype = "-1";
            try {
                String[] values = value.split("\\*");
                this.pkg = values[0];
                this.lastPkg = values[1];
                this.apptype = values[2];
                this.subtype = values[3];
            } catch (Exception e) {
                reset();
            }
        }

        public void reset() {
            this.pkg = "0";
            this.lastPkg = "0";
            this.apptype = "-1";
            this.subtype = "-1";
        }

        public String toString() {
            String app = this.pkg + "*" + this.lastPkg + "*" + this.apptype + "*" + this.subtype;
            return app;
        }
    }

    public class ModeInfo {
        public int atHome;
        public int atOffice;
        public int autoEnhanceBrightness;
        public int autoEyeCct;
        public int camera;
        public int carCastScreenMode;
        public int carKitMode;
        public int careerMode;
        public int children;
        public int deep;
        public int driver;
        public int eye;
        public int flipsub;
        public int forbidSar;
        public int game;
        public int hdr;
        public int inVehicle;
        public int lock;
        public int lowPower;
        public int onfoot;
        public int optimizedType;
        public int pip;
        public int riderMode;
        public int savePower;
        public int sleepMode;
        public int smallwindow;
        public int split;
        public int stay;
        public int sunIncreaseBrightness;
        public int systemControlBrightness;
        public int vico;
        public int wifiConnected;

        public ModeInfo() {
            this.lowPower = -1;
            this.camera = -1;
            this.deep = -1;
            this.eye = -1;
            this.children = -1;
            this.savePower = -1;
            this.driver = -1;
            this.autoEyeCct = -1;
            this.game = -1;
            this.lock = -1;
            this.split = -1;
            this.pip = -1;
            this.smallwindow = -1;
            this.hdr = -1;
            this.vico = -1;
            this.flipsub = -1;
            this.sleepMode = -1;
            this.onfoot = -1;
            this.carKitMode = -1;
            this.carCastScreenMode = -1;
            this.inVehicle = -1;
            this.atHome = -1;
            this.wifiConnected = 0;
            this.riderMode = 0;
            this.careerMode = 0;
            this.autoEnhanceBrightness = 0;
            this.stay = -1;
            this.forbidSar = 0;
            this.sunIncreaseBrightness = 0;
            this.atOffice = -1;
            this.optimizedType = -1;
            this.systemControlBrightness = 1;
            reset();
        }

        public ModeInfo(String value) {
            this.lowPower = -1;
            this.camera = -1;
            this.deep = -1;
            this.eye = -1;
            this.children = -1;
            this.savePower = -1;
            this.driver = -1;
            this.autoEyeCct = -1;
            this.game = -1;
            this.lock = -1;
            this.split = -1;
            this.pip = -1;
            this.smallwindow = -1;
            this.hdr = -1;
            this.vico = -1;
            this.flipsub = -1;
            this.sleepMode = -1;
            this.onfoot = -1;
            this.carKitMode = -1;
            this.carCastScreenMode = -1;
            this.inVehicle = -1;
            this.atHome = -1;
            this.wifiConnected = 0;
            this.riderMode = 0;
            this.careerMode = 0;
            this.autoEnhanceBrightness = 0;
            this.stay = -1;
            this.forbidSar = 0;
            this.sunIncreaseBrightness = 0;
            this.atOffice = -1;
            this.optimizedType = -1;
            this.systemControlBrightness = 1;
            try {
                String[] values = value.split("\\*");
                this.lowPower = Integer.parseInt(values[0]);
                this.camera = Integer.parseInt(values[1]);
                this.deep = Integer.parseInt(values[2]);
                this.eye = Integer.parseInt(values[3]);
                this.children = Integer.parseInt(values[4]);
                this.savePower = Integer.parseInt(values[5]);
                this.driver = Integer.parseInt(values[6]);
                this.autoEyeCct = Integer.parseInt(values[7]);
                this.game = Integer.parseInt(values[8]);
                this.lock = Integer.parseInt(values[9]);
                this.split = Integer.parseInt(values[10]);
                this.pip = Integer.parseInt(values[11]);
                this.smallwindow = Integer.parseInt(values[12]);
                this.hdr = 0;
                this.vico = 0;
                this.flipsub = 0;
                this.sleepMode = 0;
                this.onfoot = -1;
                this.carKitMode = 0;
                this.carCastScreenMode = 0;
                this.inVehicle = -1;
                this.atHome = -1;
                this.wifiConnected = 0;
                this.riderMode = 0;
                this.careerMode = 0;
                this.autoEnhanceBrightness = 0;
                this.stay = -1;
                this.sunIncreaseBrightness = 0;
                this.atOffice = -1;
                this.optimizedType = -1;
                this.systemControlBrightness = 1;
                if (values.length >= 14) {
                    this.hdr = Integer.parseInt(values[13]);
                }
                if (values.length >= 16) {
                    this.vico = Integer.parseInt(values[14]);
                    this.flipsub = Integer.parseInt(values[15]);
                }
                if (values.length >= 18) {
                    this.sleepMode = Integer.parseInt(values[16]);
                    this.onfoot = Integer.parseInt(values[17]);
                }
                if (values.length >= 23) {
                    this.carKitMode = Integer.parseInt(values[18]);
                    this.carCastScreenMode = Integer.parseInt(values[19]);
                    this.inVehicle = Integer.parseInt(values[20]);
                    this.atHome = Integer.parseInt(values[21]);
                    this.wifiConnected = Integer.parseInt(values[22]);
                }
                if (values.length >= 26) {
                    this.riderMode = Integer.parseInt(values[23]);
                    this.careerMode = Integer.parseInt(values[24]);
                    this.autoEnhanceBrightness = Integer.parseInt(values[25]);
                }
                if (values.length >= 27) {
                    this.stay = Integer.parseInt(values[26]);
                }
                if (values.length >= 28) {
                    this.forbidSar = Integer.parseInt(values[27]);
                }
                if (values.length >= 30) {
                    this.sunIncreaseBrightness = Integer.parseInt(values[28]);
                    this.atOffice = Integer.parseInt(values[29]);
                }
                if (values.length >= 31) {
                    this.optimizedType = Integer.parseInt(values[30]);
                }
                if (values.length >= 32) {
                    this.systemControlBrightness = Integer.parseInt(values[31]);
                }
            } catch (Exception e) {
                reset();
            }
        }

        public void reset() {
            this.lowPower = -1;
            this.camera = -1;
            this.deep = -1;
            this.eye = -1;
            this.children = -1;
            this.savePower = -1;
            this.driver = -1;
            this.autoEyeCct = -1;
            this.game = -1;
            this.lock = -1;
            this.split = -1;
            this.pip = -1;
            this.smallwindow = -1;
            this.hdr = -1;
            this.vico = -1;
            this.flipsub = -1;
            this.sleepMode = -1;
            this.onfoot = -1;
            this.carKitMode = -1;
            this.carCastScreenMode = -1;
            this.inVehicle = -1;
            this.atHome = -1;
            this.wifiConnected = 0;
            this.riderMode = -1;
            this.stay = -1;
            this.forbidSar = -1;
            this.sunIncreaseBrightness = 0;
            this.atOffice = -1;
            this.optimizedType = -1;
            this.systemControlBrightness = 1;
        }

        public String toString() {
            String mode = this.lowPower + "*" + this.camera + "*" + this.deep + "*" + this.eye + "*" + this.children + "*" + this.savePower + "*" + this.driver + "*" + this.autoEyeCct + "*" + this.game + "*" + this.lock + "*" + this.split + "*" + this.pip + "*" + this.smallwindow + "*" + this.hdr + "*" + this.vico + "*" + this.flipsub + "*" + this.sleepMode + "*" + this.onfoot + "*" + this.carKitMode + "*" + this.carCastScreenMode + "*" + this.inVehicle + "*" + this.atHome + "*" + this.wifiConnected + "*" + this.riderMode + "*" + this.careerMode + "*" + this.autoEnhanceBrightness + "*" + this.stay + "*" + this.forbidSar + "*" + this.sunIncreaseBrightness + "*" + this.atOffice + "*" + this.optimizedType + "*" + this.systemControlBrightness;
            return mode;
        }
    }

    public class AmbientLightInfo {
        public int afterLux;
        public int afterOriginLux;
        public int before10Lux;
        public int before2Lux;
        public int before30Lux;
        public int before60Lux;
        public int cctLux;
        public int changeCctLux;
        public int changeLux;
        public int changeOriginLux;
        public int downLux;
        public int pChangeLux;
        public int pDownLux;
        public int pUpLux;
        public int upLux;
        public int weather;

        public AmbientLightInfo() {
            this.before2Lux = -1;
            this.before10Lux = -1;
            this.before30Lux = -1;
            this.before60Lux = -1;
            this.afterLux = -1;
            this.cctLux = -1;
            this.pUpLux = -1;
            this.pDownLux = -1;
            this.pChangeLux = -1;
            this.upLux = -1;
            this.downLux = -1;
            this.changeLux = -1;
            this.weather = -1;
            this.changeCctLux = -1;
            this.afterOriginLux = -1;
            this.changeOriginLux = -1;
            reset();
        }

        public AmbientLightInfo(String value) {
            this.before2Lux = -1;
            this.before10Lux = -1;
            this.before30Lux = -1;
            this.before60Lux = -1;
            this.afterLux = -1;
            this.cctLux = -1;
            this.pUpLux = -1;
            this.pDownLux = -1;
            this.pChangeLux = -1;
            this.upLux = -1;
            this.downLux = -1;
            this.changeLux = -1;
            this.weather = -1;
            this.changeCctLux = -1;
            this.afterOriginLux = -1;
            this.changeOriginLux = -1;
            try {
                String[] values = value.split("\\*");
                this.before2Lux = Integer.parseInt(values[0]);
                this.before10Lux = Integer.parseInt(values[1]);
                this.before30Lux = Integer.parseInt(values[2]);
                this.before60Lux = Integer.parseInt(values[3]);
                this.afterLux = Integer.parseInt(values[4]);
                this.cctLux = Integer.parseInt(values[5]);
                this.pUpLux = Integer.parseInt(values[6]);
                this.pDownLux = Integer.parseInt(values[7]);
                this.pChangeLux = Integer.parseInt(values[8]);
                this.upLux = Integer.parseInt(values[9]);
                this.downLux = Integer.parseInt(values[10]);
                this.changeLux = Integer.parseInt(values[11]);
                this.weather = Integer.parseInt(values[12]);
                if (values.length >= 14) {
                    this.changeCctLux = Integer.parseInt(values[13]);
                }
                if (values.length >= 16) {
                    this.afterOriginLux = Integer.parseInt(values[14]);
                    this.changeOriginLux = Integer.parseInt(values[15]);
                }
            } catch (Exception e) {
                reset();
            }
        }

        public void reset() {
            this.before2Lux = -1;
            this.before10Lux = -1;
            this.before30Lux = -1;
            this.before60Lux = -1;
            this.afterLux = -1;
            this.cctLux = -1;
            this.pUpLux = -1;
            this.pDownLux = -1;
            this.pChangeLux = -1;
            this.upLux = -1;
            this.downLux = -1;
            this.changeLux = -1;
            this.weather = -1;
            this.changeCctLux = -1;
            this.afterOriginLux = -1;
            this.changeOriginLux = -1;
        }

        public String toString() {
            String light = this.before2Lux + "*" + this.before10Lux + "*" + this.before30Lux + "*" + this.before60Lux + "*" + this.afterLux + "*" + this.cctLux + "*" + this.pUpLux + "*" + this.pDownLux + "*" + this.pChangeLux + "*" + this.upLux + "*" + this.downLux + "*" + this.changeLux + "*" + this.weather + "*" + this.changeCctLux + "*" + this.afterOriginLux + "*" + this.changeOriginLux;
            return light;
        }
    }

    public class ScreenBrightnessInfo {
        public int animate;
        public String hbm;
        public String lcm;
        public int modify;
        public String nit;
        public String pLcm;
        public String pNit;
        public int rate;
        public int vico;
        public int xdr;

        public ScreenBrightnessInfo() {
            this.pNit = "-1";
            this.nit = "-1";
            this.pLcm = "-1";
            this.lcm = "-1";
            this.animate = -1;
            this.rate = -1;
            this.hbm = "-1";
            this.modify = -1;
            this.vico = -1;
            this.xdr = -1;
            reset();
        }

        public ScreenBrightnessInfo(String value) {
            this.pNit = "-1";
            this.nit = "-1";
            this.pLcm = "-1";
            this.lcm = "-1";
            this.animate = -1;
            this.rate = -1;
            this.hbm = "-1";
            this.modify = -1;
            this.vico = -1;
            this.xdr = -1;
            try {
                String[] values = value.split("\\*");
                this.pNit = values[0];
                this.nit = values[1];
                this.pLcm = values[2];
                this.lcm = values[3];
                this.animate = Integer.parseInt(values[4]);
                this.rate = Integer.parseInt(values[5]);
                this.hbm = values[6];
                this.modify = Integer.parseInt(values[7]);
                this.vico = Integer.parseInt(values[8]);
                this.xdr = -1;
                if (values.length >= 10) {
                    this.xdr = Integer.parseInt(values[9]);
                }
            } catch (Exception e) {
                reset();
            }
        }

        public void reset() {
            this.pNit = "-1";
            this.nit = "-1";
            this.pLcm = "-1";
            this.lcm = "-1";
            this.animate = -1;
            this.rate = -1;
            this.hbm = "-1";
            this.modify = -1;
            this.vico = -1;
            this.xdr = -1;
        }

        public void setNitAndLcm(String preNit, String curNit, String preLcm, String curLcm) {
            this.pNit = preNit;
            this.nit = curNit;
            this.pLcm = preLcm;
            this.lcm = curLcm;
        }

        public String getPreNit() {
            return this.pNit;
        }

        public String getCurNit() {
            return this.nit;
        }

        public String getPreLcm() {
            return this.pLcm;
        }

        public String getCurLcm() {
            return this.lcm;
        }

        public String toString() {
            String brightness = this.pNit + "*" + this.nit + "*" + this.pLcm + "*" + this.lcm + "*" + this.animate + "*" + this.rate + "*" + this.hbm + "*" + this.modify + "*" + this.vico + "*" + this.xdr;
            return brightness;
        }
    }

    public class DeviceStatusInfo {
        public String accData;
        public int angle;
        public int motion;
        public int pct;
        public int pem;
        public int portrait;
        public int proximity;
        public int temp;
        public int vedio;

        public DeviceStatusInfo() {
            this.temp = -1;
            this.pct = -1;
            this.pem = -1;
            this.portrait = -1;
            this.proximity = -1;
            this.motion = -1;
            this.angle = -1;
            this.vedio = 0;
            this.accData = "0*0*0";
            reset();
        }

        public DeviceStatusInfo(String value) {
            this.temp = -1;
            this.pct = -1;
            this.pem = -1;
            this.portrait = -1;
            this.proximity = -1;
            this.motion = -1;
            this.angle = -1;
            this.vedio = 0;
            this.accData = "0*0*0";
            try {
                String[] values = value.split("\\*");
                this.temp = Integer.parseInt(values[0]);
                this.pct = Integer.parseInt(values[1]);
                this.pem = Integer.parseInt(values[2]);
                this.portrait = Integer.parseInt(values[3]);
                this.proximity = Integer.parseInt(values[4]);
                this.motion = Integer.parseInt(values[5]);
                this.angle = Integer.parseInt(values[6]);
                this.vedio = 0;
                if (values.length >= 8) {
                    this.vedio = Integer.parseInt(values[7]);
                }
                if (values.length >= 11) {
                    this.accData = values[8] + "*" + values[9] + "*" + values[10];
                }
            } catch (Exception e) {
                reset();
            }
        }

        public void reset() {
            this.temp = -1;
            this.pct = -1;
            this.pem = -1;
            this.portrait = -1;
            this.proximity = -1;
            this.motion = -1;
            this.angle = -1;
            this.vedio = 0;
            this.accData = "0*0*0";
        }

        public String toString() {
            String device = this.temp + "*" + this.pct + "*" + this.pem + "*" + this.portrait + "*" + this.proximity + "*" + this.motion + "*" + this.angle + "*" + this.vedio + "*" + this.accData;
            return device;
        }
    }

    public class ScreenStatusInfo {
        public int angle;
        public int status;

        public ScreenStatusInfo() {
            this.status = -1;
            this.angle = -1;
            reset();
        }

        public ScreenStatusInfo(String value) {
            this.status = -1;
            this.angle = -1;
            try {
                String[] values = value.split("\\*");
                this.status = Integer.parseInt(values[0]);
                this.angle = Integer.parseInt(values[1]);
            } catch (Exception e) {
                reset();
            }
        }

        public void reset() {
            this.status = -1;
            this.angle = -1;
        }

        public String toString() {
            String screenStatus = this.status + "*" + this.angle;
            return screenStatus;
        }
    }

    public class ProgressBarInfo {
        public int adjustcount;
        public String changeby;
        public int closecount;
        public String offby;

        public ProgressBarInfo() {
            this.changeby = "-1";
            this.offby = "-1";
            this.adjustcount = -1;
            this.closecount = -1;
            reset();
        }

        public ProgressBarInfo(String value) {
            this.changeby = "-1";
            this.offby = "-1";
            this.adjustcount = -1;
            this.closecount = -1;
            try {
                String[] values = value.split("\\*");
                this.changeby = values[0];
                this.offby = values[1];
                this.adjustcount = Integer.parseInt(values[2]);
                this.closecount = Integer.parseInt(values[3]);
            } catch (Exception e) {
                reset();
            }
        }

        public void reset() {
            this.changeby = "-1";
            this.offby = "-1";
            this.adjustcount = -1;
            this.closecount = -1;
        }

        public String toString() {
            String progressBar = this.changeby + "*" + this.offby + "*" + this.adjustcount + "*" + this.closecount;
            return progressBar;
        }
    }

    public class OpenStatusInfo {
        public int five;
        public int half;
        public int one;
        public int ten;
        public int three;
        public int two;

        public OpenStatusInfo() {
            this.ten = 0;
            this.half = 0;
            this.one = 0;
            this.two = 0;
            this.three = 0;
            this.five = 0;
            reset();
        }

        public OpenStatusInfo(String value) {
            this.ten = 0;
            this.half = 0;
            this.one = 0;
            this.two = 0;
            this.three = 0;
            this.five = 0;
            try {
                String[] values = value.split("\\*");
                this.ten = Integer.parseInt(values[0]);
                this.half = Integer.parseInt(values[1]);
                this.one = Integer.parseInt(values[2]);
                this.two = Integer.parseInt(values[3]);
                this.three = Integer.parseInt(values[4]);
                this.five = Integer.parseInt(values[5]);
            } catch (Exception e) {
                reset();
            }
        }

        public void reset() {
            this.ten = 0;
            this.half = 0;
            this.one = 0;
            this.two = 0;
            this.three = 0;
            this.five = 0;
        }

        public String toString() {
            String openStatus = this.ten + "*" + this.half + "*" + this.one + "*" + this.two + "*" + this.three + "*" + this.five;
            return openStatus;
        }
    }

    public class CloseStatusInfo {
        public int five;
        public int half;
        public int one;
        public int ten;
        public int three;
        public int two;

        public CloseStatusInfo() {
            this.ten = 0;
            this.half = 0;
            this.one = 0;
            this.two = 0;
            this.three = 0;
            this.five = 0;
            reset();
        }

        public CloseStatusInfo(String value) {
            this.ten = 0;
            this.half = 0;
            this.one = 0;
            this.two = 0;
            this.three = 0;
            this.five = 0;
            try {
                String[] values = value.split("\\*");
                this.ten = Integer.parseInt(values[0]);
                this.half = Integer.parseInt(values[1]);
                this.one = Integer.parseInt(values[2]);
                this.two = Integer.parseInt(values[3]);
                this.three = Integer.parseInt(values[4]);
                this.five = Integer.parseInt(values[5]);
            } catch (Exception e) {
                reset();
            }
        }

        public void reset() {
            this.ten = 0;
            this.half = 0;
            this.one = 0;
            this.two = 0;
            this.three = 0;
            this.five = 0;
        }

        public String toString() {
            String closeStatus = this.ten + "*" + this.half + "*" + this.one + "*" + this.two + "*" + this.three + "*" + this.five;
            return closeStatus;
        }
    }

    public class DragStatusInfo {
        public int five;
        public int half;
        public int one;
        public int three;
        public int two;

        public DragStatusInfo() {
            this.half = 0;
            this.one = 0;
            this.two = 0;
            this.three = 0;
            this.five = 0;
            reset();
        }

        public DragStatusInfo(String value) {
            this.half = 0;
            this.one = 0;
            this.two = 0;
            this.three = 0;
            this.five = 0;
            try {
                String[] values = value.split("\\*");
                this.half = Integer.parseInt(values[0]);
                this.one = Integer.parseInt(values[1]);
                this.two = Integer.parseInt(values[2]);
                this.three = Integer.parseInt(values[3]);
                this.five = Integer.parseInt(values[4]);
            } catch (Exception e) {
                reset();
            }
        }

        public void reset() {
            this.half = 0;
            this.one = 0;
            this.two = 0;
            this.three = 0;
            this.five = 0;
        }

        public String toString() {
            String dragStatus = this.half + "*" + this.one + "*" + this.two + "*" + this.three + "*" + this.five;
            return dragStatus;
        }
    }

    public class AdjustStatusInfo {
        public int five;
        public int half;
        public int one;
        public int ten;
        public int three;
        public int two;

        public AdjustStatusInfo() {
            this.five = 0;
            this.ten = 0;
            this.half = 0;
            this.one = 0;
            this.two = 0;
            this.three = 0;
            reset();
        }

        public AdjustStatusInfo(String value) {
            this.five = 0;
            this.ten = 0;
            this.half = 0;
            this.one = 0;
            this.two = 0;
            this.three = 0;
            try {
                String[] values = value.split("\\*");
                if (values.length >= 6) {
                    this.five = Integer.parseInt(values[0]);
                    this.ten = Integer.parseInt(values[1]);
                    this.half = Integer.parseInt(values[2]);
                    this.one = Integer.parseInt(values[3]);
                    this.two = Integer.parseInt(values[4]);
                    this.three = Integer.parseInt(values[5]);
                } else {
                    this.five = 0;
                    this.ten = 0;
                    this.half = Integer.parseInt(values[0]);
                    this.one = Integer.parseInt(values[1]);
                    this.two = Integer.parseInt(values[2]);
                    this.three = Integer.parseInt(values[3]);
                }
            } catch (Exception e) {
                reset();
            }
        }

        public void reset() {
            this.five = 0;
            this.ten = 0;
            this.half = 0;
            this.one = 0;
            this.two = 0;
            this.three = 0;
        }

        public String toString() {
            String adjustStatus = this.five + "*" + this.ten + "*" + this.half + "*" + this.one + "*" + this.two + "*" + this.three;
            return adjustStatus;
        }
    }

    public String toString() {
        String record = this.reason + "_" + this.autoMode + "_" + this.windowBrightness + "_" + this.displayState + "_" + this.time.toString() + "_" + this.app.toString() + "_" + this.mode.toString() + "_" + this.ambientLight.toString() + "_" + this.screenBrightness.toString() + "_" + this.deviceStatus.toString() + "_" + this.screenStatus.toString() + "_" + this.screenOnReason + "_" + this.progressBar.toString();
        if ((this.reason == 5 || this.reason == 6 || this.reason == 7 || this.reason == 8 || this.reason == 3 || this.reason == 47 || this.reason == 27 || this.reason == 40) && "1".equals(this.autoMode)) {
            record = record + "_" + this.adjustStatus.toString();
        }
        if (this.reason == 18 || this.reason == 19) {
            record = record + "_" + this.adjustStatus.toString();
        }
        if (this.reason == 1 || this.reason == 2 || this.reason == 4 || this.reason == 48 || this.reason == 45 || this.reason == 46) {
            record = record + "_" + this.openStatus.toString() + "_" + this.closeStatus.toString() + "_" + this.dragStatus.toString();
        }
        return record + "_" + this.semanticTime + "_" + this.place;
    }
}
