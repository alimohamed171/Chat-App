package com.iti.jets.server.service.rmi;

import com.iti.jets.common.dto.request.AddContactRequestDTO;
import com.iti.jets.common.dto.response.AddContactResponseDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.server.service.AddContactsRequest;
import com.iti.jets.common.rmi.IContactService;
import com.iti.jets.server.service.business.ContactBusinessService;
import com.iti.jets.server.util.ResponseFactory;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class ContactService extends UnicastRemoteObject implements IContactService {
    private final ContactBusinessService contactService;

    public ContactService(ContactBusinessService contactService) throws RemoteException {
        this.contactService = contactService;
    }

    @Override
    public BaseResponse<AddContactResponseDTO> addContacts(AddContactRequestDTO request) {
        try {
            return contactService.addContacts(request);
        }catch (Exception e){
            e.printStackTrace();
            return List.of(ResponseFactory.failure("Server Internal Error"));
        }
    }
}
