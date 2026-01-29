package com.iti.jets.server.dao.chat;

import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.enums.ChatType;
import com.iti.jets.server.config.DBConnection;
import com.iti.jets.server.mapper.ResultSetMapper;
import com.iti.jets.server.model.entity.MessageEntity;
import com.iti.jets.server.model.entity.UserEntity;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ChatDAO implements IChatDAO {

    @Override
    public Optional<Integer> findDirectChatId(int userA, int userB) {

        String sql = """
                SELECT cu1.chat_id
                FROM chat_users cu1
                JOIN chat_users cu2
                    ON cu1.chat_id = cu2.chat_id
                JOIN chat_rooms cr
                    ON cr.chat_id = cu1.chat_id
                WHERE cr.chat_type = 'DIRECT'
                  AND cu1.user_id = ?
                  AND cu2.user_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userA);
            ps.setInt(2, userB);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(rs.getInt("chat_id"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }

    @Override
    public int createDirectChat(int userA, int userB) {

        String chatSql = "INSERT INTO chat_rooms (chat_type) VALUES ('DIRECT')";
        String usersSql = "INSERT INTO chat_users (chat_id, user_id) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            // Transaction
            con.setAutoCommit(false);

            int chatId;

            try (PreparedStatement ps = con.prepareStatement(chatSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                rs.next();
                chatId = rs.getInt(1);
            }

            try (PreparedStatement ps = con.prepareStatement(usersSql)) {
                ps.setInt(1, chatId);
                ps.setInt(2, userA);
                ps.executeUpdate();

                ps.setInt(1, chatId);
                ps.setInt(2, userB);
                ps.executeUpdate();
            }

            con.commit();
            return chatId;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    @Override
    public List<MessageEntity> getMessages(int chatId) {
        List<MessageEntity> messages = new ArrayList<>();

        String sql = """
                SELECT
                    m.message_id,
                    m.chat_id,
                    m.sender_id,
                    m.message_type,
                    m.message_content,
                    m.file_path,
                    m.is_seen,
                    m.sent_at,
                    m.message_format,
                    u.user_id,
                    u.user_name,
                    u.email,
                    u.phone_number,
                    u.gender,
                    u.country,
                    u.date_of_birth,
                    u.bio,
                    u.profile_picture,
                    u.user_status
                FROM messages m
                JOIN users u ON m.sender_id = u.user_id
                WHERE m.chat_id = ?
                ORDER BY m.sent_at ASC
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, chatId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                MessageEntity message = ResultSetMapper.toMessageEntity(rs);
                UserEntity sender = ResultSetMapper.toUserEntityForMessage(rs);
                message.setSender(sender);
                messages.add(message);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        MessageEntity mess = new MessageEntity();
        mess.setChatId(chatId);
        messages.add(mess);
        return messages;
    }

    @Override
    public boolean sendMessage(MessageEntity message) {

        String sql = """
                INSERT INTO messages
                (chat_id, 
                 sender_id,
                 message_type,
                 message_content,
                 file_path,
                 is_seen,
                 message_format)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, message.getChatId());
            ps.setInt(2, message.getSenderId());
            ps.setString(3, message.getMessageType().toString().toUpperCase());
            ps.setString(4, message.getContent());
            ps.setString(5, message.getFilePath());
            ps.setBoolean(6, message.isSeen());
            ps.setString(7, message.getMessageFormat());

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return false;
    }

    @Override
    public List<Integer> getChatUsers(int senderId, int chatId) {
        List<Integer> receivers = new ArrayList<>();

        String sql = """
                    SELECT cu.user_id
                    FROM chat_users cu
                    WHERE cu.chat_id = ?
                      AND cu.user_id <> ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, chatId);
            stmt.setInt(2, senderId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    receivers.add(rs.getInt("user_id"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return receivers;
    }

    @Override
    public Optional<ChatType> getChatType(int chatId) {
        String sql = """
                    SELECT chat_type
                    FROM chat_rooms
                    WHERE chat_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, chatId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                  return Optional.of(ChatType.valueOf(rs.getString("chat_type").toUpperCase()));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }
}
