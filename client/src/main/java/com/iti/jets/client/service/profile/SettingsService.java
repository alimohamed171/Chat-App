package com.iti.jets.client.service.profile;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.util.helper.AlertFactory;
import com.iti.jets.client.util.helper.SessionManager;
import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.request.UpdateUserDataRequestDTO;
import com.iti.jets.common.dto.response.BaseResponse;

import java.rmi.RemoteException;

public class SettingsService {

    public void updateUserData(UpdateUserDataRequestDTO request) {
        try {
            BaseResponse<Void> res =
                    RmiManager.getInstance().getUserService().updateUserData(request);

            if (res.isSuccess()) {
                updateUserSessionInfo(request);
            } else {
                AlertFactory.showError("Failed to save the changes");
            }
        } catch (RemoteException e) {
            AlertFactory.showError("Server error");
        }

        System.out.println(SessionManager.getCurrentUser());
    }

    private void updateUserSessionInfo(UpdateUserDataRequestDTO request) {
        UserDTO oldUser = SessionManager.getCurrentUser();

        System.out.println("OLD" + oldUser);

        UserDTO updatedUser = new UserDTO();
        updatedUser.setUserId(oldUser.getUserId());
        updatedUser.setUserName(request.getDisplayName());
        updatedUser.setBio(request.getBio());
        updatedUser.setEmail(oldUser.getEmail());
        updatedUser.setPhoneNumber(oldUser.getPhoneNumber());
        updatedUser.setUserStatus(oldUser.getUserStatus());
        updatedUser.setCountry(oldUser.getCountry());
        updatedUser.setGender(oldUser.getGender());
        updatedUser.setDateOfBirth(oldUser.getDateOfBirth());
        updatedUser.setAppearOffline(oldUser.isAppearOffline());
        updatedUser.setChatbotEnabled(oldUser.isChatbotEnabled());

        if (request.getProfilePicturePath() != null) {
            updatedUser.setProfilePicturePath(request.getProfilePicturePath());
        } else {
            updatedUser.setProfilePicturePath(oldUser.getProfilePicturePath());
        }

        SessionManager.setCurrentUser(updatedUser);
    }
}
