package com.iti.jets.client.network;

import com.iti.jets.client.util.AlertFactory;
import com.iti.jets.client.util.ViewManager;
import com.iti.jets.common.rmi.client.IClientCallback;
import javafx.application.Platform;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * Client callback implementation for receiving server notifications
 */
public class ClientCallback extends UnicastRemoteObject implements IClientCallback {

    private static ClientCallback instance;

    private ClientCallback() throws RemoteException {
        super();
    }

    public static ClientCallback getInstance() throws RemoteException {
        if (instance == null) {
            try {
                instance = new ClientCallback();
            } catch (RemoteException e) {
                e.printStackTrace(); // Log the exception
                throw e; // Rethrow to propagate the error
            }
        }
        return instance;
    }


    @Override
    public void onBroadcastMessage(String message) throws RemoteException {
        Platform.runLater(() -> {
            AlertFactory.showAlert(
                javafx.scene.control.Alert.AlertType.INFORMATION,
                "Server Broadcast",
                message
            );
        });
    }

    @Override
    public void onServerShutdown(String message) throws RemoteException {
        Platform.runLater(() -> {
            AlertFactory.showAlert(
                javafx.scene.control.Alert.AlertType.WARNING,
                "Server Shutdown",
                message + "\n\nThe application will now close."
            );
            // Close the application after showing the alert
            new Thread(() -> {

                    Platform.runLater(() -> {
                        // Close all windows
                        javafx.stage.Stage stage =
                                (javafx.stage.Stage) javafx.stage.Window.getWindows().get(0);
                        if (stage != null) {
                            stage.close();
                        }
                        Platform.exit();
                        System.exit(0);
                    });

            }).start();
        });
    }
}

