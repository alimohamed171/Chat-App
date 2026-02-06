package com.iti.jets.client.controller.contact;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.util.helper.AlertFactory;
import com.iti.jets.client.util.helper.SessionManager;
import com.iti.jets.common.dto.request.AddContactRequestDTO;
import com.iti.jets.common.dto.response.AddContactResponseDTO;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller class for the "Add Contact" screen.
 * <p>
 * This controller allows the user to add multiple phone numbers dynamically,
 * validates the phone number format, and sends the collected numbers to the server.
 * </p>
 */
public class AddContactController {

    /** The first phone number text field already present in the FXML.*/
    @FXML
    private TextField phoneNumberTextField;

    /** AnchorPane that contains all dynamic phone number rows.*/
    @FXML
    private AnchorPane anchorPane;

    @FXML
    private CheckBox mailCheckBox;

    /** Y-coordinate for the next phone number row.*/
    private double nextY = 0;

    /** Vertical spacing between phone number rows.*/
    private static final double ROW_SPACING = 50;

    /** Regex pattern to validate phone numbers.*/
    private static final String PHONE_REGEX = "\\+?[0-9]{10,15}";

    /** List of all phone number text fields (including dynamically added ones).*/
    private final List<TextField> phoneFields = new ArrayList<>();

    /**
     * Initializes the controller.
     * <p>
     * Adds the initial phone number text field to the tracking list
     * and sets the starting Y-coordinate for dynamic rows.
     * </p>
     */
    @FXML
    public void initialize() {
        nextY = ROW_SPACING;
        phoneFields.add(phoneNumberTextField);
    }

    /**
     * Handles the "Add Phone" button click.
     * <p>
     * Creates a new HBox containing a TextField, positions it in the AnchorPane,
     * and updates the AnchorPane's height to accommodate the new row.
     * </p>
     */
    @FXML
    private void handleAddPhoneField() {
        HBox row = createPhoneRow();
        row.setLayoutY(nextY);
        anchorPane.getChildren().add(row);

        nextY += ROW_SPACING;
        anchorPane.setPrefHeight(nextY + 10);
    }

    /**
     * Creates a new HBox containing a single phone number TextField.
     * <p>
     * The TextField is added to the phoneFields list for validation and tracking.
     * </p>
     *
     * @return a new HBox containing the phone number TextField
     */
    private HBox createPhoneRow() {
        TextField phoneField = new TextField();
        phoneField.setPrefWidth(214);
        phoneField.setPromptText("Phone number");
        phoneField.setId("phone-number");

        HBox hBox = new HBox(8, phoneField);
        hBox.setPrefHeight(30);
        hBox.setStyle("-fx-padding: 5 0 0 5;");

        phoneFields.add(phoneField);
        return hBox;
    }

    /**
     * Handles the "Add Contacts" button click.
     * <p>
     * Validates all phone numbers in the tracked TextFields.
     * If all numbers are valid, sends them to the server (currently prints to console)
     * and closes the window. Shows an error alert if any number is invalid or no numbers are entered.
     * </p>
     */
    @FXML
    private void handleAddContacts() {
        List<String> phoneNumbers = new ArrayList<>();
        Map<String, TextField> phoneFieldMap = new HashMap<>();

        // Collect phone numbers and map them to their TextField
        for (TextField tf : phoneFields) {
            String phone = tf.getText().trim();
            if (!phone.isBlank()) {
                if (validatePhone(phone)) {
                    phoneNumbers.add(phone);
                    phoneFieldMap.put(phone, tf);
                } else {
                    AlertFactory.showError("Invalid phone number: " + phone);
                    tf.requestFocus();
                    return;
                }
            }
        }

        if (phoneNumbers.isEmpty()) {
            AlertFactory.showError("Please enter at least one phone number.");
            return;
        }

        try {
            AddContactRequestDTO request = new AddContactRequestDTO(
                    SessionManager.getCurrentUser().getUserId(),
                    phoneNumbers,
                    mailCheckBox.isSelected()
            );

            BaseResponseWithListData<AddContactResponseDTO> response = RmiManager.getInstance()
                    .getContactService()
                    .addContacts(request);

            boolean isAllValid = true;

            for (AddContactResponseDTO res : response.getData()) {
                TextField field = phoneFieldMap.get(res.getPhoneNumber());

                if (field == null) continue; // Just in case

                // Clear previous state
                field.getStyleClass().removeAll("success", "error");
                field.setTooltip(null);

                Tooltip tooltip = new Tooltip(res.getMessage());
                tooltip.setWrapText(true);
                tooltip.setMaxWidth(250);
                field.setTooltip(tooltip);

                switch (res.getStatus()) {
                    case FAILED, USER_NOT_FOUND, INVALID_PHONE, SELF_ADD_NOT_ALLOWED -> {
                        field.getStyleClass().add("error");
                        isAllValid = false;
                    }
                    default -> {
                        field.getStyleClass().add("success");
                    }
                }
            }

            if (isAllValid) {
                closeWindow();
            }

        } catch (RemoteException e) {
            e.printStackTrace();
            AlertFactory.showError("Failed to connect to server: " + e.getMessage());
        }
    }


    /**
     * Handles the "Cancel" button click.
     * <p>
     * Closes the current window without saving changes.
     * </p>
     */
    @FXML
    private void handleCancelButton() {
        closeWindow();
    }

    /**
     * Closes the current window.
     */
    private void closeWindow() {
        Stage stage = (Stage) phoneNumberTextField.getScene().getWindow();
        stage.close();
    }

    /**
     * Validates a single phone number.
     *
     * @param phone the phone number to validate
     * @return true if the phone number is not empty and matches the PHONE_REGEX, false otherwise
     */
    private boolean validatePhone(String phone) {
        return !phone.isEmpty() && phone.matches(PHONE_REGEX);
    }
}