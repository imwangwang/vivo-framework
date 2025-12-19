package com.vivo.common.provider;

import android.content.ContentResolver;
import android.database.Cursor;
import android.net.Uri;
import android.provider.Settings;
import android.text.TextUtils;
import com.vivo.common.utils.VLog;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class IQooSettings {

    public static final class BlackList {
        public static final String AUTHORITY = "com.iqoo.secure.provider.blacklistprovider";
        public static final String EXTRA_NAME = "name";
        public static final String EXTRA_NUMBER = "number";
        public static final String EXTRA_TYPE = "type";
        public static final String INTENT_ACTION_ADD_BLACKLIST = "bbk.intent.action.ADD_BLACKLIST";
        public static final String INTENT_ACTION_DEL_BLACKLIST = "bbk.intent.action.DEL_BLACKLIST";
        public static final String NUMBER = "number";
        private static final String TAG = "IQooSettings";
        private static final String URI_PREFIX = "content://com.iqoo.secure.provider.blacklistprovider";
        public static final String _ID = "_id";
        private static final Uri CONTENT_BLACK_LIST_URI = Uri.parse("content://com.iqoo.secure.provider.blacklistprovider/black_list");
        private static final Uri CONTENT_WHITE_LIST_URI = Uri.parse("content://com.iqoo.secure.provider.blacklistprovider/white_list");
        private static final Uri CONTENT_QUERY_SMS_BLACK_LIST_URI = Uri.parse("content://com.iqoo.secure.provider.blacklistprovider/query_intercept_sms");
        private static final Uri CONTENT_QUERY_INCALL_BLACK_LIST_URI = Uri.parse("content://com.iqoo.secure.provider.blacklistprovider/query_intercept_incall");

        public static boolean isSmsIntercept(ContentResolver cr, String number) {
            boolean ans = isIntercept(cr, CONTENT_QUERY_SMS_BLACK_LIST_URI, number, null);
            VLog.d(TAG, "isSmsIntercept is : " + ans);
            return ans;
        }

        public static boolean isIncallIntercept(ContentResolver cr, String number) {
            boolean ans = isIntercept(cr, CONTENT_QUERY_INCALL_BLACK_LIST_URI, number, null);
            VLog.d(TAG, "isIncallIntercept is : " + ans);
            return ans;
        }

        public static boolean isInBlacklist(ContentResolver cr, String number) {
            boolean ans = isInBlacklist(cr, CONTENT_BLACK_LIST_URI, number);
            VLog.d(TAG, "isInBlacklist is : " + ans);
            return ans;
        }

        public static boolean isInWhitelist(ContentResolver cr, String number) {
            boolean ans = isInBlacklist(cr, CONTENT_WHITE_LIST_URI, number);
            VLog.d(TAG, "isInWhitelist is : " + ans);
            return ans;
        }

        private static boolean isIntercept(ContentResolver cr, Uri uri, String number, String body) {
            boolean ans;
            boolean interceptEnable = Settings.System.getInt(cr, Utils.SETTINGS_HARASS_INTERCEPT, 1) == 1;
            boolean timingInterceptEnable = Settings.System.getInt(cr, Utils.SETTINGS_TIMING_INTERCEPT, 0) == 1;
            Settings.System.getInt(cr, Utils.SETTINGS_TIMING_INTERCEPT_MODE, 2);
            Settings.System.getInt(cr, Utils.SETTINGS_INTERCEPT_MODE, 1);
            if (interceptEnable) {
                if (timingInterceptEnable && isCurrentTimeInTimingIntercept(cr)) {
                    ans = isInterceptWithMode(cr, uri, 1, number, body);
                } else {
                    ans = isInterceptWithMode(cr, uri, 0, number, body);
                }
            } else {
                ans = false;
            }
            VLog.d(TAG, "isIntercept() = " + ans);
            return ans;
        }

        public static boolean isCurrentTimeInTimingIntercept(ContentResolver cr) throws NumberFormatException {
            long currentTime = ((System.currentTimeMillis() + TimeZone.getDefault().getRawOffset()) / 60000) % 1440;
            String mStartTimeString = Settings.System.getString(cr, Utils.TIMING_INTERCEPT_START_TIME);
            if (TextUtils.isEmpty(mStartTimeString)) {
                mStartTimeString = Utils.DEFAULT_TIMING_INTERCEPT_START_TIME;
                Settings.System.putString(cr, Utils.TIMING_INTERCEPT_START_TIME, Utils.DEFAULT_TIMING_INTERCEPT_START_TIME);
            }
            int hourOfDay = Integer.parseInt(mStartTimeString.substring(0, 2));
            int minute = Integer.parseInt(mStartTimeString.substring(3));
            long startTime = (hourOfDay * 60) + minute;
            String mEndTimeString = Settings.System.getString(cr, Utils.TIMING_INTERCEPT_END_TIME);
            if (TextUtils.isEmpty(mEndTimeString)) {
                mEndTimeString = Utils.DEFAULT_TIMING_INTERCEPT_END_TIME;
                Settings.System.putString(cr, Utils.TIMING_INTERCEPT_END_TIME, Utils.DEFAULT_TIMING_INTERCEPT_END_TIME);
            }
            int hourOfDay2 = Integer.parseInt(mEndTimeString.substring(0, 2));
            int minute2 = Integer.parseInt(mEndTimeString.substring(3));
            long endTime = (hourOfDay2 * 60) + minute2;
            if (startTime < 0) {
                startTime = 0;
            }
            if (endTime < 0) {
                endTime = 0;
            }
            if (startTime > 1439) {
                startTime = 1439;
            }
            if (endTime > 1439) {
                endTime = 1439;
            }
            if (startTime <= endTime) {
                if (startTime > endTime || startTime > currentTime || currentTime > endTime) {
                    return false;
                }
                return true;
            }
            if (startTime <= currentTime && currentTime <= 1439) {
                return true;
            }
            if (0 <= currentTime && currentTime <= endTime) {
                return true;
            }
            return false;
        }

        private static boolean isInterceptWithMode(ContentResolver cr, Uri uri, int InterceptMode, String number, String body) {
            VLog.d(TAG, "isInterceptWithMode() InterceptMode = " + InterceptMode);
            switch (InterceptMode) {
                case 0:
                    boolean isRejectNoNumber = Utils.isRejectNoNumberEnable(cr);
                    if (isRejectNoNumber && TextUtils.isEmpty(number)) {
                        VLog.d(TAG, "RejectNoNumber is true, should reject. ");
                        break;
                    } else if (!isSecretContact(cr, number) && !isInWhitelist(cr, number)) {
                        if (!Utils.isRejectBlacklistEnable(cr) || !isMatchBlacklist(cr, uri, number)) {
                            if (isInContacts(cr, number)) {
                            }
                        }
                    }
                    break;
                case 1:
                    if (isSecretContact(cr, number) || isInWhitelist(cr, number) || isInContacts(cr, number)) {
                    }
                    break;
            }
            return true;
        }

        private static synchronized boolean isIntercept_PD1304T(ContentResolver cr, Uri uri, String number) {
            if (TextUtils.isEmpty(number)) {
                return false;
            }
            boolean ans = false;
            Cursor cursor = null;
            try {
                try {
                    cursor = cr.query(uri, null, number, null, null);
                    if (cursor != null) {
                        if (cursor.getCount() > 0) {
                            ans = true;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    if (cursor != null) {
                    }
                }
                return ans;
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
            }
        }

        private static boolean isInterceptInSmartMode(ContentResolver cr, Uri uri, String number, String body) {
            if (isSecretContact(cr, number)) {
                return false;
            }
            if (isMatchBlacklist(cr, uri, number)) {
                return true;
            }
            if (isInWhitelist(cr, number) || isInContacts(cr, number)) {
                return false;
            }
            VLog.d(TAG, "isInterceptInSmartMode() return false, will use TMSSDK in SmsReceiver.java");
            return false;
        }

        /* JADX WARN: Removed duplicated region for block: B:18:0x003a A[Catch: all -> 0x006e, PHI: r1 r2
          0x003a: PHI (r1v4 'ans' boolean) = (r1v2 'ans' boolean), (r1v5 'ans' boolean) binds: [B:27:0x004a, B:17:0x0038] A[DONT_GENERATE, DONT_INLINE]
          0x003a: PHI (r2v5 'cursor' android.database.Cursor) = (r2v4 'cursor' android.database.Cursor), (r2v7 'cursor' android.database.Cursor) binds: [B:27:0x004a, B:17:0x0038] A[DONT_GENERATE, DONT_INLINE], TRY_ENTER, TRY_LEAVE, TryCatch #4 {, blocks: (B:4:0x0003, B:9:0x000c, B:18:0x003a, B:29:0x004d, B:34:0x006a, B:35:0x006d), top: B:42:0x0003 }] */
        /* JADX WARN: Removed duplicated region for block: B:34:0x006a A[Catch: all -> 0x006e, TRY_ENTER, TryCatch #4 {, blocks: (B:4:0x0003, B:9:0x000c, B:18:0x003a, B:29:0x004d, B:34:0x006a, B:35:0x006d), top: B:42:0x0003 }] */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        private static synchronized boolean isInContacts(android.content.ContentResolver r12, java.lang.String r13) {
            /*
                java.lang.Class<com.vivo.common.provider.IQooSettings$BlackList> r0 = com.vivo.common.provider.IQooSettings.BlackList.class
                monitor-enter(r0)
                boolean r1 = android.text.TextUtils.isEmpty(r13)     // Catch: java.lang.Throwable -> L6e
                if (r1 == 0) goto Lc
                monitor-exit(r0)
                r0 = 0
                return r0
            Lc:
                java.lang.String r1 = "IQooSettings"
                java.lang.String r2 = "isInContacts() begin"
                com.vivo.common.utils.VLog.d(r1, r2)     // Catch: java.lang.Throwable -> L6e
                r1 = 0
                r2 = 0
                r3 = 0
                android.net.Uri r4 = android.provider.ContactsContract.PhoneLookup.CONTENT_FILTER_URI     // Catch: java.lang.Throwable -> L40 java.lang.Exception -> L44
                java.lang.String r5 = android.net.Uri.encode(r13)     // Catch: java.lang.Throwable -> L40 java.lang.Exception -> L44
                android.net.Uri r7 = android.net.Uri.withAppendedPath(r4, r5)     // Catch: java.lang.Throwable -> L40 java.lang.Exception -> L44
                java.lang.String r3 = "display_name"
                java.lang.String[] r8 = new java.lang.String[]{r3}     // Catch: java.lang.Exception -> L3e java.lang.Throwable -> L67
                r10 = 0
                r11 = 0
                r9 = 0
                r6 = r12
                android.database.Cursor r3 = r6.query(r7, r8, r9, r10, r11)     // Catch: java.lang.Exception -> L3e java.lang.Throwable -> L67
                r2 = r3
                if (r2 == 0) goto L38
                int r3 = r2.getCount()     // Catch: java.lang.Exception -> L3e java.lang.Throwable -> L67
                if (r3 <= 0) goto L38
                r1 = 1
            L38:
                if (r2 == 0) goto L4d
            L3a:
                r2.close()     // Catch: java.lang.Throwable -> L6e
                goto L4d
            L3e:
                r3 = move-exception
                goto L47
            L40:
                r4 = move-exception
                r7 = r3
                r3 = r4
                goto L68
            L44:
                r4 = move-exception
                r7 = r3
                r3 = r4
            L47:
                r3.printStackTrace()     // Catch: java.lang.Throwable -> L67
                if (r2 == 0) goto L4d
                goto L3a
            L4d:
                java.lang.String r3 = "IQooSettings"
                java.lang.StringBuilder r4 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L6e
                r4.<init>()     // Catch: java.lang.Throwable -> L6e
                java.lang.String r5 = "isInContacts() end return : "
                java.lang.StringBuilder r4 = r4.append(r5)     // Catch: java.lang.Throwable -> L6e
                java.lang.StringBuilder r4 = r4.append(r1)     // Catch: java.lang.Throwable -> L6e
                java.lang.String r4 = r4.toString()     // Catch: java.lang.Throwable -> L6e
                com.vivo.common.utils.VLog.d(r3, r4)     // Catch: java.lang.Throwable -> L6e
                monitor-exit(r0)
                return r1
            L67:
                r3 = move-exception
            L68:
                if (r2 == 0) goto L6d
                r2.close()     // Catch: java.lang.Throwable -> L6e
            L6d:
                throw r3     // Catch: java.lang.Throwable -> L6e
            L6e:
                r12 = move-exception
                monitor-exit(r0)
                throw r12
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vivo.common.provider.IQooSettings.BlackList.isInContacts(android.content.ContentResolver, java.lang.String):boolean");
        }

        private static boolean isInPrivacyContacts(ContentResolver cr, String Number) {
            return false;
        }

        private static boolean isInTencentBlacklist(ContentResolver cr, String number) {
            return false;
        }

        private static boolean isInterceptMatchKeywords(ContentResolver cr, String body) {
            return false;
        }

        private static synchronized boolean isInBlacklist(ContentResolver cr, Uri uri, String number) {
            if (TextUtils.isEmpty(number)) {
                return false;
            }
            boolean ans = false;
            String num = Utils.removePrefix12520(Utils.formatNumber(number));
            VLog.d(TAG, "is in blacklist or whitelist number is : " + num);
            Cursor cursor = null;
            String selection = uri.equals(CONTENT_BLACK_LIST_URI) ? "reject_type = 1 and number= ?" : "number = ?";
            try {
                try {
                    cursor = cr.query(uri, null, selection, new String[]{num}, "_id desc");
                    if (cursor != null) {
                        if (cursor.getCount() > 0) {
                            ans = true;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    if (cursor != null) {
                    }
                }
                return ans;
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
            }
        }

        private static synchronized boolean isMatchBlacklist(ContentResolver cr, Uri uri, String number) {
            if (TextUtils.isEmpty(number)) {
                return false;
            }
            boolean ans = false;
            Cursor cursor = null;
            try {
                try {
                    cursor = cr.query(uri, null, number, null, null);
                    if (cursor != null) {
                        if (cursor.getCount() > 0) {
                            ans = true;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    if (cursor != null) {
                    }
                }
                return ans;
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
            }
        }

        /* JADX WARN: Removed duplicated region for block: B:20:0x0060 A[Catch: all -> 0x0094, PHI: r1 r3
          0x0060: PHI (r1v3 'isSecret' boolean) = (r1v1 'isSecret' boolean), (r1v4 'isSecret' boolean) binds: [B:29:0x0070, B:19:0x005e] A[DONT_GENERATE, DONT_INLINE]
          0x0060: PHI (r3v4 'cursor' android.database.Cursor) = (r3v3 'cursor' android.database.Cursor), (r3v6 'cursor' android.database.Cursor) binds: [B:29:0x0070, B:19:0x005e] A[DONT_GENERATE, DONT_INLINE], TRY_ENTER, TRY_LEAVE, TryCatch #0 {, blocks: (B:4:0x0003, B:10:0x000f, B:20:0x0060, B:31:0x0073, B:36:0x0090, B:37:0x0093), top: B:41:0x0003 }] */
        /* JADX WARN: Removed duplicated region for block: B:36:0x0090 A[Catch: all -> 0x0094, TRY_ENTER, TryCatch #0 {, blocks: (B:4:0x0003, B:10:0x000f, B:20:0x0060, B:31:0x0073, B:36:0x0090, B:37:0x0093), top: B:41:0x0003 }] */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public static synchronized boolean isSecretContact(android.content.ContentResolver r13, java.lang.String r14) {
            /*
                java.lang.Class<com.vivo.common.provider.IQooSettings$BlackList> r0 = com.vivo.common.provider.IQooSettings.BlackList.class
                monitor-enter(r0)
                boolean r1 = android.text.TextUtils.isEmpty(r14)     // Catch: java.lang.Throwable -> L94
                if (r1 == 0) goto Lc
                monitor-exit(r0)
                r0 = 0
                return r0
            Lc:
                r1 = 0
                r2 = 0
                r3 = 0
                java.lang.String r4 = com.vivo.common.provider.Utils.formatNumber(r14)     // Catch: java.lang.Throwable -> L94
                java.lang.String r5 = com.vivo.common.provider.Utils.removePrefix12520(r4)     // Catch: java.lang.Throwable -> L94
                r4 = r5
                java.lang.String r5 = "IQooSettings"
                java.lang.StringBuilder r6 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L94
                r6.<init>()     // Catch: java.lang.Throwable -> L94
                java.lang.String r7 = "is Secret Contect num is : "
                java.lang.StringBuilder r6 = r6.append(r7)     // Catch: java.lang.Throwable -> L94
                java.lang.StringBuilder r6 = r6.append(r4)     // Catch: java.lang.Throwable -> L94
                java.lang.String r6 = r6.toString()     // Catch: java.lang.Throwable -> L94
                com.vivo.common.utils.VLog.d(r5, r6)     // Catch: java.lang.Throwable -> L94
                r5 = 0
                android.net.Uri r6 = android.provider.ContactsContract.PhoneLookup.CONTENT_FILTER_URI     // Catch: java.lang.Throwable -> L66 java.lang.Exception -> L6a
                java.lang.String r7 = android.net.Uri.encode(r4)     // Catch: java.lang.Throwable -> L66 java.lang.Exception -> L6a
                android.net.Uri r6 = android.net.Uri.withAppendedPath(r6, r7)     // Catch: java.lang.Throwable -> L66 java.lang.Exception -> L6a
                android.net.Uri$Builder r6 = r6.buildUpon()     // Catch: java.lang.Throwable -> L66 java.lang.Exception -> L6a
                java.lang.String r7 = "encrypt"
                java.lang.String r8 = "> 0"
                android.net.Uri$Builder r6 = r6.appendQueryParameter(r7, r8)     // Catch: java.lang.Throwable -> L66 java.lang.Exception -> L6a
                android.net.Uri r8 = r6.build()     // Catch: java.lang.Throwable -> L66 java.lang.Exception -> L6a
                r11 = 0
                r12 = 0
                r9 = 0
                r10 = 0
                r7 = r13
                android.database.Cursor r5 = r7.query(r8, r9, r10, r11, r12)     // Catch: java.lang.Exception -> L64 java.lang.Throwable -> L8d
                r3 = r5
                if (r3 == 0) goto L5e
                int r5 = r3.getCount()     // Catch: java.lang.Exception -> L64 java.lang.Throwable -> L8d
                if (r5 <= 0) goto L5e
                r1 = 1
            L5e:
                if (r3 == 0) goto L73
            L60:
                r3.close()     // Catch: java.lang.Throwable -> L94
                goto L73
            L64:
                r5 = move-exception
                goto L6d
            L66:
                r6 = move-exception
                r8 = r5
                r5 = r6
                goto L8e
            L6a:
                r6 = move-exception
                r8 = r5
                r5 = r6
            L6d:
                r5.printStackTrace()     // Catch: java.lang.Throwable -> L8d
                if (r3 == 0) goto L73
                goto L60
            L73:
                java.lang.String r5 = "IQooSettings"
                java.lang.StringBuilder r6 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L94
                r6.<init>()     // Catch: java.lang.Throwable -> L94
                java.lang.String r7 = "isSecretContact() is : "
                java.lang.StringBuilder r6 = r6.append(r7)     // Catch: java.lang.Throwable -> L94
                java.lang.StringBuilder r6 = r6.append(r1)     // Catch: java.lang.Throwable -> L94
                java.lang.String r6 = r6.toString()     // Catch: java.lang.Throwable -> L94
                com.vivo.common.utils.VLog.d(r5, r6)     // Catch: java.lang.Throwable -> L94
                monitor-exit(r0)
                return r1
            L8d:
                r5 = move-exception
            L8e:
                if (r3 == 0) goto L93
                r3.close()     // Catch: java.lang.Throwable -> L94
            L93:
                throw r5     // Catch: java.lang.Throwable -> L94
            L94:
                r13 = move-exception
                monitor-exit(r0)
                throw r13
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vivo.common.provider.IQooSettings.BlackList.isSecretContact(android.content.ContentResolver, java.lang.String):boolean");
        }
    }
}
