package com.iti.jets.server.service.business;

import com.iti.jets.common.dto.request.AddContactRequestDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.server.dao.contact.*;
import com.iti.jets.server.util.ResponseFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ContactBusinessService {

    private final IContactDAO contactDao;

    public ContactBusinessService(IContactDAO contactDao) {
        this.contactDao = contactDao;

    }

    public List<BaseResponse<String>> addContacts(AddContactRequestDTO request)
    {
        List<BaseResponse<String>> res = new ArrayList<>();

        if(request.getContacts().isEmpty())
        {
            res.add(ResponseFactory.failureResponse("The Contacts Can't be Empty"));
            return res;
        }

        for(String contact: request.getContacts())
        {
            if (contact == null || contact.isBlank()) {
                res.add(ResponseFactory.failureResponse("Phone number is required"));
                continue;
            }

            if (contact.length() != 11) {
                res.add(ResponseFactory.failureResponse("Phone number should be 11 numbers"));
                continue;
            }

            if (!contact.matches("\\d{11}")) {
                res.add(ResponseFactory.failureResponse("Phone number must contain only numbers"));
                continue;
            }
            Optional<GetValidContactResponse> user = contactDao.getValidUserById(new GetValidContactRequest(request.getOwnerId(), contact));
            if (user.isPresent())
            {
                if(user.get().getContactUserId() == request.getOwnerId())
                {
                    if(user.get().getInvitationStatus().equals("PENDING"))
                    {
                        Optional<Integer> isAdded = contactDao.acceptContact(new AddContact(request.getOwnerId(), user.get().getUserId()));
                        res.add(isAdded.map(integer -> ResponseFactory.successResponse(integer.toString(), "Friend Request Accepted Successfully")).orElseGet(() -> ResponseFactory.failureResponse("Something went wrong")));
                        System.out.println("accepting the user : " + user);
                    }
                    else{
                        res.add(ResponseFactory.failureResponse(
                                "This user is already in your contacts"
                        ));
                        System.out.println("this is already your friend: " + user);
                    }

                } else if (user.get().getOwnerId() == request.getOwnerId()) {
                    res.add(ResponseFactory.failureResponse(
                            "You have already sent a friend request to this user"
                    ));
                    System.out.println("you already sent a request: " + user);
                } else if (user.get().getOwnerId() == 0 && user.get().getContactUserId() == 0) {
                    Optional<Integer> isAdded = contactDao.addContact(new AddContact(request.getOwnerId(), user.get().getUserId()));
                    res.add(isAdded.map(integer -> ResponseFactory.successResponse(integer.toString(), "Friend Request Sent Successfully")).orElseGet(() -> ResponseFactory.failureResponse("Something went wrong")));
                    System.out.println("sending friend request: " + user);
                }else {
                    res.add(ResponseFactory.failureResponse(
                            "Unable to process friend request due to invalid state"
                    ));
                }
            }else {
                res.add(ResponseFactory.failureResponse("This User does not exist"));
                System.out.println("empty user is there");
            }
        }
        return res;
    }
}
