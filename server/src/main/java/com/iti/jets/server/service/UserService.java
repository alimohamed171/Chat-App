package com.iti.jets.server.service;

import com.iti.jets.common.model.mapper.UserMapper;
import com.iti.jets.server.repository.UserRepository;
import com.iti.jets.common.model.dto.UserRegistrationRequest;
import com.iti.jets.common.model.dto.UserRegistrationResponse;
import com.iti.jets.common.model.entity.User;


public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserRegistrationResponse registerUserLogic(UserRegistrationRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            return new UserRegistrationResponse(false, "Email already exists", -1);
        }


        if (request.getPasswordHash().length() < 8) {
            return new UserRegistrationResponse(false, "Password too weak", -1);
        }

        User newUser = UserMapper.INSTANCE.toUser(request);
        User savedUser = userRepository.save(newUser);

        if (savedUser != null) {
            return new UserRegistrationResponse(true, "Success", savedUser.getUserId());
        }
        return new UserRegistrationResponse(false, "Database Error", -1);
    }
}