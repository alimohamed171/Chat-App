package com.iti.jets.common.model.dto.response;

import com.iti.jets.common.model.dto.response.BaseResponse;

public class ResponseFactory {

    public static <T> BaseResponse<T> success(T data, String message) {
        return new BaseResponse<>(true, message, data);
    }

    public static <T> BaseResponse<T> failure(String message) {
        return new BaseResponse<>(false, message, null);
    }
}
