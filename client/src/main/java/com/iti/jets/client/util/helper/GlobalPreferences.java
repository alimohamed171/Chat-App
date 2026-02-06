package com.iti.jets.client.util.helper;


import java.util.prefs.Preferences;

public class GlobalPreferences {

    private static final Preferences PREFS = Preferences.userRoot().node("myApp");
    private static String session = null;
    private static String name = null;
    private GlobalPreferences() {
    }

    public static void saveSession(String sessionId) {
        if(sessionId != null && !sessionId.isEmpty()) {
            PREFS.put("session", sessionId);
            try {
                PREFS.flush(); // make sure it is saved immediately
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    public static void saveName(String name) {
        if(name != null && !name.isEmpty()) {

            PREFS.put("name", name);
            try {
                PREFS.flush(); // make sure it is saved immediately
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static String getSession() {
        if(session == null)
            session = PREFS.get("session", "");
        return session;
    }

    public static String getName() {
        if(name == null)
            name = PREFS.get("name", "");
        return name;
    }

    public static void clearSession() {
        PREFS.remove("session");
        session = null;
        try {
            PREFS.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void clearName() {
        PREFS.remove("name");
        name = null;
        try {
            PREFS.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

