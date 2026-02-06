package com.iti.jets.common.enums;

public enum Countries {
    ALGERIA("Algeria"),
    ARGENTINA("Argentina"),
    AUSTRALIA("Australia"),
    AUSTRIA("Austria"),
    BANGLADESH("Bangladesh"),
    BELGIUM("Belgium"),
    BRAZIL("Brazil"),
    CANADA("Canada"),
    CHINA("China"),
    CZECH_REPUBLIC("Czech Republic"),
    DENMARK("Denmark"),
    EGYPT("Egypt"),
    FINLAND("Finland"),
    FRANCE("France"),
    GERMANY("Germany"),
    GHANA("Ghana"),
    GREECE("Greece"),
    HUNGARY("Hungary"),
    INDIA("India"),
    INDONESIA("Indonesia"),
    IRELAND("Ireland"),
    ITALY("Italy"),
    JAPAN("Japan"),
    KENYA("Kenya"),
    MALAYSIA("Malaysia"),
    MEXICO("Mexico"),
    MOROCCO("Morocco"),
    NETHERLANDS("Netherlands"),
    NEW_ZEALAND("New Zealand"),
    NIGERIA("Nigeria"),
    NORWAY("Norway"),
    PAKISTAN("Pakistan"),
    PHILIPPINES("Philippines"),
    POLAND("Poland"),
    PORTUGAL("Portugal"),
    ROMANIA("Romania"),
    RUSSIA("Russia"),
    SAUDI_ARABIA("Saudi Arabia"),
    SINGAPORE("Singapore"),
    SOUTH_AFRICA("South Africa"),
    SOUTH_KOREA("South Korea"),
    SPAIN("Spain"),
    SWEDEN("Sweden"),
    SWITZERLAND("Switzerland"),
    THAILAND("Thailand"),
    TUNISIA("Tunisia"),
    TURKEY("Turkey"),
    UAE("United Arab Emirates"),
    UK("United Kingdom"),
    UKRAINE("Ukraine"),
    USA("United States"),
    VIETNAM("Vietnam"),
    OTHER("Other");

    private final String displayName;

    Countries(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
