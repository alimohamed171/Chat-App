package com.iti.jets.common.rmi.server;

import com.iti.jets.common.dto.request.AddContactRequestDTO;
import com.iti.jets.common.dto.response.AddContactResponseDTO;
import com.iti.jets.common.dto.response.BaseResponseWithListData;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IContactService extends Remote {
    BaseResponseWithListData<AddContactResponseDTO> addContacts(AddContactRequestDTO request) throws RemoteException;
}
