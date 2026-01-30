package com.iti.jets.client.controller;

import com.iti.jets.client.service.LoginService;
import com.iti.jets.client.util.GlobalPreferences;
import com.iti.jets.client.util.MACAddressUtil;
import com.iti.jets.client.util.ViewManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

public class SplashController {
    @FXML
    public VBox savedUserPanel;
    @FXML
    public Button continueButton;
    private final LoginService loginService = new LoginService();

    @FXML
    private void initialize() {
        String userName = GlobalPreferences.getName();
        continueButton.setText("Continue as " + userName);
    }
    public void handleContinueAsSavedUser() {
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

    public void handleSwitchAccount() {
        try {
            ViewManager.getInstance().showLogin();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
