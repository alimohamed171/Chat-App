package com.iti.jets.server.mapper;

import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.enums.InvitationStatus;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.server.model.dtos.AdminDTO;
import com.iti.jets.server.model.entity.AdminEntity;
import com.iti.jets.server.model.entity.ContactEntity;
import com.iti.jets.server.model.entity.MessageEntity;
import com.iti.jets.server.model.entity.UserEntity;

import java.sql.ResultSet;
import java.sql.SQLException;

public class ResultSetMapper {

    public static UserEntity toUserEntity(ResultSet rs) throws SQLException {

        UserEntity user = new UserEntity();
        user.setUserId(rs.getInt("user_id"));
        user.setPhoneNumber(rs.getString("phone_number"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setUserName(rs.getString("user_name"));
        user.setEmail(rs.getString("email"));
        
        String genderStr = rs.getString("gender");
        if (genderStr != null && !genderStr.trim().isEmpty()) {
            user.setGender(Gender.valueOf(genderStr.toUpperCase()));
        }
        
        String countryStr = rs.getString("country");
        if (countryStr != null && !countryStr.trim().isEmpty()) {
            user.setCountry(Countries.valueOf(countryStr.toUpperCase()));
        }
        
        java.sql.Date dob = rs.getDate("date_of_birth");
        if (dob != null) {
            user.setDateOfBirth(dob.toLocalDate());
        }
        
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
    public static AdminEntity toAdminEntity(ResultSet rs) throws SQLException {

        AdminEntity admin = new AdminEntity();
        admin.setUserId(rs.getInt("user_id"));
        admin.setPhoneNumber(rs.getString("phone_number"));
        admin.setPasswordHash(rs.getString("password_hash"));
        admin.setUserName(rs.getString("user_name"));
        admin.setEmail(rs.getString("email"));
        admin.setFirst_time(rs.getBoolean("first_time"));

        return admin;
    }
}
