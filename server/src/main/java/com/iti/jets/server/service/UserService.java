package com.iti.jets.server.service;

import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.model.dto.contacts.FriendDto;
import com.iti.jets.common.model.dto.response.BaseResponse;
import com.iti.jets.common.model.dto.response.LoginResponseDto;
import com.iti.jets.common.model.dto.response.ResponseFactory;
import com.iti.jets.common.model.dto.request.user.UserRegistrationRequest;
import com.iti.jets.common.model.dto.request.user.UserLoginRequest;
import com.iti.jets.common.model.entity.User;
import com.iti.jets.common.model.mapper.UserMapper;
import com.iti.jets.server.repository.ContactRepository;
import com.iti.jets.server.repository.UserRepository;
import com.iti.jets.server.security.PasswordHasher;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


public class UserService {

    private final UserRepository userRepository;
    private final ContactRepository contactRepository;

    private final String uploadDir = "server/uploads/profile_pics";


    public UserService(UserRepository userRepository, ContactRepository contactRepository) {
        this.userRepository = userRepository;
        this.contactRepository = contactRepository;
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();
    }

    public BaseResponse<LoginResponseDto> login(UserLoginRequest request) {

        if (request == null || request.getPhoneNumber() == null || request.getPhoneNumber().isEmpty()) {
            return ResponseFactory.failure("Phone number is required");
        }

        if (request.getPasswordHash() == null || request.getPasswordHash().isEmpty()) {
            return ResponseFactory.failure("Password is required");
        }
        Optional<User> userOptional = userRepository.login(request);

        if (userOptional.isEmpty()) {
            return ResponseFactory.failure("Invalid phone number or password");
        }

        User user = userOptional.get();
        try {
            List<FriendDto> contacts = contactRepository.getFriends(user.getUserId());
            //List<ChatRoomDto> chats = chatRepository.getChatsByUserId(user.getUserId());

            //LoginResponseDto payload = new LoginResponseDto(user, contacts, chats);
            LoginResponseDto payload = new LoginResponseDto(user, contacts);

            return ResponseFactory.success(payload, "Login successful");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failure("Login succeeded, but failed to load user data.");
        }
    }

    public BaseResponse<Integer> registerUserLogic(UserRegistrationRequest request) {

        if (request.getPhoneNumber() == null || request.getPhoneNumber().isBlank()) {
            return ResponseFactory.failure("Phone number is required");
        }

        if (request.getPhoneNumber().length() != 11) {
            return ResponseFactory.failure("Phone number should be 11 numbers");
        }

        if (!request.getPhoneNumber().matches("\\d{11}")) {
            return ResponseFactory.failure("Phone number must contain only numbers");
        }

        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            return ResponseFactory.failure("Phone number already exists");
        }

        if (request.getUserName() == null || request.getUserName().isBlank()) {
            return ResponseFactory.failure("User name is required");
        }

        if (request.getUserName().length() > 100) {
            return ResponseFactory.failure("User name too long");
        }

        if (request.getPasswordHash() == null || request.getPasswordHash().length() < 8) {
            return ResponseFactory.failure("Password too weak");
        }

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            return ResponseFactory.failure("Email is required");
        }

        if (!request.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.\\w+$")) {
            return ResponseFactory.failure("Invalid email format");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseFactory.failure("Email already exists");
        }

        if (request.getGender() == null) {
            return ResponseFactory.failure("Gender is required");
        }

        try {
            Gender.valueOf(request.getGender().toString().toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseFactory.failure("Invalid gender");
        }

        if (request.getCountry() == null) {
            return ResponseFactory.failure("Country is required");
        }

        try {
            Countries.valueOf(request.getCountry());
        } catch (IllegalArgumentException e) {
            return ResponseFactory.failure("Invalid Country");
        }

        if (request.getDateOfBirth() == null) {
            return ResponseFactory.failure("Birth Date is required");
        }

        LocalDate today = LocalDate.now();
        if (request.getDateOfBirth().isAfter(today.minusYears(3))) {
            return ResponseFactory.failure("Age must be greater than 3 years");
        }

        if (request.getBio() != null && request.getBio().length() > 200) {
            return ResponseFactory.failure("Bio too long");
        }

        request.setPasswordHash(PasswordHasher.hash(request.getPasswordHash()));
        User newUser = UserMapper.INSTANCE.toUser(request);

        String picPath = uploadProfilePicture(request.getProfilePictureFile());

        if (picPath != null && picPath.startsWith("Error:")) {
            return ResponseFactory.failure(picPath);
        }

        if (picPath != null) {
            newUser.setProfilePicturePath(picPath);
        }

        User savedUser = userRepository.save(newUser);

        if (savedUser == null) {
            return ResponseFactory.failure("Database Error");
        }

        return ResponseFactory.success(
                savedUser.getUserId(),
                "Success"
        );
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