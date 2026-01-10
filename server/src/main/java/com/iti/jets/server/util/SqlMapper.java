package com.iti.jets.server.util;

import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.common.model.entity.User;

import java.sql.ResultSet;
import java.sql.SQLException;

public class SqlMapper {
    public static User mapToUser(ResultSet rs) throws SQLException {

        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setPhoneNumber(rs.getString("phone_number"));
        user.setUserName(rs.getString("user_name"));
        user.setEmail(rs.getString("email"));
        user.setGender(Gender.valueOf(rs.getString("gender").toUpperCase()));
        user.setCountry(rs.getString("country"));
        user.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
        user.setBio(rs.getString("bio"));
        user.setProfilePicturePath(rs.getString("profile_picture"));
        user.setUserStatus(UserStatus.valueOf(rs.getString("user_status").toUpperCase()));
        user.setAppearOffline(rs.getBoolean("is_appear_offline"));
        user.setChatbotEnabled(rs.getBoolean("is_chatbot_enabled"));

        return user;
    }

}
