package com.iti.jets.server.service.rmi;

import com.iti.jets.common.dto.request.AddContactRequestDTO;
import com.iti.jets.common.dto.response.AddContactResponseDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.rmi.server.IContactService;
import com.iti.jets.server.service.business.ContactBusinessService;
import com.iti.jets.server.util.ResponseFactory;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class ContactService extends UnicastRemoteObject implements IContactService {

    private final ContactBusinessService contactBusinessService;

    public ContactService(ContactBusinessService contactBusinessService) throws RemoteException {
        this.contactBusinessService = contactBusinessService;
    }

    @Override
    public BaseResponseWithListData<AddContactResponseDTO> addContacts(AddContactRequestDTO request) throws RemoteException {
        try {
            return contactBusinessService.addContacts(request);
        }catch (Exception e){
            e.printStackTrace();
            return ResponseFactory.failureResponseWithListData("Server Internal Error");
        }
    }
}
