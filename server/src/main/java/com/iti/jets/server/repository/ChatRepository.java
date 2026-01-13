package com.iti.jets.server.repository;

import com.iti.jets.common.model.dto.request.user.UserLoginRequest;
import com.iti.jets.common.model.entity.User;
import com.iti.jets.server.config.DBConnection;
import com.iti.jets.server.security.PasswordHasher;
import com.iti.jets.server.util.SqlMapper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class ChatRepository {
    public Optional<User> login(UserLoginRequest request) {

        // Validate request
        if (request == null || request.getPhoneNumber() == null || request.getPasswordHash() == null) {
            return Optional.empty();
        }

        String sql = """
                SELECT 
                    user_id,
                    phone_number,
                    user_name,
                    password_hash,
                    email,
                    gender,
                    country,
                    date_of_birth,
                    bio,
                    profile_picture,
                    user_status,
                    is_appear_offline,
                    is_chatbot_enabled
                FROM users
                WHERE phone_number = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, request.getPhoneNumber());
            ResultSet rs = stmt.executeQuery();

            // User not found with this phone number
            if (!rs.next()) {
                return Optional.empty();
            }

            String storedHash = rs.getString("password_hash");

            // Verify the provided password against the stored hash


            // Password is correct, map and return user
            User user = SqlMapper.mapToUser(rs);
            return Optional.of(user);

        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }
}
