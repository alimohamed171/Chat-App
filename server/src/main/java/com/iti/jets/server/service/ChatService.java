package com.iti.jets.server.service;

import com.iti.jets.common.model.dto.request.user.UserLoginRequest;
import com.iti.jets.common.model.dto.response.BaseResponse;
import com.iti.jets.common.model.dto.response.ResponseFactory;
import com.iti.jets.common.model.entity.User;
import com.iti.jets.server.repository.ChatRepository;

public class ChatService {
    ChatRepository chatRepository;
    public ChatService(ChatRepository chatRepository){
        this.chatRepository = chatRepository;
    }
    public BaseResponse<Integer> login() {
        UserLoginRequest request = new UserLoginRequest("01287272444","12345");
        // Validate request
        if (request == null || request.getPhoneNumber() == null || request.getPhoneNumber().isEmpty()) {
            return ResponseFactory.failure("Phone number is required");
        }

        if (request.getPasswordHash() == null || request.getPasswordHash().isEmpty()) {
            return ResponseFactory.failure("Password is required");
        }

        return chatRepository.login(request)
                .map(user -> ResponseFactory.success(1, "Login successful"))
                .orElseGet(() -> ResponseFactory.failure("Invalid phone number or password"));
    }

}
