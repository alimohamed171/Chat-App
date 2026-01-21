package com.iti.jets.server;

import com.iti.jets.server.config.RmiConfig;

public class ServerMain {
    public static void main(String[] args) {
        try {
            RmiConfig rmiConfig = new RmiConfig();
            rmiConfig.start();

            System.out.println("Server is ready with Layered Architecture!");
            Thread.currentThread().join();

        } catch (InterruptedException e) {
            e.printStackTrace();
            System.out.println("Server is interrupted: " + e.getMessage());
        }
    }
}