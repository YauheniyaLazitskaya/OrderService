package com.services;

import com.controllers.UserFeignClient;
import com.dto.usersDto.UserDTO;
import com.dto.usersDto.UserDataDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserIntegrationService {

    private final UserFeignClient userFeignClient;

    @io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker(name = "user-service", fallbackMethod = "fallbackGetUser")
    public UserDataDTO getUserInfoSafe(Integer userId) {
        UserDTO fullUser = userFeignClient.getUserById(userId);
        if (fullUser == null) return null;
        return new UserDataDTO(fullUser.getId(), fullUser.getName(), fullUser.getSurname(),
                fullUser.getEmail(), fullUser.isActive());
    }

    public UserDataDTO fallbackGetUser(Integer userId, Throwable t) {
        System.err.println("User Service is down! Error: " + t.getMessage());
        return new UserDataDTO(userId, "Service Unavailable", "", "unknown", null);
    }
}