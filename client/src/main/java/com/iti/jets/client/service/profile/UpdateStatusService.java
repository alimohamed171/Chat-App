package com.iti.jets.client.service.profile;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.util.helper.AlertFactory;
import com.iti.jets.client.util.helper.SessionManager;
import com.iti.jets.common.dto.request.UpdateStatusRequestDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.enums.UserStatus;

public class UpdateStatusService {

    public void updateStatus(UserStatus status)
    {
        try{
            if (RmiManager.getInstance().getUserService() == null) {
                AlertFactory.showError("Connection Error: Failed to connect to server");
                return;
            }
            UpdateStatusRequestDTO request = new UpdateStatusRequestDTO(SessionManager.getCurrentUser().getUserId(),status);
            BaseResponse<Void> response = RmiManager.getInstance().getUserService().updateStatus(request);
            if (!response.isSuccess()) {
                AlertFactory.showError(response.getMessage());
            }else{
                SessionManager.getCurrentUser().setUserStatus(status);
            }
        }catch(Exception e)
        {
            e.printStackTrace();
            AlertFactory.showError("An unexpected error occurred. Please try again.");
        }
    }

}