package com.iti.jets.common.rmi;

import com.iti.jets.common.dto.request.AddContactRequestDTO;
import com.iti.jets.common.dto.response.AddContactResponseDTO;
import com.iti.jets.common.dto.response.BaseResponse;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IContactService extends Remote {
    BaseResponse<AddContactResponseDTO> addContacts(AddContactRequestDTO request) throws RemoteException;
}
