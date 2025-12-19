package com.vivo.services.motion.gesture;

import android.content.Context;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public final class GestureDetectCustom {
    public static final int CODE_LENGTH = 16;
    public static final float GESTURE_LENGTH = 50.0f;
    private static final String LETTER = "LetterGestureRecognition";
    public static final int LETTER_NUM = 3;
    public static final int MAX_DATA_NUM = 5000;
    public static final float RATE = 0.6f;
    private static final String TAG = "GestureDetectCustom";
    private static Context mContext = null;
    private static GestureUtils mGestureUtils = null;
    public static final float mINTERVAL_THS1 = 20.0f;
    public static final float sINTERVAL_THS1 = 20.0f;
    private static GestureDetectCustom singleGestureDetect = null;
    public static final float vINTERVAL_THS1 = 15.0f;
    private float centerDataX;
    private float centerDataY;
    public float maxDataX;
    public float maxDataY;
    public float minDataX;
    public float minDataY;
    private int DataSize = 0;
    private int[] codeData = new int[5000];
    public float[] dataX = new float[5000];
    public float[] dataY = new float[5000];

    public static GestureDetectCustom getInstance(Context context) {
        if (mContext == null) {
            mContext = context;
        }
        if (singleGestureDetect == null) {
            singleGestureDetect = new GestureDetectCustom();
        }
        return singleGestureDetect;
    }

    private GestureDetectCustom() {
        reset();
        mGestureUtils = new GestureUtils();
    }

    public int recognition() {
        int result = 0;
        extremeData();
        normData();
        centerData();
        int[] letter = {vRecognition(), sRecognition(), mRecognition()};
        dataFlip();
        if (letter[0] == 0) {
            letter[0] = vRecognition();
        }
        if (letter[1] == 0) {
            letter[1] = sRecognition();
        }
        if (letter[2] == 0) {
            letter[2] = mRecognition();
        }
        for (int i = 0; i < 3; i++) {
            if (letter[i] != 0) {
                result = letter[i];
            }
        }
        if (letter[0] != 0) {
            float length = traceLength();
            if (letter[2] != 0) {
                if (length > 75.0f) {
                    result = letter[2];
                } else {
                    result = letter[0];
                }
            }
        }
        VLog.d(LETTER, "gesture recognition result:" + result);
        return result;
    }

    /* JADX WARN: Code restructure failed: missing block: B:100:0x0400, code lost:
    
        r36 = r10;
     */
    /* JADX WARN: Code restructure failed: missing block: B:101:0x0406, code lost:
    
        if (r5 >= r4[1]) goto L152;
     */
    /* JADX WARN: Code restructure failed: missing block: B:102:0x0408, code lost:
    
        r37 = r11;
        r38 = r12;
     */
    /* JADX WARN: Code restructure failed: missing block: B:103:0x041a, code lost:
    
        if (r41.dataY[r5] >= r41.dataY[r5 + 1]) goto L105;
     */
    /* JADX WARN: Code restructure failed: missing block: B:104:0x041c, code lost:
    
        r8 = r8 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:106:0x042b, code lost:
    
        if (((r41.dataX[r5] * r3) + r7) <= r41.dataY[r5]) goto L108;
     */
    /* JADX WARN: Code restructure failed: missing block: B:107:0x042d, code lost:
    
        r15 = r15 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:108:0x0430, code lost:
    
        r29 = r29 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:109:0x0432, code lost:
    
        r5 = r5 + 1;
        r10 = r36;
        r11 = r37;
        r12 = r38;
     */
    /* JADX WARN: Code restructure failed: missing block: B:110:0x043b, code lost:
    
        r37 = r11;
        r11 = r4[1];
        r12 = r37;
     */
    /* JADX WARN: Code restructure failed: missing block: B:111:0x0446, code lost:
    
        r39 = r3;
     */
    /* JADX WARN: Code restructure failed: missing block: B:112:0x044e, code lost:
    
        if (r11 >= (r4[2] - 1)) goto L155;
     */
    /* JADX WARN: Code restructure failed: missing block: B:114:0x045c, code lost:
    
        if (r41.dataY[r11] <= r41.dataY[r11 + 1]) goto L116;
     */
    /* JADX WARN: Code restructure failed: missing block: B:115:0x045e, code lost:
    
        r12 = r12 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:117:0x046d, code lost:
    
        if (((r41.dataX[r11] * r9) + r32) <= r41.dataY[r11]) goto L119;
     */
    /* JADX WARN: Code restructure failed: missing block: B:118:0x046f, code lost:
    
        r31 = r31 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:119:0x0472, code lost:
    
        r33 = r33 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:120:0x0474, code lost:
    
        r11 = r11 + 1;
        r3 = r39;
     */
    /* JADX WARN: Code restructure failed: missing block: B:121:0x047a, code lost:
    
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, " vcount1: " + r8 + " count2: " + r12 + " I0: " + r4[0] + " I1: " + r4[1] + " I2: " + r4[2]);
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, " I10: " + (((r4[1] - r4[0]) / 5) * 4) + " I21: " + (((r4[2] - r4[1]) / 5) * 4));
        r1 = new java.lang.StringBuilder().append(" I10: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:122:0x0500, code lost:
    
        if (r8 >= (((r4[1] - r4[0]) / 4) * 3)) goto L124;
     */
    /* JADX WARN: Code restructure failed: missing block: B:123:0x0502, code lost:
    
        r2 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:124:0x0504, code lost:
    
        r2 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:125:0x0506, code lost:
    
        r1 = r1.append(r2).append(" I21: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:126:0x0519, code lost:
    
        if (r12 >= (((r4[2] - r4[1]) / 4) * 3)) goto L128;
     */
    /* JADX WARN: Code restructure failed: missing block: B:127:0x051b, code lost:
    
        r2 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:128:0x051d, code lost:
    
        r2 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:129:0x051f, code lost:
    
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, r1.append(r2).toString());
     */
    /* JADX WARN: Code restructure failed: missing block: B:130:0x053b, code lost:
    
        if (r8 < (((r4[1] - r4[0]) / 4.0f) * 3.0f)) goto L133;
     */
    /* JADX WARN: Code restructure failed: missing block: B:132:0x054b, code lost:
    
        if (r12 >= (((r4[2] - r4[1]) / 4.0f) * 3.0f)) goto L136;
     */
    /* JADX WARN: Code restructure failed: missing block: B:133:0x054d, code lost:
    
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, "vReturn: gesture maybe others");
     */
    /* JADX WARN: Code restructure failed: missing block: B:134:0x0553, code lost:
    
        return 0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:136:0x055e, code lost:
    
        return 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:139:0x0574, code lost:
    
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, "vReturn: special point not right");
     */
    /* JADX WARN: Code restructure failed: missing block: B:140:0x057a, code lost:
    
        return r31;
     */
    /* JADX WARN: Code restructure failed: missing block: B:145:0x0116, code lost:
    
        continue;
     */
    /* JADX WARN: Code restructure failed: missing block: B:24:0x0139, code lost:
    
        r3 = 1;
        r12 = r32;
     */
    /* JADX WARN: Code restructure failed: missing block: B:26:0x013d, code lost:
    
        if (r3 >= r1) goto L147;
     */
    /* JADX WARN: Code restructure failed: missing block: B:27:0x013f, code lost:
    
        r16 = r16 + ((float) java.lang.Math.sqrt(((r41.dataX[r3] - r41.dataX[r3 - 1]) * (r41.dataX[r3] - r41.dataX[r3 - 1])) + ((r41.dataY[r3] - r41.dataY[r3 - 1]) * (r41.dataY[r3] - r41.dataY[r3 - 1]))));
     */
    /* JADX WARN: Code restructure failed: missing block: B:28:0x017b, code lost:
    
        if (r16 < 0.0f) goto L36;
     */
    /* JADX WARN: Code restructure failed: missing block: B:30:0x0181, code lost:
    
        if (r16 > (r15 / 8.0f)) goto L36;
     */
    /* JADX WARN: Code restructure failed: missing block: B:31:0x0183, code lost:
    
        if (r21 == false) goto L33;
     */
    /* JADX WARN: Code restructure failed: missing block: B:32:0x0185, code lost:
    
        r12 = r41.dataY[r3 - 1];
        r5[0] = r41.dataX[r3 - 1];
        r4[0] = r3 - 1;
        r21 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:34:0x019f, code lost:
    
        if (r41.dataY[r3] >= r12) goto L36;
     */
    /* JADX WARN: Code restructure failed: missing block: B:35:0x01a1, code lost:
    
        r7 = r41.dataY[r3];
        r5[0] = r41.dataX[r3];
        r4[0] = r3;
        r12 = r7;
     */
    /* JADX WARN: Code restructure failed: missing block: B:36:0x01ae, code lost:
    
        r7 = r15 / 8.0f;
     */
    /* JADX WARN: Code restructure failed: missing block: B:37:0x01b4, code lost:
    
        if (r16 <= r7) goto L45;
     */
    /* JADX WARN: Code restructure failed: missing block: B:39:0x01bb, code lost:
    
        if (r16 >= ((r15 / 8.0f) * 7.0f)) goto L45;
     */
    /* JADX WARN: Code restructure failed: missing block: B:40:0x01bd, code lost:
    
        if (r22 == false) goto L42;
     */
    /* JADX WARN: Code restructure failed: missing block: B:41:0x01bf, code lost:
    
        r14 = r41.dataY[r3 - 1];
        r5[1] = r41.dataX[r3 - 1];
        r4[1] = r3 - 1;
        r22 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:43:0x01d9, code lost:
    
        if (r41.dataY[r3] <= r14) goto L45;
     */
    /* JADX WARN: Code restructure failed: missing block: B:44:0x01db, code lost:
    
        r7 = r41.dataY[r3];
        r5[1] = r41.dataX[r3];
        r4[1] = r3;
        r14 = r7;
     */
    /* JADX WARN: Code restructure failed: missing block: B:45:0x01e8, code lost:
    
        r7 = r15 / 8.0f;
     */
    /* JADX WARN: Code restructure failed: missing block: B:46:0x01ed, code lost:
    
        if (r16 < (r7 * 7.0f)) goto L149;
     */
    /* JADX WARN: Code restructure failed: missing block: B:48:0x01f1, code lost:
    
        if (r16 > r15) goto L150;
     */
    /* JADX WARN: Code restructure failed: missing block: B:49:0x01f3, code lost:
    
        if (r23 == false) goto L51;
     */
    /* JADX WARN: Code restructure failed: missing block: B:50:0x01f5, code lost:
    
        r13 = r41.dataY[r3 - 1];
        r5[2] = r41.dataX[r3 - 1];
        r4[2] = r3 - 1;
        r23 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:52:0x0210, code lost:
    
        if (r41.dataY[r3] >= r13) goto L151;
     */
    /* JADX WARN: Code restructure failed: missing block: B:53:0x0212, code lost:
    
        r7 = r41.dataY[r3];
        r5[2] = r41.dataX[r3];
        r4[2] = r3;
        r13 = r7;
     */
    /* JADX WARN: Code restructure failed: missing block: B:54:0x0220, code lost:
    
        r3 = r3 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:55:0x0224, code lost:
    
        r3 = (r14 - r12) / (r5[1] - r5[0]);
        r7 = ((r5[0] * r14) - (r5[1] * r12)) / (r5[0] - r5[1]);
        r9 = (r13 - r14) / (r5[2] - r5[1]);
        r11 = ((r5[1] * r13) - (r5[2] * r14)) / (r5[1] - r5[2]);
        r25 = (r5[2] * r3) + r7;
        r10 = (r5[0] * r9) + r11;
        r8 = new java.lang.StringBuilder().append(" vdelta11: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:56:0x0272, code lost:
    
        if ((r14 - r12) <= 16.666666f) goto L58;
     */
    /* JADX WARN: Code restructure failed: missing block: B:57:0x0274, code lost:
    
        r15 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:58:0x0278, code lost:
    
        r15 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:59:0x027c, code lost:
    
        r8 = r8.append(r15).append(" vdelta12: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:60:0x028a, code lost:
    
        if ((r14 - r13) <= 16.666666f) goto L62;
     */
    /* JADX WARN: Code restructure failed: missing block: B:61:0x028c, code lost:
    
        r31 = 0;
        r2 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:62:0x0290, code lost:
    
        r31 = 0;
        r2 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:63:0x0294, code lost:
    
        r2 = r8.append(r2).append(" vdelta21: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:64:0x02a9, code lost:
    
        if (java.lang.Math.abs(r13 - r12) >= 33.333332f) goto L66;
     */
    /* JADX WARN: Code restructure failed: missing block: B:65:0x02ab, code lost:
    
        r32 = r11;
        r11 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:66:0x02af, code lost:
    
        r32 = r11;
        r11 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:67:0x02b3, code lost:
    
        r2 = r2.append(r11).append(" y1: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:68:0x02c3, code lost:
    
        if ((r3 * r25) <= (r3 * r13)) goto L70;
     */
    /* JADX WARN: Code restructure failed: missing block: B:69:0x02c5, code lost:
    
        r11 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:70:0x02c7, code lost:
    
        r11 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:71:0x02c9, code lost:
    
        r2 = r2.append(r11).append(" y2: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:72:0x02d9, code lost:
    
        if ((r9 * r10) >= (r9 * r12)) goto L74;
     */
    /* JADX WARN: Code restructure failed: missing block: B:73:0x02db, code lost:
    
        r11 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:74:0x02dd, code lost:
    
        r11 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:75:0x02df, code lost:
    
        r2 = r2.append(r11).append(" I01: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:76:0x02f1, code lost:
    
        if (r4[0] >= r4[1]) goto L78;
     */
    /* JADX WARN: Code restructure failed: missing block: B:77:0x02f3, code lost:
    
        r7 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:78:0x02f6, code lost:
    
        r7 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:79:0x02f8, code lost:
    
        r2 = r2.append(r7).append(" I12: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:80:0x0307, code lost:
    
        if (r4[1] >= r4[2]) goto L82;
     */
    /* JADX WARN: Code restructure failed: missing block: B:81:0x0309, code lost:
    
        r0 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:82:0x030b, code lost:
    
        r0 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:83:0x030d, code lost:
    
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, r2.append(r0).toString());
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, " vdelta11: " + (r14 - r12) + " vdelta12: " + (r14 - r13) + " vdelta21: " + (r13 - r12) + " I0: " + r4[0] + " I1: " + r4[1] + " I2: " + r4[2]);
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, " minY1: " + r12 + " minY2: " + r13 + " maxY1: " + r14 + " X[0]: " + r5[0] + " X[1]: " + r5[1] + " X[2]: " + r5[2]);
     */
    /* JADX WARN: Code restructure failed: missing block: B:84:0x03bc, code lost:
    
        if ((r14 - r12) <= 16.666666f) goto L138;
     */
    /* JADX WARN: Code restructure failed: missing block: B:86:0x03c2, code lost:
    
        if ((r14 - r13) <= 16.666666f) goto L138;
     */
    /* JADX WARN: Code restructure failed: missing block: B:88:0x03cc, code lost:
    
        if (java.lang.Math.abs(r13 - r12) >= 33.333332f) goto L137;
     */
    /* JADX WARN: Code restructure failed: missing block: B:90:0x03d4, code lost:
    
        if ((r3 * r25) <= (r3 * r13)) goto L137;
     */
    /* JADX WARN: Code restructure failed: missing block: B:92:0x03dc, code lost:
    
        if ((r9 * r10) >= (r9 * r12)) goto L137;
     */
    /* JADX WARN: Code restructure failed: missing block: B:94:0x03e3, code lost:
    
        if (r4[0] >= r4[1]) goto L137;
     */
    /* JADX WARN: Code restructure failed: missing block: B:96:0x03ea, code lost:
    
        if (r4[1] >= r4[2]) goto L137;
     */
    /* JADX WARN: Code restructure failed: missing block: B:98:0x03ed, code lost:
    
        if (1 != 1) goto L135;
     */
    /* JADX WARN: Code restructure failed: missing block: B:99:0x03ef, code lost:
    
        r8 = 0;
        r11 = 0;
        r15 = 0;
        r29 = 0;
        r31 = 0;
        r33 = 0;
        r5 = r4[0];
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public int vRecognition() {
        /*
            Method dump skipped, instructions count: 1403
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.services.motion.gesture.GestureDetectCustom.vRecognition():int");
    }

    /* JADX WARN: Code restructure failed: missing block: B:100:0x0432, code lost:
    
        if (r4[1] >= r4[2]) goto L159;
     */
    /* JADX WARN: Code restructure failed: missing block: B:102:0x0439, code lost:
    
        if (r4[2] >= r4[3]) goto L159;
     */
    /* JADX WARN: Code restructure failed: missing block: B:104:0x043d, code lost:
    
        if (2 != 2) goto L157;
     */
    /* JADX WARN: Code restructure failed: missing block: B:105:0x043f, code lost:
    
        r2 = 0;
        r12 = 0;
        r13 = 0;
        r5 = r4[0];
     */
    /* JADX WARN: Code restructure failed: missing block: B:106:0x044c, code lost:
    
        r43 = r7;
     */
    /* JADX WARN: Code restructure failed: missing block: B:107:0x0452, code lost:
    
        if (r5 >= r4[1]) goto L172;
     */
    /* JADX WARN: Code restructure failed: missing block: B:108:0x0454, code lost:
    
        r44 = r8;
     */
    /* JADX WARN: Code restructure failed: missing block: B:109:0x0462, code lost:
    
        if (r47.dataX[r5] <= r47.dataX[r5 + 1]) goto L174;
     */
    /* JADX WARN: Code restructure failed: missing block: B:110:0x0464, code lost:
    
        r2 = r2 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:111:0x0466, code lost:
    
        r5 = r5 + 1;
        r7 = r43;
        r8 = r44;
     */
    /* JADX WARN: Code restructure failed: missing block: B:112:0x046d, code lost:
    
        r7 = r4[1];
     */
    /* JADX WARN: Code restructure failed: missing block: B:114:0x0475, code lost:
    
        if (r7 >= r4[2]) goto L175;
     */
    /* JADX WARN: Code restructure failed: missing block: B:116:0x0483, code lost:
    
        if (r47.dataX[r7] >= r47.dataX[r7 + 1]) goto L120;
     */
    /* JADX WARN: Code restructure failed: missing block: B:118:0x0491, code lost:
    
        if (r47.dataY[r7] >= r47.dataY[r7 + 1]) goto L120;
     */
    /* JADX WARN: Code restructure failed: missing block: B:119:0x0493, code lost:
    
        r12 = r12 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:121:0x04a1, code lost:
    
        if (r47.dataX[r7] >= r47.dataX[r7 + 1]) goto L177;
     */
    /* JADX WARN: Code restructure failed: missing block: B:123:0x04af, code lost:
    
        if (r47.dataY[r7] <= r47.dataY[r7 + 1]) goto L178;
     */
    /* JADX WARN: Code restructure failed: missing block: B:124:0x04b1, code lost:
    
        r13 = r13 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:125:0x04b3, code lost:
    
        r7 = r7 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:126:0x04b6, code lost:
    
        r7 = r4[2];
        r5 = 0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:127:0x04bb, code lost:
    
        r45 = r14;
     */
    /* JADX WARN: Code restructure failed: missing block: B:128:0x04c3, code lost:
    
        if (r7 >= (r4[3] - 1)) goto L179;
     */
    /* JADX WARN: Code restructure failed: missing block: B:130:0x04d1, code lost:
    
        if (r47.dataX[r7] <= r47.dataX[r7 + 1]) goto L181;
     */
    /* JADX WARN: Code restructure failed: missing block: B:131:0x04d3, code lost:
    
        r5 = r5 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:132:0x04d5, code lost:
    
        r7 = r7 + 1;
        r14 = r45;
     */
    /* JADX WARN: Code restructure failed: missing block: B:133:0x04da, code lost:
    
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, " scount1: " + r2 + " count21: " + r12 + " count22: " + r13 + " count3: " + r5 + " I0: " + r4[0] + " I1: " + r4[1] + " I2: " + r4[2] + " I3: " + r4[3]);
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, " I10: " + (((r4[1] - r4[0]) / 4) * 3) + " I21: " + (((r4[2] - r4[1]) / 4) * 3) + " I32: " + (((r4[3] - r4[2]) / 4) * 3));
        r3 = new java.lang.StringBuilder().append(" I10: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:134:0x059c, code lost:
    
        if (r2 >= (((r4[1] - r4[0]) / 4.0f) * 3.0f)) goto L136;
     */
    /* JADX WARN: Code restructure failed: missing block: B:135:0x059e, code lost:
    
        r7 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:136:0x05a0, code lost:
    
        r7 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:137:0x05a2, code lost:
    
        r3 = r3.append(r7).append(" I21: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:138:0x05ba, code lost:
    
        if (r12 >= (((r4[2] - r4[1]) / 4.0f) * 3.0f)) goto L142;
     */
    /* JADX WARN: Code restructure failed: missing block: B:140:0x05cb, code lost:
    
        if (r13 >= (((r4[2] - r4[1]) / 4.0f) * 3.0f)) goto L142;
     */
    /* JADX WARN: Code restructure failed: missing block: B:141:0x05cd, code lost:
    
        r7 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:142:0x05cf, code lost:
    
        r7 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:143:0x05d1, code lost:
    
        r3 = r3.append(r7).append(" I32: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:144:0x05e9, code lost:
    
        if (r5 >= (((r4[3] - r4[2]) / 4.0f) * 3.0f)) goto L146;
     */
    /* JADX WARN: Code restructure failed: missing block: B:145:0x05eb, code lost:
    
        r7 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:146:0x05ed, code lost:
    
        r7 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:147:0x05ef, code lost:
    
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, r3.append(r7).toString());
     */
    /* JADX WARN: Code restructure failed: missing block: B:148:0x0609, code lost:
    
        if (r2 < (((r4[1] - r4[0]) / 4.0f) * 3.0f)) goto L155;
     */
    /* JADX WARN: Code restructure failed: missing block: B:150:0x0619, code lost:
    
        if (r5 < (((r4[3] - r4[2]) / 4.0f) * 3.0f)) goto L155;
     */
    /* JADX WARN: Code restructure failed: missing block: B:152:0x0628, code lost:
    
        if (r12 >= (((r4[2] - r4[1]) / 4.0f) * 3.0f)) goto L158;
     */
    /* JADX WARN: Code restructure failed: missing block: B:154:0x0636, code lost:
    
        if (r13 >= (((r4[2] - r4[1]) / 4.0f) * 3.0f)) goto L158;
     */
    /* JADX WARN: Code restructure failed: missing block: B:155:0x0638, code lost:
    
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, "sReturn: gesture maybe others");
     */
    /* JADX WARN: Code restructure failed: missing block: B:156:0x063e, code lost:
    
        return 0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:158:0x0647, code lost:
    
        return 2;
     */
    /* JADX WARN: Code restructure failed: missing block: B:159:0x0648, code lost:
    
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, "sReturn: special point not right");
     */
    /* JADX WARN: Code restructure failed: missing block: B:160:0x0656, code lost:
    
        return 0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:165:0x011a, code lost:
    
        continue;
     */
    /* JADX WARN: Code restructure failed: missing block: B:24:0x013d, code lost:
    
        r3 = 1;
        r7 = 0.0f;
        r8 = 0.0f;
     */
    /* JADX WARN: Code restructure failed: missing block: B:25:0x0142, code lost:
    
        if (r3 >= r1) goto L167;
     */
    /* JADX WARN: Code restructure failed: missing block: B:26:0x0144, code lost:
    
        r19 = r19 + ((float) java.lang.Math.sqrt(((r47.dataX[r3] - r47.dataX[r3 - 1]) * (r47.dataX[r3] - r47.dataX[r3 - 1])) + ((r47.dataY[r3] - r47.dataY[r3 - 1]) * (r47.dataY[r3] - r47.dataY[r3 - 1]))));
     */
    /* JADX WARN: Code restructure failed: missing block: B:27:0x0180, code lost:
    
        if (r19 < 0.0f) goto L35;
     */
    /* JADX WARN: Code restructure failed: missing block: B:29:0x0186, code lost:
    
        if (r19 >= (r18 / 8.0f)) goto L35;
     */
    /* JADX WARN: Code restructure failed: missing block: B:30:0x0188, code lost:
    
        if (r24 == false) goto L32;
     */
    /* JADX WARN: Code restructure failed: missing block: B:31:0x018a, code lost:
    
        r14 = r47.dataX[r3 - 1];
        r5[0] = r47.dataY[r3 - 1];
        r4[0] = r3 - 1;
        r24 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:33:0x01a4, code lost:
    
        if (r47.dataX[r3] <= r14) goto L35;
     */
    /* JADX WARN: Code restructure failed: missing block: B:34:0x01a6, code lost:
    
        r10 = r47.dataX[r3];
        r5[0] = r47.dataY[r3];
        r4[0] = r3;
        r14 = r10;
     */
    /* JADX WARN: Code restructure failed: missing block: B:36:0x01b7, code lost:
    
        if (r19 <= 0.0f) goto L44;
     */
    /* JADX WARN: Code restructure failed: missing block: B:38:0x01c0, code lost:
    
        if (r19 >= ((r18 / 5.0f) * 3.0f)) goto L44;
     */
    /* JADX WARN: Code restructure failed: missing block: B:39:0x01c2, code lost:
    
        if (r25 == false) goto L41;
     */
    /* JADX WARN: Code restructure failed: missing block: B:40:0x01c4, code lost:
    
        r7 = r47.dataX[r3 - 1];
        r5[1] = r47.dataY[r3 - 1];
        r4[1] = r3 - 1;
        r25 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:42:0x01df, code lost:
    
        if (r47.dataX[r3] >= r7) goto L44;
     */
    /* JADX WARN: Code restructure failed: missing block: B:43:0x01e1, code lost:
    
        r7 = r47.dataX[r3];
        r5[1] = r47.dataY[r3];
        r4[1] = r3;
     */
    /* JADX WARN: Code restructure failed: missing block: B:45:0x01f5, code lost:
    
        if (r19 <= ((r18 / 5.0f) * 2.0f)) goto L53;
     */
    /* JADX WARN: Code restructure failed: missing block: B:47:0x01f9, code lost:
    
        if (r19 >= r18) goto L53;
     */
    /* JADX WARN: Code restructure failed: missing block: B:48:0x01fb, code lost:
    
        if (r26 == false) goto L50;
     */
    /* JADX WARN: Code restructure failed: missing block: B:49:0x01fd, code lost:
    
        r15 = r47.dataX[r3 - 1];
        r5[2] = r47.dataY[r3 - 1];
        r4[2] = r3 - 1;
        r26 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:51:0x0218, code lost:
    
        if (r47.dataX[r3] <= r15) goto L53;
     */
    /* JADX WARN: Code restructure failed: missing block: B:52:0x021a, code lost:
    
        r9 = r47.dataX[r3];
        r5[2] = r47.dataY[r3];
        r4[2] = r3;
        r15 = r9;
     */
    /* JADX WARN: Code restructure failed: missing block: B:53:0x0228, code lost:
    
        r9 = r18 / 8.0f;
     */
    /* JADX WARN: Code restructure failed: missing block: B:54:0x022f, code lost:
    
        if (r19 <= (r9 * 7.0f)) goto L169;
     */
    /* JADX WARN: Code restructure failed: missing block: B:56:0x0233, code lost:
    
        if (r19 > r18) goto L170;
     */
    /* JADX WARN: Code restructure failed: missing block: B:57:0x0235, code lost:
    
        if (r27 == false) goto L59;
     */
    /* JADX WARN: Code restructure failed: missing block: B:58:0x0237, code lost:
    
        r8 = r47.dataX[r3 - 1];
        r5[3] = r47.dataY[r3 - 1];
        r4[3] = r3 - 1;
        r27 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:60:0x0252, code lost:
    
        if (r47.dataX[r3] >= r8) goto L171;
     */
    /* JADX WARN: Code restructure failed: missing block: B:61:0x0254, code lost:
    
        r8 = r47.dataX[r3];
        r5[3] = r47.dataY[r3];
        r4[3] = r3;
     */
    /* JADX WARN: Code restructure failed: missing block: B:62:0x0261, code lost:
    
        r3 = r3 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:63:0x0265, code lost:
    
        r9 = (r5[2] - r5[1]) / (r15 - r7);
        r11 = ((r5[2] * r7) - (r5[1] * r15)) / (r7 - r15);
        r3 = (r9 * r14) + r11;
        r10 = (r9 * r8) + r11;
        r31 = (r5[3] - r5[0]) / (r8 - r14);
        r32 = ((r5[3] * r14) - (r5[0] * r8)) / (r14 - r8);
        r12 = (r31 * r7) + r32;
        r33 = (r31 * r15) + r32;
        r13 = new java.lang.StringBuilder().append(" sdelta20: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:64:0x02b8, code lost:
    
        if ((r5[3] - r5[0]) <= 12.5f) goto L66;
     */
    /* JADX WARN: Code restructure failed: missing block: B:65:0x02ba, code lost:
    
        r9 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:66:0x02be, code lost:
    
        r9 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:67:0x02c2, code lost:
    
        r9 = r13.append(r9).append(" y11: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:68:0x02d0, code lost:
    
        if (r3 <= r5[0]) goto L70;
     */
    /* JADX WARN: Code restructure failed: missing block: B:69:0x02d2, code lost:
    
        r13 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:70:0x02d4, code lost:
    
        r13 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:71:0x02d6, code lost:
    
        r9 = r9.append(r13).append(" y12: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:72:0x02e5, code lost:
    
        if (r10 >= r5[3]) goto L74;
     */
    /* JADX WARN: Code restructure failed: missing block: B:73:0x02e7, code lost:
    
        r13 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:74:0x02e9, code lost:
    
        r13 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:75:0x02eb, code lost:
    
        r9 = r9.append(r13).append(" y21: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:76:0x02fa, code lost:
    
        if (r12 <= r5[1]) goto L78;
     */
    /* JADX WARN: Code restructure failed: missing block: B:77:0x02fc, code lost:
    
        r13 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:78:0x02fe, code lost:
    
        r13 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:79:0x0300, code lost:
    
        r9 = r9.append(r13).append(" y22: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:80:0x030f, code lost:
    
        if (r33 >= r5[2]) goto L82;
     */
    /* JADX WARN: Code restructure failed: missing block: B:81:0x0311, code lost:
    
        r13 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:82:0x0313, code lost:
    
        r13 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:83:0x0315, code lost:
    
        r9 = r9.append(r13).append(" I01: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:84:0x0327, code lost:
    
        if (r4[0] >= r4[1]) goto L86;
     */
    /* JADX WARN: Code restructure failed: missing block: B:85:0x0329, code lost:
    
        r3 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:86:0x032c, code lost:
    
        r3 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:87:0x032e, code lost:
    
        r3 = r9.append(r3).append(" I12: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:88:0x033f, code lost:
    
        if (r4[1] >= r4[2]) goto L90;
     */
    /* JADX WARN: Code restructure failed: missing block: B:89:0x0341, code lost:
    
        r9 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:90:0x0343, code lost:
    
        r9 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:91:0x0345, code lost:
    
        r3 = r3.append(r9).append(" I23: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:92:0x0354, code lost:
    
        if (r4[2] >= r4[3]) goto L94;
     */
    /* JADX WARN: Code restructure failed: missing block: B:93:0x0356, code lost:
    
        r9 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:94:0x0358, code lost:
    
        r9 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:95:0x035a, code lost:
    
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, r3.append(r9).toString());
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, " sdelta20: " + (r5[3] - r5[0]) + " I0: " + r4[0] + " I1: " + r4[1] + " I2: " + r4[2] + " I3: " + r4[3]);
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, " maxX1: " + r14 + " maxX2: " + r15 + " minX1: " + r7 + " minX2: " + r8 + " Y[0]: " + r5[0] + " Y[1]: " + r5[1] + " Y[2]: " + r5[2] + " Y[3]: " + r5[3]);
     */
    /* JADX WARN: Code restructure failed: missing block: B:96:0x0424, code lost:
    
        if ((r5[3] - r5[0]) <= 10.0f) goto L159;
     */
    /* JADX WARN: Code restructure failed: missing block: B:98:0x042b, code lost:
    
        if (r4[0] >= r4[1]) goto L159;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public int sRecognition() {
        /*
            Method dump skipped, instructions count: 1623
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.services.motion.gesture.GestureDetectCustom.sRecognition():int");
    }

    /* JADX WARN: Code restructure failed: missing block: B:100:0x0496, code lost:
    
        r53 = " X40: ";
        r5 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:101:0x049a, code lost:
    
        r0 = r0.append(r5).append(" X13: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:102:0x04ac, code lost:
    
        if (r3[1] >= r3[3]) goto L104;
     */
    /* JADX WARN: Code restructure failed: missing block: B:103:0x04ae, code lost:
    
        r55 = " X13: ";
        r5 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:104:0x04b3, code lost:
    
        r55 = " X13: ";
        r5 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:105:0x04b7, code lost:
    
        r0 = r0.append(r5).append(" y11: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:106:0x04c7, code lost:
    
        if ((r1 * r12) >= (r1 * r7)) goto L108;
     */
    /* JADX WARN: Code restructure failed: missing block: B:107:0x04c9, code lost:
    
        r5 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:108:0x04cc, code lost:
    
        r5 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:109:0x04ce, code lost:
    
        r0 = r0.append(r5).append(" y12: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:110:0x04de, code lost:
    
        if ((r1 * r14) <= (r1 * r11)) goto L112;
     */
    /* JADX WARN: Code restructure failed: missing block: B:111:0x04e0, code lost:
    
        r5 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:112:0x04e3, code lost:
    
        r5 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:113:0x04e5, code lost:
    
        r0 = r0.append(r5).append(" y21: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:114:0x04f5, code lost:
    
        if ((r38 * r13) >= (r38 * r10)) goto L116;
     */
    /* JADX WARN: Code restructure failed: missing block: B:115:0x04f7, code lost:
    
        r5 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:116:0x04fa, code lost:
    
        r5 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:117:0x04fc, code lost:
    
        r0 = r0.append(r5).append(" y22: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:118:0x050c, code lost:
    
        if ((r38 * r40) <= (r38 * r9)) goto L120;
     */
    /* JADX WARN: Code restructure failed: missing block: B:119:0x050e, code lost:
    
        r5 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:120:0x0511, code lost:
    
        r5 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:121:0x0513, code lost:
    
        r0 = r0.append(r5).append(" y31: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:122:0x0523, code lost:
    
        if ((r41 * r43) <= (r41 * r10)) goto L124;
     */
    /* JADX WARN: Code restructure failed: missing block: B:123:0x0525, code lost:
    
        r5 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:124:0x0528, code lost:
    
        r5 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:125:0x052a, code lost:
    
        r0 = r0.append(r5).append(" y32: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:126:0x053a, code lost:
    
        if ((r41 * r16) <= (r41 * r11)) goto L128;
     */
    /* JADX WARN: Code restructure failed: missing block: B:127:0x053c, code lost:
    
        r5 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:128:0x053f, code lost:
    
        r5 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:129:0x0541, code lost:
    
        r0 = r0.append(r5).append(" y41: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:130:0x0551, code lost:
    
        if ((r17 * r15) <= (r17 * r7)) goto L132;
     */
    /* JADX WARN: Code restructure failed: missing block: B:131:0x0553, code lost:
    
        r5 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:132:0x0556, code lost:
    
        r5 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:133:0x0558, code lost:
    
        r0 = r0.append(r5).append(" y42: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:134:0x0568, code lost:
    
        if ((r17 * r18) <= (r17 * r8)) goto L136;
     */
    /* JADX WARN: Code restructure failed: missing block: B:135:0x056a, code lost:
    
        r5 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:136:0x056d, code lost:
    
        r5 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:137:0x056f, code lost:
    
        r0 = r0.append(r5).append(" y43: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:138:0x057f, code lost:
    
        if ((r17 * r19) <= (r17 * r9)) goto L140;
     */
    /* JADX WARN: Code restructure failed: missing block: B:139:0x0581, code lost:
    
        r5 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:140:0x0584, code lost:
    
        r5 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:141:0x0586, code lost:
    
        r0 = r0.append(r5).append(" abstLength: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:142:0x0596, code lost:
    
        if (r2 <= (r27 / 2.0f)) goto L144;
     */
    /* JADX WARN: Code restructure failed: missing block: B:143:0x0598, code lost:
    
        r5 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:144:0x059b, code lost:
    
        r5 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:145:0x059d, code lost:
    
        r0 = r0.append(r5).append(" I01: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:146:0x05ad, code lost:
    
        if (r4[0] >= r4[1]) goto L148;
     */
    /* JADX WARN: Code restructure failed: missing block: B:147:0x05af, code lost:
    
        r5 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:148:0x05b2, code lost:
    
        r5 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:149:0x05b4, code lost:
    
        r0 = r0.append(r5).append(" I12: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:150:0x05c2, code lost:
    
        if (r4[1] >= r4[2]) goto L152;
     */
    /* JADX WARN: Code restructure failed: missing block: B:151:0x05c4, code lost:
    
        r5 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:152:0x05c7, code lost:
    
        r5 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:153:0x05c9, code lost:
    
        r0 = r0.append(r5).append(" I23: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:154:0x05da, code lost:
    
        if (r4[2] >= r4[3]) goto L156;
     */
    /* JADX WARN: Code restructure failed: missing block: B:155:0x05dc, code lost:
    
        r2 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:156:0x05df, code lost:
    
        r2 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:157:0x05e1, code lost:
    
        r0 = r0.append(r2).append(" I34: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:158:0x05ef, code lost:
    
        if (r4[3] >= r4[4]) goto L160;
     */
    /* JADX WARN: Code restructure failed: missing block: B:159:0x05f1, code lost:
    
        r2 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:160:0x05f4, code lost:
    
        r2 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:161:0x05f6, code lost:
    
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, r0.append(r2).toString());
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, " mdelta11: " + (r7 - r10) + " mdelta21: " + (r8 - r10) + " mdelta22: " + (r8 - r11) + r50 + (r9 - r11) + r51 + (r3[0] - r3[2]) + r52 + (r3[2] - r3[4]) + r53 + (r3[4] - r3[0]) + r55 + (r3[1] - r3[3]) + " I0: " + r4[0] + " I1: " + r4[1] + " I2: " + r4[2] + " I3: " + r4[3] + " I4: " + r4[4]);
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, " maxY1: " + r7 + " maxY2: " + r8 + " maxY3: " + r9 + " minY1: " + r10 + " minY2: " + r11 + " X[0]: " + r3[0] + " X[1]: " + r3[1] + " X[2]: " + r3[2] + " X[3]: " + r3[3] + " X[4]: " + r3[4]);
     */
    /* JADX WARN: Code restructure failed: missing block: B:162:0x0734, code lost:
    
        if ((r7 - r10) <= 6.25f) goto L245;
     */
    /* JADX WARN: Code restructure failed: missing block: B:164:0x073a, code lost:
    
        if ((r8 - r10) <= 6.25f) goto L245;
     */
    /* JADX WARN: Code restructure failed: missing block: B:166:0x0740, code lost:
    
        if ((r8 - r11) <= 6.25f) goto L245;
     */
    /* JADX WARN: Code restructure failed: missing block: B:168:0x0746, code lost:
    
        if ((r9 - r11) <= 6.25f) goto L245;
     */
    /* JADX WARN: Code restructure failed: missing block: B:170:0x074f, code lost:
    
        if ((r3[4] - r3[0]) <= 12.5f) goto L245;
     */
    /* JADX WARN: Code restructure failed: missing block: B:172:0x0757, code lost:
    
        if ((r1 * r12) >= (r1 * r7)) goto L245;
     */
    /* JADX WARN: Code restructure failed: missing block: B:174:0x075f, code lost:
    
        if ((r1 * r14) <= (r1 * r11)) goto L245;
     */
    /* JADX WARN: Code restructure failed: missing block: B:176:0x0767, code lost:
    
        if ((r38 * r13) >= (r38 * r10)) goto L245;
     */
    /* JADX WARN: Code restructure failed: missing block: B:178:0x076f, code lost:
    
        if ((r38 * r40) <= (r38 * r9)) goto L245;
     */
    /* JADX WARN: Code restructure failed: missing block: B:180:0x0777, code lost:
    
        if (r2 <= (r27 / 2.0f)) goto L245;
     */
    /* JADX WARN: Code restructure failed: missing block: B:182:0x077d, code lost:
    
        if (r4[0] >= r4[1]) goto L245;
     */
    /* JADX WARN: Code restructure failed: missing block: B:184:0x0783, code lost:
    
        if (r4[1] >= r4[2]) goto L245;
     */
    /* JADX WARN: Code restructure failed: missing block: B:186:0x078a, code lost:
    
        if (r4[2] >= r4[3]) goto L245;
     */
    /* JADX WARN: Code restructure failed: missing block: B:188:0x0790, code lost:
    
        if (r4[3] >= r4[4]) goto L245;
     */
    /* JADX WARN: Code restructure failed: missing block: B:190:0x0793, code lost:
    
        if (3 != 3) goto L243;
     */
    /* JADX WARN: Code restructure failed: missing block: B:191:0x0795, code lost:
    
        r5 = 0;
        r6 = 0;
        r13 = 0;
        r14 = 0;
        r15 = r4[0];
     */
    /* JADX WARN: Code restructure failed: missing block: B:192:0x079b, code lost:
    
        r20 = r1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:193:0x079f, code lost:
    
        if (r15 >= r4[1]) goto L258;
     */
    /* JADX WARN: Code restructure failed: missing block: B:194:0x07a1, code lost:
    
        r32 = r3;
        r49 = r6;
     */
    /* JADX WARN: Code restructure failed: missing block: B:195:0x07b3, code lost:
    
        if (r58.dataY[r15] <= r58.dataY[r15 + 1]) goto L260;
     */
    /* JADX WARN: Code restructure failed: missing block: B:196:0x07b5, code lost:
    
        r5 = r5 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:197:0x07b7, code lost:
    
        r15 = r15 + 1;
        r1 = r20;
        r3 = r32;
        r6 = r49;
     */
    /* JADX WARN: Code restructure failed: missing block: B:198:0x07c0, code lost:
    
        r3 = r4[1];
     */
    /* JADX WARN: Code restructure failed: missing block: B:200:0x07ca, code lost:
    
        if (r3 >= r4[2]) goto L261;
     */
    /* JADX WARN: Code restructure failed: missing block: B:201:0x07cc, code lost:
    
        r50 = r7;
     */
    /* JADX WARN: Code restructure failed: missing block: B:202:0x07da, code lost:
    
        if (r58.dataY[r3] >= r58.dataY[r3 + 1]) goto L263;
     */
    /* JADX WARN: Code restructure failed: missing block: B:203:0x07dc, code lost:
    
        r6 = r6 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:204:0x07de, code lost:
    
        r3 = r3 + 1;
        r7 = r50;
     */
    /* JADX WARN: Code restructure failed: missing block: B:205:0x07e3, code lost:
    
        r3 = r4[2];
     */
    /* JADX WARN: Code restructure failed: missing block: B:207:0x07ea, code lost:
    
        if (r3 >= r4[3]) goto L264;
     */
    /* JADX WARN: Code restructure failed: missing block: B:209:0x07f8, code lost:
    
        if (r58.dataY[r3] <= r58.dataY[r3 + 1]) goto L266;
     */
    /* JADX WARN: Code restructure failed: missing block: B:210:0x07fa, code lost:
    
        r13 = r13 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:211:0x07fc, code lost:
    
        r3 = r3 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:212:0x07ff, code lost:
    
        r7 = r4[3];
     */
    /* JADX WARN: Code restructure failed: missing block: B:214:0x0806, code lost:
    
        if (r7 >= (r4[4] - 1)) goto L267;
     */
    /* JADX WARN: Code restructure failed: missing block: B:216:0x0814, code lost:
    
        if (r58.dataY[r7] >= r58.dataY[r7 + 1]) goto L269;
     */
    /* JADX WARN: Code restructure failed: missing block: B:217:0x0816, code lost:
    
        r14 = r14 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:218:0x0818, code lost:
    
        r7 = r7 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:219:0x081b, code lost:
    
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, " count1: " + r5 + " count2: " + r6 + " count3: " + r13 + " count4: " + r14);
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, " I10: " + (((r4[1] - r4[0]) / 4) * 3) + " I21: " + (((r4[2] - r4[1]) / 4) * 3) + " I32: " + (((r4[3] - r4[2]) / 4) * 3) + " I43: " + (((r4[4] - r4[3]) / 4) * 3));
        r3 = new java.lang.StringBuilder().append(" I10: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:220:0x08bb, code lost:
    
        if (r5 >= (((r4[1] - r4[0]) / 4) * 3)) goto L222;
     */
    /* JADX WARN: Code restructure failed: missing block: B:221:0x08bd, code lost:
    
        r7 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:222:0x08c0, code lost:
    
        r7 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:223:0x08c2, code lost:
    
        r3 = r3.append(r7).append(" I21: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:224:0x08d5, code lost:
    
        if (r6 >= (((r4[2] - r4[1]) / 4) * 3)) goto L226;
     */
    /* JADX WARN: Code restructure failed: missing block: B:225:0x08d7, code lost:
    
        r7 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:226:0x08da, code lost:
    
        r7 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:227:0x08dc, code lost:
    
        r3 = r3.append(r7).append(" I32: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:228:0x08ef, code lost:
    
        if (r13 >= (((r4[3] - r4[2]) / 4) * 3)) goto L230;
     */
    /* JADX WARN: Code restructure failed: missing block: B:229:0x08f1, code lost:
    
        r7 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:230:0x08f4, code lost:
    
        r7 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:231:0x08f6, code lost:
    
        r3 = r3.append(r7).append(" I43: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:232:0x0909, code lost:
    
        if (r14 >= (((r4[4] - r4[3]) / 4) * 3)) goto L234;
     */
    /* JADX WARN: Code restructure failed: missing block: B:233:0x090b, code lost:
    
        r7 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:234:0x090e, code lost:
    
        r7 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:235:0x0910, code lost:
    
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, r3.append(r7).toString());
     */
    /* JADX WARN: Code restructure failed: missing block: B:236:0x092c, code lost:
    
        if (r6 < (((r4[2] - r4[1]) / 8.0f) * 5.0f)) goto L241;
     */
    /* JADX WARN: Code restructure failed: missing block: B:238:0x093e, code lost:
    
        if (r13 < (((r4[3] - r4[2]) / 8.0f) * 5.0f)) goto L241;
     */
    /* JADX WARN: Code restructure failed: missing block: B:240:0x0951, code lost:
    
        if (r14 >= (((r4[4] - r4[3]) / 8.0f) * 5.0f)) goto L244;
     */
    /* JADX WARN: Code restructure failed: missing block: B:241:0x0953, code lost:
    
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, "mReturn: gesture maybe others");
     */
    /* JADX WARN: Code restructure failed: missing block: B:242:0x0958, code lost:
    
        return 0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:244:0x0961, code lost:
    
        return 3;
     */
    /* JADX WARN: Code restructure failed: missing block: B:245:0x0962, code lost:
    
        com.vivo.common.utils.VLog.d(com.vivo.services.motion.gesture.GestureDetectCustom.LETTER, "mReturn: special point not right");
     */
    /* JADX WARN: Code restructure failed: missing block: B:246:0x096f, code lost:
    
        return 0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:24:0x0155, code lost:
    
        r5 = 1;
        r7 = 0.0f;
        r8 = 0.0f;
        r9 = 0.0f;
        r10 = 0.0f;
        r11 = 0.0f;
     */
    /* JADX WARN: Code restructure failed: missing block: B:251:0x0132, code lost:
    
        continue;
     */
    /* JADX WARN: Code restructure failed: missing block: B:26:0x0168, code lost:
    
        if (r5 >= r1) goto L253;
     */
    /* JADX WARN: Code restructure failed: missing block: B:27:0x016a, code lost:
    
        r47 = r1;
        r48 = r13;
        r49 = r14;
        r28 = r28 + ((float) java.lang.Math.sqrt(((r58.dataX[r5] - r58.dataX[r5 - 1]) * (r58.dataX[r5] - r58.dataX[r5 - 1])) + ((r58.dataY[r5] - r58.dataY[r5 - 1]) * (r58.dataY[r5] - r58.dataY[r5 - 1]))));
     */
    /* JADX WARN: Code restructure failed: missing block: B:28:0x01ac, code lost:
    
        if (r28 < 0.0f) goto L36;
     */
    /* JADX WARN: Code restructure failed: missing block: B:30:0x01b2, code lost:
    
        if (r28 > (r27 / 3.0f)) goto L36;
     */
    /* JADX WARN: Code restructure failed: missing block: B:31:0x01b4, code lost:
    
        if (r33 == false) goto L33;
     */
    /* JADX WARN: Code restructure failed: missing block: B:32:0x01b6, code lost:
    
        r7 = r58.dataY[r5 - 1];
        r3[0] = r58.dataX[r5 - 1];
        r4[0] = r5 - 1;
        r33 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:34:0x01d0, code lost:
    
        if (r58.dataY[r5] <= r7) goto L36;
     */
    /* JADX WARN: Code restructure failed: missing block: B:35:0x01d2, code lost:
    
        r1 = r58.dataY[r5];
        r3[0] = r58.dataX[r5];
        r4[0] = r5;
        r7 = r1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:37:0x01e5, code lost:
    
        if (r28 <= (r27 / 5.0f)) goto L45;
     */
    /* JADX WARN: Code restructure failed: missing block: B:39:0x01ec, code lost:
    
        if (r28 >= ((r27 / 5.0f) * 3.0f)) goto L45;
     */
    /* JADX WARN: Code restructure failed: missing block: B:40:0x01ee, code lost:
    
        if (r34 == false) goto L42;
     */
    /* JADX WARN: Code restructure failed: missing block: B:41:0x01f0, code lost:
    
        r10 = r58.dataY[r5 - 1];
        r3[1] = r58.dataX[r5 - 1];
        r4[1] = r5 - 1;
        r34 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:43:0x020a, code lost:
    
        if (r58.dataY[r5] >= r10) goto L45;
     */
    /* JADX WARN: Code restructure failed: missing block: B:44:0x020c, code lost:
    
        r1 = r58.dataY[r5];
        r3[1] = r58.dataX[r5];
        r4[1] = r5;
        r10 = r1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:45:0x0219, code lost:
    
        r1 = r27 / 3.0f;
     */
    /* JADX WARN: Code restructure failed: missing block: B:46:0x021f, code lost:
    
        if (r28 <= r1) goto L54;
     */
    /* JADX WARN: Code restructure failed: missing block: B:48:0x0226, code lost:
    
        if (r28 >= ((r27 / 4.0f) * 3.0f)) goto L54;
     */
    /* JADX WARN: Code restructure failed: missing block: B:49:0x0228, code lost:
    
        if (r35 == false) goto L51;
     */
    /* JADX WARN: Code restructure failed: missing block: B:50:0x022a, code lost:
    
        r8 = r58.dataY[r5 - 1];
        r3[2] = r58.dataX[r5 - 1];
        r4[2] = r5 - 1;
        r35 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:52:0x0244, code lost:
    
        if (r58.dataY[r5] <= r8) goto L54;
     */
    /* JADX WARN: Code restructure failed: missing block: B:53:0x0246, code lost:
    
        r1 = r58.dataY[r5];
        r3[2] = r58.dataX[r5];
        r4[2] = r5;
        r8 = r1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:55:0x025a, code lost:
    
        if (r28 <= ((r27 / 5.0f) * 3.0f)) goto L63;
     */
    /* JADX WARN: Code restructure failed: missing block: B:57:0x0263, code lost:
    
        if (r28 >= ((r27 / 6.0f) * 5.0f)) goto L63;
     */
    /* JADX WARN: Code restructure failed: missing block: B:58:0x0265, code lost:
    
        if (r36 == false) goto L60;
     */
    /* JADX WARN: Code restructure failed: missing block: B:59:0x0267, code lost:
    
        r11 = r58.dataY[r5 - 1];
        r3[3] = r58.dataX[r5 - 1];
        r4[3] = r5 - 1;
        r36 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:61:0x0282, code lost:
    
        if (r58.dataY[r5] >= r11) goto L63;
     */
    /* JADX WARN: Code restructure failed: missing block: B:62:0x0284, code lost:
    
        r1 = r58.dataY[r5];
        r3[3] = r58.dataX[r5];
        r4[3] = r5;
        r11 = r1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:63:0x0292, code lost:
    
        r1 = r27 / 4.0f;
     */
    /* JADX WARN: Code restructure failed: missing block: B:64:0x0297, code lost:
    
        if (r28 < (r1 * 3.0f)) goto L255;
     */
    /* JADX WARN: Code restructure failed: missing block: B:66:0x029b, code lost:
    
        if (r28 > r27) goto L256;
     */
    /* JADX WARN: Code restructure failed: missing block: B:67:0x029d, code lost:
    
        if (r37 == false) goto L69;
     */
    /* JADX WARN: Code restructure failed: missing block: B:68:0x029f, code lost:
    
        r9 = r58.dataY[r5 - 1];
        r3[4] = r58.dataX[r5 - 1];
        r4[4] = r5 - 1;
        r37 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:70:0x02b9, code lost:
    
        if (r58.dataY[r5] <= r9) goto L257;
     */
    /* JADX WARN: Code restructure failed: missing block: B:71:0x02bb, code lost:
    
        r1 = r58.dataY[r5];
        r3[4] = r58.dataX[r5];
        r4[4] = r5;
        r9 = r1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:72:0x02c8, code lost:
    
        r5 = r5 + 1;
        r1 = r47;
        r13 = r48;
        r14 = r49;
     */
    /* JADX WARN: Code restructure failed: missing block: B:73:0x02d2, code lost:
    
        r1 = (r8 - r10) / (r3[2] - r3[1]);
        r5 = ((r3[1] * r8) - (r3[2] * r10)) / (r3[1] - r3[2]);
        r12 = (r3[0] * r1) + r5;
        r14 = (r3[3] * r1) + r5;
        r38 = (r11 - r8) / (r3[3] - r3[2]);
        r39 = ((r3[2] * r11) - (r3[3] * r8)) / (r3[2] - r3[3]);
        r13 = (r3[1] * r38) + r39;
        r40 = (r3[4] * r38) + r39;
        r41 = (r9 - r7) / (r3[4] - r3[0]);
        r42 = ((r3[0] * r9) - (r3[4] * r7)) / (r3[0] - r3[4]);
        r43 = (r3[1] * r41) + r42;
        r16 = (r3[3] * r41) + r42;
        r17 = (r11 - r10) / (r3[3] - r3[1]);
        r45 = ((r3[1] * r11) - (r3[3] * r10)) / (r3[1] - r3[3]);
        r15 = (r3[0] * r17) + r45;
        r18 = (r3[2] * r17) + r45;
        r19 = (r3[4] * r17) + r45;
        r5 = ((r3[1] - r3[0]) * (r3[1] - r3[0])) + ((r10 - r7) * (r10 - r7));
        r2 = (float) (((java.lang.Math.sqrt(r5) + java.lang.Math.sqrt(((r3[2] - r3[1]) * (r3[2] - r3[1])) + ((r8 - r10) * (r8 - r10)))) + java.lang.Math.sqrt(((r3[3] - r3[2]) * (r3[3] - r3[2])) + ((r11 - r8) * (r11 - r8)))) + java.lang.Math.sqrt(((r3[4] - r3[3]) * (r3[4] - r3[3])) + ((r9 - r11) * (r9 - r11))));
        r5 = new java.lang.StringBuilder().append(" mdelta11: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:74:0x03f9, code lost:
    
        if ((r7 - r10) <= 6.25f) goto L76;
     */
    /* JADX WARN: Code restructure failed: missing block: B:75:0x03fb, code lost:
    
        r13 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:76:0x03fe, code lost:
    
        r13 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:77:0x0400, code lost:
    
        r5 = r5.append(r13).append(" mdelta21: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:78:0x040e, code lost:
    
        if ((r8 - r10) <= 6.25f) goto L80;
     */
    /* JADX WARN: Code restructure failed: missing block: B:79:0x0410, code lost:
    
        r14 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:80:0x0413, code lost:
    
        r14 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:81:0x0415, code lost:
    
        r5 = r5.append(r14).append(" mdelta22: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:82:0x0425, code lost:
    
        if ((r8 - r11) <= 6.25f) goto L84;
     */
    /* JADX WARN: Code restructure failed: missing block: B:83:0x0427, code lost:
    
        r0 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:84:0x042a, code lost:
    
        r0 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:85:0x042c, code lost:
    
        r0 = r5.append(r0).append(" mdelta32: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:86:0x043a, code lost:
    
        if ((r9 - r11) <= 6.25f) goto L88;
     */
    /* JADX WARN: Code restructure failed: missing block: B:87:0x043c, code lost:
    
        r50 = " mdelta32: ";
        r5 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:88:0x0441, code lost:
    
        r50 = " mdelta32: ";
        r5 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:89:0x0445, code lost:
    
        r0 = r0.append(r5).append(" X02: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:90:0x0455, code lost:
    
        if (r3[0] >= r3[2]) goto L92;
     */
    /* JADX WARN: Code restructure failed: missing block: B:91:0x0457, code lost:
    
        r51 = " X02: ";
        r5 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:92:0x045c, code lost:
    
        r51 = " X02: ";
        r5 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:93:0x0460, code lost:
    
        r0 = r0.append(r5).append(" X24: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:94:0x0470, code lost:
    
        if (r3[2] >= r3[4]) goto L96;
     */
    /* JADX WARN: Code restructure failed: missing block: B:95:0x0472, code lost:
    
        r52 = " X24: ";
        r5 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:96:0x0477, code lost:
    
        r52 = " X24: ";
        r5 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:97:0x047b, code lost:
    
        r0 = r0.append(r5).append(" X40: ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:98:0x048f, code lost:
    
        if ((r3[4] - r3[0]) <= 12.5f) goto L100;
     */
    /* JADX WARN: Code restructure failed: missing block: B:99:0x0491, code lost:
    
        r53 = " X40: ";
        r5 = true;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public int mRecognition() {
        /*
            Method dump skipped, instructions count: 2416
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.services.motion.gesture.GestureDetectCustom.mRecognition():int");
    }

    public float traceLength() {
        float length = 0.0f;
        int num = dataSize();
        for (int i = 1; i < num; i++) {
            length += (float) Math.sqrt(((this.dataX[i] - this.dataX[i - 1]) * (this.dataX[i] - this.dataX[i - 1])) + ((this.dataY[i] - this.dataY[i - 1]) * (this.dataY[i] - this.dataY[i - 1])));
        }
        return length;
    }

    public void centerData() {
        float sumX = 0.0f;
        float sumY = 0.0f;
        int num = dataSize();
        for (int i = 1; i < num; i++) {
            sumX += this.dataX[i];
            sumY += this.dataY[i];
        }
        this.centerDataX = sumX / num;
        this.centerDataY = sumY / num;
    }

    public void extremeData() {
        int num = dataSize();
        this.minDataX = this.dataX[0];
        this.maxDataX = this.dataX[0];
        this.minDataY = this.dataY[0];
        this.maxDataY = this.dataY[0];
        for (int i = 1; i < num; i++) {
            if (this.dataX[i] < this.minDataX) {
                this.minDataX = this.dataX[i];
            }
            if (this.dataX[i] > this.maxDataX) {
                this.maxDataX = this.dataX[i];
            }
            if (this.dataY[i] < this.minDataY) {
                this.minDataY = this.dataY[i];
            }
            if (this.dataY[i] > this.maxDataY) {
                this.maxDataY = this.dataY[i];
            }
        }
        VLog.d(TAG, "minDataX: " + this.minDataX + " maxDataX: " + this.maxDataX + " minDataY: " + this.minDataY + " maxDataY: " + this.maxDataY);
    }

    public int codeFromDeltaPos(float x, float y) {
        int num = ((int) Math.round(((Math.atan2(x, y) + 3.141592653589793d) * 4.0d) / 3.141592653589793d)) + 1;
        if (num == 9) {
            return 1;
        }
        return num;
    }

    public void normData() {
        int num = dataSize();
        float deltaX = this.maxDataX - this.minDataX;
        float deltaX2 = this.maxDataY;
        float deltaY = deltaX2 - this.minDataY;
        VLog.d(TAG, "normdeltaX: " + deltaX + " deltaY: " + deltaY);
        for (int i = 0; i < num; i++) {
            this.dataX[i] = (this.dataX[i] * 50.0f) / deltaY;
            this.dataY[i] = (this.dataY[i] * 50.0f) / deltaY;
        }
    }

    public void dataFlip() {
        int num = dataSize();
        for (int i = 0; i < num; i++) {
            this.dataX[i] = this.dataX[i] + ((this.centerDataX - this.dataX[i]) * 2.0f);
        }
    }

    public void dataRotate() {
        int num = dataSize();
        float[] points = new float[num * 2];
        for (int i = 0; i < num; i++) {
            points[i * 2] = this.dataX[i];
            points[(i * 2) + 1] = this.dataY[i];
        }
        VLog.d(TAG, "++++++++step1++++++++");
        GestureUtils.translate(points, -this.centerDataX, -this.centerDataY);
        float[][] array = GestureUtils.computeCoVariance(points);
        VLog.d(TAG, "++++++++step2++++++++");
        float[] targetVector = GestureUtils.computeOrientation(array);
        VLog.d(TAG, "++++++++step3++++++++");
        if (targetVector[0] != 0.0f || targetVector[1] != 0.0f) {
            float angle = (float) Math.atan2(targetVector[1], targetVector[0]);
            GestureUtils.rotate(points, -angle);
        }
        VLog.d(TAG, "++++++++step4++++++++");
        for (int i2 = 0; i2 < num; i2++) {
            this.dataX[i2] = points[i2 * 2] + this.centerDataX;
            this.dataY[i2] = points[(i2 * 2) + 1] + this.centerDataY;
        }
        VLog.d(TAG, "++++++++step5++++++++");
    }

    public void path2dData(float x, float y, int i) {
        this.dataX[i] = x;
        this.dataY[i] = y;
        VLog.d(TAG, "orix: " + this.dataX[i] + " y: " + this.dataY[i]);
    }

    public int dataSize() {
        int num = 0;
        for (int i = 0; i < 5000; i++) {
            if (this.dataX[i] == 0.0f && this.dataY[i] == 0.0f) {
                return num;
            }
            num++;
        }
        return num;
    }

    public void reset() {
        for (int i = 0; i < 5000; i++) {
            this.dataX[i] = 0.0f;
            this.dataY[i] = 0.0f;
        }
        for (int i2 = 0; i2 < 16; i2++) {
            this.codeData[i2] = 0;
        }
    }
}
