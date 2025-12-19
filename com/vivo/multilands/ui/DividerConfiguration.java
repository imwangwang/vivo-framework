package com.vivo.multilands.ui;

import android.graphics.Point;
import android.graphics.Rect;
import android.text.TextUtils;
import android.view.SurfaceControl;
import com.vivo.multilands.util.MultiLandsTaskScene;
import java.io.Serializable;

/* loaded from: classes.dex */
public class DividerConfiguration implements Serializable {
    public static final int FLAG_ONLY_UPDATE_BUBBLE_MARGIN = 2;
    public static final int FLAG_SKIP_SET_FLOAT_BUTTON_ALPHA = 1;
    public int mDisplayId;
    public String mDisplayName;
    public int mDragMiddlePadding;
    public String mFloatingKey;
    public boolean mIsDraggable;
    public boolean mIsInAssoState;
    public boolean mIsNavVisible;
    public boolean mIsNight;
    public boolean mIsSupportDragToFull;
    public boolean mIsSupportRemoveAsso;
    public boolean mIsTaskVisible;
    public Rect mLeftBounds;
    public int mLeftNavMargin;
    public int mLeftPadding;
    public int mNavHeight;
    public int mNavOccupyColor;
    public int mNavPos;
    public Point mOffsetPosInFrame;
    public int mOrientation;
    public String mPackageName;
    public int mRightPadding;
    public boolean mRtl;
    public float mScaleInFrame;
    public MultiLandsTaskScene mScene;
    public SplitTaskPosition mSplitTaskPosition;
    public Rect mTaskFrame;
    public int mTaskId;
    public SurfaceControl mTaskSurface;
    public int mUpdateFlag;
    public int mUserId;

    public enum SplitTaskPosition {
        POS_DEFAULT,
        POS_TOP,
        POS_BOTTOM
    }

    public DividerConfiguration() {
        this.mUpdateFlag = 0;
        this.mFloatingKey = null;
        this.mPackageName = null;
        this.mScene = MultiLandsTaskScene.SCENE_NORMAL;
        this.mSplitTaskPosition = SplitTaskPosition.POS_DEFAULT;
        this.mTaskFrame = new Rect();
        this.mLeftBounds = new Rect();
        this.mOffsetPosInFrame = new Point();
        this.mScaleInFrame = 1.0f;
        this.mNavOccupyColor = -1710619;
    }

    public DividerConfiguration(String floatingKey, String packageName, MultiLandsTaskScene scene, SplitTaskPosition splitTaskPosition, int orientation, boolean isNight, Rect taskFrame, Rect leftBounds, int userId, String displayName, boolean assoState, boolean supportRemoveAsso, int displayId, boolean isDraggable, int leftNavMargin, boolean rtl, boolean isSupportDragToFull, int taskId, SurfaceControl taskSurface, int navHeight, int navPos, boolean isNavVisible, int dragMiddlePadding, int leftPadding, int rightPadding, int navOccupyColor, boolean isTaskVisible) {
        this.mUpdateFlag = 0;
        this.mFloatingKey = null;
        this.mPackageName = null;
        this.mScene = MultiLandsTaskScene.SCENE_NORMAL;
        this.mSplitTaskPosition = SplitTaskPosition.POS_DEFAULT;
        this.mTaskFrame = new Rect();
        this.mLeftBounds = new Rect();
        this.mOffsetPosInFrame = new Point();
        this.mScaleInFrame = 1.0f;
        this.mNavOccupyColor = -1710619;
        this.mFloatingKey = floatingKey;
        this.mPackageName = packageName;
        this.mScene = scene;
        this.mSplitTaskPosition = splitTaskPosition;
        this.mOrientation = orientation;
        this.mIsNight = isNight;
        this.mTaskFrame.set(taskFrame);
        this.mLeftBounds.set(leftBounds);
        this.mUserId = userId;
        this.mDisplayName = displayName;
        this.mIsInAssoState = assoState;
        this.mIsSupportRemoveAsso = supportRemoveAsso;
        this.mDisplayId = displayId;
        this.mIsDraggable = isDraggable;
        this.mLeftNavMargin = leftNavMargin;
        this.mRtl = rtl;
        this.mIsSupportDragToFull = isSupportDragToFull;
        this.mTaskId = taskId;
        this.mTaskSurface = taskSurface;
        this.mNavHeight = navHeight;
        this.mNavPos = navPos;
        this.mIsNavVisible = isNavVisible;
        this.mDragMiddlePadding = dragMiddlePadding;
        this.mLeftPadding = leftPadding;
        this.mRightPadding = rightPadding;
        this.mNavOccupyColor = navOccupyColor;
        this.mIsTaskVisible = isTaskVisible;
    }

    public boolean shouldUpdateDivider(DividerConfiguration newConfig, boolean isDividerVisible, boolean inDragFullFloatingState, boolean floatButtonSideChanged) {
        boolean boundsChanged = (this.mLeftBounds.isEmpty() || this.mLeftBounds.equals(newConfig.mLeftBounds)) ? false : true;
        if (isDividerVisible) {
            if (!TextUtils.equals(newConfig.mPackageName, this.mPackageName) || isSceneChangedInNormalAndVivoMultiTask(newConfig) || this.mIsNight != newConfig.mIsNight || !this.mTaskFrame.equals(newConfig.mTaskFrame)) {
                return true;
            }
            if (boundsChanged && !inDragFullFloatingState) {
                return true;
            }
            if ((!this.mIsTaskVisible && newConfig.mIsTaskVisible && inDragFullFloatingState) || floatButtonSideChanged) {
                return true;
            }
        }
        return false;
    }

    public void setUpdateFlag(DividerConfiguration newConfig, boolean inDragFullFloatingState) {
        if (inDragFullFloatingState && this.mOrientation != newConfig.mOrientation) {
            this.mUpdateFlag |= 1;
        }
        if (!inDragFullFloatingState && isSceneChangedInNormalAndVivoMultiTask(newConfig)) {
            this.mUpdateFlag |= 2;
        }
    }

    private boolean isSceneChangedInNormalAndVivoMultiTask(DividerConfiguration newConfig) {
        return (this.mScene == MultiLandsTaskScene.SCENE_NORMAL && newConfig.mScene == MultiLandsTaskScene.SCENE_VIVO_MULTI_TASK) || (this.mScene == MultiLandsTaskScene.SCENE_VIVO_MULTI_TASK && newConfig.mScene == MultiLandsTaskScene.SCENE_NORMAL);
    }

    public void clearUpdateFlag() {
        this.mUpdateFlag = 0;
    }

    public void setTo(DividerConfiguration config) {
        this.mFloatingKey = config.mFloatingKey;
        this.mPackageName = config.mPackageName;
        this.mScene = config.mScene;
        this.mSplitTaskPosition = config.mSplitTaskPosition;
        this.mOrientation = config.mOrientation;
        this.mIsNight = config.mIsNight;
        this.mTaskFrame.set(config.mTaskFrame);
        this.mLeftBounds.set(config.mLeftBounds);
        this.mUserId = config.mUserId;
        this.mDisplayName = config.mDisplayName;
        this.mIsInAssoState = config.mIsInAssoState;
        this.mIsSupportRemoveAsso = config.mIsSupportRemoveAsso;
        this.mDisplayId = config.mDisplayId;
        this.mIsDraggable = config.mIsDraggable;
        this.mLeftNavMargin = config.mLeftNavMargin;
        this.mRtl = config.mRtl;
        this.mIsSupportDragToFull = config.mIsSupportDragToFull;
        this.mTaskId = config.mTaskId;
        this.mTaskSurface = config.mTaskSurface;
        this.mNavHeight = config.mNavHeight;
        this.mNavPos = config.mNavPos;
        this.mIsNavVisible = config.mIsNavVisible;
        this.mDragMiddlePadding = config.mDragMiddlePadding;
        this.mLeftPadding = config.mLeftPadding;
        this.mRightPadding = config.mRightPadding;
        this.mNavOccupyColor = config.mNavOccupyColor;
        this.mIsTaskVisible = config.mIsTaskVisible;
    }

    public String toString() {
        return "DividerConfiguration{mTaskId=" + this.mTaskId + ", mFloatingKey=" + this.mFloatingKey + ", mPackageName=" + this.mPackageName + ", mScene=" + this.mScene + ", mSplitTaskPosition=" + this.mSplitTaskPosition + ", mTaskFrame=" + this.mTaskFrame + ", mLeftBounds=" + this.mLeftBounds + ", mOrientation=" + this.mOrientation + ", mIsNight=" + this.mIsNight + ", mUserId=" + this.mUserId + ", mDisplayName=" + this.mDisplayName + ", mIsInAssoState=" + this.mIsInAssoState + ", mIsSupportRemoveAsso=" + this.mIsSupportRemoveAsso + ", mDisplayId=" + this.mDisplayId + ", mIsDraggable=" + this.mIsDraggable + ", mLeftNavMargin=" + this.mLeftNavMargin + ", mRtl=" + this.mRtl + ", mIsSupportDragToFull=" + this.mIsSupportDragToFull + ", mTaskSurface=" + this.mTaskSurface + ", mNavHeight=" + this.mNavHeight + ", mNavPos=" + this.mNavPos + ", mIsNavVisible=" + this.mIsNavVisible + ", mDragMiddlePadding=" + this.mDragMiddlePadding + ", mLeftPadding=" + this.mLeftPadding + ", mRightPadding=" + this.mRightPadding + ", mNavOccupyColor=" + Integer.toHexString(this.mNavOccupyColor) + ", mIsTaskVisible=" + this.mIsTaskVisible + '}';
    }
}
