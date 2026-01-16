package com.iti.jets.server.repository;

import com.iti.jets.common.model.dto.contacts.AddContactRequest;
import com.iti.jets.common.model.dto.request.user.UserLoginRequest;
import com.iti.jets.common.model.entity.User;
import com.iti.jets.server.config.DBConnection;
import com.iti.jets.server.security.PasswordHasher;
import com.iti.jets.server.util.SqlMapper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class UserRepository {

    public User save(User user) {
        String sql = """
                INSERT INTO users (
                phone_number, user_name, password_hash, email, gender, country, date_of_birth, bio, profile_picture)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);
                """;

        try (Connection conn = DBConnection.getConnection();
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

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        user.setUserId(generatedKeys.getInt(1));
                    }
                }
                return user;
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            String msg = e.getMessage().toLowerCase();
            if (msg.contains("phone")) {
                throw new RuntimeException("Phone number already exists");
            }
            if (msg.contains("email")) {
                throw new RuntimeException("Email already exists");
            }
            throw new RuntimeException("Duplicate value", e);

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean existsByEmail(String email) {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean existsByPhoneNumber(String number) {
        String sql = "SELECT 1 FROM users WHERE phone_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, number);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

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
            if (!PasswordHasher.verify(request.getPasswordHash(), storedHash)) {
                return Optional.empty();
            }

            // Password is correct, map and return user
            User user = SqlMapper.mapToUser(rs);
            return Optional.of(user);

        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public Optional<User> getUserById(int userId) {

        String sql = """
                    SELECT 
                        user_id,
                        phone_number,
                        user_name,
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
                    WHERE user_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(SqlMapper.mapToUser(rs));
            }

            return Optional.empty();

        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public Optional<Integer> addContacts(AddContactRequest request)
    {
        //(5, ?)
        String inClause = request.getContacts().stream().map(c -> "?").collect(Collectors.joining(","));
        String selectQuery = "SELECT user_id FROM users WHERE phone_number IN (" + inClause + ")";

        try (Connection con = DBConnection.getConnection();PreparedStatement stmtSelect = con.prepareStatement(selectQuery)) {
            for(int i = 1; i<= request.getContacts().size();i++)
            {
                stmtSelect.setString(i, request.getContacts().get(i-1));
            }

            ResultSet rs = stmtSelect.executeQuery();
            List<Integer> userIds = new ArrayList<>();

            while (rs.next()) {
                userIds.add(rs.getInt("user_id"));
            }
            StringBuilder sql = new StringBuilder("INSERT INTO contacts (owner_id, contact_user_id) VALUES ");
            for(int i = 1; i< userIds.size();i++)
            {
                sql.append("(").append(request.getOwnerId()).append(", ?),");
            }
            sql.append("(").append(request.getOwnerId()).append(", ?)");

            PreparedStatement stmt = con.prepareStatement(sql.toString());
            for(int i = 1; i<= userIds.size();i++)
            {
                stmt.setInt(i, userIds.get(i-1));
            }
            int count = stmt.executeUpdate();
            return Optional.of(count);

        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}