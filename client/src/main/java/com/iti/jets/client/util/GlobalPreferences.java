package com.iti.jets.client.util;


import java.util.prefs.Preferences;

public class GlobalPreferences {

    private static final Preferences PREFS = Preferences.userRoot().node("myApp");
    private static String session = null;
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

    public static String getSession() {
        if(session == null)
            session = PREFS.get("session", "");
        return session;
    }

    public static void clearSession() {
        PREFS.remove("session");
        try {
            PREFS.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

