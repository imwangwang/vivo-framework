package com.vivo.clipboard.ui;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.provider.Settings;
import android.util.FtDeviceInfo;
import android.util.LruCache;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.vivo.clipboard.IVivoSupClipboardBitmapBinder;
import com.vivo.clipboard.VivoClipHistoryController;
import com.vivo.clipboard.VivoSupClipData;
import com.vivo.clipboard.VivoSupClipboardCallback;
import com.vivo.clipboard.VivoSupClipboardConnect;
import com.vivo.clipboard.VivoSupClipboardManager;
import com.vivo.common.utils.FontSizeLimitUtils;
import com.vivo.common.utils.VLog;
import vivo.app.clipboard.ClipboardItemLayout;

/* loaded from: classes.dex */
public class VivoClipboardInputDataAdapter extends BaseAdapter implements VivoClipHistoryController.Callback {
    private static final int BITMAP_CACHE_SIZE = 10;
    private static final String TAG = "VivoClipboardInputDataAdapter";
    protected Context mContext;
    private Drawable mDamagedDrawable;
    private final LayoutInflater mInflater;
    private LoadImageThread mLoadImageThread;
    private VivoSupClipboardConnect mServiceConnect;
    private int mUserId;
    private VivoClipHistoryController mVivoClipHistoryDataCtrl;
    private int mMaxtShowTextlenght = 65536;
    private final int CLIPBOARD_LOAD_IMG = 0;
    protected final int TYPE_TEXT = 0;
    protected final int TYPE_IMG = 1;
    protected final int TYPE_MULTI_IMG = 2;
    protected final int TYPE_HTML = 3;
    private final LruCache<String, Bitmap> mBitmapCache = new LruCache<>(10);
    private boolean needDoItemAddAnim = false;
    private int mCurDeletePosition = -1;
    private PathInterpolator itemInterpolator = new PathInterpolator(0.25f, 0.1f, 0.25f, 1.0f);
    private final float ALPHA_STAR_VALUE = 0.0f;
    private final float ALPHA_END_VALUE = 1.0f;
    private final float SCALE_START_VALUE = 0.0f;
    private final float SCALE_END_VALUE = 1.0f;
    private final int ANIM_DURATION_TIME = 350;
    private int mGridViewColumn = 4;
    private boolean isTablet = "tablet".equals(FtDeviceInfo.getDeviceType());
    private Handler mLoadImageHandler = new Handler() { // from class: com.vivo.clipboard.ui.VivoClipboardInputDataAdapter.1
        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 0:
                    ViewContentProperty viewContentProperty = (ViewContentProperty) msg.obj;
                    VivoClipboardInputDataAdapter.this.setViewContent(viewContentProperty.viewHolder, viewContentProperty.position, viewContentProperty.isTextViewVisiable, viewContentProperty.text, viewContentProperty.isImageViewVisiable, viewContentProperty.bitmap, viewContentProperty.isMultiImg, viewContentProperty.isGifImg);
                    break;
            }
        }
    };
    protected int mItemHeight = getItemHeight();

    public VivoClipboardInputDataAdapter(Context context, int userId) {
        this.mContext = context;
        this.mUserId = userId;
        this.mInflater = LayoutInflater.from(this.mContext);
        this.mDamagedDrawable = this.mContext.getResources().getDrawable(50464081, null);
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.mVivoClipHistoryDataCtrl.getSize();
    }

    @Override // android.widget.Adapter
    public VivoSupClipData getItem(int position) {
        return this.mVivoClipHistoryDataCtrl.getClipData(position);
    }

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return position;
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        int viewType = getItemViewType(position);
        View mView = this.mInflater.inflate(getItemLayoutRes(viewType), parent, false);
        if (mView == null) {
            throw new RuntimeException("Clipboard input view is null");
        }
        ViewGroup.LayoutParams lp = mView.getLayoutParams();
        if (lp != null) {
            lp.height = this.mItemHeight;
            mView.setLayoutParams(lp);
        }
        if (this.isTablet && this.needDoItemAddAnim) {
            int itemWith = parent.getMeasuredWidth() / this.mGridViewColumn;
            doAddAnim(mView, position, itemWith, this.mItemHeight);
        }
        TextView superClipboardTextView = (TextView) mView.findViewById(51183724);
        ImageView superClipboardLockImage = (ImageView) mView.findViewById(51183722);
        ImageView superClipboardItemImage = (ImageView) mView.findViewById(51183721);
        ImageView superClipboardPicType = (ImageView) mView.findViewById(51183723);
        ImageView superClipboadGif = (ImageView) mView.findViewById(51183720);
        ViewHolder mViewHolder = new ViewHolder();
        mViewHolder.superClipboardDataText = superClipboardTextView;
        mViewHolder.superLockImage = superClipboardLockImage;
        mViewHolder.superClipboardDataImg = superClipboardItemImage;
        mViewHolder.superClipboardPicType = superClipboardPicType;
        mViewHolder.superClipboaardGif = superClipboadGif;
        if (mView instanceof ClipboardItemLayout) {
            ((ClipboardItemLayout) mView).setTextView(superClipboardTextView);
        }
        setupViewHolder(mViewHolder, position);
        return mView;
    }

    private void doAddAnim(View itemView, int position, int itemWidth, int itemHeight) {
        if (position == 0) {
            AnimatorSet animatorSet = new AnimatorSet();
            ObjectAnimator alphaAnimator = ObjectAnimator.ofFloat(itemView, "alpha", 0.0f, 1.0f);
            ObjectAnimator scaleXAnimator = ObjectAnimator.ofFloat(itemView, "scaleX", 0.0f, 1.0f);
            ObjectAnimator scaleYAnimator = ObjectAnimator.ofFloat(itemView, "scaleY", 0.0f, 1.0f);
            animatorSet.playTogether(alphaAnimator, scaleXAnimator, scaleYAnimator);
            animatorSet.setInterpolator(this.itemInterpolator);
            animatorSet.setDuration(350L);
            animatorSet.start();
            return;
        }
        doAddMoveAnim(itemView, position, itemWidth, itemHeight);
    }

    private void doAddMoveAnim(View view, int position, int itemWidth, int itemHeight) {
        float translationX;
        float translationY;
        AnimatorSet animatorSet = new AnimatorSet();
        if (position != 0 && position % this.mGridViewColumn == 0 && position == getCount() - 1) {
            translationX = (this.mGridViewColumn - 1) * itemWidth;
            translationY = -itemHeight;
        } else {
            translationX = -itemWidth;
            translationY = 0.0f;
        }
        ObjectAnimator translationXAnimator = ObjectAnimator.ofFloat(view, "translationX", translationX, 0.0f);
        ObjectAnimator translationYAnimator = ObjectAnimator.ofFloat(view, "translationY", translationY, 0.0f);
        animatorSet.playTogether(translationXAnimator, translationYAnimator);
        animatorSet.setDuration(350L);
        animatorSet.setInterpolator(this.itemInterpolator);
        animatorSet.start();
    }

    protected int getItemLayoutRes(int viewType) {
        return 0;
    }

    protected int getItemHeight() {
        int itemHeight = (int) this.mContext.getResources().getDimension(51119151);
        VLog.d(TAG, "Item  height:" + itemHeight);
        return itemHeight;
    }

    public int getLockedNumber() {
        return this.mVivoClipHistoryDataCtrl.getLockedNumber();
    }

    public CharSequence getItemText(int position) {
        VivoSupClipData clip = getItem(position);
        if (clip != null) {
            return clip.getClipDataText();
        }
        return "";
    }

    protected CharSequence limitShowTextLength(CharSequence text) {
        if (text.length() > this.mMaxtShowTextlenght) {
            return text.subSequence(0, this.mMaxtShowTextlenght - 1);
        }
        return text;
    }

    public boolean getItemLockedState(int position) {
        VivoSupClipData clip = getItem(position);
        if (clip != null) {
            return clip.getIsLocked();
        }
        return false;
    }

    public void deleteSelectedItem(int position) {
        VivoSupClipData clip = getItem(position);
        if (clip != null) {
            resetAddAnimCondition();
            this.mVivoClipHistoryDataCtrl.deleteClipData(clip.getClipId());
        }
    }

    public void deleteUnLockedItem() {
        this.mVivoClipHistoryDataCtrl.deleteUnLockedData();
    }

    public void setClipHistoryData(VivoClipHistoryController clipHistoryData) {
        this.mVivoClipHistoryDataCtrl = clipHistoryData;
        if (this.mVivoClipHistoryDataCtrl != null) {
            this.mVivoClipHistoryDataCtrl.setDataChangedCallback(this);
        }
    }

    public void updateItemLockedState(int position) {
        VivoSupClipData clip = getItem(position);
        if (clip != null) {
            this.mVivoClipHistoryDataCtrl.updateLockedState(clip.getClipId(), !clip.getIsLocked());
        }
    }

    @Override // com.vivo.clipboard.VivoClipHistoryController.Callback
    public void onDataChanged() {
        notifyDataSetChanged();
    }

    @Override // com.vivo.clipboard.VivoClipHistoryController.Callback
    public void clipDataAdd() {
        this.needDoItemAddAnim = true;
    }

    public void resetAddAnimCondition() {
        this.needDoItemAddAnim = false;
    }

    public void setGridViewColumn(int curColumn) {
        this.mGridViewColumn = curColumn;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getItemViewType(int position) {
        switch (getSupClipType(position)) {
            case 1:
                break;
            case 2:
                break;
            case 4:
                break;
            case 8:
                break;
            case 16:
            case 32:
                break;
        }
        return 0;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getViewTypeCount() {
        return 6;
    }

    private int getReversePosition(int position) {
        int length = getCount();
        return (length - position) - 1;
    }

    class ViewHolder {
        ImageView superClipboaardGif;
        ImageView superClipboardDataImg;
        TextView superClipboardDataText;
        ImageView superClipboardPicType;
        ImageView superLockImage;

        ViewHolder() {
        }
    }

    public int getSupClipType(int position) {
        VivoSupClipData vivoSupClipData = getItem(position);
        if (vivoSupClipData == null) {
            return 0;
        }
        return vivoSupClipData.getType();
    }

    /* JADX WARN: Removed duplicated region for block: B:56:0x0183  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    protected void setupViewHolder(com.vivo.clipboard.ui.VivoClipboardInputDataAdapter.ViewHolder r23, int r24) {
        /*
            Method dump skipped, instructions count: 626
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.clipboard.ui.VivoClipboardInputDataAdapter.setupViewHolder(com.vivo.clipboard.ui.VivoClipboardInputDataAdapter$ViewHolder, int):void");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setViewContent(ViewHolder viewHolder, int position, boolean isTextDataViewVisiable, CharSequence text, boolean isImageDataViewVisiable, Bitmap bitmap, boolean isMultiImg, boolean isGifImg) {
        if (viewHolder.superClipboardDataText != null && isTextDataViewVisiable) {
            viewHolder.superClipboardDataText.setText(text);
            viewHolder.superClipboardDataText.setPadding(0, 0, 0, 0);
            FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, viewHolder.superClipboardDataText, 3);
        }
        if (viewHolder.superClipboardDataImg != null && isImageDataViewVisiable) {
            if (bitmap == null) {
                viewHolder.superClipboardDataImg.setBackground(this.mDamagedDrawable);
            } else {
                Drawable d = new BitmapDrawable(this.mContext.getResources(), bitmap);
                viewHolder.superClipboardDataImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
                viewHolder.superClipboardDataImg.setImageDrawable(d);
            }
        }
        if (viewHolder.superClipboaardGif != null) {
            if (isGifImg && bitmap != null) {
                viewHolder.superClipboaardGif.setImageDrawable(this.mContext.getResources().getDrawable(50464649));
                viewHolder.superClipboaardGif.setVisibility(0);
            } else {
                viewHolder.superClipboaardGif.setVisibility(8);
            }
        }
        if (isMultiImg) {
            viewHolder.superClipboardPicType.setImageDrawable(this.mContext.getResources().getDrawable(50464655));
            viewHolder.superClipboardPicType.setVisibility(0);
        } else {
            viewHolder.superClipboardPicType.setVisibility(8);
        }
        if (getItemLockedState(position)) {
            viewHolder.superLockImage.setVisibility(0);
        } else {
            viewHolder.superLockImage.setVisibility(8);
        }
    }

    private static boolean isNightMode(Context context) {
        boolean nightmode = Settings.System.getInt(context.getContentResolver(), "vos_nightmode_state", 0) == 1;
        VLog.d(TAG, "nightMode: " + nightmode);
        return nightmode;
    }

    public void setUserId(int userId) {
        this.mUserId = userId;
    }

    class ViewContentProperty {
        Bitmap bitmap;
        boolean isGifImg;
        boolean isImageViewVisiable;
        boolean isMultiImg;
        boolean isTextViewVisiable;
        int position;
        CharSequence text;
        ViewHolder viewHolder;

        public ViewContentProperty(ViewHolder viewHolder, int position, boolean isTextViewVisiable, CharSequence text, boolean isImageViewVisiable, boolean isMultiImg, boolean isGifImg) {
            this.viewHolder = viewHolder;
            this.position = position;
            this.isTextViewVisiable = isTextViewVisiable;
            this.text = text;
            this.isImageViewVisiable = isImageViewVisiable;
            this.isMultiImg = isMultiImg;
            this.isGifImg = isGifImg;
        }
    }

    class LoadImageThread extends Thread {
        Handler mImgHandler;
        VivoSupClipData mImgSupClipData;
        ViewContentProperty mViewContentProperty;

        public LoadImageThread(Handler imgHandler, VivoSupClipData imgSupClipData, ViewContentProperty viewContentProperty) {
            this.mImgHandler = imgHandler;
            this.mImgSupClipData = imgSupClipData;
            this.mViewContentProperty = viewContentProperty;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            if (this.mViewContentProperty.isImageViewVisiable) {
                if (0 != 0) {
                    this.mViewContentProperty.bitmap = null;
                    Message msg = new Message();
                    msg.what = 0;
                    msg.obj = this.mViewContentProperty;
                    this.mImgHandler.sendMessage(msg);
                    return;
                }
                VivoSupClipboardManager mVivoSupClipboardManager = VivoSupClipboardManager.getInstance(VivoClipboardInputDataAdapter.this.mContext, VivoClipboardInputDataAdapter.this.mLoadImageHandler);
                mVivoSupClipboardManager.getBitmapFromUri(this.mImgSupClipData.getThumbnailUri(), VivoClipboardInputDataAdapter.this.mUserId, VivoClipboardInputDataAdapter.this.mServiceConnect, new VivoSupClipboardCallback() { // from class: com.vivo.clipboard.ui.VivoClipboardInputDataAdapter.LoadImageThread.1
                    @Override // com.vivo.clipboard.VivoSupClipboardCallback
                    public void onBitmapResult(IBinder binder) throws RemoteException {
                        IVivoSupClipboardBitmapBinder iBitmapBinder = IVivoSupClipboardBitmapBinder.Stub.asInterface(binder);
                        Bitmap bitmap = null;
                        if (VivoClipboardInputDataAdapter.this.mServiceConnect == null) {
                            return;
                        }
                        try {
                            bitmap = iBitmapBinder.getBitmap();
                        } catch (Exception e) {
                        }
                        LoadImageThread.this.mViewContentProperty.bitmap = bitmap;
                        if (bitmap != null && LoadImageThread.this.mImgSupClipData.getThumbnailUriStr() != null) {
                            VivoClipboardInputDataAdapter.this.mBitmapCache.put(LoadImageThread.this.mImgSupClipData.getThumbnailUriStr(), bitmap);
                        }
                        Message msg2 = new Message();
                        msg2.what = 0;
                        msg2.obj = LoadImageThread.this.mViewContentProperty;
                        LoadImageThread.this.mImgHandler.sendMessage(msg2);
                    }
                });
            }
        }
    }

    public void clearBitmapCache() {
        if (this.mBitmapCache != null) {
            this.mBitmapCache.evictAll();
        }
    }

    public void putServiceConnect(VivoSupClipboardConnect connect) {
        this.mServiceConnect = connect;
    }

    public void clearServiceConnect() {
        this.mServiceConnect = null;
    }
}
