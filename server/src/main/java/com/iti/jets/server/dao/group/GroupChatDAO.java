package com.iti.jets.server.dao.group;

import com.iti.jets.server.config.DBConnection;
import com.iti.jets.server.model.entity.GroupChatEntity;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GroupChatDAO implements IGroupChatDAO {

    @Override
    public Optional<GroupChatEntity> createGroupChat(
            String groupName,
            String groupDescription,
            String groupPicture,
            int adminId,
            List<Integer> memberIds) {

        if (memberIds == null || memberIds.isEmpty()) {
            throw new IllegalArgumentException("Group must have at least one member besides the admin");
        }

        String createChatRoomSql = "INSERT INTO chat_rooms (chat_type) VALUES ('GROUP')";
        String createGroupChatSql = """
                INSERT INTO group_chats (group_name, group_picture, group_description, admin_id, chat_id)
                VALUES (?, ?, ?, ?, ?)
                """;
        String addChatUserSql = "INSERT INTO chat_users (chat_id, user_id) VALUES (?, ?)";

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false); // Start transaction

            int chatId;
            int groupId;

            // 1. Create chat room
            try (PreparedStatement ps = con.prepareStatement(createChatRoomSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    chatId = rs.getInt(1);
                } else {
                    throw new SQLException("Failed to create chat room");
                }
            }

            // 2. Create group chat entry
            try (PreparedStatement ps = con.prepareStatement(createGroupChatSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, groupName);
                ps.setString(2, groupPicture);
                ps.setString(3, groupDescription);
                ps.setInt(4, adminId);
                ps.setInt(5, chatId);

                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    groupId = rs.getInt(1);
                } else {
                    throw new SQLException("Failed to create group chat");
                }
            }

            // 3. Add admin to chat_users
            try (PreparedStatement ps = con.prepareStatement(addChatUserSql)) {
                ps.setInt(1, chatId);
                ps.setInt(2, adminId);
                ps.executeUpdate();
            }

            // 4. Add all members to chat_users
            try (PreparedStatement ps = con.prepareStatement(addChatUserSql)) {
                for (Integer memberId : memberIds) {
                    // Skip admin if already in the list
                    if (memberId == adminId) {
                        continue;
                    }
                    ps.setInt(1, chatId);
                    ps.setInt(2, memberId);
                    ps.executeUpdate();
                }
            }

            con.commit(); // Commit transaction

            // Return the created group chat entity
            GroupChatEntity groupChat = new GroupChatEntity();
            groupChat.setGroupId(groupId);
            groupChat.setGroupName(groupName);
            groupChat.setGroupPicture(groupPicture);
            groupChat.setGroupDescription(groupDescription);
            groupChat.setAdminId(adminId);
            groupChat.setChatId(chatId);

            return Optional.of(groupChat);

        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback(); // Rollback on error
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return Optional.empty();
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    public boolean addGroupMember(int chatId, int userId) {
        String sql = "INSERT INTO chat_users (chat_id, user_id) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, chatId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean removeGroupMember(int chatId, int userId) {
        String sql = "DELETE FROM chat_users WHERE chat_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, chatId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateGroupChat(GroupChatEntity groupChat) {
        String sql = """
                UPDATE group_chats
                SET group_name = ?,
                    group_picture = ?,
                    group_description = ?
                WHERE group_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, groupChat.getGroupName());
            ps.setString(2, groupChat.getGroupPicture());
            ps.setString(3, groupChat.getGroupDescription());
            ps.setInt(4, groupChat.getGroupId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<GroupChatEntity> getUserGroupChats(int userId) {
        List<GroupChatEntity> groupChats = new ArrayList<>();

        String sql = """
        SELECT
            gc.group_id,
            gc.group_name,
            gc.group_picture,
            gc.group_description,
            gc.admin_id,
            gc.chat_id,

            lm.message_content AS last_message_content,
            lm.sent_at        AS last_message_time,
            lm.message_type   AS last_message_type,
            lm.is_seen        AS last_message_seen,
            lm.sender_id      AS last_message_sender_id

        FROM group_chats gc
        JOIN chat_users cu
            ON gc.chat_id = cu.chat_id

        LEFT JOIN (
            SELECT
                m.chat_id,
                m.message_content,
                m.sent_at,
                m.message_type,
                m.is_seen,
                m.sender_id,
                ROW_NUMBER() OVER (PARTITION BY m.chat_id ORDER BY m.sent_at DESC) rn
            FROM messages m
        ) lm
            ON lm.chat_id = gc.chat_id
           AND lm.rn = 1

        WHERE cu.user_id = ?
        ORDER BY lm.sent_at DESC
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    GroupChatEntity groupChat = new GroupChatEntity();

                    groupChat.setGroupId(rs.getInt("group_id"));
                    groupChat.setGroupName(rs.getString("group_name"));
                    groupChat.setGroupPicture(rs.getString("group_picture"));
                    groupChat.setGroupDescription(rs.getString("group_description"));
                    groupChat.setAdminId(rs.getInt("admin_id"));
                    groupChat.setChatId(rs.getInt("chat_id"));

                    //  Last message fields
                    groupChat.setLastMessageContent(rs.getString("last_message_content"));
                    Timestamp ts = rs.getTimestamp("last_message_time");
                    if (ts != null) {
                        groupChat.setLastMessageTime(ts.toLocalDateTime());
                    } else {
                        groupChat.setLastMessageTime(null);
                    }

                    groupChat.setLastMessageType(rs.getString("last_message_type"));
                    groupChat.setLastMessageSeen(
                            rs.getObject("last_message_seen") != null
                                    && rs.getBoolean("last_message_seen")
                    );

                    groupChats.add(groupChat);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch group chats", e);
        }

        return groupChats;
    }

    @Override
    public Optional<GroupChatEntity> getGroupChatById(int groupId) {
        String sql = """
                SELECT
                    group_id,
                    group_name,
                    group_picture,
                    group_description,
                    admin_id,
                    chat_id
                FROM group_chats
                WHERE group_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    GroupChatEntity groupChat = new GroupChatEntity();
                    groupChat.setGroupId(rs.getInt("group_id"));
                    groupChat.setGroupName(rs.getString("group_name"));
                    groupChat.setGroupPicture(rs.getString("group_picture"));
                    groupChat.setGroupDescription(rs.getString("group_description"));
                    groupChat.setAdminId(rs.getInt("admin_id"));
                    groupChat.setChatId(rs.getInt("chat_id"));

                    return Optional.of(groupChat);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }

    @Override
    public Optional<GroupChatEntity> getGroupChatByChatId(int chatId) {
        String sql = """
                SELECT
                    group_id,
                    group_name,
                    group_picture,
                    group_description,
                    admin_id,
                    chat_id
                FROM group_chats
                WHERE chat_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, chatId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    GroupChatEntity groupChat = new GroupChatEntity();
                    groupChat.setGroupId(rs.getInt("group_id"));
                    groupChat.setGroupName(rs.getString("group_name"));
                    groupChat.setGroupPicture(rs.getString("group_picture"));
                    groupChat.setGroupDescription(rs.getString("group_description"));
                    groupChat.setAdminId(rs.getInt("admin_id"));
                    groupChat.setChatId(rs.getInt("chat_id"));

                    return Optional.of(groupChat);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }

    @Override
    public List<Integer> getGroupMembers(int chatId) {
        List<Integer> members = new ArrayList<>();

        String sql = "SELECT user_id FROM chat_users WHERE chat_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, chatId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    members.add(rs.getInt("user_id"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return members;
    }

    @Override
    public boolean isGroupMember(int chatId, int userId) {
        String sql = "SELECT 1 FROM chat_users WHERE chat_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, chatId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}