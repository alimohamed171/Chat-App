package com.iti.jets.server.dao.userSession;

import com.iti.jets.server.model.dtos.CreateUserSessionDTO;
import com.iti.jets.server.model.entity.UserSessionEntity;

import java.util.Optional;

public interface IUserSessionDAO {
    Optional<UserSessionEntity> findById(int sessionId);
    String createSessionId(CreateUserSessionDTO session);
    boolean deleteById(int sessionId);
}
