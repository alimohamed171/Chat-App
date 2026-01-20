package com.iti.jets.server.dao.contact;

import java.util.Optional;

public interface IContactDAO {
    Optional<GetValidContactResponse> getValidUserById(GetValidContactRequest request);

    Optional<Integer> addContact(AddContact request);

    Optional<Integer> acceptContact(AddContact request);
}
