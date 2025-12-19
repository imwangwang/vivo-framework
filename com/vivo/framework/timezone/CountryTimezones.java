package com.vivo.framework.timezone;

import java.util.Map;
import vivo.app.timezone.AbsCountryTimezones;

/* loaded from: classes.dex */
public class CountryTimezones extends AbsCountryTimezones {
    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public void setIDCityMap(Map idCityMap) {
        this.idCityMap = idCityMap;
    }

    public String getCountryCode() {
        return this.countryCode;
    }

    public String getCountry() {
        return this.country;
    }

    public Map getIDCityMap() {
        return this.idCityMap;
    }
}
