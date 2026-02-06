package com.iti.jets.server.model.entity;

import java.time.LocalDateTime;

public class UserSessionEntity {

    private int sessionId;
    private int userId;
    private String macAddress;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;

    public UserSessionEntity() {
    }

    public UserSessionEntity(int sessionId, int userId,
                             String macAddress,
                             LocalDateTime createdAt,
                             LocalDateTime expiresAt
                             ) {
        this.sessionId = sessionId;
        this.userId = userId;
        this.macAddress = macAddress;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }


    @Override
    public String toString() {
        return "UserSession{" +
                "sessionId=" + sessionId +
                ", userId=" + userId +
                ", macAddress='" + macAddress + '\'' +
                ", createdAt=" + createdAt +
                ", expiresAt=" + expiresAt +
                '}';
    }
}
