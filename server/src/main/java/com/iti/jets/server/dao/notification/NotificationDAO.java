package com.iti.jets.server.dao.notification;

import com.iti.jets.common.enums.NotificationType;
import com.iti.jets.server.config.DBConnection;
import com.iti.jets.server.model.entity.NotificationEntity;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO implements INotificationDAO {

    @Override
    public boolean addNotification(NotificationEntity notification) {
        String sql = """
                INSERT INTO notifications(
                receiver_id,
                sender_id,
                notification_type,
                content,
                created_at)
                
                VALUES(?, ?, ?, ?, ?)
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, notification.getReceiverId());

            System.out.println("Entity " + notification);


            if (notification.getSenderId() != null) stmt.setInt(2, notification.getSenderId());
            else stmt.setNull(2, Types.INTEGER);

            stmt.setString(3, notification.getNotificationType().toString());
            stmt.setString(4, notification.getContent());
            stmt.setTimestamp(5, Timestamp.valueOf(notification.getTime()));

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public List<NotificationEntity> getAllNotification(int receiverId) {
        String sql = "SELECT * FROM notifications WHERE receiver_id = ? ORDER BY created_at DESC";

        List<NotificationEntity> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, receiverId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new NotificationEntity(
                        rs.getInt("notification_id"),
                        rs.getInt("receiver_id"),
                        rs.getInt("sender_id"),
                        NotificationType.valueOf(rs.getString("notification_type")),
                        rs.getString("content"),
                        rs.getBoolean("is_read"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public void markAllAsRead(int receiverId) {
        String sql = "DELETE FROM notifications WHERE receiver_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, receiverId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
