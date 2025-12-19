package com.vivo.clipboard;

import android.content.ContentValues;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.widget.IVigourTierConfig;
import android.widget.Toast;
import com.vivo.clipboard.database.VivoSupClipDbDaoWrap;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes.dex */
public class VivoClipHistoryController {
    public static final int S_MAX_CLIPDATA_HISTORY_COUNT = 20;
    private static final String TAG = "VivoClipHistoryController";
    public static VivoClipHistoryController mInstance = null;
    private VivoSupClipDbDaoWrap mClipDbDao;
    private Context mContext;
    private LinkClipData mTail;
    private int mUserId;
    private ArrayList<VivoSupClipData> mVivoClipDatas;
    private Callback mVivoDataChangedCallback;
    private Handler mWorkHandler;
    private final Object mLock = new Object();
    private LinkClipData mVivoLinkClipDatas = null;
    private int mTotalNum = 0;
    private boolean mIsXSpace = false;
    private int mXSpaceTotoalNum = 0;
    private Handler mUIHandler = new Handler(Looper.getMainLooper());

    public interface Callback {
        void clipDataAdd();

        void onDataChanged();
    }

    private VivoClipHistoryController(Context context, Handler handler) {
        this.mVivoClipDatas = null;
        this.mContext = context;
        this.mVivoClipDatas = new ArrayList<>();
        this.mClipDbDao = new VivoSupClipDbDaoWrap(context);
        this.mWorkHandler = handler;
    }

    public static VivoClipHistoryController getInstance(Context context, Handler handler) {
        if (mInstance == null) {
            synchronized (VivoClipHistoryController.class) {
                if (mInstance == null) {
                    mInstance = new VivoClipHistoryController(context, handler);
                }
            }
        }
        return mInstance;
    }

    public void initialize(int userId) {
        VLog.d(TAG, "initialize user:" + userId);
        synchronized (this.mLock) {
            this.mUserId = userId;
            ArrayList<VivoSupClipData> datas = this.mClipDbDao.queryLimit(userId);
            this.mTail = null;
            this.mVivoLinkClipDatas = null;
            this.mTotalNum = 0;
            if (datas != null && datas.size() > 0) {
                Iterator<VivoSupClipData> it = datas.iterator();
                while (it.hasNext()) {
                    VivoSupClipData data = it.next();
                    if (this.mVivoLinkClipDatas == null) {
                        this.mVivoLinkClipDatas = new LinkClipData(data);
                        this.mTail = this.mVivoLinkClipDatas;
                    } else {
                        this.mTail.mNext = new LinkClipData(data);
                        this.mTail.mNext.mPrivious = this.mTail;
                        this.mTail = this.mTail.mNext;
                    }
                    this.mTotalNum++;
                }
            }
            flushClipDatas();
        }
    }

    public void setXSpace(boolean xspace) {
        this.mIsXSpace = xspace;
    }

    public boolean getXSpace() {
        return this.mIsXSpace;
    }

    public void addClipData(VivoSupClipData clipData) {
        if (clipData == null || clipData.getXSpace()) {
            return;
        }
        VLog.d(TAG, "add clipdata:" + clipData.toString());
        synchronized (this.mLock) {
            if (checkClipDataValid(clipData)) {
                checkDuplicateData(clipData);
                addClipDataInternal(clipData);
                flushClipDatas();
            }
        }
    }

    public VivoSupClipData getClipData(int index) {
        synchronized (this.mLock) {
            if (index >= 0) {
                if (index < getSize()) {
                    return this.mVivoClipDatas.get(index);
                }
            }
            return null;
        }
    }

    public void deleteClipData(String clipId) {
        synchronized (this.mLock) {
            deleteClipDataLocked(clipId);
            flushClipDatas();
        }
    }

    public void deleteUnLockedData() {
        synchronized (this.mLock) {
            deleteUnLockedDataLocked();
            flushClipDatas();
        }
    }

    public void deleteDeadlineData() {
        synchronized (this.mLock) {
            deleteDeadlineDataLocked();
            flushClipDatas();
        }
    }

    public void updateLockedState(String clipId, boolean isLocked) {
        synchronized (this.mLock) {
            updateLockedStateLock(clipId, isLocked);
            flushClipDatas();
        }
    }

    public int getLockedNumber() {
        int locked;
        synchronized (this.mLock) {
            locked = 0;
            for (LinkClipData guard = this.mVivoLinkClipDatas; guard != null; guard = guard.mNext) {
                if (guard.mClipData.getIsLocked()) {
                    locked++;
                }
            }
        }
        return locked;
    }

    public boolean isEmpty() {
        boolean zIsEmpty;
        synchronized (this.mLock) {
            zIsEmpty = this.mVivoClipDatas.isEmpty();
        }
        return zIsEmpty;
    }

    public int getSize() {
        int size;
        synchronized (this.mLock) {
            size = this.mVivoClipDatas.size();
        }
        return size;
    }

    public void setDataChangedCallback(Callback callback) {
        this.mVivoDataChangedCallback = callback;
    }

    public boolean contiansSpecialUri(String cpiAuthory) {
        synchronized (this.mLock) {
            for (LinkClipData guard = this.mVivoLinkClipDatas; guard != null; guard = guard.mNext) {
                if (guard.mClipData.contians(cpiAuthory)) {
                    return true;
                }
            }
            return false;
        }
    }

    private void copyOnWrite() {
    }

    private boolean checkClipDataValid(VivoSupClipData clipData) {
        int type = clipData.getType();
        if (type == 8) {
            VivoSupMulImageClipData vivoSupMulImageClipData = (VivoSupMulImageClipData) clipData;
            if (vivoSupMulImageClipData.getUris().size() > 9) {
                showToast(51250013);
                return false;
            }
        }
        if (type == 1) {
            VivoSupTextClipData textClipData = (VivoSupTextClipData) clipData;
            CharSequence str = textClipData.getText();
            if (TextUtils.isEmpty(str) || TextUtils.isEmpty(str.toString().trim())) {
                return false;
            }
        }
        return ((type == 2 || type == 3) && clipData.getContainVideo()) ? false : true;
    }

    private void showToast(final int resId) {
        this.mUIHandler.post(new Runnable() { // from class: com.vivo.clipboard.VivoClipHistoryController$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$showToast$0(resId);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showToast$0(int resId) {
        Toast.makeText(this.mContext, resId, 0).show();
    }

    private boolean checkDuplicateData(VivoSupClipData destClipData) {
        for (LinkClipData guard = this.mVivoLinkClipDatas; guard != null; guard = guard.mNext) {
            if (destClipData.equals(guard.mClipData)) {
                guard.setInvalid(true);
                destClipData.setIsLocked(guard.mClipData.getIsLocked());
                return true;
            }
        }
        return false;
    }

    private void addClipDataInternal(VivoSupClipData clipData) {
        deleteInValidDataLocked();
        deleteMoreDataLocked();
        VLog.d(TAG, "add clipdata total before:" + this.mTotalNum);
        if (this.mTotalNum < 20) {
            addClipDataLocked(clipData);
        }
    }

    private void deleteClipDataLocked(String clipId) {
        LinkClipData guard = this.mVivoLinkClipDatas;
        while (true) {
            if (guard == null) {
                break;
            }
            if (guard.mClipData.getClipId().equals(clipId)) {
                guard.setInvalid(true);
                break;
            }
            guard = guard.mNext;
        }
        deleteInValidDataLocked();
    }

    private void deleteInValidDataLocked() {
        ArrayList<String> deleteClipIDs = new ArrayList<>();
        for (LinkClipData guard = this.mVivoLinkClipDatas; guard != null; guard = guard.mNext) {
            if (guard.getInvalid()) {
                deleteLinkedData(guard);
                deleteClipIDs.add(guard.mClipData.getClipId());
            }
        }
        deleteDbData(deleteClipIDs);
    }

    private void deleteMoreDataLocked() {
        ArrayList<String> deleteClipIDs = new ArrayList<>();
        for (LinkClipData guard = this.mTail; this.mTotalNum >= 20 && guard != null; guard = guard.mPrivious) {
            if (!guard.mClipData.getIsLocked()) {
                deleteLinkedData(guard);
                deleteClipIDs.add(guard.mClipData.getClipId());
            }
        }
        deleteDbData(deleteClipIDs);
    }

    private void deleteUnLockedDataLocked() {
        ArrayList<String> deleteClipIDs = new ArrayList<>();
        for (LinkClipData guard = this.mVivoLinkClipDatas; guard != null; guard = guard.mNext) {
            if (!guard.mClipData.getIsLocked()) {
                deleteLinkedData(guard);
                deleteClipIDs.add(guard.mClipData.getClipId());
            }
        }
        deleteDbData(deleteClipIDs);
    }

    private void deleteDeadlineDataLocked() {
        ArrayList<String> deleteClipIDs = new ArrayList<>();
        for (LinkClipData guard = this.mVivoLinkClipDatas; guard != null; guard = guard.mNext) {
            if (guard.mClipData.isDeadline() && !guard.mClipData.getIsLocked()) {
                deleteLinkedData(guard);
                deleteClipIDs.add(guard.mClipData.getClipId());
            }
        }
        deleteDbData(deleteClipIDs);
    }

    private void deleteLinkedData(LinkClipData linkClip) {
        if (linkClip.mPrivious == null) {
            if (linkClip.mNext == null) {
                this.mTail = null;
                this.mVivoLinkClipDatas = null;
            } else {
                linkClip.mNext.mPrivious = null;
                this.mVivoLinkClipDatas = linkClip.mNext;
            }
        } else if (linkClip.mNext == null) {
            this.mTail = linkClip.mPrivious;
            linkClip.mPrivious.mNext = null;
        } else {
            linkClip.mPrivious.mNext = linkClip.mNext;
            linkClip.mNext.mPrivious = linkClip.mPrivious;
        }
        this.mTotalNum--;
    }

    private void updateLockedStateLock(String clipId, boolean isLocked) {
        new ArrayList();
        for (LinkClipData guard = this.mVivoLinkClipDatas; guard != null; guard = guard.mNext) {
            if (guard.mClipData.getClipId().equals(clipId)) {
                guard.mClipData.setIsLocked(isLocked);
                if (IVigourTierConfig.VOS) {
                    long timeStamp = System.currentTimeMillis();
                    guard.mClipData.setTimestamp(timeStamp);
                    ContentValues values = new ContentValues();
                    values.put("flag", Integer.valueOf(guard.mClipData.getPrivateFlag()));
                    if (!isLocked) {
                        values.put("timestamp", Long.valueOf(guard.mClipData.getTimestamp()));
                    }
                    VLog.d(TAG, "update locked:" + values.toString());
                    updateDbValue(clipId, values);
                    return;
                }
                updateDbLockedData(clipId, isLocked);
                return;
            }
        }
    }

    private void deleteDbData(String clipId) {
        if (this.mClipDbDao != null && !TextUtils.isEmpty(clipId)) {
            this.mClipDbDao.delete(clipId, this.mWorkHandler);
        }
    }

    private void deleteDbData(ArrayList<String> clipIds) {
        if (this.mClipDbDao != null && clipIds != null && clipIds.size() > 0) {
            this.mClipDbDao.deleteParitial(clipIds, this.mWorkHandler);
        }
    }

    private void updateDbLockedData(String clipId, boolean isLocked) {
        if (this.mClipDbDao != null && clipId != null) {
            this.mClipDbDao.updataClipLocked(clipId, isLocked);
        }
    }

    private void updateDbValue(String clipId, ContentValues values) {
        if (this.mClipDbDao != null && clipId != null) {
            this.mClipDbDao.updata(clipId, values);
        }
    }

    private void addClipDataLocked(VivoSupClipData clipData) {
        if (this.mVivoLinkClipDatas == null) {
            LinkClipData linkClipData = new LinkClipData(clipData);
            this.mTail = linkClipData;
            this.mVivoLinkClipDatas = linkClipData;
        } else {
            this.mVivoLinkClipDatas.mPrivious = new LinkClipData(clipData);
            this.mVivoLinkClipDatas.mPrivious.mNext = this.mVivoLinkClipDatas;
            this.mVivoLinkClipDatas = this.mVivoLinkClipDatas.mPrivious;
        }
        this.mTotalNum++;
        if (this.mClipDbDao != null && clipData != null) {
            this.mClipDbDao.save(clipData, this.mWorkHandler);
        }
        if (this.mVivoDataChangedCallback != null) {
            this.mVivoDataChangedCallback.clipDataAdd();
        }
    }

    private void flushClipDatas() {
        VLog.d(TAG, "flush clipboard datas size:" + this.mTotalNum);
        clear();
        for (LinkClipData guard = this.mVivoLinkClipDatas; guard != null; guard = guard.mNext) {
            add(guard.mClipData);
        }
        this.mUIHandler.post(new Runnable() { // from class: com.vivo.clipboard.VivoClipHistoryController$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$flushClipDatas$1();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: notityDataChanged, reason: merged with bridge method [inline-methods] */
    public void lambda$flushClipDatas$1() {
        VLog.d(TAG, "notify data changed:" + this.mVivoDataChangedCallback);
        if (this.mVivoDataChangedCallback != null) {
            this.mVivoDataChangedCallback.onDataChanged();
        }
    }

    private void add(VivoSupClipData clipData) {
        this.mVivoClipDatas.add(clipData);
    }

    private void clear() {
        this.mVivoClipDatas.clear();
    }

    private class LinkClipData {
        public VivoSupClipData mClipData;
        public LinkClipData mNext = null;
        public LinkClipData mPrivious = null;
        private boolean mInvalid = false;

        public LinkClipData(VivoSupClipData clipData) {
            this.mClipData = null;
            this.mClipData = clipData;
        }

        public void setInvalid(boolean invalid) {
            this.mInvalid = invalid;
        }

        public boolean getInvalid() {
            return this.mInvalid;
        }
    }
}
