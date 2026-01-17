package com.iti.jets.server;

import com.iti.jets.common.rmi.IServerManager;
import com.iti.jets.server.controller.ContactController;
import com.iti.jets.server.controller.UserController;
import com.iti.jets.server.repository.ContactRepository;
import com.iti.jets.server.repository.UserRepository;
import com.iti.jets.server.service.ContactService;
import com.iti.jets.server.service.UserService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import com.iti.jets.common.rmi.IClientCallback;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class ServerManager implements IServerManager {

    private Registry registry;
    private boolean running = false;

    private final List<IClientCallback> clients = new ArrayList<>();

    public void startServer() throws Exception {
        if (running) return;

        UserRepository userRepo = new UserRepository();
        UserService userService = new UserService(userRepo);
        UserController userController = new UserController(userService);

        ContactRepository contactRepo = new ContactRepository();
        ContactService contactService = new ContactService(contactRepo);
        ContactController contactController = new ContactController(contactService);

        registry = LocateRegistry.createRegistry(1099);
        registry.rebind("UserService", userController);
        registry.rebind("ContactService", contactController);
        registry.rebind("ServerManager", this);

        running = true;
        System.out.println("Server started");

        // Notify all registered clients
        notifyServerStarted();
    }

    public void stopServer() throws Exception {
        if (!running) return;

        UnicastRemoteObject.unexportObject(registry, true);
        registry = null;

        running = false;
        System.out.println("Server stopped");

        // Notify all registered clients
        notifyServerStopped();
    }

    public boolean isRunning() {
        return running;
    }

    @Override
    public void registerClient(IClientCallback client) throws RemoteException {
        clients.add(client);
        System.out.println("Client ---AliMoh--- registered for callbacks");
    }

    private void notifyServerStarted() {
        for (IClientCallback client : clients) {
            try {
                client.serverStarted();
                System.out.println("Client ---AliMoh--- notifyServerStarted");
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    private void notifyServerStopped() {
        for (IClientCallback client : clients) {
            try {
                client.serverStopped();
                System.out.println("Client ---AliMoh--- notifyServerStopped");
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }
}
