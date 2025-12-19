package com.vivo.framework.autorecover;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.view.IWindow;
import vivo.app.autorecover.AbsSystemAutoRecoverManager;
import vivo.app.autorecover.ISystemAutoRecoverManager;
import vivo.app.autorecover.VivoParcelableException;

/* loaded from: classes.dex */
public class SystemAutoRecoverManager extends AbsSystemAutoRecoverManager {
    private static SystemAutoRecoverManager sInstance = null;
    private static ISystemAutoRecoverManager sService;

    private SystemAutoRecoverManager() {
    }

    public static synchronized SystemAutoRecoverManager getInstance() {
        if (sInstance == null) {
            sInstance = new SystemAutoRecoverManager();
            getService();
        }
        return sInstance;
    }

    private static ISystemAutoRecoverManager getService() {
        if (sService == null) {
            IBinder binderService = ServiceManager.getService("system_auto_recover_service");
            if (binderService != null) {
                sService = ISystemAutoRecoverManager.Stub.asInterface(binderService);
            } else {
                return null;
            }
        }
        return sService;
    }

    public boolean ignoreExceptionIfNeed(Throwable exception) {
        try {
            if (getService() != null) {
                return getService().ignoreExceptionIfNeed(new VivoParcelableException(exception));
            }
            return false;
        } catch (RemoteException e) {
            return false;
        }
    }

    public void requestCheckForInputException(IWindow window, boolean isOpaque) {
        try {
            if (getService() != null) {
                getService().requestCheckForInputException(window, isOpaque);
            }
        } catch (RemoteException e) {
        }
    }

    public void reportBackKeyException(IWindow window, int exceptionType) {
        try {
            if (getService() != null) {
                getService().reportBackKeyException(window, exceptionType);
            }
        } catch (RemoteException e) {
        }
    }

    public void reportImeBackKeyException(String inputMethodId, int exceptionType, String packageName) {
        try {
            if (getService() != null) {
                getService().reportImeBackKeyException(inputMethodId, exceptionType, packageName);
            }
        } catch (RemoteException e) {
        }
    }

    public void reportDeadSystemException() {
        try {
            if (getService() != null) {
                getService().reportDeadSystemException();
            }
        } catch (RemoteException e) {
        }
    }

    public void reportTransparentWindowExceptionHandled(IWindow window, int seq) {
        try {
            if (getService() != null) {
                getService().reportTransparentWindowExceptionHandled(window, seq);
            }
        } catch (RemoteException e) {
        }
    }

    public void reportSystemException(int callingUid, String descriptor, int transactionCode, int oneway, Exception exp) {
        try {
            if (getService() != null) {
                getService().reportSystemException(callingUid, descriptor, transactionCode, oneway, new VivoParcelableException(exp));
            }
        } catch (RemoteException e) {
        }
    }
}
