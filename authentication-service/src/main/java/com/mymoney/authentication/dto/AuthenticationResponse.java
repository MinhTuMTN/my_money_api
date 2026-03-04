package com.mymoney.authentication.dto;

import com.mymoney.common.dto.Token;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@AllArgsConstructor
public class AuthenticationResponse {
    private String userId;
    private Token accessToken;
    private Token refreshToken;
}
