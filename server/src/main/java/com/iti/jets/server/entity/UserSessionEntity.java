package com.iti.jets.server.entity;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

public class UserSessionEntity {

    // @Serial
    // private static final long serialVersionUID = 1L;

    private int sessionId;
    private int userId;
    private String macAddress;
    private LocalDateTime loginTime;
    private LocalDateTime lastActivity;
    private boolean online;

    public UserSessionEntity() {
    }

    public UserSessionEntity(int sessionId, int userId,
                             String macAddress,
                             LocalDateTime loginTime,
                             LocalDateTime lastActivity,
                             boolean online) {
        this.sessionId = sessionId;
        this.userId = userId;
        this.macAddress = macAddress;
        this.loginTime = loginTime;
        this.lastActivity = lastActivity;
        this.online = online;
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

    public LocalDateTime getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(LocalDateTime loginTime) {
        this.loginTime = loginTime;
    }

    public LocalDateTime getLastActivity() {
        return lastActivity;
    }

    public void setLastActivity(LocalDateTime lastActivity) {
        this.lastActivity = lastActivity;
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    @Override
    public String toString() {
        return "UserSession{" +
                "sessionId=" + sessionId +
                ", userId=" + userId +
                ", macAddress='" + macAddress + '\'' +
                ", loginTime=" + loginTime +
                ", lastActivity=" + lastActivity +
                ", online=" + online +
                '}';
    }
}
