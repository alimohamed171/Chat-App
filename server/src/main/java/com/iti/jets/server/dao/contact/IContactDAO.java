package com.iti.jets.server.dao.contact;

import com.iti.jets.server.model.entity.ContactEntity;
import com.iti.jets.server.model.joins.ChatContact;

import java.util.List;
import java.util.Optional;

public interface IContactDAO {

    boolean addContact(ContactEntity contact);

    boolean updateContact(ContactEntity contact);

    Optional<ContactEntity> findRelation(int ownerId, int contactUserId);

    List<ContactEntity> findIncomingFriendRequests(int userId);

    List<ChatContact> findChatContacts(int ownerId);

    boolean createCategory(int ownerId, List<Integer> membersIds, String categoryName);
}
