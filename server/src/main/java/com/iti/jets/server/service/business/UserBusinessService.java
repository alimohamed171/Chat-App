package com.iti.jets.server.service.business;

import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.request.LoginRequestDTO;
import com.iti.jets.common.dto.request.RegisterRequestDTO;
import com.iti.jets.common.dto.request.UpdateStatusRequestDTO;
import com.iti.jets.common.dto.request.UpdateUserDataRequestDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.common.util.ValidationUtility;
import com.iti.jets.server.dao.user.IUserDAO;
import com.iti.jets.server.model.entity.UserEntity;
import com.iti.jets.server.mapper.UserMapper;
import com.iti.jets.server.util.PasswordHasher;
import com.iti.jets.server.util.ResponseFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Optional;
import java.util.UUID;

public class UserBusinessService {

    private final IUserDAO userDAO;
    private static final String UPLOAD_DIR = "server/src/main/resources/uploads/profile_pics";

    public UserBusinessService(IUserDAO userDAO) {
        this.userDAO = userDAO;
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public BaseResponse<UserDTO> loginUserLogic(LoginRequestDTO request) {

        if (request == null ||
                request.getPhoneNumber() == null ||
                request.getPhoneNumber().isBlank()) {
            return ResponseFactory.failureResponse("Phone number is required");
        }

        if(!ValidationUtility.isValidPhoneNumber(request.getPhoneNumber())){
            return ResponseFactory.failureResponse("Invalid Phone number formate");
        }

        if (request.getPassword() == null ||
                request.getPassword().isBlank()) {
            return ResponseFactory.failureResponse("Password is required");
        }

        Optional<UserEntity> userOptional = userDAO.findByPhoneNumber(request.getPhoneNumber());

        if(userOptional.isEmpty()){
            return ResponseFactory.failureResponse("Phone number is not exists");
        }

        UserEntity userEntity = userOptional.get();

        if(!PasswordHasher.verify(request.getPassword(), userEntity.getPasswordHash())){
            return ResponseFactory.failureResponse("Wrong Password");
        }

        /* TODO: Create a session for this user
        if(request.isRememberMe()){

        }
        */

        // Update user status to ONLINE/AVAILABLE
        if(userEntity.getUserStatus() == UserStatus.OFFLINE){
            userEntity.setUserStatus(UserStatus.AVAILABLE);
            userDAO.updateUserStatus(userEntity.getUserId(), UserStatus.AVAILABLE);
        }

        UserDTO userDto = UserMapper.INSTANCE.toUserDTO(userEntity);
        return ResponseFactory.successResponse(userDto, "Login successful");
    }

    public BaseResponse<UserDTO> registerUserLogic(RegisterRequestDTO request) {

        if (request.getPhoneNumber() == null || request.getPhoneNumber().isBlank()) {
            return ResponseFactory.failureResponse("Phone number is required");
        }

        if (!ValidationUtility.isValidPhoneNumber(request.getPhoneNumber())) {
            return ResponseFactory.failureResponse("Invalid Phone number formate");
        }

        if (userDAO.existsByPhoneNumber(request.getPhoneNumber())) {
            return ResponseFactory.failureResponse("Phone number already exists");
        }

        if (request.getUserName() == null || request.getUserName().isBlank()) {
            return ResponseFactory.failureResponse("User name is required");
        }

        if (request.getUserName().length() > 100) {
            return ResponseFactory.failureResponse("User name too long");
        }

        if (request.getPassword() == null || !ValidationUtility.isStrongPassword(request.getPassword())) {
            return ResponseFactory.failureResponse("Password too weak");
        }

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            return ResponseFactory.failureResponse("Email is required");
        }

        if (!ValidationUtility.isValidEmail(request.getEmail())) {
            return ResponseFactory.failureResponse("Invalid email format");
        }

        if (userDAO.existsByEmail(request.getEmail())) {
            return ResponseFactory.failureResponse("Email already exists");
        }

        if (request.getGender() == null) {
            return ResponseFactory.failureResponse("Gender is required");
        }

        try {
            Gender.valueOf(request.getGender().toString().toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseFactory.failureResponse("Invalid gender");
        }

        if (request.getCountry() == null) {
            return ResponseFactory.failureResponse("Country is required");
        }

        try {
            Countries.valueOf(request.getCountry().toString().toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseFactory.failureResponse("Invalid country");
        }

        if (request.getDateOfBirth() == null) {
            return ResponseFactory.failureResponse("Birth date is required");
        }

        if (!ValidationUtility.isValidDateOfBirth(request.getDateOfBirth())) {
            return ResponseFactory.failureResponse("Age must be greater than 3 years");
        }

        if (request.getBio() != null && request.getBio().length() > 200) {
            return ResponseFactory.failureResponse("Bio too long");
        }

        UserEntity userEntity = UserMapper.INSTANCE.registerRequestDtoToEntity(request);

        userEntity.setPasswordHash(PasswordHasher.hash(request.getPassword()));

        String picPath = uploadProfilePicture(request.getProfilePictureFile());

        if (picPath != null && picPath.startsWith("Error")) {
            return ResponseFactory.failureResponse(picPath);
        }

        userEntity.setProfilePicturePath(picPath);

        UserEntity savedUser = userDAO.save(userEntity);

        if (savedUser == null) {
            return ResponseFactory.failureResponse("Database error");
        }

        UserDTO userDto = UserMapper.INSTANCE.toUserDTO(userEntity);

        return ResponseFactory.successResponse(userDto,"Registration successful");
    }

    private String uploadProfilePicture(File file) {

        if (file == null) return null;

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
            File destFile = new File(UPLOAD_DIR, newFileName);

            try (InputStream fileInputStream = new FileInputStream(file);
                 FileOutputStream fos = new FileOutputStream(destFile)) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesRead);
                }
            }

            return destFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return "Error: Upload failed";
        }
    }

    public BaseResponse<Void> updateStatusLogic(UpdateStatusRequestDTO request)
    {
        if(request == null || request.getStatus() == null) {
            return ResponseFactory.failureResponse("The new status is required");
        }
        int userId = request.getUserId();
        UserStatus status = request.getStatus();
        if(userDAO.updateUserStatus(userId,status))
            return ResponseFactory.successResponse(null,"Status updated");
        else
            return ResponseFactory.failureResponse("Failed to update the status");
    }

    public BaseResponse<Void> updateUserDataLogic(UpdateUserDataRequestDTO request){
        if(request == null) {
            return ResponseFactory.failureResponse("Error");
        }

        if((request.getDisplayName() == null) && (request.getBio() == null) && (request.getProfilePicturePath() == null)){
            return ResponseFactory.failureResponse("Invalid request format");
        }

        Optional<UserEntity> oUser = userDAO.findById(request.getUserId());
        if(oUser.isEmpty()){
            return ResponseFactory.failureResponse("This user is not found");
        }

        UserEntity user = oUser.get();
        if(request.getDisplayName() != null)
            user.setUserName(request.getDisplayName());
        if(request.getBio() != null)
            user.setBio(request.getBio());
        if(request.getProfilePicturePath() != null)
            user.setProfilePicturePath(request.getProfilePicturePath());

        boolean isUpdated = userDAO.updateUserData(user);
        if(!isUpdated){
            return ResponseFactory.failureResponse("Database error");
        }
        return ResponseFactory.successResponse(null,"Data updated successfully");
    }
}