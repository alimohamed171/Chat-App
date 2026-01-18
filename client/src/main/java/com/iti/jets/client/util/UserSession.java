package com.iti.jets.client.util;

import com.iti.jets.common.dto.model.UserDto;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

public class UserSession {

    private static final ObjectProperty<UserDto> currentUser =
            new SimpleObjectProperty<>();

    private UserSession() {}

    public static ObjectProperty<UserDto> currentUserProperty() {
        return currentUser;
    }

    public static UserDto getCurrentUser() {
        return currentUser.get();
    }

    public static void setCurrentUser(UserDto user) {
        currentUser.set(user);
    }

    public static void clear() {
        currentUser.set(null);
    }
}
