package org.bisag.JKRevenue.models.enums;

public enum Locale {
    EN("en"),
    UR("ur"),
    HI("hi");

    private final String code;

    Locale(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
