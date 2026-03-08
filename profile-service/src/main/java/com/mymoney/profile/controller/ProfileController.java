package com.mymoney.profile.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mymoney.common.dto.GeneralResponse;
import com.mymoney.profile.dto.UpdateProfileRequest;
import com.mymoney.profile.service.ProfileService;

import lombok.AllArgsConstructor;

@RestController
@AllArgsConstructor
@RequestMapping("/profile")
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    public GeneralResponse getProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return GeneralResponse.builder()
                .message("Get profile successfully")
                .data(profileService.getProfileByUserId(authentication.getName()))
                .build();
    }

    @PatchMapping
    public GeneralResponse updateProfile(@ModelAttribute UpdateProfileRequest request) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return GeneralResponse.builder()
                .message("Update profile successfully")
                .data(profileService.updateProfile(authentication.getName(), request))
                .build();
    }
}
