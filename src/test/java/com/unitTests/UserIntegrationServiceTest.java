package com.unitTests;

import com.controllers.UserFeignClient;
import com.dto.usersDto.UserDTO;
import com.dto.usersDto.UserDataDTO;
import com.services.UserIntegrationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserIntegrationServiceTest {

    @Mock
    private UserFeignClient userFeignClient;

    @InjectMocks
    private UserIntegrationService userIntegrationService;

    @Test
    void getUserInfoSafe_Success() {
        UserDTO feignResponse = new UserDTO();
        feignResponse.setId(1);
        feignResponse.setName("RealName");
        feignResponse.setActive(true);

        when(userFeignClient.getUserById(1)).thenReturn(feignResponse);

        UserDataDTO result = userIntegrationService.getUserInfoSafe(1);
        assertEquals("RealName", result.getName());
    }

    @Test
    void fallbackGetUserReturnsStub() {
        UserDataDTO result = userIntegrationService.fallbackGetUser(1, new RuntimeException("Error"));

        assertEquals("Service Unavailable", result.getName());
        assertEquals("unknown", result.getEmail());
    }
}