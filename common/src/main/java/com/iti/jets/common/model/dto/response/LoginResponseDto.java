package com.iti.jets.common.model.dto.response;

import com.iti.jets.common.model.dto.contacts.FriendDto;
//import com.iti.jets.common.model.entity.ChatRoom;
import com.iti.jets.common.model.entity.User;

import java.io.Serializable;
import java.util.List;

public class LoginResponseDto implements Serializable {
    private User user;
    private List<FriendDto> friends;

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<FriendDto> getFriends() {
        return friends;
    }

    public void setFriends(List<FriendDto> friends) {
        this.friends = friends;
    }

    public LoginResponseDto(User user, List<FriendDto> friends) {
        this.user = user;
        this.friends = friends;
    }
//private List<ChatRoomDto> chatRooms
}
