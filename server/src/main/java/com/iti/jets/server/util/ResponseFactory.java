package com.iti.jets.server.util;

import com.iti.jets.common.dto.response.BaseResponse;

public class ResponseFactory {

    public static <T> BaseResponse<T> success(T data, String message) {
        return new BaseResponse<>(true, message, data);
    }

    public static <T> BaseResponse<T> failure(String message) {
        return new BaseResponse<>(false, message, null);
    }
}

