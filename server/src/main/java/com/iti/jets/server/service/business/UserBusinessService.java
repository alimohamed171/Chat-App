package com.iti.jets.server.service.business;

import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.request.*;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.LoginResponse;
import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.common.util.ValidationUtility;
import com.iti.jets.server.dao.user.IUserDAO;
import com.iti.jets.server.dao.userSession.IUserSessionDAO;
import com.iti.jets.server.mapper.UserMapper;
import com.iti.jets.server.model.dtos.CreateUserSessionDTO;
import com.iti.jets.server.model.entity.UserEntity;
import com.iti.jets.server.model.entity.UserSessionEntity;
import com.iti.jets.server.util.PasswordHasher;
import com.iti.jets.server.util.PictureHelper;
import com.iti.jets.server.util.ResponseFactory;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class UserBusinessService {

    private final IUserDAO userDAO;
    private final IUserSessionDAO sessionDAO;

    private static final String UPLOAD_DIR = "server/src/main/resources/uploads/profile_pics";

    public UserBusinessService(IUserDAO userDAO, IUserSessionDAO sessionDAO) {
        this.userDAO = userDAO;
        this.sessionDAO = sessionDAO;
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public BaseResponse<LoginResponse> loginUserLogic(LoginRequestDTO request) {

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
        // TODO: Create a session for this user
        String sessionId = null;
        if(request.isRememberMe()){
            if(request.getMacAddress() != null && !request.getMacAddress().isEmpty()) {
                LocalDateTime expiry = LocalDateTime.now().plusDays(30);
                String id = sessionDAO.createSessionId(new CreateUserSessionDTO(userEntity.getUserId(),request.getMacAddress(), expiry));
                if(!id.isEmpty())
                    sessionId = id;
            }
        }

        // Update user status to ONLINE/AVAILABLE
        if(userEntity.getUserStatus() == UserStatus.OFFLINE){
            userEntity.setUserStatus(UserStatus.AVAILABLE);
            userDAO.updateUserStatus(userEntity.getUserId(), UserStatus.AVAILABLE);
        }

        UserDTO userDto = UserMapper.INSTANCE.toUserDTO(userEntity);
        return ResponseFactory.successResponse(new LoginResponse(userDto, sessionId), "Login successful");
    }

    public BaseResponse<UserDTO> loginWithTokenLogic(AutoLoginRequestDTO request) {

        if (request == null ||
                request.getMac_address() == null ||
                 request.getSessionId() == null) {
            return ResponseFactory.failureResponse("SessionId and MacAddress are required");
        }
        Optional<UserSessionEntity> session = sessionDAO.findById(request.getSessionId());

        if (session.isEmpty() || !session.get().getExpiresAt().isAfter(LocalDateTime.now()) || !session.get().getMacAddress().equals(request.getMac_address())) {
            return ResponseFactory.failureResponse("Invalid sessionId or mac address");
        }

        Optional<UserEntity> userOptional = userDAO.findById(session.get().getUserId());

        if(userOptional.isEmpty()){
            return ResponseFactory.failureResponse("user id does not exists");
        }

        UserEntity userEntity = userOptional.get();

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

        String picPath = PictureHelper.uploadProfilePicture(request.getProfilePictureFile());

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

    public List<Integer> getFriendIds(int userId) {
        return userDAO.getFriendsIdsById(userId);
    }

    public BaseResponse<UserDTO> findUserByIdLogic(int userId){
        Optional<UserEntity> oUser = userDAO.findById(userId);

        if(oUser.isEmpty()){
            return ResponseFactory.failureResponse("User does not exist");
        }

        return ResponseFactory.successResponse(UserMapper.INSTANCE.toUserDTO(oUser.get()),
                "Return the user successfully");
    }
    public BaseResponse<Boolean> destroySessionLogic(int sessionId)
    {
        boolean isSuccess = sessionDAO.deleteById(sessionId);
        return isSuccess? ResponseFactory.successResponse(true,
                "Session deleted successfully") : ResponseFactory.failureResponse("User does not exist");
    }

}