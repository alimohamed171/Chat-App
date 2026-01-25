package com.iti.jets.server.dao.admin;

import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.server.config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
}
