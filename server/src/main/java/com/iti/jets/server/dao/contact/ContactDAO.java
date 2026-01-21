package com.iti.jets.server.dao.contact;

import com.iti.jets.common.enums.InvitationStatus;
import com.iti.jets.server.config.DBConnection;
import com.iti.jets.server.model.entity.ContactEntity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class ContactDAO implements IContactDAO {

    @Override
    public boolean addContact(ContactEntity contact) {

        String sql = """
        INSERT INTO contacts (owner_id, contact_user_id)
        VALUES (?, ?)
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, contact.getOwnerId());
            stmt.setInt(2, contact.getContactUserId());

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
            WHERE (owner_id = ? AND contact_user_id = ?)
               OR (owner_id = ? AND contact_user_id = ?)
            LIMIT 1
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, ownerId);
            stmt.setInt(2, contactUserId);
            stmt.setInt(3, contactUserId);
            stmt.setInt(4, ownerId);

            ResultSet rs = stmt.executeQuery();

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

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }
}