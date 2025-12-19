package com.vivo.framework.timezone;

import android.content.Context;
import android.content.res.Resources;
import android.icu.text.LocaleDisplayNames;
import android.icu.text.TimeZoneFormat;
import android.icu.text.TimeZoneNames;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import com.android.i18n.timezone.CountryZonesFinder;
import com.android.i18n.timezone.TimeZoneFinder;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import vivo.app.timezone.AbsCountryTimezones;
import vivo.app.timezone.AbsTZManager;
import vivo.app.timezone.ITZManager;

/* loaded from: classes.dex */
public class TZManager extends AbsTZManager {
    private static final String ALL_LANGUAGES = "all_languages";
    private static final String CITY_BELONGING_MODIFICATION = "city_belonging_modificaiton";
    private static final String CITY_EXTEND = "city_extend";
    private static final String CITY_NAME_MODIFICATION = "city_name_modification";
    private static final String COUNTRY_HIDE = "COUNTRY_HIDE";
    private static final String COUNTRY_NAME_MODIFICATION = "country_name_modification";
    private static final String HIDE_COUNTRY_NAME = "hide_country_name";
    private static final String HIDE_COUNTRY_NAME_FOR_CITY = "hide_country_name_for_city";
    private static final String HIDE_COUNTRY_NAME_FOR_TIMEZONE_ID = "hide_country_name_for_id";
    private static final String RESTORE_COUNTRY_NAME = "restore_country_name";
    private static final String TAG = "TZManager";
    private static final String TIMEZONE_ID_BELONGING_MODIFICATION = "id_belonging_modification";
    private static final String TIMEZONE_ID_MODIFICATION = "timezone_id_modification";
    private static final String TIMEZONE_ID_MODIFICATION_FOR_CITY = "id_modification_for_city";
    private CountryZonesFinder mCountryZonesFinder;
    private TimeZoneFinder mTimeZoneFinder;
    private TimeZoneFormat mTimeZoneFormat = null;
    private static ITZManager sService = null;
    private static TZManager sInstance = null;
    private static String[] nativeDataCache = null;

    private TZManager() {
        this.mTimeZoneFinder = null;
        this.mCountryZonesFinder = null;
        sService = getService();
        if (this.mTimeZoneFinder == null) {
            this.mTimeZoneFinder = TimeZoneFinder.getInstance();
        }
        if (this.mCountryZonesFinder == null) {
            this.mCountryZonesFinder = this.mTimeZoneFinder.getCountryZonesFinder();
        }
        if (nativeDataCache == null) {
            getNativeData(Resources.getSystem());
        }
    }

    public static TZManager getInstance() {
        if (sInstance == null) {
            sInstance = new TZManager();
        }
        return sInstance;
    }

    private static ITZManager getService() {
        if (sService != null) {
            return sService;
        }
        IBinder b = ServiceManager.getService("tz_moniter");
        if (b == null) {
            return null;
        }
        sService = ITZManager.Stub.asInterface(b);
        return sService;
    }

    public void plmnUpdateTimeZone(String timeZone) {
        ITZManager service = getService();
        if (service == null) {
            return;
        }
        try {
            service.plmnUpdateTimeZone(timeZone);
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in ping", e);
        }
    }

    public String locationToTimeZone(double lat, double lon) {
        ITZManager service = getService();
        if (service == null) {
            return null;
        }
        try {
            return service.locationToTimeZone(lat, lon);
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in ping", e);
            return null;
        }
    }

    public CountryTimezones getCountryTimezonesByCityID(String cityID, Context context) {
        try {
            CountryTimezones target = (CountryTimezones) getCountryTimezonesByCityIDInner(cityID, context);
            return target;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public AbsCountryTimezones getCountryTimezonesByCityIDInner(String cityID, Context context) {
        String str = cityID;
        if (str == null) {
            return null;
        }
        boolean finded = false;
        CountryTimezones target = null;
        try {
            List<CountryTimezones> countryTimezonesList = new ArrayList<>();
            Map<String, CountryTimezones> countryTimezonesMap = new HashMap<>();
            try {
                getAllTimezoneData(context, countryTimezonesMap);
                Collection<CountryTimezones> collectionCountryTimezones = countryTimezonesMap.values();
                Iterator<CountryTimezones> it = collectionCountryTimezones.iterator();
                while (it.hasNext()) {
                    countryTimezonesList.add(it.next());
                }
                for (CountryTimezones countryTimezones : countryTimezonesList) {
                    Map<String, List<City>> idCityMap = countryTimezones.getIDCityMap();
                    for (Map.Entry<String, List<City>> entry : idCityMap.entrySet()) {
                        List<City> cityList = entry.getValue();
                        Iterator<City> it2 = cityList.iterator();
                        while (true) {
                            if (!it2.hasNext()) {
                                break;
                            }
                            City city = it2.next();
                            if (city.getCityID().equals(str)) {
                                List<City> theCity = new ArrayList<>();
                                theCity.add(city);
                                CountryTimezones target2 = createCountryTimezonesWithoutCountryName(countryTimezones.getCountryCode(), entry.getKey(), theCity);
                                target2.setCountry(countryTimezones.getCountry());
                                target = target2;
                                finded = true;
                                break;
                            }
                            str = cityID;
                        }
                        if (finded) {
                            break;
                        }
                        str = cityID;
                    }
                    if (finded) {
                        break;
                    }
                    str = cityID;
                }
                return target;
            } catch (Exception e) {
                e = e;
                e.printStackTrace();
                return null;
            }
        } catch (Exception e2) {
            e = e2;
        }
    }

    private void getAllTimezoneData(Context context, Map<String, CountryTimezones> countryTimezonesMap) {
        try {
            ITZManager service = getService();
            if (service == null) {
                return;
            }
            this.mTimeZoneFormat = TimeZoneFormat.getInstance(Locale.getDefault());
            TimeZoneNames timeZoneNames = this.mTimeZoneFormat.getTimeZoneNames();
            LocaleDisplayNames localeDisplayNames = LocaleDisplayNames.getInstance(Locale.getDefault());
            getNativeDataTranslation(nativeDataCache, timeZoneNames, localeDisplayNames, countryTimezonesMap);
            processCityExtend(countryTimezonesMap, context.getResources());
            processCountryNameModification(countryTimezonesMap, context.getResources());
            processCityNameModification(countryTimezonesMap, context.getResources());
            processTimezoneIDModification(countryTimezonesMap, context.getResources());
            processIDModificationForCity(countryTimezonesMap, context.getResources());
            processIDBelongingModification(countryTimezonesMap, context.getResources());
            processCityBelongingModification(countryTimezonesMap, context.getResources());
            processHideCountryName(countryTimezonesMap, context.getResources());
            processHideCountryNameForID(countryTimezonesMap, context.getResources());
            processHideCountryNameForCity(countryTimezonesMap, context.getResources());
            processTWCountryName(countryTimezonesMap);
            List<String> onlinePushData = service.getOnlineConfigurationData();
            if (onlinePushData != null && onlinePushData.size() > 0) {
                processOnlinePushData(countryTimezonesMap, onlinePushData);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<AbsCountryTimezones> getCombinedTimezoneList(Context context) {
        try {
            Map<String, CountryTimezones> countryTimezonesMap = new HashMap<>();
            getAllTimezoneData(context, countryTimezonesMap);
            return getReturnAbsObject(countryTimezonesMap);
        } catch (Exception e) {
            VLog.e(TAG, "get vivo timezone list dead", e);
            e.printStackTrace();
            return null;
        }
    }

    private List<AbsCountryTimezones> getReturnAbsObject(Map<String, CountryTimezones> countryTimezonesMap) {
        List<CountryTimezones> countryTimezonesList = new ArrayList<>();
        Collection<CountryTimezones> collectionCountryTimezones = countryTimezonesMap.values();
        Iterator<CountryTimezones> it = collectionCountryTimezones.iterator();
        while (it.hasNext()) {
            countryTimezonesList.add(it.next());
        }
        return new ArrayList(countryTimezonesList);
    }

    private void getNativeData(Resources res) {
        try {
            nativeDataCache = res.getStringArray(50725041);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void getNativeDataTranslation(String[] nativeDataCache2, TimeZoneNames timeZoneNames, LocaleDisplayNames localeDisplayNames, Map<String, CountryTimezones> countryTimezonesMap) {
        if (nativeDataCache2 != null) {
            try {
                if (nativeDataCache2.length > 0) {
                    int length = nativeDataCache2.length;
                    int i = 0;
                    int i2 = 0;
                    while (i2 < length) {
                        String item = nativeDataCache2[i2];
                        String[] elements = item.split(",");
                        String countryCode = elements[i];
                        String[] cityUnion = elements[1].split("\\+");
                        String country = localeDisplayNames.regionDisplayName(countryCode);
                        int length2 = cityUnion.length;
                        int i3 = i;
                        while (i3 < length2) {
                            String cityData = cityUnion[i3];
                            String[] ids = cityData.split("\\*");
                            String cityID = ids[i];
                            String timezoneID = ids[1];
                            try {
                                String cityName = timeZoneNames.getExemplarLocationName(timezoneID);
                                int i4 = i3;
                                int i5 = length2;
                                processNativeData(countryCode, country, timezoneID, cityID, cityName, countryTimezonesMap);
                                i3 = i4 + 1;
                                length2 = i5;
                                i = 0;
                            } catch (Exception e) {
                                e = e;
                                e.printStackTrace();
                                return;
                            }
                        }
                        i2++;
                        i = 0;
                    }
                }
            } catch (Exception e2) {
                e = e2;
            }
        }
    }

    private void processNativeData(String countryCode, String country, String timezoneID, String cityID, String cityName, Map<String, CountryTimezones> countryTimezonesMap) {
        try {
            CountryTimezones targetCountryTimezones = countryTimezonesMap.get(countryCode);
            if (targetCountryTimezones == null) {
                CountryTimezones countryTimezones = new CountryTimezones();
                countryTimezones.setCountryCode(countryCode);
                countryTimezones.setCountry(country);
                List<City> cityList = createCityListWithSingleCity(cityID, cityName);
                Map<String, List<City>> idCityMap = new HashMap<>();
                idCityMap.put(timezoneID, cityList);
                countryTimezones.setIDCityMap(idCityMap);
                countryTimezonesMap.put(countryCode, countryTimezones);
            } else {
                Map<String, List<City>> targetIDCityMap = targetCountryTimezones.getIDCityMap();
                List<City> cityList2 = createCityListWithSingleCity(cityID, cityName);
                targetIDCityMap.put(timezoneID, cityList2);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private List<City> createCityListWithSingleCity(String cityID, String cityName) {
        if (cityID == null || cityName == null) {
            return null;
        }
        try {
            City city = new City();
            city.setCityID(cityID);
            city.setCity(cityName);
            List<City> cityList = new ArrayList<>();
            cityList.add(city);
            return cityList;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void processCityExtend(Map<String, CountryTimezones> countryTimezonesMap, Resources res) throws Resources.NotFoundException {
        try {
            String[] cityExtendItems = res.getStringArray(50724933);
            processCityExtend(countryTimezonesMap, cityExtendItems);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void processCityExtend(Map<String, CountryTimezones> countryTimezonesMap, String[] cityExtendItems) {
        Map<String, List<City>> targetIDCityMap;
        if (cityExtendItems != null) {
            try {
                if (cityExtendItems.length > 0) {
                    for (String item : cityExtendItems) {
                        String[] elements = item.split(",");
                        String targetCountryCode = elements[0];
                        String targetTimezoneID = elements[1];
                        String cityID = elements[2];
                        String cityName = elements[3];
                        CountryTimezones targetCountryTimezones = countryTimezonesMap.get(targetCountryCode);
                        if (targetCountryTimezones != null && (targetIDCityMap = targetCountryTimezones.getIDCityMap()) != null) {
                            City newCity = new City();
                            newCity.setCityID(cityID);
                            newCity.setCity(cityName);
                            if (targetIDCityMap.containsKey(targetTimezoneID)) {
                                List<City> targetCityList = targetIDCityMap.get(targetTimezoneID);
                                targetCityList.add(newCity);
                            } else {
                                List<City> newCityList = new ArrayList<>();
                                newCityList.add(newCity);
                                targetIDCityMap.put(targetTimezoneID, newCityList);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void processCountryNameModification(Map<String, CountryTimezones> countryTimezonesMap, Resources res) throws Resources.NotFoundException {
        try {
            String[] countryNameModificationItems = res.getStringArray(50724947);
            processCountryNameModification(countryTimezonesMap, countryNameModificationItems);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void processCountryNameModification(Map<String, CountryTimezones> countryTimezonesMap, String[] countryNameModificationItems) {
        if (countryNameModificationItems != null) {
            try {
                if (countryNameModificationItems.length > 0) {
                    for (String item : countryNameModificationItems) {
                        String[] elements = item.split(",");
                        String targetCountryCode = elements[0];
                        String newCountryName = elements[1];
                        CountryTimezones targetCountryTimezones = countryTimezonesMap.get(targetCountryCode);
                        if (targetCountryTimezones != null) {
                            targetCountryTimezones.setCountry(newCountryName);
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void processCityNameModification(Map<String, CountryTimezones> countryTimezonesMap, Resources res) throws Resources.NotFoundException {
        try {
            String[] cityNameModicicationItems = res.getStringArray(50724934);
            processCityNameModification(countryTimezonesMap, cityNameModicicationItems);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void processCityNameModification(Map<String, CountryTimezones> countryTimezonesMap, String[] cityNameModicicationItems) {
        Map<String, List<City>> targetIDCityMap;
        List<City> targetCityList;
        if (cityNameModicicationItems != null) {
            try {
                if (cityNameModicicationItems.length > 0) {
                    int length = cityNameModicicationItems.length;
                    char c = 0;
                    int i = 0;
                    while (i < length) {
                        String item = cityNameModicicationItems[i];
                        String[] elements = item.split(",");
                        String targetCountryCode = elements[c];
                        String targetTimezoneID = elements[1];
                        String targetCityID = elements[2];
                        String newCityName = elements[3];
                        try {
                            CountryTimezones targetCountryTimezones = countryTimezonesMap.get(targetCountryCode);
                            if (targetCountryTimezones != null && (targetIDCityMap = targetCountryTimezones.getIDCityMap()) != null && (targetCityList = targetIDCityMap.get(targetTimezoneID)) != null && targetCityList.size() > 0) {
                                Iterator<City> it = targetCityList.iterator();
                                while (true) {
                                    if (it.hasNext()) {
                                        City city = it.next();
                                        if (targetCityID.equals(city.getCityID())) {
                                            city.setCity(newCityName);
                                            break;
                                        }
                                    }
                                }
                            }
                            i++;
                            c = 0;
                        } catch (Exception e) {
                            e = e;
                            e.printStackTrace();
                            return;
                        }
                    }
                }
            } catch (Exception e2) {
                e = e2;
            }
        }
    }

    private void processTimezoneIDModification(Map<String, CountryTimezones> countryTimezonesMap, Resources res) throws Resources.NotFoundException {
        try {
            String[] timezoneIDModificationItems = res.getStringArray(50726680);
            processTimezoneIDModification(countryTimezonesMap, timezoneIDModificationItems);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void processTimezoneIDModification(Map<String, CountryTimezones> countryTimezonesMap, String[] timezoneIDModificationItems) {
        if (timezoneIDModificationItems != null) {
            try {
                if (timezoneIDModificationItems.length > 0) {
                    int length = timezoneIDModificationItems.length;
                    char c = 0;
                    int i = 0;
                    while (i < length) {
                        String item = timezoneIDModificationItems[i];
                        String[] elements = item.split(",");
                        String originalCountryCode = elements[c];
                        String originalTimezoneID = elements[1];
                        String targetCountryCode = elements[2];
                        String targetTimezoneID = elements[3];
                        CountryTimezones originalCountryTimezones = countryTimezonesMap.get(originalCountryCode);
                        CountryTimezones targetCountryTimezones = countryTimezonesMap.get(targetCountryCode);
                        if (originalCountryTimezones != null && targetCountryTimezones != null) {
                            Map<String, List<City>> originalIDCityMap = originalCountryTimezones.getIDCityMap();
                            Map<String, List<City>> targetIDCityMap = targetCountryTimezones.getIDCityMap();
                            if (originalIDCityMap != null && targetIDCityMap != null) {
                                List<City> transferedCityList = originalIDCityMap.get(originalTimezoneID);
                                List<City> targetCityList = targetIDCityMap.get(targetTimezoneID);
                                targetCityList.addAll(transferedCityList);
                                originalIDCityMap.remove(originalTimezoneID);
                            }
                        }
                        i++;
                        c = 0;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void processIDModificationForCity(Map<String, CountryTimezones> countryTimezonesMap, Resources res) throws Resources.NotFoundException {
        try {
            String[] idModificationForCityItems = res.getStringArray(50725029);
            processIDModificationForCity(countryTimezonesMap, idModificationForCityItems);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void processIDModificationForCity(Map<String, CountryTimezones> countryTimezonesMap, String[] idModificationForCityItems) {
        int i;
        Map<String, CountryTimezones> map = countryTimezonesMap;
        if (idModificationForCityItems != null) {
            try {
                if (idModificationForCityItems.length > 0) {
                    int length = idModificationForCityItems.length;
                    char c = 0;
                    int i2 = 0;
                    while (i2 < length) {
                        String item = idModificationForCityItems[i2];
                        String[] elements = item.split(",");
                        String originalCountryCode = elements[c];
                        String originalTimezoneID = elements[1];
                        String targetCityID = elements[2];
                        String targetCountryCode = elements[3];
                        String targetTimezoneID = elements[4];
                        CountryTimezones originalCountryTimezones = map.get(originalCountryCode);
                        CountryTimezones targetCountryTimezones = map.get(targetCountryCode);
                        if (originalCountryTimezones == null || targetCountryTimezones == null) {
                            i = length;
                        } else {
                            Map<String, List<City>> originalIDCityMap = originalCountryTimezones.getIDCityMap();
                            Map<String, List<City>> targetIDCityMap = targetCountryTimezones.getIDCityMap();
                            if (originalIDCityMap == null || targetIDCityMap == null) {
                                i = length;
                            } else {
                                List<City> originalCityList = originalIDCityMap.get(originalTimezoneID);
                                List<City> targetCityList = targetIDCityMap.get(targetTimezoneID);
                                if (originalCityList == null || originalCityList.size() <= 0) {
                                    i = length;
                                } else {
                                    Iterator<City> it = originalCityList.iterator();
                                    while (true) {
                                        if (!it.hasNext()) {
                                            i = length;
                                            break;
                                        }
                                        City city = it.next();
                                        i = length;
                                        if (targetCityID.equals(city.getCityID())) {
                                            targetCityList.add(city);
                                            originalCityList.remove(city);
                                            break;
                                        }
                                        length = i;
                                    }
                                }
                            }
                        }
                        i2++;
                        map = countryTimezonesMap;
                        length = i;
                        c = 0;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void processIDBelongingModification(Map<String, CountryTimezones> countryTimezonesMap, Resources res) throws Resources.NotFoundException {
        try {
            String[] idBelongingModificationItems = res.getStringArray(50725028);
            processIDBelongingModification(countryTimezonesMap, idBelongingModificationItems);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void processIDBelongingModification(Map<String, CountryTimezones> countryTimezonesMap, String[] idBelongingModificationItems) {
        if (idBelongingModificationItems != null) {
            try {
                if (idBelongingModificationItems.length > 0) {
                    for (String item : idBelongingModificationItems) {
                        String[] elements = item.split(",");
                        String originalCountryCode = elements[0];
                        String targetTimezoneID = elements[1];
                        String targetCountryCode = elements[2];
                        CountryTimezones originalCountryTimezones = countryTimezonesMap.get(originalCountryCode);
                        CountryTimezones targetCountryTimezones = countryTimezonesMap.get(targetCountryCode);
                        if (originalCountryTimezones != null && targetCountryTimezones != null) {
                            Map<String, List<City>> originalIDCityMap = originalCountryTimezones.getIDCityMap();
                            Map<String, List<City>> targetIDCityMap = targetCountryTimezones.getIDCityMap();
                            if (originalIDCityMap != null && targetIDCityMap != null) {
                                List<City> transferedCityList = originalIDCityMap.get(targetTimezoneID);
                                if (targetIDCityMap.containsKey(targetTimezoneID)) {
                                    List<City> targetCityList = targetIDCityMap.get(targetTimezoneID);
                                    targetCityList.addAll(transferedCityList);
                                } else {
                                    targetIDCityMap.put(targetTimezoneID, transferedCityList);
                                }
                                originalIDCityMap.remove(targetTimezoneID);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void processCityBelongingModification(Map<String, CountryTimezones> countryTimezonesMap, Resources res) throws Resources.NotFoundException {
        try {
            String[] cityBelongingModificationItems = res.getStringArray(50724932);
            processCityBelongingModification(countryTimezonesMap, cityBelongingModificationItems);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void processCityBelongingModification(Map<String, CountryTimezones> countryTimezonesMap, String[] cityBelongingModificationItems) {
        int i;
        City city;
        if (cityBelongingModificationItems != null) {
            try {
                if (cityBelongingModificationItems.length > 0) {
                    int length = cityBelongingModificationItems.length;
                    char c = 0;
                    int i2 = 0;
                    while (i2 < length) {
                        String item = cityBelongingModificationItems[i2];
                        String[] elements = item.split(",");
                        String originalCountryCode = elements[c];
                        String targetTimezoneID = elements[1];
                        String targetCityID = elements[2];
                        String targetCountryCode = elements[3];
                        CountryTimezones originalCountryTimezones = countryTimezonesMap.get(originalCountryCode);
                        CountryTimezones targetCountryTimezones = countryTimezonesMap.get(targetCountryCode);
                        if (originalCountryTimezones == null || targetCountryTimezones == null) {
                            i = length;
                        } else {
                            Map<String, List<City>> originalIDCityMap = originalCountryTimezones.getIDCityMap();
                            Map<String, List<City>> targetIDCityMap = targetCountryTimezones.getIDCityMap();
                            if (originalIDCityMap == null || targetIDCityMap == null) {
                                i = length;
                            } else {
                                List<City> originalCityList = originalIDCityMap.get(targetTimezoneID);
                                if (originalCityList == null || originalCityList.size() <= 0) {
                                    i = length;
                                } else {
                                    Iterator<City> it = originalCityList.iterator();
                                    while (true) {
                                        if (!it.hasNext()) {
                                            i = length;
                                            break;
                                        }
                                        City city2 = it.next();
                                        if (targetCityID.equals(city2.getCityID())) {
                                            if (targetIDCityMap.containsKey(targetTimezoneID)) {
                                                List<City> targetCityList = targetIDCityMap.get(targetTimezoneID);
                                                i = length;
                                                city = city2;
                                                targetCityList.add(city);
                                            } else {
                                                i = length;
                                                city = city2;
                                                List<City> newCityList = new ArrayList<>();
                                                newCityList.add(city);
                                                targetIDCityMap.put(targetTimezoneID, newCityList);
                                            }
                                            originalCityList.remove(city);
                                        } else {
                                            length = length;
                                        }
                                    }
                                }
                            }
                        }
                        i2++;
                        length = i;
                        c = 0;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void processHideCountryName(Map<String, CountryTimezones> countryTimezonesMap, Resources res) throws Resources.NotFoundException {
        try {
            String[] hideCountryNameItems = res.getStringArray(50725013);
            processHideCountryName(countryTimezonesMap, hideCountryNameItems);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void processHideCountryName(Map<String, CountryTimezones> countryTimezonesMap, String[] hideCountryNameItems) {
        if (hideCountryNameItems != null) {
            try {
                if (hideCountryNameItems.length > 0) {
                    for (String targetCountryCode : hideCountryNameItems) {
                        CountryTimezones targetCountryTimezones = countryTimezonesMap.get(targetCountryCode);
                        if (targetCountryTimezones != null) {
                            targetCountryTimezones.setCountry("");
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void processHideCountryNameForID(Map<String, CountryTimezones> countryTimezonesMap, Resources res) throws Resources.NotFoundException {
        try {
            String[] hideCountryNameForIDItems = res.getStringArray(50725015);
            processHideCountryNameForID(countryTimezonesMap, hideCountryNameForIDItems);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void processHideCountryNameForID(Map<String, CountryTimezones> countryTimezonesMap, String[] hideCountryNameForIDItems) {
        Map<String, List<City>> targetIDCityMap;
        List<City> cityList;
        if (hideCountryNameForIDItems != null) {
            try {
                if (hideCountryNameForIDItems.length > 0) {
                    for (String item : hideCountryNameForIDItems) {
                        String[] elements = item.split(",");
                        String targetCountryCode = elements[0];
                        String targetTimezoneID = elements[1];
                        CountryTimezones targetCountryTimezones = countryTimezonesMap.get(targetCountryCode);
                        if (targetCountryTimezones != null && (targetIDCityMap = targetCountryTimezones.getIDCityMap()) != null && (cityList = targetIDCityMap.get(targetTimezoneID)) != null && cityList.size() > 0) {
                            CountryTimezones newCountryTimezones = createCountryTimezonesWithoutCountryName(COUNTRY_HIDE, targetTimezoneID, cityList);
                            countryTimezonesMap.put(getTempMapKey(), newCountryTimezones);
                            targetIDCityMap.remove(targetTimezoneID);
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private CountryTimezones createCountryTimezonesWithoutCountryName(String countryCode, String timezoneID, List<City> cities) {
        CountryTimezones countryTimezones = new CountryTimezones();
        countryTimezones.setCountryCode(countryCode);
        Map<String, List<City>> idCityMap = new HashMap<>();
        idCityMap.put(timezoneID, cities);
        countryTimezones.setIDCityMap(idCityMap);
        countryTimezones.setCountry("");
        return countryTimezones;
    }

    private String getTempMapKey() {
        return UUID.randomUUID().toString().replace("-", "").toLowerCase();
    }

    private void processHideCountryNameForCity(Map<String, CountryTimezones> countryTimezonesMap, Resources res) throws Resources.NotFoundException {
        try {
            String[] hideCountryNameForCityItems = res.getStringArray(50725014);
            processHideCountryNameForCity(countryTimezonesMap, hideCountryNameForCityItems);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:19:0x0052, code lost:
    
        r13 = new java.util.ArrayList<>();
        r13.add(r14);
     */
    /* JADX WARN: Code restructure failed: missing block: B:21:0x005e, code lost:
    
        r15 = createCountryTimezonesWithoutCountryName(com.vivo.framework.timezone.TZManager.COUNTRY_HIDE, r8, r13);
        r16 = r0;
        r18.put(getTempMapKey(), r15);
        r12.remove(r14);
     */
    /* JADX WARN: Code restructure failed: missing block: B:23:0x006f, code lost:
    
        r0 = e;
     */
    /* JADX WARN: Code restructure failed: missing block: B:33:0x0091, code lost:
    
        r0.printStackTrace();
     */
    /* JADX WARN: Code restructure failed: missing block: B:36:0x0098, code lost:
    
        return;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void processHideCountryNameForCity(java.util.Map<java.lang.String, com.vivo.framework.timezone.CountryTimezones> r18, java.lang.String[] r19) {
        /*
            r17 = this;
            r1 = r18
            r2 = r19
            if (r2 == 0) goto L95
            int r0 = r2.length     // Catch: java.lang.Exception -> L8e
            if (r0 <= 0) goto L95
            int r0 = r2.length     // Catch: java.lang.Exception -> L8e
            r3 = 0
            r4 = r3
        Lc:
            if (r4 >= r0) goto L8b
            r5 = r2[r4]     // Catch: java.lang.Exception -> L8e
            java.lang.String r6 = ","
            java.lang.String[] r6 = r5.split(r6)     // Catch: java.lang.Exception -> L8e
            r7 = r6[r3]     // Catch: java.lang.Exception -> L8e
            r8 = 1
            r8 = r6[r8]     // Catch: java.lang.Exception -> L8e
            r9 = 2
            r9 = r6[r9]     // Catch: java.lang.Exception -> L8e
            java.lang.Object r10 = r1.get(r7)     // Catch: java.lang.Exception -> L8e
            com.vivo.framework.timezone.CountryTimezones r10 = (com.vivo.framework.timezone.CountryTimezones) r10     // Catch: java.lang.Exception -> L8e
            if (r10 == 0) goto L81
            java.util.Map r11 = r10.getIDCityMap()     // Catch: java.lang.Exception -> L8e
            java.lang.Object r12 = r11.get(r8)     // Catch: java.lang.Exception -> L8e
            java.util.List r12 = (java.util.List) r12     // Catch: java.lang.Exception -> L8e
            if (r12 == 0) goto L7c
            int r13 = r12.size()     // Catch: java.lang.Exception -> L8e
            if (r13 <= 0) goto L7c
            java.util.Iterator r13 = r12.iterator()     // Catch: java.lang.Exception -> L8e
        L3c:
            boolean r14 = r13.hasNext()     // Catch: java.lang.Exception -> L8e
            if (r14 == 0) goto L77
            java.lang.Object r14 = r13.next()     // Catch: java.lang.Exception -> L8e
            com.vivo.framework.timezone.City r14 = (com.vivo.framework.timezone.City) r14     // Catch: java.lang.Exception -> L8e
            java.lang.String r15 = r14.getCityID()     // Catch: java.lang.Exception -> L8e
            boolean r15 = r9.equals(r15)     // Catch: java.lang.Exception -> L8e
            if (r15 == 0) goto L71
            java.util.ArrayList r13 = new java.util.ArrayList     // Catch: java.lang.Exception -> L8e
            r13.<init>()     // Catch: java.lang.Exception -> L8e
            r13.add(r14)     // Catch: java.lang.Exception -> L8e
            java.lang.String r15 = "COUNTRY_HIDE"
            r3 = r17
            com.vivo.framework.timezone.CountryTimezones r15 = r3.createCountryTimezonesWithoutCountryName(r15, r8, r13)     // Catch: java.lang.Exception -> L6f
            r16 = r0
            java.lang.String r0 = r17.getTempMapKey()     // Catch: java.lang.Exception -> L6f
            r1.put(r0, r15)     // Catch: java.lang.Exception -> L6f
            r12.remove(r14)     // Catch: java.lang.Exception -> L6f
            goto L85
        L6f:
            r0 = move-exception
            goto L91
        L71:
            r3 = r17
            r16 = r0
            r3 = 0
            goto L3c
        L77:
            r3 = r17
            r16 = r0
            goto L85
        L7c:
            r3 = r17
            r16 = r0
            goto L85
        L81:
            r3 = r17
            r16 = r0
        L85:
            int r4 = r4 + 1
            r0 = r16
            r3 = 0
            goto Lc
        L8b:
            r3 = r17
            goto L97
        L8e:
            r0 = move-exception
            r3 = r17
        L91:
            r0.printStackTrace()
            goto L98
        L95:
            r3 = r17
        L97:
        L98:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.framework.timezone.TZManager.processHideCountryNameForCity(java.util.Map, java.lang.String[]):void");
    }

    private void processTWCountryName(Map<String, CountryTimezones> countryTimezonesMap) {
        Map<String, List<City>> chinaIDCityMap;
        String sellRegion1 = SystemProperties.get("ro.product.country.region", "UNKNOWN");
        String sellResion2 = SystemProperties.get("ro.product.customize.bbk", "UNKNOWN");
        if ("TW".equals(sellRegion1) || "TW".equals(sellResion2)) {
            CountryTimezones chinaCountryTimezones = countryTimezonesMap.get("CN");
            CountryTimezones taiwanCountryTimezones = countryTimezonesMap.get("TW");
            if (chinaCountryTimezones != null && taiwanCountryTimezones != null && (chinaIDCityMap = chinaCountryTimezones.getIDCityMap()) != null) {
                List<City> taipei = chinaIDCityMap.get("Asia/Taipei");
                Map<String, List<City>> taiwanIDCityMap = taiwanCountryTimezones.getIDCityMap();
                taiwanIDCityMap.put("Asia/Taipei", taipei);
                taiwanCountryTimezones.setCountry("");
                chinaIDCityMap.remove("Asia/Taipei");
            }
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:44:0x00b5  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void processOnlinePushData(java.util.Map<java.lang.String, com.vivo.framework.timezone.CountryTimezones> r11, java.util.List<java.lang.String> r12) {
        /*
            Method dump skipped, instructions count: 306
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.framework.timezone.TZManager.processOnlinePushData(java.util.Map, java.util.List):void");
    }

    private boolean isValidLanguageEnvironment(String targetLocale) {
        if (ALL_LANGUAGES.equals(targetLocale) || Locale.getDefault().toString().equals(targetLocale)) {
            return true;
        }
        return false;
    }

    private void processRestoreCountryName(Map<String, CountryTimezones> countryTimezonesMap, String[] restoreCountryNameItems) {
        if (restoreCountryNameItems != null) {
            try {
                if (restoreCountryNameItems.length > 0) {
                    for (String item : restoreCountryNameItems) {
                        String[] elements = item.split(",");
                        if (elements.length == 2) {
                            restoreCountryForID(countryTimezonesMap, elements);
                        } else if (elements.length == 3) {
                            restoreCountryForCity(countryTimezonesMap, elements);
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void restoreCountryForID(Map<String, CountryTimezones> countryTimezonesMap, String[] elements) {
        Map<String, List<City>> idCityMap;
        try {
            String timezoneID = elements[0];
            String targetCountryCode = elements[1];
            List<String> removedKey = new ArrayList<>();
            for (Map.Entry<String, CountryTimezones> entry : countryTimezonesMap.entrySet()) {
                String mapKey = entry.getKey();
                CountryTimezones countryTimezones = entry.getValue();
                if (COUNTRY_HIDE.equals(countryTimezones.getCountryCode()) && (idCityMap = countryTimezones.getIDCityMap()) != null && idCityMap.containsKey(timezoneID)) {
                    CountryTimezones targetCountryTimezones = countryTimezonesMap.get(targetCountryCode);
                    Map<String, List<City>> targetIDCityMap = targetCountryTimezones.getIDCityMap();
                    if (targetIDCityMap != null && targetIDCityMap.containsKey(timezoneID)) {
                        List<City> cityList = idCityMap.get(timezoneID);
                        List<City> targetCityList = targetIDCityMap.get(timezoneID);
                        targetCityList.addAll(cityList);
                    } else if (targetIDCityMap != null && !targetIDCityMap.containsKey(timezoneID)) {
                        targetIDCityMap.put(timezoneID, idCityMap.get(timezoneID));
                    }
                    removedKey.add(mapKey);
                }
            }
            for (String key : removedKey) {
                countryTimezonesMap.remove(key);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void restoreCountryForCity(Map<String, CountryTimezones> countryTimezonesMap, String[] elements) {
        Map<String, List<City>> idCityMap;
        List<City> cityList;
        try {
            String timezoneID = elements[0];
            String cityID = elements[1];
            String targetCountryCode = elements[2];
            for (Map.Entry<String, CountryTimezones> entry : countryTimezonesMap.entrySet()) {
                String mapKey = entry.getKey();
                CountryTimezones countryTimezones = entry.getValue();
                boolean findCity = false;
                if (COUNTRY_HIDE.equals(countryTimezones.getCountryCode()) && (idCityMap = countryTimezones.getIDCityMap()) != null && idCityMap.containsKey(timezoneID) && (cityList = idCityMap.get(timezoneID)) != null && cityList.size() > 0) {
                    Iterator<City> it = cityList.iterator();
                    while (true) {
                        if (!it.hasNext()) {
                            break;
                        }
                        City city = it.next();
                        if (cityID.equals(city.getCityID())) {
                            CountryTimezones targetCountryTimezones = countryTimezonesMap.get(targetCountryCode);
                            Map<String, List<City>> targetIDCityMap = targetCountryTimezones.getIDCityMap();
                            List<City> targetCityList = targetIDCityMap.get(timezoneID);
                            targetCityList.add(city);
                            countryTimezonesMap.remove(mapKey);
                            findCity = true;
                            break;
                        }
                    }
                }
                if (findCity) {
                    return;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
