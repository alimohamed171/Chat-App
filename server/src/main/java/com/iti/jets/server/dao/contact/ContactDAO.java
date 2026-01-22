package com.iti.jets.server.dao.contact;

import com.iti.jets.common.enums.InvitationStatus;
import com.iti.jets.server.config.DBConnection;
import com.iti.jets.server.model.entity.ContactEntity;
import com.iti.jets.server.model.joins.ChatContact;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
                    contact.setInvitationStatus(InvitationStatus.valueOf(rs.getString("invitation_status")));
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
                    c.category,
                    profile_picture
                FROM contacts c
                JOIN users u
                    ON u.user_id = c.contact_user_id
                WHERE c.owner_id = ?
                  AND c.invitation_status = 'accepted'
                  AND c.is_blocked = FALSE    
                """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, ownerId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ChatContact contact = new ChatContact();
                    contact.setUserId(rs.getInt("user_id"));
                    contact.setUserName(rs.getString("user_name"));
                    contact.setPhoneNumber(rs.getString("phone_number"));
                    contact.setUserStatus(rs.getString("user_status"));
                    contact.setAppearOffline(rs.getBoolean("is_appear_offline"));
                    contact.setCategory(rs.getString("category"));
                    contact.setProfilePicturePath(rs.getString("profile_picture"));

                    contacts.add(contact);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch chat contacts", e);
        }

        return contacts;
    }


}