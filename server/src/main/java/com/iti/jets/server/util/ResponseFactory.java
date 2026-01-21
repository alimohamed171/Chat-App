package com.iti.jets.server.util;

import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;

import java.util.List;

public class ResponseFactory {

    public static <T> BaseResponse<T> successResponse(T data, String message) {
        return new BaseResponse<>(true, message, data);
    }

    public static <T> BaseResponse<T> failureResponse(String message) {
        return new BaseResponse<>(false, message, null);
    }

    public static <T> BaseResponseWithListData<T> successResponseWithListData(List<T> data, String message) {
        return new BaseResponseWithListData<>(true, message, data);
    }

    public static <T> BaseResponseWithListData<T> failureResponseWithListData(String message) {
        return new BaseResponseWithListData<>(false, message, null);
    }
}

