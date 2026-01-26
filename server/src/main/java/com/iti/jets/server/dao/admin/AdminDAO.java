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

}
