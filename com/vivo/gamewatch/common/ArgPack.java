package com.vivo.gamewatch.common;

import android.os.IBinder;
import android.os.Parcel;
import android.os.Parcelable;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class ArgPack implements Parcelable {
    public static final byte ARG = 15;
    public static final String ARG_NAME = "ArgPack";
    public static final byte BOOLEAN = 2;
    public static final String BOOLEAN_NAME = "boolean";
    public static final byte BYTE = 3;
    public static final byte BYTE_ARRAY = 8;
    public static final String BYTE_ARRAY_NAME = "byte[]";
    public static final String BYTE_NAME = "byte";
    public static final Parcelable.Creator<ArgPack> CREATOR = new Parcelable.Creator<ArgPack>() { // from class: com.vivo.gamewatch.common.ArgPack.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ArgPack createFromParcel(Parcel source) {
            return ArgPack.createFromParcel(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ArgPack[] newArray(int size) {
            return new ArgPack[size];
        }
    };
    public static final byte FLOAT = 13;
    public static final byte FLOAT_ARRAY = 14;
    public static final String FLOAT_ARRAY_NAME = "float[]";
    public static final String FLOAT_NAME = "float";
    public static final byte IBINDER = 7;
    public static final String IBINDER_NAME = "IBinder";
    public static final byte INT = 4;
    public static final byte INT_ARRAY = 10;
    public static final String INT_ARRAY_NAME = "int[]";
    public static final String INT_NAME = "int";
    public static final byte LONG = 5;
    public static final byte LONG_ARRAY = 11;
    public static final String LONG_ARRAY_NAME = "long[]";
    public static final String LONG_NAME = "long";
    public static final byte NULL = 1;
    public static final String NULL_NAME = "null";
    private static final String PARAM = "param";
    public static final byte PARCELABLE = 16;
    public static final String PARCELABLE_NAME = "Parcelable";
    public static final byte STRING = 6;
    public static final byte STRING_ARRAY = 9;
    public static final String STRING_ARRAY_NAME = "String[]";
    public static final byte STRING_LIST = 12;
    public static final String STRING_LIST_NAME = "ArrayList<String>";
    public static final String STRING_NAME = "String";
    private static final String TAG = "ArgPack";
    public static final byte VOID = 0;
    public static final String VOID_NAME = "void";
    private Object[] mObjectArgs;
    private byte[] mTypeArgs;

    public ArgPack(Object... args) {
        fill(args);
    }

    public void fill(Object... args) {
        if (args == null) {
            this.mObjectArgs = new Object[1];
            this.mObjectArgs[0] = null;
        } else {
            this.mObjectArgs = args;
        }
        generateTypes();
    }

    public void wrap(Object[] args) {
        if (args == null) {
            this.mObjectArgs = new Object[1];
            this.mObjectArgs[0] = null;
        } else {
            this.mObjectArgs = args;
        }
        generateTypes();
    }

    private void generateTypes() {
        if (this.mObjectArgs.length == 0) {
            this.mTypeArgs = new byte[]{0};
            return;
        }
        if (this.mTypeArgs == null || this.mTypeArgs.length != this.mObjectArgs.length) {
            this.mTypeArgs = new byte[this.mObjectArgs.length];
        }
        for (int i = 0; i < size(); i++) {
            this.mTypeArgs[i] = objectType(this.mObjectArgs[i]);
        }
    }

    public Object get(int i) {
        return this.mObjectArgs[i];
    }

    public int size() {
        return this.mObjectArgs.length;
    }

    public Object[] getObjects() {
        return this.mObjectArgs;
    }

    public boolean isEmpty() {
        return this.mObjectArgs.length == 0;
    }

    public byte[] getTypes() {
        return this.mTypeArgs;
    }

    public boolean matches(byte[] pattern) {
        return matches(pattern, this.mTypeArgs);
    }

    public static boolean nullable(byte type) {
        return (type == 2 || type == 3 || type == 4 || type == 5 || type == 13) ? false : true;
    }

    public static boolean matches(byte pattern, byte input) {
        return (input == 1 && nullable(pattern)) || input == pattern;
    }

    public static boolean matches(byte[] pattern, byte[] input) {
        if (pattern == null || input == null || pattern.length != input.length) {
            return false;
        }
        for (int i = 0; i < pattern.length; i++) {
            if (!matches(pattern[i], input[i])) {
                return false;
            }
        }
        return true;
    }

    public static String typeName(byte type) {
        switch (type) {
            case 0:
                return "void";
            case 1:
                return "null";
            case 2:
                return "boolean";
            case 3:
                return "byte";
            case 4:
                return "int";
            case 5:
                return "long";
            case 6:
                return "String";
            case 7:
                return "IBinder";
            case 8:
                return "byte[]";
            case 9:
                return "String[]";
            case 10:
                return "int[]";
            case 11:
                return "long[]";
            case 12:
                return "ArrayList<String>";
            case 13:
                return "float";
            case 14:
                return "float[]";
            case 15:
                return "ArgPack";
            case 16:
                return "Parcelable";
            default:
                return "unkown";
        }
    }

    public static Class<?> typeClass(byte type) {
        switch (type) {
            case 2:
                return Boolean.TYPE;
            case 3:
                return Byte.TYPE;
            case 4:
                return Integer.TYPE;
            case 5:
                return Long.TYPE;
            case 6:
                return String.class;
            case 7:
                return IBinder.class;
            case 8:
                return byte[].class;
            case 9:
                return String[].class;
            case 10:
                return int[].class;
            case 11:
                return long[].class;
            case 12:
                return ArrayList.class;
            case 13:
                return Float.TYPE;
            case 14:
                return float[].class;
            case 15:
                return ArgPack.class;
            case 16:
                return Parcelable.class;
            default:
                return null;
        }
    }

    public static Class<?>[] classArray(byte[] type) {
        if (type == null || type.length == 0) {
            return new Class[0];
        }
        if (type.length == 1 && type[0] == 0) {
            return new Class[0];
        }
        Class<?>[] c = new Class[type.length];
        for (int i = 0; i < type.length; i++) {
            c[i] = typeClass(type[i]);
        }
        return c;
    }

    public static byte objectType(Object o) {
        if (o == null) {
            return (byte) 1;
        }
        if (o instanceof Boolean) {
            return (byte) 2;
        }
        if (o instanceof Byte) {
            return (byte) 3;
        }
        if (o instanceof Integer) {
            return (byte) 4;
        }
        if (o instanceof Long) {
            return (byte) 5;
        }
        if (o instanceof String) {
            return (byte) 6;
        }
        if (o instanceof IBinder) {
            return (byte) 7;
        }
        if (o instanceof byte[]) {
            return (byte) 8;
        }
        if (o instanceof int[]) {
            return (byte) 10;
        }
        if (o instanceof long[]) {
            return (byte) 11;
        }
        if (o instanceof String[]) {
            return (byte) 9;
        }
        if (o instanceof ArrayList) {
            return (byte) 12;
        }
        if (o instanceof Float) {
            return (byte) 13;
        }
        if (o instanceof float[]) {
            return (byte) 14;
        }
        if (o instanceof ArgPack) {
            return (byte) 15;
        }
        if (o instanceof Parcelable) {
            return (byte) 16;
        }
        VLog.e("ArgPack", "Unsupported type,please support it" + o);
        throw new IllegalArgumentException("Unsupported type ");
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeByteArray(this.mTypeArgs);
        if (this.mTypeArgs[0] == 0) {
            this.mObjectArgs = new Object[0];
            return;
        }
        for (int i2 = 0; i2 < this.mTypeArgs.length; i2++) {
            switch (this.mTypeArgs[i2]) {
                case 2:
                    parcel.writeInt(((Boolean) this.mObjectArgs[i2]).booleanValue() ? 1 : 0);
                    break;
                case 3:
                    parcel.writeByte(((Byte) this.mObjectArgs[i2]).byteValue());
                    break;
                case 4:
                    parcel.writeInt(((Integer) this.mObjectArgs[i2]).intValue());
                    break;
                case 5:
                    parcel.writeLong(((Long) this.mObjectArgs[i2]).longValue());
                    break;
                case 6:
                    parcel.writeString((String) this.mObjectArgs[i2]);
                    break;
                case 7:
                    parcel.writeStrongBinder((IBinder) this.mObjectArgs[i2]);
                    break;
                case 8:
                    parcel.writeByteArray((byte[]) this.mObjectArgs[i2]);
                    break;
                case 9:
                    parcel.writeStringArray((String[]) this.mObjectArgs[i2]);
                    break;
                case 10:
                    parcel.writeIntArray((int[]) this.mObjectArgs[i2]);
                    break;
                case 11:
                    parcel.writeLongArray((long[]) this.mObjectArgs[i2]);
                    break;
                case 12:
                    parcel.writeStringList((ArrayList) this.mObjectArgs[i2]);
                    break;
                case 13:
                    parcel.writeFloat(((Float) this.mObjectArgs[i2]).floatValue());
                    break;
                case 14:
                    parcel.writeFloatArray((float[]) this.mObjectArgs[i2]);
                    break;
                case 15:
                    ((ArgPack) this.mObjectArgs[i2]).writeToParcel(parcel, i);
                    break;
                case 16:
                    parcel.writeParcelable((Parcelable) this.mObjectArgs[i2], i);
                    break;
            }
        }
    }

    public void readFromParcel(Parcel source) {
        this.mTypeArgs = source.createByteArray();
        if (this.mTypeArgs[0] == 0) {
            this.mObjectArgs = new Object[0];
            return;
        }
        this.mObjectArgs = new Object[this.mTypeArgs.length];
        for (int i = 0; i < this.mTypeArgs.length; i++) {
            switch (this.mTypeArgs[i]) {
                case 1:
                    this.mObjectArgs[i] = null;
                    break;
                case 2:
                    this.mObjectArgs[i] = Boolean.valueOf(source.readInt() == 1);
                    break;
                case 3:
                    this.mObjectArgs[i] = Byte.valueOf(source.readByte());
                    break;
                case 4:
                    this.mObjectArgs[i] = Integer.valueOf(source.readInt());
                    break;
                case 5:
                    this.mObjectArgs[i] = Long.valueOf(source.readLong());
                    break;
                case 6:
                    this.mObjectArgs[i] = source.readString();
                    break;
                case 7:
                    this.mObjectArgs[i] = source.readStrongBinder();
                    break;
                case 8:
                    this.mObjectArgs[i] = source.createByteArray();
                    break;
                case 9:
                    this.mObjectArgs[i] = source.createStringArray();
                    break;
                case 10:
                    this.mObjectArgs[i] = source.createIntArray();
                    break;
                case 11:
                    this.mObjectArgs[i] = source.createLongArray();
                    break;
                case 12:
                    ArrayList<String> list = new ArrayList<>();
                    source.readStringList(list);
                    this.mObjectArgs[i] = list;
                    break;
                case 13:
                    this.mObjectArgs[i] = Float.valueOf(source.readFloat());
                    break;
                case 14:
                    this.mObjectArgs[i] = source.createFloatArray();
                    break;
                case 15:
                    ArgPack arg = new ArgPack(new Object[0]);
                    arg.readFromParcel(source);
                    this.mObjectArgs[i] = arg;
                    break;
                case 16:
                    this.mObjectArgs[i] = source.readParcelable(getClass().getClassLoader(), Object.class);
                    break;
            }
        }
    }

    public static String toString(byte[] argsType) {
        StringBuilder builder = new StringBuilder(16);
        builder.append("(");
        for (int i = 0; i < argsType.length; i++) {
            if (i != 0) {
                builder.append(",");
            }
            builder.append(typeName(argsType[i]));
            builder.append(" ");
            builder.append(PARAM);
            builder.append(i);
        }
        builder.append(")");
        return builder.toString();
    }

    public String toString() {
        if (isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder(16);
        builder.append("[");
        for (int i = 0; i < this.mObjectArgs.length; i++) {
            if (i != 0) {
                builder.append(",");
            }
            builder.append(this.mObjectArgs[i]);
        }
        builder.append("]");
        return builder.toString();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public static ArgPack[] createArgArray(Parcel source) {
        int N = source.readInt();
        if (N < 0) {
            return null;
        }
        ArgPack[] val = new ArgPack[N];
        for (int i = 0; i < N; i++) {
            val[i] = createFromParcel(source);
            if (val[i].isEmpty()) {
                val[i] = null;
            }
        }
        return val;
    }

    public static void writeArgArray(ArgPack[] args, Parcel dest) {
        if (args != null) {
            int N = args.length;
            dest.writeInt(N);
            for (int i = 0; i < N; i++) {
                if (args[i] == null) {
                    args[i] = new ArgPack(new Object[0]);
                }
                args[i].writeToParcel(dest, 0);
            }
            return;
        }
        dest.writeInt(-1);
    }

    public static ArgPack createFromParcel(Parcel source) {
        try {
            ArgPack arg = new ArgPack(new Object[0]);
            arg.readFromParcel(source);
            return arg;
        } catch (Exception e) {
            VLog.e("ArgPack", "Exception when create ArgPack from parcel : " + e.getMessage());
            return null;
        }
    }
}
