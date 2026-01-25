package com.iti.jets.common.enums;

public enum Countries {
    EGYPT("Egypt"),
    USA("USA"),
    UK("UK"),
    GERMANY("Germany"),
    FRANCE("France"),
    OTHER("Other");

    private final String displayName;

    Countries(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
