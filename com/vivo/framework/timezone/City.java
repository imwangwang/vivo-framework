package com.vivo.framework.timezone;

import vivo.app.timezone.AbsCity;

/* loaded from: classes.dex */
public class City extends AbsCity {
    public void setCityID(String cityID) {
        this.cityID = cityID;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCityID() {
        return this.cityID;
    }

    public String getCity() {
        return this.city;
    }
}
