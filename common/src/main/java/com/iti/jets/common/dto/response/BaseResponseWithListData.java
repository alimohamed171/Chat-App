package com.iti.jets.common.dto.response;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

public class BaseResponseWithListData<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 2L;

    private boolean success;
    private String message;
    private List<T> data;

    public BaseResponseWithListData() {}

    public BaseResponseWithListData(boolean success, String message, List<T> data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<T> getData() {
        return data;
    }

    public void setData(List<T> data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "BaseResponseWithListData{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", data=" + data +
                '}';
    }
}
