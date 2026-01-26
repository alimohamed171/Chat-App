package com.iti.jets.client.service;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.util.AlertFactory;
import com.iti.jets.client.util.SessionManager;
import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.request.UpdateUserDataRequestDTO;
import com.iti.jets.common.dto.response.BaseResponse;

import java.rmi.RemoteException;

public class SettingsService {

    public void updateUserData(UpdateUserDataRequestDTO request){
        try {
            BaseResponse<Void> res =
                    RmiManager.getInstance().getUserService().updateUserData(request);

            if(res.isSuccess()){
                updateUserSessionInfo(request);
            }else{
                AlertFactory.showError("Failed to save the changes");
            }
        } catch (RemoteException e) {
            AlertFactory.showError("Server error");
        }

        System.out.println(SessionManager.getCurrentUser());
    }

    private void updateUserSessionInfo(UpdateUserDataRequestDTO request){
        UserDTO updatedUser = SessionManager.getCurrentUser();
        updatedUser.setUserName(request.getDisplayName());
        updatedUser.setBio(request.getBio());
        if(request.getProfilePicturePath() != null)
            updatedUser.setProfilePicturePath(request.getProfilePicturePath());

        SessionManager.setCurrentUser(updatedUser);
    }
}
