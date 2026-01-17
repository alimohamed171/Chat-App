package com.iti.jets.server.repository;

import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.common.model.dto.contacts.AddContact;
import com.iti.jets.common.model.dto.contacts.FriendDto;
import com.iti.jets.common.model.dto.contacts.GetValidContactRequest;
import com.iti.jets.common.model.dto.contacts.GetValidContactResponse;
import com.iti.jets.server.config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ContactRepository {

    public Optional<GetValidContactResponse> getValidUserById(GetValidContactRequest request)
    {
        String sql = """
                SELECT
                    u.user_id,
                    u.phone_number,
                    c.owner_id,
                    c.contact_user_id,
                    c.invitation_status
                FROM users u
                LEFT JOIN contacts c
                    ON (
                        (c.owner_id = ? AND c.contact_user_id = u.user_id)
                        OR
                        (c.contact_user_id = ? AND c.owner_id = u.user_id)
                    )
                WHERE u.phone_number= ?""";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            int paramIndex = 1;
            stmt.setInt(paramIndex++, request.getOwnerId());
            stmt.setInt(paramIndex++, request.getOwnerId());
            stmt.setString(paramIndex, request.getPhoneNumber());
            ResultSet rs = stmt.executeQuery();
            if(rs.next()) {
                return Optional.of(new GetValidContactResponse(
                        rs.getInt("user_id"),
                        rs.getInt("owner_id"),
                        rs.getInt("contact_user_id"),
                        rs.getString("invitation_status"),
                        rs.getString("phone_number")
                ));
            }
            return Optional.empty();

        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Integer> addContact(AddContact request) {

        String sql = """
        INSERT INTO contacts (owner_id, contact_user_id)
        VALUES (?, ?)
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, request.getOwnerId());
            stmt.setInt(2, request.getContact());

            int rows = stmt.executeUpdate();
            return Optional.of(rows);

        } catch (SQLException e) {
            return Optional.empty();
        }
    }
    public Optional<Integer> acceptContact(AddContact request) {

        String sql = """
        UPDATE contacts
        SET invitation_status = 'ACCEPTED'
        WHERE owner_id = ?
          AND contact_user_id = ?
          AND invitation_status = 'PENDING'
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, request.getContact());
            stmt.setInt(2, request.getOwnerId());

            int rows = stmt.executeUpdate();
            return Optional.of(rows);

        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }


    public List<FriendDto> getFriends(int userId) {

        String sql = """
                SELECT
                    u.user_id,
                    u.phone_number,
                    u.user_name,
                    u.email,
                    u.gender,
                    u.country,
                    u.date_of_birth,
                    u.bio,
                    u.profile_picture,
                    u.user_status,
                    c.category
                FROM contacts c
                JOIN users u ON c.contact_user_id = u.user_id
                WHERE c.owner_id = ?
                  AND c.invitation_status = 'ACCEPTED'
                  AND c.is_blocked = FALSE;
            """;

            List<FriendDto> contacts = new ArrayList<>();

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement stmt = con.prepareStatement(sql)) {

                stmt.setInt(1, userId);

                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    FriendDto contact = new FriendDto(
                            rs.getInt("user_id"),
                            rs.getString("phone_number"),
                            rs.getString("user_name"),
                            rs.getString("email"),
                            rs.getString("gender") != null ? Gender.valueOf(rs.getString("gender").toUpperCase()) : null,
                            rs.getString("country"),
                            rs.getDate("date_of_birth") != null ? rs.getDate("date_of_birth").toLocalDate() : null,
                            rs.getString("bio"),
                            rs.getString("profile_picture"),
                            rs.getString("user_status") != null ? UserStatus.valueOf(rs.getString("user_status").toUpperCase()) : UserStatus.AVAILABLE,
                            rs.getString("category")
                    );
                    contacts.add(contact);
                }
                System.out.println(contacts);

            } catch (SQLException e) {
                e.printStackTrace();
            }

            return contacts;
        }

    }
