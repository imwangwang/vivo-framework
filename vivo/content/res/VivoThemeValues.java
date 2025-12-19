package vivo.content.res;

import android.content.res.Resources;
import android.os.FtBuild;
import android.text.TextUtils;
import com.android.internal.util.XmlUtils;
import com.vivo.common.utils.VLog;
import com.vivo.internal.R;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.w3c.dom.DOMException;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/* loaded from: classes.dex */
public class VivoThemeValues {
    private static final boolean DBG = true;
    private static final boolean OS_4_0;
    private static final String TAG = "VivoThemeValues";
    private static final String TYPE_BOOLEAN = "bool";
    private static final String TYPE_COLOR = "color";
    private static final String TYPE_DIMEN = "dimen";
    private static final String TYPE_DRAWABLE = "drawable";
    private static final String TYPE_INTEGER = "integer";
    private static final String TYPE_INTEGER_ARRAY = "integer-array";
    private static final String TYPE_STRING = "string";
    private static final String TYPE_STRING_ARRAY = "string-array";
    public ConcurrentHashMap<Integer, int[]> mIntegerArrays;
    public ConcurrentHashMap<Integer, Integer> mIntegers;
    public ConcurrentHashMap<Integer, String[]> mStringArrays;
    public ConcurrentHashMap<Integer, String> mStrings;
    public ConcurrentHashMap<String, List<ThemeItemInfo>> mSystemAarHashMap;
    public List<ThemeItemInfo> mSystemItems;

    static {
        OS_4_0 = "Funtouch".equalsIgnoreCase(FtBuild.getOsName()) && FtBuild.getRomVersion() >= 14.0f;
    }

    private static void logd(String msg) {
        VLog.d(TAG, msg);
    }

    public VivoThemeValues() {
        this.mIntegerArrays = null;
        this.mIntegers = null;
        this.mStringArrays = null;
        this.mStrings = null;
        this.mSystemItems = null;
        this.mSystemAarHashMap = null;
        this.mIntegerArrays = new ConcurrentHashMap<>();
        this.mIntegers = new ConcurrentHashMap<>();
        this.mStringArrays = new ConcurrentHashMap<>();
        this.mStrings = new ConcurrentHashMap<>();
        this.mSystemItems = Collections.synchronizedList(new ArrayList());
        this.mSystemAarHashMap = new ConcurrentHashMap<>();
    }

    public boolean isEmpty() {
        return this.mIntegers.isEmpty() && this.mStrings.isEmpty() && this.mIntegerArrays.isEmpty() && this.mStringArrays.isEmpty();
    }

    public void putAll(VivoThemeValues themeValues) {
        if (themeValues == null || themeValues.isEmpty()) {
            return;
        }
        this.mIntegers.putAll(themeValues.mIntegers);
        this.mStrings.putAll(themeValues.mStrings);
        this.mIntegerArrays.putAll(themeValues.mIntegerArrays);
        this.mStringArrays.putAll(themeValues.mStringArrays);
    }

    public void clearCache() {
        this.mIntegerArrays.clear();
        this.mIntegers.clear();
        this.mStringArrays.clear();
        this.mStrings.clear();
        this.mSystemItems.clear();
        if (this.mSystemAarHashMap != null) {
            this.mSystemAarHashMap.clear();
        }
    }

    private static int getIdentifier(Resources res, String resType, String name, String pkg, Class<?> cls) throws IllegalAccessException, IllegalArgumentException {
        if (TYPE_INTEGER_ARRAY.equals(resType) || TYPE_STRING_ARRAY.equals(resType)) {
            if (res != null) {
                return res.getIdentifier(name, "array", pkg);
            }
            return -1;
        }
        if (cls != null) {
            try {
                int resId = cls.getField(name).getInt(cls);
                return resId;
            } catch (IllegalAccessException e) {
                return -1;
            } catch (NoSuchFieldException e2) {
                return -1;
            } catch (Exception e3) {
                return -1;
            }
        }
        if (res == null) {
            return -1;
        }
        try {
            int resId2 = res.getIdentifier(name, resType, pkg);
            return resId2;
        } catch (Exception e4) {
            VLog.e(TAG, "getIdentifier packageName = " + pkg + ", name = " + name + ", e = " + e4);
            return -1;
        }
    }

    private static Object parseResourceArrayValue(String resourceType, Element element) {
        int length;
        NodeList itemList = element.getElementsByTagName("item");
        if (itemList == null || (length = itemList.getLength()) == 0) {
            return null;
        }
        if (TYPE_STRING_ARRAY.equals(resourceType)) {
            ArrayList<String> list = new ArrayList<>(length);
            for (int j = 0; j < length; j++) {
                list.add(itemList.item(j).getTextContent());
            }
            return list;
        }
        if (!TYPE_INTEGER_ARRAY.equals(resourceType)) {
            return null;
        }
        int[] list2 = new int[length];
        for (int j2 = 0; j2 < length; j2++) {
            list2[j2] = Integer.valueOf(itemList.item(j2).getTextContent()).intValue();
        }
        return list2;
    }

    private static Object parseResourceNonArrayValue(String str, String str2) {
        if (TextUtils.isEmpty(str2)) {
            return null;
        }
        String strTrim = str2.trim();
        if (TYPE_BOOLEAN.equals(str)) {
            return Integer.valueOf("true".equals(strTrim) ? 1 : 0);
        }
        if ("color".equals(str) || TYPE_INTEGER.equals(str) || TYPE_DRAWABLE.equals(str)) {
            return Integer.valueOf(XmlUtils.convertValueToUnsignedInt(strTrim, 0));
        }
        if (TYPE_DIMEN.equals(str)) {
            return VivoThemeHelper.parseDimension(strTrim);
        }
        return strTrim;
    }

    /* JADX WARN: Can't wrap try/catch for region: R(11:33|(1:38)(1:37)|39|(3:41|(2:43|(5:(1:46)|47|(2:61|(4:63|(5:65|(1:67)|68|(1:70)(1:71)|72)(1:73)|74|169)(4:75|(1:77)(1:78)|(1:88)(6:80|(1:83)|84|145|85|(1:87))|(4:90|(1:98)(3:93|(1:95)|96)|99|170)(2:102|171)))(3:52|(1:58)|(2:60|168)(0))|149|129)(2:103|172))(2:104|167)|105)|166|106|161|107|111|149|129) */
    /* JADX WARN: Code restructure failed: missing block: B:109:0x01e1, code lost:
    
        r0 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:110:0x01e2, code lost:
    
        r0.printStackTrace();
     */
    /* JADX WARN: Removed duplicated region for block: B:143:0x0214 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:61:0x0105 A[PHI: r13 r14
      0x0105: PHI (r13v3 'isAarRes' boolean) = (r13v2 'isAarRes' boolean), (r13v2 'isAarRes' boolean), (r13v2 'isAarRes' boolean), (r13v7 'isAarRes' boolean) binds: [B:48:0x00d0, B:49:0x00d2, B:51:0x00da, B:59:0x00f6] A[DONT_GENERATE, DONT_INLINE]
      0x0105: PHI (r14v2 'aarType' java.lang.String) = 
      (r14v1 'aarType' java.lang.String)
      (r14v1 'aarType' java.lang.String)
      (r14v1 'aarType' java.lang.String)
      (r14v6 'aarType' java.lang.String)
     binds: [B:48:0x00d0, B:49:0x00d2, B:51:0x00da, B:59:0x00f6] A[DONT_GENERATE, DONT_INLINE]] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static vivo.content.res.VivoThemeValues parseThemeValues(android.content.res.Resources r22, java.io.InputStream r23, java.lang.String r24, boolean r25, boolean r26, vivo.content.res.VivoThemeResources r27, boolean r28, java.util.HashSet<java.lang.String> r29) throws java.lang.Throwable {
        /*
            Method dump skipped, instructions count: 555
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: vivo.content.res.VivoThemeValues.parseThemeValues(android.content.res.Resources, java.io.InputStream, java.lang.String, boolean, boolean, vivo.content.res.VivoThemeResources, boolean, java.util.HashSet):vivo.content.res.VivoThemeValues");
    }

    public static void mergeValues(VivoThemeValues themeValues, List<ThemeItemInfo> tobeMerged, Resources res, String pkg, VivoThemeResources themeResources) throws IllegalAccessException, IllegalArgumentException {
        ConcurrentHashMap map;
        if (tobeMerged == null || tobeMerged.isEmpty() || themeValues == null) {
            return;
        }
        for (int i = 0; i < tobeMerged.size(); i++) {
            ThemeItemInfo item = tobeMerged.get(i);
            if (item != null) {
                int id = themeResources != null ? themeResources.getResIdFromHashMap(pkg, item.type, item.name) : -2;
                if (id == -2) {
                    id = getIdentifier(res, item.type, item.name, pkg, null);
                    if (themeResources != null) {
                        themeResources.addResNameIdToHashMap(pkg, item.type, item.name, id);
                    }
                }
                if (id > 0) {
                    if (TYPE_INTEGER_ARRAY.equals(item.type)) {
                        map = themeValues.mIntegerArrays;
                    } else if (TYPE_STRING_ARRAY.equals(item.type)) {
                        map = themeValues.mStringArrays;
                    } else if (TYPE_STRING.equals(item.type)) {
                        map = themeValues.mStrings;
                    } else {
                        map = themeValues.mIntegers;
                    }
                    if (map != null && !map.containsKey(Integer.valueOf(id))) {
                        map.put(Integer.valueOf(id), item.value);
                    }
                }
            }
        }
    }

    public static void mergeValues(VivoThemeValues themeValues, VivoThemeValues tobeMerged) {
        if (tobeMerged == null) {
            return;
        }
        mergeMapValues(themeValues.mIntegers, tobeMerged.mIntegers);
        mergeMapValues(themeValues.mStrings, tobeMerged.mStrings);
        mergeMapValues(themeValues.mIntegerArrays, tobeMerged.mIntegerArrays);
        mergeMapValues(themeValues.mStringArrays, tobeMerged.mStringArrays);
    }

    private static void mergeMapValues(ConcurrentHashMap map, ConcurrentHashMap tobeMerged) {
        if (tobeMerged.isEmpty()) {
            return;
        }
        for (Map.Entry entry : tobeMerged.entrySet()) {
            Integer id = (Integer) entry.getKey();
            if (!map.containsKey(id)) {
                map.put(id, entry.getValue());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static class ThemeItemInfo {
        String name;
        String type;
        Object value;

        ThemeItemInfo(String nameStr, String typeStr, Object values) {
            this.name = nameStr;
            this.type = typeStr;
            this.value = values;
        }
    }

    private static Class<?> getClassType(String type) {
        if (TYPE_DIMEN.equals(type)) {
            return R.dimen.class;
        }
        if ("color".equals(type)) {
            return R.color.class;
        }
        if (TYPE_DRAWABLE.equals(type)) {
            return R.drawable.class;
        }
        return null;
    }

    private static String getAarType(String name) {
        if (!TextUtils.isEmpty(name)) {
            try {
                name = name.substring(9);
                int aarTypeIndx = name == null ? -1 : name.indexOf("_");
                if (aarTypeIndx != -1) {
                    return name.substring(0, aarTypeIndx);
                }
                return null;
            } catch (Exception e) {
                VLog.e(TAG, "getAarType name = " + name + ", e = " + e);
            }
        }
        return null;
    }

    private static Object getValueFromResType(String resType, int resId, VivoThemeValues themeValues, Node node) {
        Object value = null;
        if (!TextUtils.isEmpty(resType)) {
            boolean isAddToMap = resId > 0 && themeValues != null;
            ConcurrentHashMap map = null;
            try {
                if (TYPE_INTEGER_ARRAY.equals(resType)) {
                    if (isAddToMap) {
                        map = themeValues.mIntegerArrays;
                    }
                    value = parseResourceArrayValue(resType, (Element) node);
                } else if (TYPE_STRING_ARRAY.equals(resType)) {
                    if (isAddToMap) {
                        map = themeValues.mStringArrays;
                    }
                    value = parseResourceArrayValue(resType, (Element) node);
                } else if (TYPE_STRING.equals(resType)) {
                    if (isAddToMap) {
                        map = themeValues.mStrings;
                    }
                    value = parseResourceNonArrayValue(resType, ((Element) node).getTextContent());
                } else {
                    if (isAddToMap) {
                        map = themeValues.mIntegers;
                    }
                    value = parseResourceNonArrayValue(resType, ((Element) node).getTextContent());
                }
            } catch (DOMException e) {
            } catch (Exception e2) {
            }
            if (isAddToMap && map != null && value != null) {
                map.put(Integer.valueOf(resId), value);
            }
        }
        return value;
    }

    public static void mergeValues(VivoThemeValues themeValues, ConcurrentHashMap<String, List<ThemeItemInfo>> systemAarHashMap, HashSet<String> packageSupportAarSet, Resources res, String pkg, VivoThemeResources themeResources) throws IllegalAccessException, IllegalArgumentException {
        if (systemAarHashMap == null || systemAarHashMap.isEmpty() || packageSupportAarSet == null || packageSupportAarSet.isEmpty()) {
            return;
        }
        List<ThemeItemInfo> tobeMerged = new ArrayList<>();
        for (Map.Entry<String, List<ThemeItemInfo>> entry : systemAarHashMap.entrySet()) {
            if (packageSupportAarSet.contains(entry.getKey())) {
                tobeMerged.addAll(entry.getValue());
            }
        }
        mergeValues(themeValues, tobeMerged, res, pkg, themeResources);
        tobeMerged.clear();
    }
}
