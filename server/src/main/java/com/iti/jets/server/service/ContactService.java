package com.iti.jets.server.service;


import com.iti.jets.common.model.dto.contacts.AddContact;
import com.iti.jets.common.model.dto.contacts.AddContactsRequest;
import com.iti.jets.common.model.dto.contacts.GetValidContactRequest;
import com.iti.jets.common.model.dto.contacts.GetValidContactResponse;
import com.iti.jets.common.model.dto.response.BaseResponse;
import com.iti.jets.common.model.dto.response.ResponseFactory;
import com.iti.jets.server.repository.ContactRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ContactService {

    private final ContactRepository contactRepository;
    public ContactService(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;

    }
    public List<BaseResponse<String>> addContacts(AddContactsRequest request)
    {
        List<BaseResponse<String>> res = new ArrayList<>();

        if(request.getContacts().isEmpty())
        {
            res.add(ResponseFactory.failure("The Contacts Can't be Empty"));
            return res;
        }

        for(String contact: request.getContacts())
        {
            if (contact == null || contact.isBlank()) {
                res.add(ResponseFactory.failure("Phone number is required"));
                continue;
            }

            if (contact.length() != 11) {
                res.add(ResponseFactory.failure("Phone number should be 11 numbers"));
                continue;
            }

            if (!contact.matches("\\d{11}")) {
                res.add(ResponseFactory.failure("Phone number must contain only numbers"));
                continue;
            }
            Optional<GetValidContactResponse> user = contactRepository.getValidUserById(new GetValidContactRequest(request.getOwnerId(), contact));
            if (user.isPresent())
            {
                if(user.get().getContactUserId() == request.getOwnerId())
                {
                    if(user.get().getInvitationStatus().equals("PENDING"))
                    {
                        Optional<Integer> isAdded = contactRepository.acceptContact(new AddContact(request.getOwnerId(), user.get().getUserId()));
                        res.add(isAdded.map(integer -> ResponseFactory.success(integer.toString(), "Friend Request Accepted Successfully")).orElseGet(() -> ResponseFactory.failure("Something went wrong")));
                        System.out.println("accepting the user : " + user);
                    }
                    else{
                        res.add(ResponseFactory.failure(
                                "This user is already in your contacts"
                        ));
                        System.out.println("this is already your friend: " + user);
                    }

                } else if (user.get().getOwnerId() == request.getOwnerId()) {
                    res.add(ResponseFactory.failure(
                            "You have already sent a friend request to this user"
                    ));
                    System.out.println("you already sent a request: " + user);
                } else if (user.get().getOwnerId() == 0 && user.get().getContactUserId() == 0) {
                    Optional<Integer> isAdded = contactRepository.addContact(new AddContact(request.getOwnerId(), user.get().getUserId()));
                    res.add(isAdded.map(integer -> ResponseFactory.success(integer.toString(), "Friend Request Sent Successfully")).orElseGet(() -> ResponseFactory.failure("Something went wrong")));
                    System.out.println("sending friend request: " + user);
                }else {
                    res.add(ResponseFactory.failure(
                            "Unable to process friend request due to invalid state"
                    ));
                }
            }else {
                res.add(ResponseFactory.failure("This User does not exist"));
                System.out.println("empty user is there");
            }
        }
        return res;
    }
}
