package com.iti.jets.server.dao.contact;

import com.iti.jets.common.dto.request.AddContactRequestDTO;
import com.iti.jets.server.model.entity.ContactEntity;

import java.util.Optional;

public interface IContactDAO {

    boolean addContact(ContactEntity contact);

    boolean updateContact(ContactEntity contact);

    Optional<ContactEntity> findRelation(int ownerId, int contactUserId);
}
