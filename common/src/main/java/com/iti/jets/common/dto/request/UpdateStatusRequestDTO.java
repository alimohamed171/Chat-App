package com.iti.jets.common.dto.request;

import com.iti.jets.common.enums.UserStatus;

import java.io.Serial;
import java.io.Serializable;

public class UpdateStatusRequestDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private int userId;
    private UserStatus status;

    public UpdateStatusRequestDTO(){}
    public UpdateStatusRequestDTO(int userId, UserStatus status) {
        this.userId = userId;
        this.status = status;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public UserStatus getStatus() {
        return status;
    }

    public void setStatus(UserStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "UpdateStatusRequestDTO{" +
                "userId=" + userId +
                ", status=" + status +
                '}';
    }
}
