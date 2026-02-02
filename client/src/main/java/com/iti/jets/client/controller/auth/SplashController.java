package com.iti.jets.client.controller.auth;

import com.iti.jets.client.service.auth.LoginService;
import com.iti.jets.client.util.helper.GlobalPreferences;
import com.iti.jets.client.util.helper.MACAddressUtil;
import com.iti.jets.client.util.helper.ViewManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class SplashController {

    @FXML
    public Button continueButton;

    @FXML
    private Label userNameLabel;

    private final LoginService loginService = new LoginService();

    @FXML
    private void initialize() {
        String userName = GlobalPreferences.getName();
        userNameLabel.setText("Continue as " + userName);
    }

    @FXML
    private void handleContinueAsSavedUser() {
        String mac = MACAddressUtil.getMacAddress();
        if(GlobalPreferences.getSession() == null || GlobalPreferences.getSession().isEmpty() || mac == null || mac.isEmpty())
        {
            try {
                ViewManager.getInstance().showLogin();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return;
        }
        try {
            int sessionId = Integer.parseInt(GlobalPreferences.getSession());
            boolean isSuccess = loginService.performLoginWithToken(sessionId, mac);
            if(!isSuccess)
            {
                handleSwitchAccount();
            }
        } catch (NumberFormatException e) {
            handleSwitchAccount();
        }

    }

    @FXML
    private void handleSwitchAccount() {
        try {
            ViewManager.getInstance().showLogin();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
