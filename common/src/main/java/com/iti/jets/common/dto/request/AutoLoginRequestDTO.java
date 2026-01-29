package com.iti.jets.common.dto.request;

import java.io.Serializable;

public class AutoLoginRequestDTO implements Serializable {
    Integer sessionId;
    String mac_address;

    public AutoLoginRequestDTO(int sessionId, String mac_address) {
        this.sessionId = sessionId;
        this.mac_address = mac_address;
    }
    public AutoLoginRequestDTO() {}

    public Integer getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public String getMac_address() {
        return mac_address;
    }

    public void setMac_address(String mac_address) {
        this.mac_address = mac_address;
    }
}
