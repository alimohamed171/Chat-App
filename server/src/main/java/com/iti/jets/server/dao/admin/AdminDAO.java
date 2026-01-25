package com.iti.jets.server.dao.admin;

import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.server.config.DBConnection;
import com.iti.jets.server.model.entity.UserEntity;

import java.sql.*;
import java.util.Arrays;
import java.util.HashMap;

public class AdminDAO implements IAdminDAO {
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
    public UserEntity saveWithoutPassword(UserEntity user) {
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
}
