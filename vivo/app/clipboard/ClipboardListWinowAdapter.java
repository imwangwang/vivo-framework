package vivo.app.clipboard;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;

/* loaded from: classes.dex */
public class ClipboardListWinowAdapter extends BaseAdapter {
    private Context context;
    private View group;
    public Button pMenuDeleteItem;
    public Button pMenuDetailsItem;
    public Button pMenuLockItem;

    public ClipboardListWinowAdapter(Context context) {
        this.group = null;
        this.context = context;
        this.group = LayoutInflater.from(context).inflate(50528288, (ViewGroup) null, false);
        this.pMenuLockItem = (Button) this.group.findViewById(51183696);
        this.pMenuDetailsItem = (Button) this.group.findViewById(51183697);
        this.pMenuDeleteItem = (Button) this.group.findViewById(51183695);
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return 1;
    }

    @Override // android.widget.Adapter
    public Object getItem(int position) {
        return null;
    }

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return position;
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        View convertView2 = this.group;
        return convertView2;
    }

    public View getContentView() {
        return this.group;
    }

    public String getStringfromId(int resid) {
        return this.context.getString(resid);
    }

    public int getContentHeight() {
        if (this.group == null) {
            this.group = LayoutInflater.from(this.context).inflate(50528288, (ViewGroup) null, false);
        }
        this.group.measure(0, 0);
        return this.group.getMeasuredHeight();
    }

    public int getContentWidth() {
        if (this.group == null) {
            this.group = LayoutInflater.from(this.context).inflate(50528288, (ViewGroup) null, false);
        }
        this.group.measure(0, 0);
        return this.group.getMeasuredWidth();
    }
}
