package com.iti.jets.server.controller;

import com.iti.jets.common.model.dto.contacts.AddContactsRequest;
import com.iti.jets.common.model.dto.response.BaseResponse;
import com.iti.jets.common.model.dto.response.ResponseFactory;
import com.iti.jets.common.rmi.IContactService;
import com.iti.jets.server.service.ContactService;
import com.iti.jets.server.service.UserService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class ContactController extends UnicastRemoteObject implements IContactService {
    private final ContactService contactService;

    public ContactController(ContactService contactService) throws RemoteException {
        this.contactService = contactService;
    }

    @Override
    public List<BaseResponse<String>> addContacts(AddContactsRequest request) {
        try {
            return contactService.addContacts(request);
        }catch (Exception e){
            e.printStackTrace();
            return List.of(ResponseFactory.failure("Server Internal Error"));
        }
    }
}
