package com.mymoney.authentication.controller;

import com.mymoney.authentication.dto.SessionInformation;
import com.mymoney.authentication.service.DeviceService;
import com.mymoney.common.dto.GeneralResponse;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@AllArgsConstructor
@RequestMapping("/auth/devices")
public class DeviceController {

    private final DeviceService deviceService;

    @GetMapping
    public GeneralResponse getDevices() {

        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        Map<String, SessionInformation> data = deviceService.getDevices(userId);

        return GeneralResponse.builder()
                .message("Retrieve devices successful")
                .data(data)
                .build();
    }

    @DeleteMapping("/{refreshTokenId}")
    public GeneralResponse revokeDevice(@PathVariable("refreshTokenId") String refreshTokenId) {

        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        deviceService.revokeDevice(userId, refreshTokenId);

        return GeneralResponse.builder()
                .message("Revoke device successful")
                .data(null)
                .build();
    }
}
