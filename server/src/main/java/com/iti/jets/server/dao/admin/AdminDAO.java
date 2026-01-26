package com.iti.jets.server.dao.admin;

import com.iti.jets.server.config.DBConnection;
import com.iti.jets.server.mapper.ResultSetMapper;
import com.iti.jets.server.model.entity.UserEntity;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.server.model.entity.AdminEntity;
import java.sql.*;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Optional;

public class AdminDAO implements IAdminDAO{
    @Override
    public List<UserEntity> findAllUsers() {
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
                ORDER BY user_id
                """;

        List<UserEntity> users = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                users.add(ResultSetMapper.toUserEntity(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return users;
    }


    @Override
    public HashMap<Countries, Integer> getCountriesStats() {


        String sql = "SELECT country, count(*) as count FROM users group by country";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            HashMap<Countries, Integer> res = new HashMap<>();
            Arrays.stream(Countries.values()).forEach(country -> res.put(country, 0));
            while(rs.next()) {
                res.put(Countries.valueOf(rs.getString("country").toUpperCase()), rs.getInt("count"));
            }
            return res;

        } catch (SQLException e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }
    @Override
    public HashMap<Gender, Integer> getGenderStats() {


        String sql = "SELECT gender, count(*) as count FROM users group by gender";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            HashMap<Gender, Integer> res = new HashMap<>();
            Arrays.stream(Gender.values()).forEach(gender -> res.put(gender, 0));
            while(rs.next()) {
                res.put(Gender.valueOf(rs.getString("gender").toUpperCase()), rs.getInt("count"));
            }
            return res;

        } catch (SQLException e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }
    @Override
    public HashMap<UserStatus, Integer> getOnlineStats() {


        String sql = "SELECT user_status, count(*) as count FROM users group by user_status";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            HashMap<UserStatus, Integer> res = new HashMap<>();
            Arrays.stream(UserStatus.values()).forEach(user_status -> res.put(user_status, 0));
            while(rs.next()) {
                res.put(UserStatus.valueOf(rs.getString("user_status").toUpperCase()), rs.getInt("count"));
            }
            return res;

        } catch (SQLException e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }
    @Override
    public UserEntity saveUserWithoutPassword(UserEntity user) {
        String sql = """
                INSERT INTO users (
                phone_number, user_name, password_hash, email, gender, country, date_of_birth, bio, profile_picture, first_time)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getPhoneNumber());
            stmt.setString(2, user.getUserName());
            stmt.setString(3, user.getPasswordHash());
            stmt.setString(4, user.getEmail());
            stmt.setString(5, user.getGender() != null ? user.getGender().name() : null);
            stmt.setString(6, user.getCountry().toString().toUpperCase());

            if (user.getDateOfBirth() != null) {
                stmt.setDate(7, java.sql.Date.valueOf(user.getDateOfBirth()));
            } else {
                stmt.setNull(7, java.sql.Types.DATE);
            }

            stmt.setString(8, user.getBio());
            stmt.setString(9, user.getProfilePicturePath());
            stmt.setBoolean(10,true);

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

    @Override
    public AdminEntity saveAdmin(AdminEntity admin) {
        String sql = """
                INSERT INTO admins (
                phone_number, user_name, password_hash, email, first_time)
                VALUES (?, ?, ?, ?, ?);
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, admin.getPhoneNumber());
            stmt.setString(2, admin.getUserName());
            stmt.setString(3, admin.getPasswordHash());
            stmt.setString(4, admin.getEmail());
            stmt.setBoolean(5, true);


            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        admin.setUserId(generatedKeys.getInt(1));
                    }
                }
                return admin;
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
    @Override
    public boolean existsByPhoneNumber(String number) {
        String sql = "SELECT 1 FROM admins WHERE phone_number = ?";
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
    @Override
    public boolean existsByEmail(String email) {
        String sql = "SELECT 1 FROM admins WHERE email = ?";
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
    @Override
    public Optional<AdminEntity> findByPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return Optional.empty();
        }

        String sql = "SELECT * FROM admins WHERE phone_number = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, phoneNumber);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(ResultSetMapper.toAdminEntity(rs));
            }

            return Optional.empty();

        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    @Override
    public boolean updatePassword(int adminId, String newPasswordHash) {
        String sql = "UPDATE admins SET password_hash = ?, first_time = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newPasswordHash);
            stmt.setBoolean(2, false);
            stmt.setInt(3, adminId);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
