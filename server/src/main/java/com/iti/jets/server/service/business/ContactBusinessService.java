package com.iti.jets.server.service.business;

import com.iti.jets.common.dto.request.AddContactRequestDTO;
import com.iti.jets.common.dto.response.AddContactResponseDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.enums.AddContactStatus;
import com.iti.jets.common.enums.InvitationStatus;
import com.iti.jets.common.util.ValidationUtility;
import com.iti.jets.server.dao.contact.*;
import com.iti.jets.server.dao.user.IUserDAO;
import com.iti.jets.server.model.entity.ContactEntity;
import com.iti.jets.server.model.entity.UserEntity;
import com.iti.jets.server.util.ResponseFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ContactBusinessService {

    private final IContactDAO contactDao;
    private final IUserDAO userDao;

    public ContactBusinessService(IContactDAO contactDao, IUserDAO userDao) {
        this.contactDao = contactDao;
        this.userDao = userDao;

    }

    public BaseResponseWithListData<AddContactResponseDTO> addContacts(AddContactRequestDTO request) {

        List<AddContactResponseDTO> results = new ArrayList<>();

        Optional<UserEntity> ownerOpt = userDao.findById(request.getOwnerId());
        if (ownerOpt.isEmpty()) {
            return ResponseFactory.failureResponseWithListData("Owner user not found");
        }

        UserEntity owner = ownerOpt.get();

        if (request.getContacts() == null || request.getContacts().isEmpty()) {
            return ResponseFactory.failureResponseWithListData("Contacts list cannot be empty");
        }

        for (String phone : request.getContacts()) {

            // Validation
            if (phone == null || phone.isBlank()) {
                results.add(new AddContactResponseDTO(
                        phone,
                        AddContactStatus.INVALID_PHONE,
                        "Phone number is required"
                ));
                continue;
            }

            if (!ValidationUtility.isValidPhoneNumber(phone)) {
                results.add(new AddContactResponseDTO(
                        phone,
                        AddContactStatus.INVALID_PHONE,
                        "Invalid phone number format"
                ));
                continue;
            }

            Optional<UserEntity> userOpt = userDao.findByPhoneNumber(phone);
            if (userOpt.isEmpty()) {
                results.add(new AddContactResponseDTO(
                        phone,
                        AddContactStatus.USER_NOT_FOUND,
                        "User does not exist"
                ));
                continue;
            }

            UserEntity user = userOpt.get();

            if (owner.getUserId() == user.getUserId()) {
                results.add(new AddContactResponseDTO(
                        phone,
                        AddContactStatus.SELF_ADD_NOT_ALLOWED,
                        "You cannot add yourself"
                ));
                continue;
            }

            // Existing relation
            Optional<ContactEntity> relation =
                    contactDao.findRelation(owner.getUserId(), user.getUserId());

            if (relation.isPresent()) {

                ContactEntity existing = relation.get();

                switch (existing.getInvitationStatus()) {

                    case ACCEPTED -> results.add(
                            new AddContactResponseDTO(
                                    phone,
                                    AddContactStatus.ALREADY_EXISTS,
                                    "User already in your contacts"
                            )
                    );

                    case REJECTED -> results.add(
                            new AddContactResponseDTO(
                                    phone,
                                    AddContactStatus.FAILED,
                                    "Friend request was rejected before"
                            )
                    );

                    case PENDING -> {
                        if (existing.getOwnerId() == owner.getUserId()) {
                            results.add(
                                    new AddContactResponseDTO(
                                            phone,
                                            AddContactStatus.REQUEST_PENDING,
                                            "Friend request already sent"
                                    )
                            );
                        } else {
                            existing.setInvitationStatus(InvitationStatus.ACCEPTED);
                            boolean updated = contactDao.updateContact(existing);

                            results.add(new AddContactResponseDTO(
                                    phone,
                                    updated
                                            ? AddContactStatus.REQUEST_ACCEPTED
                                            : AddContactStatus.FAILED,
                                    updated
                                            ? "Friend request accepted"
                                            : "Failed to accept friend request"
                            ));

                            ContactEntity newContact = new ContactEntity();
                            newContact.setOwnerId(user.getUserId());
                            newContact.setContactUserId(owner.getUserId());
                            newContact.setInvitationStatus(InvitationStatus.ACCEPTED);
                            newContact.setBlocked(false);

                            contactDao.addContact(newContact);
                        }
                    }
                }
                continue;
            }

            // New request
            ContactEntity newContact = new ContactEntity();
            newContact.setOwnerId(owner.getUserId());
            newContact.setContactUserId(user.getUserId());
            newContact.setInvitationStatus(InvitationStatus.PENDING);
            newContact.setBlocked(false);

            boolean added = contactDao.addContact(newContact);

            results.add(new AddContactResponseDTO(
                    phone,
                    added
                            ? AddContactStatus.REQUEST_SENT
                            : AddContactStatus.FAILED,
                    added
                            ? "Friend request sent successfully"
                            : "Failed to send friend request"
            ));
        }

        return ResponseFactory.successResponseWithListData(
                results,
                "Contacts processed successfully"
        );
    }
}