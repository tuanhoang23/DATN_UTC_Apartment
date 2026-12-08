package com.utc.smartapartment.service;

import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.controller.VisitorRegistrationController;
import com.utc.smartapartment.dto.VisitorRegistrationDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class VisitorRegistrationServiceIntegrationTest {

    @Autowired
    private VisitorRegistrationController visitorRegistrationController;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getTodayAndGetAll_ShouldSucceedWithoutErrors() {
        SecurityContextHolder.getContext().setAuthentication(
                new TestingAuthenticationToken("test-security", "N/A", "ROLE_SECURITY")
        );

        ResponseEntity<ApiResponse<List<VisitorRegistrationDTO>>> todayRes = visitorRegistrationController.getToday();
        assertEquals(200, todayRes.getStatusCode().value());
        assertNotNull(todayRes.getBody());
        assertNotNull(todayRes.getBody().getData());

        ResponseEntity<ApiResponse<List<VisitorRegistrationDTO>>> allRes = visitorRegistrationController.getAll();
        assertEquals(200, allRes.getStatusCode().value());
        assertNotNull(allRes.getBody());
        List<VisitorRegistrationDTO> allList = allRes.getBody().getData();
        assertNotNull(allList);
        assertFalse(allList.isEmpty());
        assertTrue(allList.stream().anyMatch(dto -> "APPROVED".equals(dto.getStatus())));
    }
}
