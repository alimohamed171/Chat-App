package com.iti.jets.server.service.business;

import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.request.LoginRequestDTO;
import com.iti.jets.common.dto.request.RegisterRequestDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.common.util.ValidationUtility;
import com.iti.jets.server.dao.admin.IAdminDAO;
import com.iti.jets.server.dao.user.IUserDAO;
import com.iti.jets.server.mapper.AdminMapper;
import com.iti.jets.server.mapper.UserMapper;
import com.iti.jets.server.model.entity.AdminEntity;
import com.iti.jets.server.model.entity.UserEntity;
import com.iti.jets.server.model.dtos.AdminDTO;
import com.iti.jets.server.model.dtos.AdminRegisterRequestDTO;
import com.iti.jets.server.util.PasswordHasher;
import com.iti.jets.server.util.PictureHelper;
import com.iti.jets.server.util.ResponseFactory;

import java.util.HashMap;
import java.util.Optional;

public class AdminBusinessService {
    private final IAdminDAO adminDao;
    private final IUserDAO userDAO;
    AdminBusinessService(IAdminDAO adminDao, IUserDAO userDAO)
    {
        this.userDAO = userDAO;
        this.adminDao = adminDao;
    }
    public BaseResponse<HashMap<Countries, Integer>> getCountriesStats()
    {

        HashMap<Countries, Integer> res = adminDao.getCountriesStats();
        return res.isEmpty()? ResponseFactory.failureResponse("Failed to fetch data") : ResponseFactory.successResponse(res, "data fetched successfully");
    }
    public BaseResponse<HashMap<Gender, Integer>> getGenderStats() {
        HashMap<Gender, Integer> res = adminDao.getGenderStats();
        return res.isEmpty()? ResponseFactory.failureResponse("Failed to fetch data") : ResponseFactory.successResponse(res, "data fetched successfully");
    }
    public BaseResponse<HashMap<UserStatus, Integer>> getOnlineStats() {
        HashMap<UserStatus, Integer> res = adminDao.getOnlineStats();
        return res.isEmpty()? ResponseFactory.failureResponse("Failed to fetch data") : ResponseFactory.successResponse(res, "data fetched successfully");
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

        String picPath = PictureHelper.uploadProfilePicture(request.getProfilePictureFile());

        if (picPath != null && picPath.startsWith("Error")) {
            return ResponseFactory.failureResponse(picPath);
        }

        userEntity.setProfilePicturePath(picPath);

        UserEntity savedUser = adminDao.saveUserWithoutPassword(userEntity);

        if (savedUser == null) {
            return ResponseFactory.failureResponse("Database error");
        }

        UserDTO userDto = UserMapper.INSTANCE.toUserDTO(userEntity);

        return ResponseFactory.successResponse(userDto,"Registration successful");
    }

    public BaseResponse<AdminDTO> registerAdminLogic(AdminRegisterRequestDTO request) {

        if (request.getPhoneNumber() == null || request.getPhoneNumber().isBlank()) {
            return ResponseFactory.failureResponse("Phone number is required");
        }

        if (!ValidationUtility.isValidPhoneNumber(request.getPhoneNumber())) {
            return ResponseFactory.failureResponse("Invalid Phone number formate");
        }

        if (adminDao.existsByPhoneNumber(request.getPhoneNumber())) {
            return ResponseFactory.failureResponse("Phone number already exists");
        }

        if (request.getUserName() == null || request.getUserName().isBlank()) {
            return ResponseFactory.failureResponse("User name is required");
        }

        if (request.getUserName().length() > 100) {
            return ResponseFactory.failureResponse("User name too long");
        }

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            return ResponseFactory.failureResponse("Email is required");
        }

        if (!ValidationUtility.isValidEmail(request.getEmail())) {
            return ResponseFactory.failureResponse("Invalid email format");
        }

        if (adminDao.existsByEmail(request.getEmail())) {
            return ResponseFactory.failureResponse("Email already exists");
        }

        AdminEntity adminEntity = AdminMapper.INSTANCE.registerRequestDtoToEntity(request);

        adminEntity.setPasswordHash(PasswordHasher.hash(request.getPassword()));

        AdminEntity savedUser = adminDao.saveAdmin(adminEntity);

        if (savedUser == null) {
            return ResponseFactory.failureResponse("Database error");
        }

        AdminDTO adminDto = AdminMapper.INSTANCE.toAdminDTO(adminEntity);

        return ResponseFactory.successResponse(adminDto,"Registration successful");
    }
    public BaseResponse<AdminDTO> loginAdminLogic(LoginRequestDTO request) {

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

        Optional<AdminEntity> adminOptional = adminDao.findByPhoneNumber(request.getPhoneNumber());

        if(adminOptional.isEmpty()){
            return ResponseFactory.failureResponse("Phone number is not exists");
        }

        AdminEntity adminEntity = adminOptional.get();

        if(!PasswordHasher.verify(request.getPassword(), adminEntity.getPasswordHash())){
            return ResponseFactory.failureResponse("Wrong Password");
        }

        AdminDTO adminDto = AdminMapper.INSTANCE.toAdminDTO(adminEntity);
        return ResponseFactory.successResponse(adminDto, "Login successful");
    }
}
