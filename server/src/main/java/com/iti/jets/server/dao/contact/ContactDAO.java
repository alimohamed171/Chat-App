package com.iti.jets.server.dao.contact;

import com.iti.jets.common.enums.InvitationStatus;
import com.iti.jets.server.config.DBConnection;
import com.iti.jets.server.mapper.ResultSetMapper;
import com.iti.jets.server.model.entity.ContactEntity;
import com.iti.jets.server.model.joins.ChatContact;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ContactDAO implements IContactDAO {

    @Override
    public boolean addContact(ContactEntity contact) {

        String sql = """
                INSERT INTO contacts (
                    owner_id,
                    contact_user_id,
                    invitation_status
                )
                VALUES (?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, contact.getOwnerId());
            stmt.setInt(2, contact.getContactUserId());
            stmt.setString(3, contact.getInvitationStatus().name());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }


    @Override
    public boolean updateContact(ContactEntity contact) {

        String sql = """
                UPDATE contacts
                SET invitation_status = ?,
                    category = ?,
                    is_blocked = ?
                WHERE owner_id = ?
                  AND contact_user_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, contact.getInvitationStatus().toString());
            stmt.setString(2, contact.getCategory());
            stmt.setBoolean(3, contact.isBlocked());
            stmt.setInt(4, contact.getOwnerId());
            stmt.setInt(5, contact.getContactUserId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public Optional<ContactEntity> findRelation(int ownerId, int contactUserId) {

        String sql = """
                SELECT owner_id,
                       contact_user_id,
                       invitation_status,
                       category,
                       is_blocked
                FROM contacts
                WHERE owner_id = ?
                  AND contact_user_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, ownerId);
            stmt.setInt(2, contactUserId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    ContactEntity contact = new ContactEntity();
                    contact.setOwnerId(rs.getInt("owner_id"));
                    contact.setContactUserId(rs.getInt("contact_user_id"));
                    contact.setInvitationStatus(
                            InvitationStatus.valueOf(rs.getString("invitation_status"))
                    );
                    contact.setCategory(rs.getString("category"));
                    contact.setBlocked(rs.getBoolean("is_blocked"));

                    return Optional.of(contact);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }

    @Override
    public List<ContactEntity> findIncomingFriendRequests(int userId) {
        String sql = """
                SELECT owner_id,
                       contact_user_id,
                       invitation_status,
                       category,
                       is_blocked
                FROM contacts
                WHERE contact_user_id = ?
                AND invitation_status = 'PENDING'
                """;

        List<ContactEntity> Friendrequests = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ContactEntity contact = new ContactEntity();
                    contact.setOwnerId(rs.getInt("owner_id"));
                    contact.setContactUserId(rs.getInt("contact_user_id"));
                    contact.setInvitationStatus(InvitationStatus.valueOf(rs.getString("invitation_status").toUpperCase()));
                    contact.setCategory(rs.getString("category"));
                    contact.setBlocked(rs.getBoolean("is_blocked"));
                    Friendrequests.add(contact);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Friendrequests;
    }


    @Override
    public List<ChatContact> findChatContacts(int ownerId) {
        List<ChatContact> contacts = new ArrayList<>();
        String sql = """
            SELECT
                u.user_id,
                u.user_name,
                u.phone_number,
                u.user_status,
                u.is_appear_offline,
                u.bio,
                u.country,
                u.date_of_birth,
                u.gender,
                u.email,
                u.profile_picture,
                c.category,
                lm.message_content AS last_message_content,
                lm.sent_at AS last_message_time,
                lm.message_type AS last_message_type,
                lm.is_seen AS last_message_seen
            FROM contacts c
            JOIN users u
                ON u.user_id = c.contact_user_id
            LEFT JOIN (
                SELECT 
                    m.chat_id,
                    m.message_content,
                    m.sent_at,
                    m.message_type,
                    m.is_seen,
                    ROW_NUMBER() OVER (PARTITION BY m.chat_id ORDER BY m.sent_at DESC) as rn
                FROM messages m
            ) lm ON lm.chat_id IN (
                SELECT cu1.chat_id
                FROM chat_users cu1
                JOIN chat_users cu2 ON cu1.chat_id = cu2.chat_id
                JOIN chat_rooms cr ON cr.chat_id = cu1.chat_id
                WHERE cr.chat_type = 'DIRECT'
                  AND cu1.user_id = ?
                  AND cu2.user_id = u.user_id
            ) AND lm.rn = 1
            WHERE c.owner_id = ?
              AND c.invitation_status = 'ACCEPTED'
              AND c.is_blocked = FALSE
            ORDER BY lm.sent_at DESC
            """;


        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, ownerId);
            stmt.setInt(2, ownerId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ChatContact contact = ResultSetMapper.toChatContact(rs);

                    contacts.add(contact);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch chat contacts", e);
        }

        return contacts;
    }

    @Override
    public boolean createCategory(int ownerId, List<Integer> membersIds, String categoryName) {

        if (membersIds == null || membersIds.isEmpty()) {
            return false;
        }

        // Build (?, ?, ?, ...)
        String placeholders = membersIds.stream()
                .map(id -> "?")
                .collect(Collectors.joining(","));

        String sql = """
            UPDATE contacts
            SET category = ?
            WHERE owner_id = ?
              AND category IS NULL
              AND invitation_status = 'ACCEPTED'
              AND contact_user_id IN (%s)
            """.formatted(placeholders);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            int index = 1;

            // category name
            stmt.setString(index++, categoryName);

            // owner id
            stmt.setInt(index++, ownerId);

            // members ids
            for (Integer memberId : membersIds) {
                stmt.setInt(index++, memberId);
            }

            int updatedRows = stmt.executeUpdate();
            return updatedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}