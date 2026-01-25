package com.iti.jets.client.util.ui;

public class Helper {
    public static String capitalize(String s) {
        if (s == null || s.isBlank()) return "";
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }
}
