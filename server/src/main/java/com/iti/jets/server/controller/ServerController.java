package com.iti.jets.server.controller;

import com.iti.jets.server.config.RmiConfig;
import com.iti.jets.server.config.ServerDependencyContainer;
import com.iti.jets.server.dao.admin.AdminDAO;
import com.iti.jets.server.dao.admin.IAdminDAO;
import com.iti.jets.server.model.entity.UserEntity;
import com.iti.jets.server.service.business.AdminBusinessService;
import com.iti.jets.server.util.ClientManager;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ServerController {

    @FXML
    private Button startButton;
    
    @FXML
    private Button stopButton;
    
    @FXML
    private Button broadcastButton;
    
    @FXML
    private Label statusLabel;
    
    @FXML
    private Label clientCountLabel;
    
    @FXML
    private TextArea broadcastTextArea;
    
    @FXML
    private TextArea logTextArea;

    @FXML
    private TabPane mainTabPane;

    @FXML
    private TableView<UserEntity> usersTableView;

    @FXML
    private TableColumn<UserEntity, Integer> userIdColumn;

    @FXML
    private TableColumn<UserEntity, String> userNameColumn;

    @FXML
    private TableColumn<UserEntity, String> phoneNumberColumn;

    @FXML
    private TableColumn<UserEntity, String> emailColumn;

    @FXML
    private TableColumn<UserEntity, String> genderColumn;

    @FXML
    private TableColumn<UserEntity, String> countryColumn;

    @FXML
    private TableColumn<UserEntity, String> dateOfBirthColumn;

    @FXML
    private Button refreshUsersButton;

    private RmiConfig rmiConfig;
    private AdminBusinessService adminService;
    private boolean isServerRunning = false;
    private Thread clientCountUpdateThread;

    /**
     * Public method to stop server (called from ServerMain on window close)
     */
    public void stopServer() {
        handleStopServer();
    }

    @FXML
    public void initialize() {
        setupUsersTable();
        updateClientCount();
        startClientCountUpdater();
    }

    public void setApplicationContext(ServerDependencyContainer context) {
        this.rmiConfig = context.getRmiConfig();
        this.adminService = context.getAdminBusinessService();
    }

    private void setupUsersTable() {
        userIdColumn.setCellValueFactory(new PropertyValueFactory<>("userId"));
        userNameColumn.setCellValueFactory(new PropertyValueFactory<>("userName"));
        phoneNumberColumn.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        
        emailColumn.setCellValueFactory(cellData -> {
            String email = cellData.getValue().getEmail();
            return new SimpleStringProperty(email != null ? email : "N/A");
        });
        
        genderColumn.setCellValueFactory(cellData -> {
            var gender = cellData.getValue().getGender();
            return new SimpleStringProperty(gender != null ? gender.toString() : "N/A");
        });
        
        countryColumn.setCellValueFactory(cellData -> {
            var country = cellData.getValue().getCountry();
            return new SimpleStringProperty(country != null ? country.toString() : "N/A");
        });
        
        dateOfBirthColumn.setCellValueFactory(cellData -> {
            LocalDate dob = cellData.getValue().getDateOfBirth();
            return new SimpleStringProperty(dob != null ? dob.toString() : "N/A");
        });
    }

    @FXML
    private void handleUsersTabSelected() {
        if (mainTabPane.getSelectionModel().getSelectedIndex() == 1) {
            loadUsers();
        }
    }

    @FXML
    private void handleRefreshUsers() {
        loadUsers();
    }

    private void loadUsers() {
        try {
            List<UserEntity> users = adminService.findAllUsers().getData();
            ObservableList<UserEntity> userList = FXCollections.observableArrayList(users);
            Platform.runLater(() -> {
                usersTableView.setItems(userList);
                log("Loaded " + users.size() + " users from database");
            });
        } catch (Exception e) {
            log("Error loading users: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleStartServer() {
        try {
            rmiConfig.start();

            isServerRunning = true;
            updateUIForServerState(true);
            log("Server started successfully on port " + RmiConfig.RMI_PORT);
            
        } catch (Exception e) {
            log("Error starting server: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleStopServer() {
        try {
            if (isServerRunning) {
                // Notify all clients about server shutdown
                log("Notifying all clients about server shutdown...");
                ClientManager.getInstance().notifyServerShutdown("Server is shutting down. Please reconnect later.");
                
                // Wait a bit for notifications to be sent
                Thread.sleep(500);
                
                // Clear RMI registry
                try {
                    Registry registry = LocateRegistry.getRegistry("localhost", RmiConfig.RMI_PORT);
                    registry.unbind(RmiConfig.USER_SERVICE_NAME);
                    registry.unbind(RmiConfig.CONTACT_SERVICE_NAME);
                    log("RMI services unbound successfully");
                } catch (Exception e) {
                    log("Error unbinding services: " + e.getMessage());
                }
                
                // Clear client manager
                ClientManager.getInstance().clearAll();
                
                // Stop the RMI config
                if (rmiConfig != null) {
                    rmiConfig = null;
                }
                
                isServerRunning = false;
                adminService = null;
                updateUIForServerState(false);
                log("Server stopped. All clients have been notified.");
            }
        } catch (Exception e) {
            log("Error stopping server: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBroadcast() {
        String message = broadcastTextArea.getText().trim();
        if (message.isEmpty()) {
            log("Cannot broadcast empty message");
            return;
        }

        if (adminService == null) {
            log("Server is not running. Cannot broadcast message.");
            return;
        }

        try {
            var response = adminService.broadcastMessage(message);
            if (response.isSuccess()) {
                log("Message broadcasted: " + message);
                broadcastTextArea.clear();
            } else {
                log("Failed to broadcast message: " + response.getMessage());
            }
        } catch (Exception e) {
            log("Error broadcasting message: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateUIForServerState(boolean running) {
        Platform.runLater(() -> {
            startButton.setDisable(running);
            stopButton.setDisable(!running);
            broadcastButton.setDisable(!running);
            statusLabel.setText(running ? "Running" : "Stopped");
            statusLabel.getStyleClass().removeAll("running");
            if (running) {
                statusLabel.getStyleClass().add("running");
            }
            if (!running) {
                clientCountLabel.setText("0");
            }
        });
    }

    private void updateClientCount() {
        if (adminService != null && isServerRunning) {
            try {
                int count = adminService.getConnectedClientCount();
                Platform.runLater(() -> clientCountLabel.setText(String.valueOf(count)));
            } catch (Exception e) {
                // Server might be stopping, ignore
            }
        } else {
            Platform.runLater(() -> clientCountLabel.setText("0"));
        }
    }

    private void startClientCountUpdater() {
        clientCountUpdateThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Thread.sleep(2000); // Update every 2 seconds
                    updateClientCount();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        clientCountUpdateThread.setDaemon(true);
        clientCountUpdateThread.start();
    }

    private void log(String message) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        Platform.runLater(() -> {
            logTextArea.appendText("[" + timestamp + "] " + message + "\n");
            // Auto-scroll to bottom
            logTextArea.setScrollTop(Double.MAX_VALUE);
        });
    }
}

