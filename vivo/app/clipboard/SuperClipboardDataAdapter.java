package vivo.app.clipboard;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.provider.Settings;
import android.util.LruCache;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

/* loaded from: classes.dex */
public class SuperClipboardDataAdapter extends BaseAdapter implements VivoClipHistoryController.Callback {
    private static final int BITMAP_CACHE_SIZE = 10;
    private static final String TAG = "SuperClipboardDataAdapter";
    private Context mContext;
    private Drawable mDamagedDrawable;
    private final LayoutInflater mInflater;
    private int mItemHeight;
    private LoadImageThread mLoadImageThread;
    private VivoSupClipboardConnect mServiceConnect;
    private int mUserId;
    private VivoClipHistoryController mVivoClipHistoryDataCtrl;
    private int mMaxtShowTextlenght = 200;
    private final int CLIPBOARD_LOAD_IMG = 0;
    private final int TYPE_TEXT = 0;
    private final int TYPE_IMG = 1;
    private final int TYPE_MULTI_IMG = 2;
    private final int TYPE_HTML = 3;
    private final LruCache<String, Bitmap> mBitmapCache = new LruCache<>(10);
    private Handler mLoadImageHandler = new Handler() { // from class: vivo.app.clipboard.SuperClipboardDataAdapter.1
        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 0:
                    ViewContentProperty viewContentProperty = (ViewContentProperty) msg.obj;
                    SuperClipboardDataAdapter.this.setViewContent(viewContentProperty.viewHolder, viewContentProperty.position, viewContentProperty.isTextViewVisiable, viewContentProperty.text, viewContentProperty.isImageViewVisiable, viewContentProperty.bitmap, viewContentProperty.isMultiImg, viewContentProperty.isGifImg);
                    break;
            }
        }
    };

    public SuperClipboardDataAdapter(Context context, int userId) {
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
        View mView;
        switch (getItemViewType(position)) {
            case 0:
                mView = this.mInflater.inflate(50528533, parent, false);
                break;
            case 1:
                mView = this.mInflater.inflate(50528529, parent, false);
                break;
            case 2:
                mView = this.mInflater.inflate(50528531, parent, false);
                break;
            case 3:
                mView = this.mInflater.inflate(50528528, parent, false);
                break;
            default:
                mView = this.mInflater.inflate(50528533, parent, false);
                break;
        }
        this.mItemHeight = (int) this.mContext.getResources().getDimension(51119151);
        ViewGroup.LayoutParams lp = mView.getLayoutParams();
        if (lp != null) {
            lp.height = this.mItemHeight;
            mView.setLayoutParams(lp);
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

    private CharSequence limitShowTextLength(CharSequence text) {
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

    /* JADX WARN: Removed duplicated region for block: B:53:0x0179  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void setupViewHolder(vivo.app.clipboard.SuperClipboardDataAdapter.ViewHolder r22, int r23) {
        /*
            Method dump skipped, instructions count: 600
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: vivo.app.clipboard.SuperClipboardDataAdapter.setupViewHolder(vivo.app.clipboard.SuperClipboardDataAdapter$ViewHolder, int):void");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setViewContent(ViewHolder viewHolder, int position, boolean isTextDataViewVisiable, CharSequence text, boolean isImageDataViewVisiable, Bitmap bitmap, boolean isMultiImg, boolean isGifImg) {
        if (viewHolder.superClipboardDataText != null && isTextDataViewVisiable) {
            viewHolder.superClipboardDataText.setText(text);
            viewHolder.superClipboardDataText.setPadding(0, 0, 0, 0);
            FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, viewHolder.superClipboardDataText, 5);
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
                VivoSupClipboardManager mVivoSupClipboardManager = VivoSupClipboardManager.getInstance(SuperClipboardDataAdapter.this.mContext, SuperClipboardDataAdapter.this.mLoadImageHandler);
                mVivoSupClipboardManager.getBitmapFromUri(this.mImgSupClipData.getThumbnailUri(), SuperClipboardDataAdapter.this.mUserId, SuperClipboardDataAdapter.this.mServiceConnect, new VivoSupClipboardCallback() { // from class: vivo.app.clipboard.SuperClipboardDataAdapter.LoadImageThread.1
                    @Override // com.vivo.clipboard.VivoSupClipboardCallback
                    public void onBitmapResult(IBinder binder) throws RemoteException {
                        IVivoSupClipboardBitmapBinder iBitmapBinder = IVivoSupClipboardBitmapBinder.Stub.asInterface(binder);
                        Bitmap bitmap = null;
                        if (SuperClipboardDataAdapter.this.mServiceConnect == null) {
                            return;
                        }
                        try {
                            bitmap = iBitmapBinder.getBitmap();
                        } catch (Exception e) {
                        }
                        LoadImageThread.this.mViewContentProperty.bitmap = bitmap;
                        if (bitmap != null && LoadImageThread.this.mImgSupClipData.getThumbnailUriStr() != null) {
                            SuperClipboardDataAdapter.this.mBitmapCache.put(LoadImageThread.this.mImgSupClipData.getThumbnailUriStr(), bitmap);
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
