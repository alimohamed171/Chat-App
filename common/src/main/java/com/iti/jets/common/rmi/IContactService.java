package com.iti.jets.common.rmi;

import com.iti.jets.common.model.dto.contacts.AddContactsRequest;
import com.iti.jets.common.model.dto.response.BaseResponse;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IContactService extends Remote {
    List<BaseResponse<String>> addContacts(AddContactsRequest request) throws RemoteException;

}
