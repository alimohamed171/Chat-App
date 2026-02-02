package com.iti.jets.client.util.helper;

import com.iti.jets.common.dto.model.UserDTO;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

public class SessionManager {

    private static final ObjectProperty<UserDTO> currentUser =
            new SimpleObjectProperty<>();

    private SessionManager() {}

    public static ObjectProperty<UserDTO> currentUserProperty() {
        return currentUser;
    }

    public static UserDTO getCurrentUser() {
        return currentUser.get();
    }

    public static void setCurrentUser(UserDTO user) {
        currentUser.set(user);
    }

    public static void clear() {
        currentUser.set(null);
    }
}
