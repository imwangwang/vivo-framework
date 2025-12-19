package com.android.internal.os;

import android.media.VivoAudioRecordImpl;
import android.os.Debug;
import android.os.IBinder;
import android.os.Process;
import android.os.StatFs;
import android.os.SystemProperties;
import com.vivo.vcodetransbase.EventTransfer;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.UUID;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoRuntimeInitImpl implements IVivoRuntimeInit {
    static final String TAG = "VivoRuntimeInitImpl";
    private static boolean isdumping = false;
    private boolean IS_LOG_CTRL_OPEN = "yes".equals(SystemProperties.get("persist.sys.log.ctrl", "no"));
    String path = "/data/bbklog/hprof/system_server.hprof";
    String tarPath = "/data/bbklog/hprof/systemhprof.tar.gz";
    String hprofDir = "/data/bbklog/hprof/";

    public void dumpSystemServerHprofInner(boolean dumpSystemuiLauncher) throws IOException {
        String cmd_dump_sf;
        File hropFile = new File(this.tarPath);
        File dir = new File(this.hprofDir);
        VSlog.i(TAG, " hropFile.exists:" + hropFile.exists() + ",dumpSystemServerHprof begin:" + Process.myPid() + ",hprofDir exists:" + dir.exists() + ",dumpSystemuiLauncher:" + dumpSystemuiLauncher);
        try {
            if (!dir.exists()) {
                dir.mkdirs();
            }
            if (!hropFile.exists()) {
                hropFile.createNewFile();
            }
        } catch (IOException e) {
            VSlog.w(TAG, "system server heap dumpHprof failed ");
        }
        try {
            if (SystemProperties.get("persist.vivo.vivo_daemon", "") != "") {
                execRunShellWithResult("buggxXR+YfNQhPTs5GmBhvvBIZ/tfst/1YqZmUmbzXnfi2qeJN/FUs/SAI7HRHuVvAe69874sK8En/GBOZDJOHliFV0Nuns67cO10Xe2mLHFvH80pPU5FF27ax0NG+ru8g0uSJyijiC+wQ2/rKr7CyzlIFh0xh8PsFMwzNvLVtryiPx8OimMsoNLdV7In0bOn9OQgB5KehF9AnebB0rCq7ZsRrgdCDYLTOSrOpIpPsU1PRwAX5GkQPvMjzyHMNWLLY0JQdJQ7iEPru6hcKZyaju+xo8w2doySrt3Xxwpmmme1a/0juLFb5oG/f7AcaIeHw7zQSJldn/ZAgVQ5WLjTw==");
                Debug.dumpHprofData(this.tarPath);
                execRunShellWithResult("j83QZEwUBSLYnCHkhLuXCDLdBK6N7OBtrFUZ4ULcOYiACOIwiN8WG4BdYu7kRtdKm1mXu47QJnCNl11r/Ksqa+7CtlWp+dMvW6O8rPMn0QFBSebjuq1FMdPfkvXvMSeKve4ToBKu0VV0mqiWZm2V6iFuAoAy3H/wdoTmV6SwQFqnDDzWYN+aG3ueH7rpwKXivZlf+R8t4mrV2N0j3WJOdASTivUbE/FR5nKPMZFjOntN+9mHKMXufhhZYxdW71Jik4lDSPltTzNEcsyeSXD16ObqPTXiCimYMei7g7kiQ3TaVWfFmnMpJ4/EhnLKBAs5l3HfdV3SEfKXWwr15yLoGQ==");
                if (dumpSystemuiLauncher) {
                    execRunShellWithResult("UULb5G0UrndImAMzJ9PRezyY9WGG6lciCCL7cOh7lRg7GUsgsX/mV1QON/hyIQSr/IUmu8UlwLX0XD63rw9RVLoNv0izJdM1hnrWaGm+Mm1r2I1E0ynrJNzRAzQX0VZ6HerJxIBN/G+02ZDG8L1tsbudW39Vc3/57tcOpYk0tmEvgAX+eGlF+v3czXa8iFz5nvaADYD1n+vi6P2QFhiV+OOwmBSzGqsvZtmCP+LuXRZEYAeJt1X7ZVf500kFe3OYmnaPD6nOLrecrHMq2vAvK0Qfc18uUlS50UuBmNpkDzh/FAkFVAv8PcS/ApXtj4RhQFIgf9qUrso7IcVcJKTxhg==");
                    execRunShellWithResult("djnqG4RA8aVoI8Q0kWEbPNRURoDx1srZxCfbVkC4uzEhp+P1f96kH/lPYQbvJmDe8TOAQlpIVGK7a3bSoU9NdD7LxjOSwzGcdcjsEidjnj2WPRGSCPimng8yE1mSXUetP+LDfRLDFzjde2NFQMcB76Aa9I27pMlaQ37DxfiYKxNQXs2imCPtZ+BLGkRfGkKe0ETbLyoGd/RjPfJsRqWWY/kAT7XsF7DDEHDYt6vuwgYYztb4khTnZ/2gdSQqQ9pMMfUP/u0kep0xVGhdhLcpse7zg09iq3F2mFbenSqRaeG0k7KhRNjqVetWYA0nor53qQw4NxUQPmcdtwFDQGDF5Q==");
                    if (isOversea()) {
                        cmd_dump_sf = "HzZ6fZPyyYYiouDVTVHWGNAmc6Z4ZSJuM9rl502Xxw6/1lxICC9HTXp7tEPCrQjxxDndq5r0oa2AJUMZB6Bdopk7WJqlM8juIqVfAR3EM6jSmsi2xxPrvCspBtmPG9iNAeawzl/TeWcR0yXf9ApBZYTj+Axl6DFdsZen+K2TFPbz6uhBJwISbxm31RpuYHG3VS+5ytM9MaxEVjliQ8lKB0Eq+0IqR8rzXRq0EkLHmFUST+I0LhUuC8bWXGaRhWcXe+AdmkaySk7aQ/h1X1KufFfA9qphRUSSX5f7BK6loIvcHN54FdXqxxMU5J6opZDwHoEEIwQaZy7V1xiQo+4yTg==";
                    } else {
                        cmd_dump_sf = "NWxq+yXBxmWvrk9Nlv+l+KtBA+SeRTR8NXVYTIraE0IAMrAV/nHInAliMnao7+d31tFaEXOhvzc6vl8akozWi7pXJhb4PLoRC5EmWuf4eh0FZWYiUDORYwEeB6vnli6BIsLs7duFt2ccIK4QUEkLWWgp9M15tyLDeFXOG6wkXakSqptg9of9sT+VAJiHBZ589gZ3sa5UXCKicF7x0X8gfTdLP0gS1zqH6m7YTxaGtWIQV00RmWvYabRV9Osh58iMjMa+9F87xFQJYhp3ifooVRu+WhkOKGFYpq9opEmBEkYjGUxhL/XkjndO9cSCa9k+CitGiuvq+09LxgvjRpOLzw==";
                    }
                    execRunShellWithResult(cmd_dump_sf);
                    execRunShellWithResult("BpT9GSptxsi04myEB21TZwcHn4awGYMdocrhzSSiKJaZkJot0VDEf6+PiVwSid91cHs19PGClwW3/WXW/82RJN/IdduAeuFPmxu76UewimmeiyQqOHTUatL4gezxTqvE+5px3kkoLVAfmVqaP/8nv9Qi3ogAHC6uy/sQk033eVP3EThxtA0HLW9CPs/a3DQJTkVVwPe+2qkgt5DhP/W/1ecZQmSj5uSi5EyhxpsfeuLcX5GfKP8w4NY0R/iisjgsYYbac81d9Zap4InYZ+v2+RbqKUwhXggV/DYiQRLoMJMXpy4Kzky4Lksr9PBXXmg1QLMtfcNcjOOxv3Q0/dQvhg==");
                    execRunShellWithResult("IVObVqwCMLDV0iyMLYYI6rs91vQ2UaSjD92D7p3A1ZVywSYNvbxEMm28NSmLLBCinlB8CKk5BqedixVxY0CwkB4ImYsiYLULNu8If+Sbs+islZ+j7Bz2K9l938KwOxWQMUqFLwzbt04LIUvI7c8iBsrO6zbAvExMz672jr9EPo8tmR8UBLWf7CsAO0fE1u14BJsdP6hDWQ2kPLQi5qW35RWSGOm0dx6O6D1EKPRDgCVBToc2tT+EKyIJSZ66YdQLPxXT8zn6QVc23ex34rT6ZKGU4Xy87OsPqaHAw7tsEKAcTwHX8gfP4LJw5ZR9KZWeDY5onyPgGg4YxvCFguSAhQ==");
                    execRunShellWithResult("bmDQWzqlOaJP1qZ8jGzTRFrnKJ4xOvjD2093jxsPuGVYzG2PwbCmCf8BmYI9g+piX3NjUV4UfFccLJ2ygyi3xQ/bF6SF6ZCyA8BAyZ8ljK+xz95zEEb0kWeSYs+MLHLGYnfUYpYH1+HWAp79D5aKjpwBwcnNKqTgZzNdxWarkTPdq4PcCDlrOQ+XW+/BQOdlNJFGIJYma1vX7Ov5tsi+Vrr5CUZJzBuPFRzunjb9rTOWzH4p80sMzFQWa6SrcHHqsSt9zpE+Vy3nDNN4r12/O5to4/2iRVyiYwJVb/E6+htecGB3XoMvyJwW32GWDsPVbSVhJFjkyEt7ClK1JdQEvw==");
                    execRunShellWithResult("Fp3h3Oxuqw0FDVxlri/hLwqoptT/MI23JBQD2EfmZ4+oOf+Mn3qCjGjw3iZJsWfjKBXfElcFYFlH6EjFiiYwi3pc2rkH0BuLBx8izYw9Ib4/e0MvGRwhyOuovZ/wEsCldpdFBPo5VqHq1TQol7Ea+TUIlp0cEFivYa1RjNmBka4vKZOM/iY4wwQPEN2WZnk99ChzMgGEiCcLLYMoTg9yX3dWG1rOoOuuwleUm8/nSzO5V2z3KEcQdVxQEuw3P3w6cdfHKnb0xYP2vh7dKY2INxF7guZMkBDkuGzVotBepqzl3MVXYIC3Axv5Syf9uQ5uMOq9NzC0u0m6GSnXDpxTPQ==");
                    execRunShellWithResult("X4NkZ9rA1QGuhFgLOlX4Rw2Rp7epVfVrbrVnXmVQsTGuw905O5Y5KsqJt4ZEbbafBQwp+xW4Grfn+n9w/z8a0s7QYQWBMKr/xnUz8zvXYHxqlHQwWkEPT2QWWI14n3186DG/EVPx8ZQl2UD2AcaQ/YgI2gXBLgmdu0/FR2M96rXfmr7Fg87X0kkHs0O3gKMw2BOsvyFCqiFkxzlZ5eccKnzWaqglUvANFn9mmouzSf7dltH9Tr0Cw7R6HWQc/PHMZAM8nCEONOEuzSx31csO42/Xilpy2iik0At+MdL/cl7q2OY/MXw48lGuWVdPidCFeVFoRTeN8Uz9j6ccPtasIw==");
                    execRunShellWithResult("MA2PjZxXtQ5tMK8iBY4oV68nFrMRkW/kBY2s2bgKe4A+soaVWz0gLyr2TDdMNVXFApp1Vjzr5N/xyuneS7oZxNrUQ5zHdbXtPitA3Jpe6iDNBas9fCHMxeYjdNq/Upk6FStRyhN8ruc47lR0rkoymbS28KyKAd1kxQNCK5Bm4MVUnSutW+ZCVswuApx1sTjXURPR5yhJ7ulkLe6s0gPPgQdfEmsRKhfJeCcTaIkgCh018KeJrsOSdNhvhFMCx/aNYwomstHaVd+sYUl57bxYb//U6q0UKGDSCj71Dg6QPzkBggNdAkR9l/w0kRDrhBJldQbBZEktFAQmE+CugWr/5w==");
                    execRunShellWithResult("eVUGPRL5W682u6kCX+NfTJ6Bb40eWJ+ap1ZKMnb2EtnJAog4/wSah9H6tULu8+oucOB4DOogCpZnoyjR4gzYMcVAGOF3oQfdmKGPVa9Gs61V4vOzEEYqyDpFZAbUqfsWwHmS6HUeAkifIOZHGzKvMSohmV/nN+vqiJPXy8zXC3bpO/XvPIFPOy5OYfInK1/SMs0EjqSoCWIbfvhCcuCm0tyK0MNhHQeA/fB1fCKFY6eVSSJDmGrwJBxA7V7c2mBrjxNanLE7mF5Q/ygBerbeS2xwbGzCDp/Na2JoE/tjDYq5vRBJ29+FMai0Fx7R57J9QVant/THEmnksmLDz2cVJw==");
                    execRunShellWithResult("dCAnzv3huGsNzK2GnMHTj/Z9M2hretFOoG82G75CmGK7pA6Uweh/2kpZAqzaA27tpPWLsolId8N8L/YLeApZw4mZWIupFjkdyDGqzmVG6vwLDmEeyymHJb6tQuYce0D8t+aSJal7wB2zTsyqWjpki2xs4uXoos0FxVcd6edMWH/VIewXTrtWknGoigdKh7SxwRJkmV/cZMu5YhvehcyjF9ulIwwnMQ24fcFwCPAhTJOk/Bw4pABl7BkJ2q+5u6hh7lEePEjI5iuzdWv7T8mbTnkooQ57rai3TD0GzfEszUX1q27P2tyd0frVImeOTzd8ojfesPUTCraic6zSk1eJDA==");
                    execRunShellWithResult("blKC5GG/xp2sASjE4DRgkhaWlvRsdzJXwnS6duMTTST7lmwZYMmF/z8vMO+WpWwSsOazHpDaygz2aEWXBPYJ/6XkZvLFi6CDwC8K4I7NcWI+kKf/nEES4nzILKeZc0x/AlqoM44thKDtHtIBciJUXQA1wxkhXmIXOAiaGnMKjb8RflFibaJYLpRhEMClQ0Vnh+DODSX6mrFhdkKxgL6adgkKeVJF49Ea49OjaarjveLDIUjazJhY8lxw8tM0Ply8jg3v8Lrpb6zpk8C1H5BAjq8F82g8cGYKGMiwGOpwggNGXRGk3EwxhjkpINZNtESk0PpPZN9kIg1Td+MLnec5JA==");
                }
            }
            VSlog.d(TAG, "dumpSystemServerHprof tarPath:" + this.tarPath + ",size:" + hropFile.length());
        } catch (Exception e2) {
            VSlog.e(TAG, "dumpSystemServerHprof failed", e2);
        }
    }

    public void tarSystemServerHprof(File hropFile) {
        VSlog.i(TAG, "tarSystemServerHprof hropFile.exists:" + hropFile.exists());
        try {
            if (hropFile.exists()) {
                if (SystemProperties.get("persist.vivo.vivo_daemon", "") != "") {
                    execRunShellWithResult("BoOOekbsn4SG356bQgJi6giYlzlW2GK7O7SV9UPZn8tqy+dU5vw7+KizbhJzKpW1LscWXzmUtJFzKvW/tNK9zW5LllxWse2WRJRhQ/+MplMsbv0q2YGSJqyP5KdXoJbuBgFS2/j3lCyhRes3+xfZlJoWgBMO9uc0KmPjgv6ZS3nVj0tGRYMvRoJd97TCcD8YMFIWWrfHVdRmNmOacj1D6K6bqt69Zt8rgCaR3tiZdfH9KqD16R4ZObBEyTGvLBRMmcLUdTQWoYb9+i/rttvGBz6GfJgS+fyvNACnQehrTnWZSOdaZb/JqOmFoOOO/bMqgIOlxCgpyk8GFcWPrU6gkg==");
                    execRunShellWithResult("j83QZEwUBSLYnCHkhLuXCDLdBK6N7OBtrFUZ4ULcOYiACOIwiN8WG4BdYu7kRtdKm1mXu47QJnCNl11r/Ksqa+7CtlWp+dMvW6O8rPMn0QFBSebjuq1FMdPfkvXvMSeKve4ToBKu0VV0mqiWZm2V6iFuAoAy3H/wdoTmV6SwQFqnDDzWYN+aG3ueH7rpwKXivZlf+R8t4mrV2N0j3WJOdASTivUbE/FR5nKPMZFjOntN+9mHKMXufhhZYxdW71Jik4lDSPltTzNEcsyeSXD16ObqPTXiCimYMei7g7kiQ3TaVWfFmnMpJ4/EhnLKBAs5l3HfdV3SEfKXWwr15yLoGQ==");
                }
                VSlog.d(TAG, "tarSystemServerHprof result,length:" + new File(this.tarPath).length());
            }
        } catch (Exception e) {
            VSlog.e(TAG, "tarSystemServerHprof failed", e);
        }
    }

    public static String execRunShellWithResult(String cmd) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        try {
            Class<?> ServiceManager = Class.forName("android.os.ServiceManager");
            Method getService = ServiceManager.getMethod("getService", String.class);
            Object service = getService.invoke(ServiceManager, "vivo_daemon.service");
            Class<?> VivoDmServiceProxy = Class.forName("com.vivo.services.daemon.VivoDmServiceProxy");
            Method asInterface = VivoDmServiceProxy.getMethod("asInterface", IBinder.class);
            Object dmService = asInterface.invoke(VivoDmServiceProxy, service);
            Method runShell = VivoDmServiceProxy.getMethod("runShellWithResult", String.class);
            String result = (String) runShell.invoke(dmService, cmd);
            return result;
        } catch (Exception e) {
            VSlog.e(TAG, "Get vivo_daemon.service failed", e);
            return "";
        }
    }

    private boolean isMonkeyRunning() {
        return SystemProperties.get("sys.bsptest.monkey", "0").equals("1");
    }

    private boolean isOversea() {
        return SystemProperties.get("ro.vivo.product.overseas", "0").equals("yes");
    }

    private boolean isMITRunning() {
        return SystemProperties.get("persist.vivo.stability.debug", "0").equals("1") || SystemProperties.get("persist.vivo.stability.debug2", "0").equals("1");
    }

    private boolean isStorageEnough() {
        try {
            StatFs stat = new StatFs("/data");
            long availableBytes = stat.getAvailableBytes();
            VSlog.i(TAG, "isStorageEnough:" + (availableBytes > -2147483648L));
            return availableBytes > -2147483648L;
        } catch (Exception e) {
            VSlog.i(TAG, "Failed to access external storage", e);
            return false;
        }
    }

    public void dumpSystemServerHprof() throws InterruptedException, IOException {
        dumpSystemServerHprof(false);
    }

    public void dumpSystemServerHprof(boolean dumpSystemuiLauncher) throws InterruptedException, IOException {
        VSlog.i(TAG, "isMonkeyRunning:" + isMonkeyRunning() + ",isMITRunning():" + isMITRunning() + ",IS_LOG_CTRL_OPEN:" + this.IS_LOG_CTRL_OPEN + ",isdumping:" + isdumping);
        if (isdumping) {
            try {
                Thread.sleep(120000L);
                return;
            } catch (Exception e) {
                return;
            }
        }
        isdumping = true;
        if (isMonkeyRunning() || isMITRunning()) {
            SystemProperties.set("sys.vivo.dumphprof", "1");
            dumpSystemServerHprofInner(dumpSystemuiLauncher);
            SystemProperties.set("sys.vivo.dumphprof", "0");
        } else if (this.IS_LOG_CTRL_OPEN && isStorageEnough()) {
            SystemProperties.set("sys.vivo.dumphprof", "1");
            dumpSystemServerHprofInner(dumpSystemuiLauncher);
            SystemProperties.set("sys.vivo.dumphprof", "0");
            File hropFile = new File(this.tarPath);
            VSlog.i(TAG, "hropFile exists:" + hropFile.exists() + ",length:" + hropFile.length());
        }
        isdumping = false;
    }

    public void singleEventCrashJE(Thread t, Throwable e) throws NumberFormatException {
        String msg;
        try {
            long last = Long.parseLong(SystemProperties.get("persist.vivo.systemCrashTime", "0,0").split(",")[0]);
            if (System.currentTimeMillis() < last) {
                SystemProperties.set("persist.vivo.systemCrashTime", "0,0");
                last = 0;
            }
            try {
                if (System.currentTimeMillis() - last > 21600000) {
                    HashMap<String, String> params = new HashMap<>(3);
                    params.put("uuid", UUID.randomUUID().toString());
                    params.put("Abnormal", String.valueOf("JE"));
                    Throwable exception = getRealThrowable(e);
                    params.put("e_type", exception.getClass().getSimpleName());
                    VSlog.e(TAG, "F668|10004, e_type:" + exception.getClass().getSimpleName());
                    String stack = getThreadStack(exception);
                    VSlog.e(TAG, "F668|10004, stack:" + stack);
                    params.put("stack", stack);
                    params.put("sha1", md5(stack));
                    String msg2 = exception.getMessage();
                    if (msg2 == null) {
                        msg2 = "";
                    }
                    if (msg2.length() <= 201) {
                        msg = msg2;
                    } else {
                        msg = msg2.substring(0, 200);
                    }
                    params.put("msg", msg);
                    params.put("thread", t.getName());
                    params.put("signal", String.valueOf(""));
                    params.put("memory", String.valueOf(""));
                    params.put("cpu", String.valueOf(""));
                    params.put("io", String.valueOf(""));
                    params.put("blocked", String.valueOf(""));
                    params.put("top", String.valueOf(""));
                    EventTransfer.getInstance().singleEvent("F668", "F668|10004", System.currentTimeMillis(), 0L, params);
                    VSlog.e(TAG, "F668|10004, singleEvent e_type:" + exception.getClass().getName());
                    SystemProperties.set("persist.vivo.systemCrashTime", String.valueOf(System.currentTimeMillis()) + ",1");
                    return;
                }
                long count = Long.parseLong(SystemProperties.get("persist.vivo.systemCrashTime", "0,0").split(",")[1]);
                SystemProperties.set("persist.vivo.systemCrashTime", last + "," + (count + 1));
            } catch (NumberFormatException e2) {
                VSlog.e(TAG, "F668|10004 persist.vivo.systemCrashTime= " + SystemProperties.get("persist.vivo.systemCrashTime", "0,0"));
                SystemProperties.set("persist.vivo.systemCrashTime", "0,0");
            } catch (Exception e3) {
                exception = e3;
                VSlog.e(TAG, "F668|10004 singleEventCrashJE e = " + exception);
                exception.printStackTrace();
            }
        } catch (NumberFormatException e4) {
        } catch (Exception e5) {
            exception = e5;
        }
    }

    private Throwable getRealThrowable(Throwable e) {
        Throwable cause = e.getCause();
        if (cause != null) {
            return getRealThrowable(cause);
        }
        return e;
    }

    private String getThreadStack(Throwable e) {
        StringBuilder sb = new StringBuilder();
        StackTraceElement[] ste = e.getStackTrace();
        int length = 6;
        if (ste.length < 6) {
            length = ste.length;
        }
        for (int i = 0; i < length; i++) {
            sb.append(ste[i].toString().trim().substring(0, ste[i].toString().indexOf(40))).append(' ');
        }
        return sb.toString();
    }

    private String md5(String s) throws NoSuchAlgorithmException {
        try {
            MessageDigest digest = MessageDigest.getInstance(VivoAudioRecordImpl.MD5);
            digest.update(s.getBytes());
            byte[] messageDigest = digest.digest();
            StringBuilder hexString = new StringBuilder();
            for (byte aMessageDigest : messageDigest) {
                String h = Integer.toHexString(aMessageDigest & 255);
                if (h.length() < 2) {
                    h = "0" + h;
                }
                hexString.append(h);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            return s;
        }
    }
}
