package vendor.vivo.hardware.biometrics.fingerprint.V3_1;

import android.os.HidlSupport;
import android.os.HwBlob;
import android.os.HwParcel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;

/* loaded from: classes.dex */
public final class TouchEvent {
    public int panel = 0;
    public int fid = 0;
    public int type = 0;
    public int x = 0;
    public int y = 0;
    public int inside = 0;
    public int outside = 0;
    public int major_axis = 0;
    public int minor_axis = 0;
    public int pressure = 0;
    public int signal = 0;
    public int[] reserved = new int[8];

    public final boolean equals(Object otherObject) {
        if (this == otherObject) {
            return true;
        }
        if (otherObject == null || otherObject.getClass() != TouchEvent.class) {
            return false;
        }
        TouchEvent other = (TouchEvent) otherObject;
        if (this.panel == other.panel && this.fid == other.fid && this.type == other.type && this.x == other.x && this.y == other.y && this.inside == other.inside && this.outside == other.outside && this.major_axis == other.major_axis && this.minor_axis == other.minor_axis && this.pressure == other.pressure && this.signal == other.signal && HidlSupport.deepEquals(this.reserved, other.reserved)) {
            return true;
        }
        return false;
    }

    public final int hashCode() {
        return Objects.hash(Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.panel))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.fid))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.type))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.x))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.y))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.inside))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.outside))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.major_axis))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.minor_axis))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.pressure))), Integer.valueOf(HidlSupport.deepHashCode(Integer.valueOf(this.signal))), Integer.valueOf(HidlSupport.deepHashCode(this.reserved)));
    }

    public final String toString() {
        return "{.panel = " + this.panel + ", .fid = " + this.fid + ", .type = " + this.type + ", .x = " + this.x + ", .y = " + this.y + ", .inside = " + this.inside + ", .outside = " + this.outside + ", .major_axis = " + this.major_axis + ", .minor_axis = " + this.minor_axis + ", .pressure = " + this.pressure + ", .signal = " + this.signal + ", .reserved = " + Arrays.toString(this.reserved) + "}";
    }

    public final void readFromParcel(HwParcel parcel) {
        HwBlob blob = parcel.readBuffer(76L);
        readEmbeddedFromParcel(parcel, blob, 0L);
    }

    public static final ArrayList<TouchEvent> readVectorFromParcel(HwParcel parcel) {
        ArrayList<TouchEvent> _hidl_vec = new ArrayList<>();
        HwBlob _hidl_blob = parcel.readBuffer(16L);
        int _hidl_vec_size = _hidl_blob.getInt32(8L);
        HwBlob childBlob = parcel.readEmbeddedBuffer(_hidl_vec_size * 76, _hidl_blob.handle(), 0L, true);
        _hidl_vec.clear();
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            TouchEvent _hidl_vec_element = new TouchEvent();
            _hidl_vec_element.readEmbeddedFromParcel(parcel, childBlob, _hidl_index_0 * 76);
            _hidl_vec.add(_hidl_vec_element);
        }
        return _hidl_vec;
    }

    public final void readEmbeddedFromParcel(HwParcel parcel, HwBlob _hidl_blob, long _hidl_offset) {
        this.panel = _hidl_blob.getInt32(0 + _hidl_offset);
        this.fid = _hidl_blob.getInt32(4 + _hidl_offset);
        this.type = _hidl_blob.getInt32(8 + _hidl_offset);
        this.x = _hidl_blob.getInt32(12 + _hidl_offset);
        this.y = _hidl_blob.getInt32(16 + _hidl_offset);
        this.inside = _hidl_blob.getInt32(20 + _hidl_offset);
        this.outside = _hidl_blob.getInt32(24 + _hidl_offset);
        this.major_axis = _hidl_blob.getInt32(28 + _hidl_offset);
        this.minor_axis = _hidl_blob.getInt32(32 + _hidl_offset);
        this.pressure = _hidl_blob.getInt32(36 + _hidl_offset);
        this.signal = _hidl_blob.getInt32(40 + _hidl_offset);
        long _hidl_array_offset_0 = 44 + _hidl_offset;
        _hidl_blob.copyToInt32Array(_hidl_array_offset_0, this.reserved, 8);
    }

    public final void writeToParcel(HwParcel parcel) {
        HwBlob _hidl_blob = new HwBlob(76);
        writeEmbeddedToBlob(_hidl_blob, 0L);
        parcel.writeBuffer(_hidl_blob);
    }

    public static final void writeVectorToParcel(HwParcel parcel, ArrayList<TouchEvent> _hidl_vec) {
        HwBlob _hidl_blob = new HwBlob(16);
        int _hidl_vec_size = _hidl_vec.size();
        _hidl_blob.putInt32(8L, _hidl_vec_size);
        _hidl_blob.putBool(12L, false);
        HwBlob childBlob = new HwBlob(_hidl_vec_size * 76);
        for (int _hidl_index_0 = 0; _hidl_index_0 < _hidl_vec_size; _hidl_index_0++) {
            _hidl_vec.get(_hidl_index_0).writeEmbeddedToBlob(childBlob, _hidl_index_0 * 76);
        }
        _hidl_blob.putBlob(0L, childBlob);
        parcel.writeBuffer(_hidl_blob);
    }

    public final void writeEmbeddedToBlob(HwBlob _hidl_blob, long _hidl_offset) {
        _hidl_blob.putInt32(0 + _hidl_offset, this.panel);
        _hidl_blob.putInt32(4 + _hidl_offset, this.fid);
        _hidl_blob.putInt32(8 + _hidl_offset, this.type);
        _hidl_blob.putInt32(12 + _hidl_offset, this.x);
        _hidl_blob.putInt32(16 + _hidl_offset, this.y);
        _hidl_blob.putInt32(20 + _hidl_offset, this.inside);
        _hidl_blob.putInt32(24 + _hidl_offset, this.outside);
        _hidl_blob.putInt32(28 + _hidl_offset, this.major_axis);
        _hidl_blob.putInt32(32 + _hidl_offset, this.minor_axis);
        _hidl_blob.putInt32(36 + _hidl_offset, this.pressure);
        _hidl_blob.putInt32(40 + _hidl_offset, this.signal);
        long _hidl_array_offset_0 = 44 + _hidl_offset;
        int[] _hidl_array_item_0 = this.reserved;
        if (_hidl_array_item_0 == null || _hidl_array_item_0.length != 8) {
            throw new IllegalArgumentException("Array element is not of the expected length");
        }
        _hidl_blob.putInt32Array(_hidl_array_offset_0, _hidl_array_item_0);
    }
}
