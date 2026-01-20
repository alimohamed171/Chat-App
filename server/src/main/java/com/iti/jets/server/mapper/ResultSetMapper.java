package com.iti.jets.server.mapper;

import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.enums.InvitationStatus;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.server.entity.ContactEntity;
import com.iti.jets.server.entity.MessageEntity;
import com.iti.jets.server.entity.UserEntity;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class ResultSetMapper {

    public static UserEntity toUserEntity(ResultSet rs) throws SQLException {

        UserEntity user = new UserEntity();
        user.setUserId(rs.getInt("user_id"));
        user.setPhoneNumber(rs.getString("phone_number"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setUserName(rs.getString("user_name"));
        user.setEmail(rs.getString("email"));
        user.setGender(Gender.valueOf(rs.getString("gender").toUpperCase()));
        user.setCountry(Countries.valueOf(rs.getString("country").toUpperCase()));
        user.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
        user.setBio(rs.getString("bio"));
        user.setProfilePicturePath(rs.getString("profile_picture"));
        user.setUserStatus(UserStatus.valueOf(rs.getString("user_status").toUpperCase()));
        user.setAppearOffline(rs.getBoolean("is_appear_offline"));
        user.setChatbotEnabled(rs.getBoolean("is_chatbot_enabled"));

        return user;
    }

    public static ContactEntity toContactEntity(ResultSet rs) throws SQLException {
        ContactEntity contact = new ContactEntity();

        contact.setOwnerId(rs.getInt("owner_id"));
        contact.setContactUserId(rs.getInt("contact_user_id"));
        contact.setBlocked(false);
        if(rs.getString("invitation_status") != null){
            contact.setInvitationStatus(InvitationStatus.valueOf(rs.getString("invitation_status").toUpperCase()));
        }else{
            contact.setInvitationStatus(InvitationStatus.PENDING);
        }
        return contact;
    }

    public static MessageEntity toMessageEntity(ResultSet rs) throws SQLException {

        return new MessageEntity();
    }
}
