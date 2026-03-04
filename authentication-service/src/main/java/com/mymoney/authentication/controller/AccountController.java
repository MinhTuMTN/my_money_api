package com.mymoney.authentication.controller;

import com.mymoney.authentication.dto.AuthenticationResponse;
import com.mymoney.authentication.dto.LoginRequest;
import com.mymoney.authentication.dto.SignupRequest;
import com.mymoney.authentication.dto.TokenRequest;
import com.mymoney.authentication.service.AccountService;
import com.mymoney.common.dto.GeneralResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/auth")
public class AccountController {

    private final AccountService accountService;
    private final RedisTemplate<String, Object> redisTemplate;


    @PostMapping("/signup")
    public GeneralResponse signupAccount(@RequestBody @Valid SignupRequest signupRequest) {
        AuthenticationResponse authenticationResponse = accountService.signupAccount(signupRequest);
        return GeneralResponse.builder()
                .message("Signup successful")
                .data(authenticationResponse)
                .build();
    }

    @PostMapping("/login")
    public GeneralResponse loginAccount(@RequestBody @Valid LoginRequest loginRequest) {
        AuthenticationResponse authenticationResponse = accountService.loginAccount(loginRequest);
        return GeneralResponse.builder()
                .message("Login successful")
                .data(authenticationResponse)
                .build();

    }

    @PostMapping("/check-token")
    public GeneralResponse checkToken(@RequestBody @Valid TokenRequest request) {
        boolean isValidToken = accountService.checkToken(request);
        return GeneralResponse.builder()
                .message("Check token successful")
                .data(isValidToken)
                .build();
    }
    
    @PostMapping("/refresh-token")
    public GeneralResponse refreshToken(@RequestBody @Valid TokenRequest request) {
        AuthenticationResponse authenticationResponse = accountService.refreshToken(request);
        return GeneralResponse.builder()
                .message("Refresh token successful")
                .data(authenticationResponse)
                .build();
    }
}
