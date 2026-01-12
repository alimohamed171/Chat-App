package com.iti.jets.server.service;

import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.model.dto.BaseResponse;
import com.iti.jets.common.model.dto.ResponseFactory;
import com.iti.jets.common.model.dto.user.UserLoginRequest;
import com.iti.jets.common.model.mapper.UserMapper;
import com.iti.jets.server.repository.UserRepository;
import com.iti.jets.common.model.dto.UserRegistrationRequest;
import com.iti.jets.common.model.dto.UserRegistrationResponse;
import com.iti.jets.common.model.entity.User;
import com.iti.jets.server.security.PasswordHasher;

import java.io.*;
import java.time.LocalDate;
import java.util.UUID;


public class UserService {

    private final UserRepository userRepository;
    private final String uploadDir = "server/uploads/profile_pics";


    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();
    }

    public BaseResponse<User> login(UserLoginRequest request) {

        return userRepository.login(request)
                .map(user -> ResponseFactory.success(user, "Login successful"))
                .orElseGet(() -> {


                    return ResponseFactory.failure("Invalid phone number or password");
                });
    }

    public UserRegistrationResponse registerUserLogic(UserRegistrationRequest request) {

        UserRegistrationResponse response = new UserRegistrationResponse(false, "", -1);

        if (request.getPhoneNumber() == null || request.getPhoneNumber().isBlank()) {
            response.setMessage("Phone number is required");
            return response;
        }
        if (request.getPhoneNumber().length() != 11) {
            response.setMessage("Phone number should be 11 numbers");
            return response;
        }
        if (!request.getPhoneNumber().matches("\\d{11}")) {
            response.setMessage("Phone number must contain only numbers");
            return response;
        }
        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            response.setMessage("Phone number already exists");
            return response;
        }

        if (request.getUserName() == null || request.getUserName().isBlank()) {
            response.setMessage("User name is required");
            return response;
        }
        if (request.getUserName().length() > 100) {
            response.setMessage("User name too long");
            return response;
        }

        if (request.getPasswordHash() == null || request.getPasswordHash().length() < 8) {
            response.setMessage("Password too weak");
            return response;
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            response.setMessage("Email is required");
            return response;
        }
        if (!request.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.\\w+$")) {
            response.setMessage("Invalid email format");
            return response;
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            response.setMessage("Email already exists");
            return response;
        }

        if (request.getGender() == null) {
            response.setMessage("Gender is required");
            return response;
        }
        try {
            Gender.valueOf(request.getGender().toString().toUpperCase());
        } catch (IllegalArgumentException e) {
            response.setMessage("Invalid gender");
            return response;
        }

        if (request.getCountry() == null) {
            response.setMessage("Country is required");
            return response;
        }
        try {
            Countries.valueOf(request.getCountry());
        } catch (IllegalArgumentException e) {
            response.setMessage("Invalid Country");
            return response;
        }
        if (request.getDateOfBirth() == null)
        {
            response.setMessage("Birth Date is required");
            return response;
        }
        LocalDate today = LocalDate.now();
        if(request.getDateOfBirth().isAfter(today.minusYears(3)))
        {
            response.setMessage("Age must be greater than 3 years");
            return response;
        }
        if (request.getBio() != null && request.getBio().length() > 200) {
            response.setMessage("Bio too long");
            return response;
        }


        request.setPasswordHash(PasswordHasher.hash(request.getPasswordHash()));
        User newUser = UserMapper.INSTANCE.toUser(request);


        String picPath = uploadProfilePicture(request.getProfilePictureFile());

        if (picPath != null) {
            if (picPath.startsWith("Error:")) {
                response.setMessage(picPath);
                return response;
            }
            newUser.setProfilePicturePath(picPath);
        }

        User savedUser = userRepository.save(newUser);

        if (savedUser != null) {
            response.setSuccess(true);
            response.setMessage("Success");
            response.setUserId(savedUser.getUserId());
            return response;
        }



        response.setMessage("Database Error");
        return response;
    }

    private String uploadProfilePicture(File file) {

        if (file == null) {
            return null;
        }
        if (!file.exists() || !file.isFile()) {
            return "Error: File not found";
        }

        String fileName = file.getName();
        String extension = "";
        int i = fileName.lastIndexOf('.');

        if (i > 0) {
            extension = fileName.substring(i + 1).toLowerCase();
        }

        if (!extension.equals("png") && !extension.equals("jpg") && !extension.equals("jpeg")) {
            return "Error: Invalid file extension. Only PNG, JPG, and JPEG allowed.";
        }

        if (file.length() > 2 * 1024 * 1024) {
            return "Error: Profile picture too large (max 2 MB)";
        }

        try {
            String newFileName = UUID.randomUUID() + "." + extension;
            File destFile = new File(uploadDir, newFileName);

            try (InputStream fileInputStream = new FileInputStream(file);
                 FileOutputStream fos = new FileOutputStream(destFile)) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesRead);
                }
            }

            return uploadDir + "/" + newFileName;
        } catch (Exception e) {
            e.printStackTrace();
            return "Error: Upload failed";
        }
    }

}