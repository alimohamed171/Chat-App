package com.iti.jets.client.util;

import com.iti.jets.common.model.entity.User;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

public class UserSession {

    private static final ObjectProperty<User> currentUser =
            new SimpleObjectProperty<>();

    private UserSession() {}

    public static ObjectProperty<User> currentUserProperty() {
        return currentUser;
    }

    public static User getCurrentUser() {
        return currentUser.get();
    }

    public static void setCurrentUser(User user) {
        currentUser.set(user);
    }

    public static void clear() {
        currentUser.set(null);
    }
}
