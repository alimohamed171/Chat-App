package com.iti.jets.server.service.business;

import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.dto.request.LoginRequestDTO;
import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.common.util.ValidationUtility;
import com.iti.jets.server.dao.admin.IAdminDAO;
import com.iti.jets.server.model.entity.UserEntity;
import com.iti.jets.server.util.ClientManager;
import com.iti.jets.server.util.ResponseFactory;

import java.rmi.RemoteException;

import com.iti.jets.server.mapper.AdminMapper;
import com.iti.jets.server.model.entity.AdminEntity;
import com.iti.jets.server.model.dtos.AdminDTO;
import com.iti.jets.server.model.dtos.AdminRegisterRequestDTO;
import com.iti.jets.server.util.PasswordHasher;

import java.util.HashMap;
import java.util.Optional;

public class AdminBusinessService {
    private final IAdminDAO adminDao;
    private final ClientManager clientManager;


    public AdminBusinessService(IAdminDAO adminDao)
    {
        this.adminDao = adminDao;
        this.clientManager = ClientManager.getInstance();

    }

    public BaseResponse<String> broadcastMessage(String message) throws RemoteException {
        try {
            if (message == null || message.trim().isEmpty()) {
                return ResponseFactory.failureResponse("Message cannot be empty");
            }

            clientManager.broadcastMessage(message);
            return ResponseFactory.successResponse("Message broadcasted successfully",
                    "Broadcasted to " + clientManager.getConnectedClientCount() + " clients");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponse("Failed to broadcast message: " + e.getMessage());
        }
    }

    public int getConnectedClientCount() throws RemoteException {
        return clientManager.getConnectedClientCount();
    }


    public BaseResponseWithListData<UserEntity> findAllUsers() {
        try {
            return ResponseFactory.successResponseWithListData( adminDao.findAllUsers(),"Total registered users fetched successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponseWithListData("Failed to fetch total registered users: " + e.getMessage());
        }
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
            return ResponseFactory.failureResponse("Phone number does not exist");
        }

        AdminEntity adminEntity = adminOptional.get();

        if(!PasswordHasher.verify(request.getPassword(), adminEntity.getPasswordHash())){
            return ResponseFactory.failureResponse("Wrong Password");
        }

        AdminDTO adminDto = AdminMapper.INSTANCE.toAdminDTO(adminEntity);
        

        if(adminEntity.isFirst_time()){
            return ResponseFactory.failureResponse("FIRST_TIME_LOGIN:" + adminEntity.getPhoneNumber());
        }

        return ResponseFactory.successResponse(adminDto, "Login successful");
    }

    public BaseResponse<AdminDTO> resetFirstTimePasswordLogic(String phoneNumber, String newPassword) {
        if (newPassword == null || newPassword.isBlank()) {
            return ResponseFactory.failureResponse("Password is required");
        }

        if (newPassword.length() < 6) {
            return ResponseFactory.failureResponse("Password must be at least 6 characters");
        }

        Optional<AdminEntity> adminOptional = adminDao.findByPhoneNumber(phoneNumber);
        if (adminOptional.isEmpty()) {
            return ResponseFactory.failureResponse("Admin not found");
        }

        AdminEntity admin = adminOptional.get();
        String passwordHash = PasswordHasher.hash(newPassword);
        boolean updated = adminDao.updatePassword(admin.getUserId(), passwordHash);

        if (!updated) {
            return ResponseFactory.failureResponse("Failed to update password");
        }

        adminOptional = adminDao.findByPhoneNumber(phoneNumber);
        if (adminOptional.isPresent()) {
            AdminDTO adminDto = AdminMapper.INSTANCE.toAdminDTO(adminOptional.get());
            return ResponseFactory.successResponse(adminDto, "Password updated successfully");
        }

        return ResponseFactory.failureResponse("Failed to retrieve updated admin");
    }
}
