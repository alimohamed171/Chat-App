package com.iti.jets.server.dao.userSession;

import com.iti.jets.server.config.DBConnection;
import com.iti.jets.server.mapper.ResultSetMapper;
import com.iti.jets.server.model.dtos.CreateUserSessionDTO;
import com.iti.jets.server.model.entity.UserSessionEntity;

import java.sql.*;
import java.util.Optional;

public class UserSessionDAO implements IUserSessionDAO {
    @Override
    public Optional<UserSessionEntity> findById(int sessionId) {

        if (sessionId < 0) {
            return Optional.empty();
        }

        String sql = """
                SELECT * FROM user_sessions WHERE session_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, sessionId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(ResultSetMapper.toUserSessionEntity(rs));
            }

            return Optional.empty();

        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    @Override
    public String createSessionId(CreateUserSessionDTO session) {

        String sql = """
            INSERT INTO user_sessions (user_id, mac_address, expires_at)
            VALUES (?, ?, ?)
            ON DUPLICATE KEY UPDATE
                expires_at = VALUES(expires_at)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, session.getUserId());
            ps.setString(2, session.getMacAddress());
            ps.setTimestamp(3, Timestamp.valueOf(session.getExpiresAt()));

            int affectedRows = ps.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return String.valueOf(rs.getInt(1));
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "";
    }
    @Override
    public boolean deleteById(int sessionId)
    {
        if (sessionId < 0) {
            return false;
        }

        String sql = "DELETE FROM user_sessions WHERE session_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, sessionId);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}