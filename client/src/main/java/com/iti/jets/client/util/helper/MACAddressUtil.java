package com.iti.jets.client.util.helper;

import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;

public class MACAddressUtil {

    /**
     * Returns the MAC address of the first network interface found, formatted as XX-XX-XX-XX-XX-XX.
     * @return MAC address as a String, or null if not found
     */
    public static String getMacAddress() {
        try {
            Enumeration<NetworkInterface> networks = NetworkInterface.getNetworkInterfaces();
            while (networks.hasMoreElements()) {
                NetworkInterface network = networks.nextElement();
                byte[] mac = network.getHardwareAddress();

                if (mac != null && mac.length > 0) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < mac.length; i++) {
                        sb.append(String.format("%02X%s", mac[i], (i < mac.length - 1) ? "-" : ""));
                    }
                    return sb.toString();
                }
            }
        } catch (SocketException e) {
            e.printStackTrace();
        }
        return null; // MAC address not found
    }
}

