package com.iti.jets.server.service.business;

import com.iti.jets.common.dto.model.NotificationDTO;
import com.iti.jets.common.dto.request.AddContactRequestDTO;
import com.iti.jets.common.dto.request.CreateNewCategoryDTO;
import com.iti.jets.common.dto.response.*;
import com.iti.jets.common.enums.AddContactStatus;
import com.iti.jets.common.enums.InvitationStatus;
import com.iti.jets.common.enums.NotificationType;
import com.iti.jets.common.util.ValidationUtility;
import com.iti.jets.server.dao.contact.IContactDAO;
import com.iti.jets.server.dao.user.IUserDAO;
import com.iti.jets.server.mapper.UserMapper;
import com.iti.jets.server.model.entity.ContactEntity;
import com.iti.jets.server.model.entity.UserEntity;
import com.iti.jets.server.model.joins.ChatContact;
import com.iti.jets.server.util.MailServiceUtil;
import com.iti.jets.server.util.ResponseFactory;

import java.time.LocalDateTime;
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

            Optional<ContactEntity> outgoing = contactDao.findRelation(owner.getUserId(), user.getUserId());

            if (outgoing.isPresent()) {

                ContactEntity existing = outgoing.get();

                switch (existing.getInvitationStatus()) {

                    case PENDING -> results.add(
                            new AddContactResponseDTO(
                                    phone,
                                    AddContactStatus.REQUEST_PENDING,
                                    "Friend request already sent"
                            )
                    );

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
                }
                continue;
            }

            Optional<ContactEntity> incoming = contactDao.findRelation(user.getUserId(), owner.getUserId());

            if (incoming.isPresent()) {

                ContactEntity existing = incoming.get();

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
                        existing.setInvitationStatus(InvitationStatus.ACCEPTED);
                        boolean updated = contactDao.updateContact(existing);

                        if (updated) {
                            Optional<ContactEntity> reverse =
                                    contactDao.findRelation(owner.getUserId(), user.getUserId());

                            if (reverse.isEmpty()) {
                                ContactEntity reverseContact = new ContactEntity();
                                reverseContact.setOwnerId(owner.getUserId());
                                reverseContact.setContactUserId(user.getUserId());
                                reverseContact.setInvitationStatus(InvitationStatus.ACCEPTED);
                                reverseContact.setBlocked(false);

                                contactDao.addContact(reverseContact);
                            }
                        }

                        results.add(new AddContactResponseDTO(
                                phone,
                                updated
                                        ? AddContactStatus.REQUEST_ACCEPTED
                                        : AddContactStatus.FAILED,
                                updated
                                        ? "Friend request accepted"
                                        : "Failed to accept friend request"
                        ));
                    }
                }
                continue;
            }

            ContactEntity newRequest = new ContactEntity();
            newRequest.setOwnerId(owner.getUserId());
            newRequest.setContactUserId(user.getUserId());
            newRequest.setInvitationStatus(InvitationStatus.PENDING);
            newRequest.setBlocked(false);

            boolean added = contactDao.addContact(newRequest);

            if (added && request.isSendEmail()) {
                // send async so main request is not blocked
                new Thread(() -> MailServiceUtil.sendMailInvitation(owner, user)).start();
            }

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


    public BaseResponse<Void> acceptFriendRequest(int senderId, int receiverId) {

        Optional<ContactEntity> incoming = contactDao.findRelation(senderId, receiverId);

        if (incoming.isEmpty() || incoming.get().getInvitationStatus() != InvitationStatus.PENDING) {
            return ResponseFactory.failureResponse("No pending request found");
        }

        ContactEntity contact = incoming.get();
        contact.setInvitationStatus(InvitationStatus.ACCEPTED);

        boolean updated = contactDao.updateContact(contact);
        if (!updated) {
            return ResponseFactory.failureResponse("Failed to accept request");
        }

        Optional<ContactEntity> reverse = contactDao.findRelation(receiverId, senderId);

        if (reverse.isEmpty()) {
            ContactEntity reverseContact = new ContactEntity();
            reverseContact.setOwnerId(receiverId);
            reverseContact.setContactUserId(senderId);
            reverseContact.setInvitationStatus(InvitationStatus.ACCEPTED);
            reverseContact.setBlocked(false);

            contactDao.addContact(reverseContact);
        }

        return ResponseFactory.successResponse(null, "Friend request accepted");
    }

    public void sendAcceptFriendNotification(int senderId, int receiverId, NotificationBusinessService notificationBusinessService){

        // Notify sender
        NotificationDTO senderNotification = new NotificationDTO();
        senderNotification.setReceiverId(senderId);
        senderNotification.setSenderId(receiverId);
        senderNotification.setNotificationType(NotificationType.INVITATION);
        senderNotification.setContent("Your friend request was accepted by " + userDao.findById(receiverId).get().getUserName());
        senderNotification.setTime(LocalDateTime.now());

        notificationBusinessService.sendNotificationLogic(senderNotification);
    }

    public void sendRejectFriendNotification(int senderId, int receiverId, NotificationBusinessService notificationBusinessService){

        // Notify sender
        NotificationDTO senderNotification = new NotificationDTO();
        senderNotification.setReceiverId(senderId);
        senderNotification.setSenderId(receiverId);
        senderNotification.setNotificationType(NotificationType.INVITATION);
        senderNotification.setContent("Your friend request was rejected by " + userDao.findById(receiverId).get().getUserName());
        senderNotification.setTime(LocalDateTime.now());

        notificationBusinessService.sendNotificationLogic(senderNotification);
    }

    public void sendFriendRequestNotification(int senderId, int receiverId, NotificationBusinessService notificationBusinessService){

        // Notify receiver
        NotificationDTO senderNotification = new NotificationDTO();
        senderNotification.setReceiverId(receiverId);
        senderNotification.setSenderId(senderId);
        senderNotification.setNotificationType(NotificationType.INVITATION);
        senderNotification.setContent(userDao.findById(senderId).get().getUserName() + " wants to follow you");
        senderNotification.setTime(LocalDateTime.now());

        notificationBusinessService.sendNotificationLogic(senderNotification);
    }

    public BaseResponse<Void> rejectRequest(int senderId, int receiverId) {

        Optional<ContactEntity> incoming = contactDao.findRelation(senderId, receiverId);

        if (incoming.isEmpty() || incoming.get().getInvitationStatus() != InvitationStatus.PENDING) {
            return ResponseFactory.failureResponse("No pending request found");
        }

        ContactEntity contact = incoming.get();
        contact.setInvitationStatus(InvitationStatus.REJECTED);

        boolean updated = contactDao.updateContact(contact);

        return updated
                ? ResponseFactory.successResponse(null, "Friend request rejected")
                : ResponseFactory.failureResponse("Failed to reject request");
    }


    public BaseResponseWithListData<IncomingFriendRequestDTO> getIncomingFriendRequests(int userId) {

        List<ContactEntity> requests = contactDao.findIncomingFriendRequests(userId);
        List<IncomingFriendRequestDTO> dtos = new ArrayList<>();

        for (ContactEntity c : requests) {

            UserEntity sender = userDao.findById(c.getOwnerId()).orElse(null);
            if (sender == null)
                continue;

            dtos.add(new IncomingFriendRequestDTO(
                    sender.getUserId(),
                    sender.getUserName(),
                    sender.getPhoneNumber(),
                    sender.getProfilePicturePath()
            ));
        }

        return ResponseFactory.successResponseWithListData(dtos, "Incoming friend requests loaded");
    }

    public BaseResponseWithListData<ChatContactDTO> getContactList(int ownerId) {

        List<ChatContact> contacts = contactDao.findChatContacts(ownerId);
        List<ChatContactDTO> dtos = new ArrayList<>();

        for (ChatContact c : contacts) {


            ChatContactDTO dto = new ChatContactDTO(
                    UserMapper.INSTANCE.toUserDTO(c.getUser()),
                    c.getCategory(),
                    c.getLastMessageContent(),
                    c.getLastMessageTime(),
                    c.getLastMessageType(),
                    c.isLastMessageSeen()
            );

            dtos.add(dto);
        }

        return ResponseFactory.successResponseWithListData(
                dtos,
                "Contact list loaded successfully"
        );
    }

    public int getUserIdByPhone(String phoneNumber) {
        Optional<UserEntity> oUser = userDao.findByPhoneNumber(phoneNumber);
        if (oUser.isEmpty()) {
            return -1;
        } else {
            return oUser.get().getUserId();
        }
    }

    public BaseResponse<Void> createCategory(CreateNewCategoryDTO request){
        if(request == null){
            return ResponseFactory.failureResponse("Request is mandatory");
        }
        if (request.getCategoryName() == null){
            return ResponseFactory.failureResponse("Category name is mandatory");
        }
        if(request.getMembersIds().isEmpty()){
            return ResponseFactory.failureResponse("Must have at least one member");
        }

        Optional<UserEntity> oUser = userDao.findById(request.getOwnerId());
        if (oUser.isEmpty()) {
            return ResponseFactory.failureResponse("User does not exist");
        }

        boolean isValid = contactDao.createCategory(request.getOwnerId(), request.getMembersIds(), request.getCategoryName().trim());

        if(!isValid)
            return ResponseFactory.failureResponse("Can not add this category for these contacts");

        return ResponseFactory.successResponse(null, "Category created successfully");
    }
}