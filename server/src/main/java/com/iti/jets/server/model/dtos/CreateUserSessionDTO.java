package com.iti.jets.server.model.dtos;

import java.time.LocalDateTime;

public class CreateUserSessionDTO {
    int userId;
    String macAddress;
    LocalDateTime expiresAt;

    public CreateUserSessionDTO(int userId, String macAddress, LocalDateTime expiresAt) {
        this.userId = userId;
        this.macAddress = macAddress;
        this.expiresAt = expiresAt;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getMacAddress() {
        return macAddress;
    }

    public void setMacAddress(String macAddress) {
        this.macAddress = macAddress;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

}
