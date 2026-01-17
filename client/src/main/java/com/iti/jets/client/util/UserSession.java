package com.iti.jets.client.util;

import com.iti.jets.common.model.dto.contacts.FriendDto;
import com.iti.jets.common.model.entity.User;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

public class UserSession {

    private static final ObjectProperty<User> currentUser =
            new SimpleObjectProperty<>();

    private static final ObservableList<FriendDto> friends = FXCollections.observableArrayList();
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

    /**
     * Returns the ObservableList. Bind your ListView items to this method.
     */
    public static ObservableList<FriendDto> getFriends() {
        return friends;
    }

    /**
     * Clears the old list and adds the new ones.
     * Use this when logging in or refreshing the contact list.
     */

    public static void setFriends(List<FriendDto> newFriends) {
        friends.clear();
        if (newFriends != null) {
            friends.addAll(newFriends);
        }
    }

    /**
     * Helper to clean up everything on Logout
     */
    public static void clear() {
        currentUser.set(null);
        friends.clear();
    }
}
