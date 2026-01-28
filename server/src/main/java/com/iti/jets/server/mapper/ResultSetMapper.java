package com.iti.jets.server.mapper;

import com.iti.jets.common.enums.*;
import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.enums.InvitationStatus;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.server.model.dtos.AdminDTO;
import com.iti.jets.server.model.entity.AdminEntity;
import com.iti.jets.server.model.entity.ContactEntity;
import com.iti.jets.server.model.entity.MessageEntity;
import com.iti.jets.server.model.entity.UserEntity;
import com.iti.jets.server.model.joins.ChatContact;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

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
    public static ChatContact toChatContact(ResultSet rs) throws SQLException {

        ChatContact contact = new ChatContact();

        UserEntity user = new UserEntity();
        user.setUserId(rs.getInt("user_id"));
        user.setPhoneNumber(rs.getString("phone_number"));
        user.setUserName(rs.getString("user_name"));
        user.setEmail(rs.getString("email"));
        user.setGender(Gender.valueOf(rs.getString("gender").toUpperCase()));
        user.setCountry(Countries.valueOf(rs.getString("country").toUpperCase()));
        user.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
        user.setBio(rs.getString("bio"));
        user.setProfilePicturePath(rs.getString("profile_picture"));
        user.setUserStatus(UserStatus.valueOf(rs.getString("user_status").toUpperCase()));
        user.setAppearOffline(rs.getBoolean("is_appear_offline"));

        contact.setUser(user);

        contact.setCategory(rs.getString("category"));

        contact.setLastMessageContent(rs.getString("last_message_content"));
        Timestamp lastMessageTimestamp = rs.getTimestamp("last_message_time");
        if (lastMessageTimestamp != null) {
            contact.setLastMessageTime(lastMessageTimestamp.toLocalDateTime());
        } else {
            contact.setLastMessageTime(null); // or a default value
        }
        contact.setLastMessageType(rs.getString("last_message_type"));
        contact.setLastMessageSeen(rs.getBoolean("last_message_seen"));


        return contact;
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

        MessageEntity message = new MessageEntity();

        message.setMessageId(rs.getInt("message_id"));
        message.setChatId(rs.getInt("chat_id"));
        message.setSenderId(rs.getInt("sender_id"));
        message.setMessageType(MessageType.valueOf(rs.getString("message_type").toUpperCase()));
        message.setContent(rs.getString("message_content"));
        message.setFilePath(rs.getString("file_path"));
        message.setSeen(rs.getBoolean("is_seen"));
        message.setSentAt(rs.getTimestamp("sent_at").toLocalDateTime());
        message.setMessageFormat(rs.getString("message_format"));

        return message;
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
    public static UserEntity toUserEntityForMessage(ResultSet rs) throws SQLException {
        UserEntity user = new UserEntity();
        user.setUserId(rs.getInt("user_id"));
        user.setPhoneNumber(rs.getString("phone_number"));
        user.setUserName(rs.getString("user_name"));
        user.setEmail(rs.getString("email"));
        user.setGender(Gender.valueOf(rs.getString("gender").toUpperCase()));
        user.setCountry(Countries.valueOf(rs.getString("country").toUpperCase()));
        user.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
        user.setBio(rs.getString("bio"));
        user.setProfilePicturePath(rs.getString("profile_picture"));
        user.setUserStatus(UserStatus.valueOf(rs.getString("user_status").toUpperCase()));

        return user;
    }
}
