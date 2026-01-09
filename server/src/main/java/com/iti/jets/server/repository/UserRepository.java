package com.iti.jets.server.repository;

import com.iti.jets.common.model.entity.User;
import com.iti.jets.server.config.DBConnection;
import java.sql.*;

public class UserRepository {

    public User save(User user) {
        String sql = """
                INSERT INTO users (
                phone_number, user_name, password_hash, email, gender, country, date_of_birth, bio, profile_picture,
                user_role, user_status, is_appear_offline, is_chatbot_enabled)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
                """;

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getPhoneNumber());
            stmt.setString(2, user.getUserName());
            stmt.setString(3, user.getPasswordHash());
            stmt.setString(4, user.getEmail());

            stmt.setString(5, user.getGender() != null ? user.getGender().name() : null);
            stmt.setString(6, user.getCountry());

            if (user.getDateOfBirth() != null) {
                stmt.setDate(7, java.sql.Date.valueOf(user.getDateOfBirth()));
            } else {
                stmt.setNull(7, java.sql.Types.DATE);
            }

            stmt.setString(8, user.getBio());
            stmt.setString(9, user.getProfilePicturePath());


            stmt.setString(10, user.getUserRole() != null ? user.getUserRole().name() : "USER");
            stmt.setString(11, user.getUserStatus() != null ? user.getUserStatus().name() : "AVAILABLE");

            stmt.setBoolean(12, user.isAppearOffline());
            stmt.setBoolean(13, user.isChatbotEnabled());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        user.setUserId(generatedKeys.getInt(1));
                    }
                }
                return user;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
    public boolean existsByEmail(String email) {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}