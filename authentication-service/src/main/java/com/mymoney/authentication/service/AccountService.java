package com.mymoney.authentication.service;

import com.mymoney.authentication.dto.*;
import com.mymoney.authentication.entity.Account;
import com.mymoney.authentication.grpc.ProfileGrpcServiceClient;
import com.mymoney.authentication.repository.AccountRepository;
import com.mymoney.common.constant.Role;
import com.mymoney.common.dto.Token;
import com.mymoney.common.exception.MyMoneyErrorCode;
import com.mymoney.common.exception.MyMoneyException;
import com.mymoney.common.jwt.JwtProvider;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;

import static com.mymoney.common.exception.MyMoneyErrorCode.*;

@Service
@Slf4j
@AllArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final JwtProvider jwtProvider;
    private final ProfileGrpcServiceClient profileGrpcServiceClient;
    private final PasswordEncoder passwordEncoder;
    private final RedisService redisService;

    @Transactional(rollbackFor = Exception.class)
    public AuthenticationResponse signupAccount(SignupRequest request) {
        // Check if email already exists
        if (accountRepository.findByEmailAndDeletedAtIsNull(request.getEmail()).isPresent()) {
            throw new MyMoneyException(MyMoneyErrorCode.USER_ALREADY_EXISTS);
        }

        // Check if password is valid
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new MyMoneyException(MyMoneyErrorCode.INVALID_CONFIRM_PASSWORD);
        }

        Account account = new Account();
        account.setEmail(request.getEmail());
        account.setPassword(passwordEncoder.encode(request.getPassword()));
        account.setRole(Role.USER);

        Account savedAccount = accountRepository.save(account);
        Token accessToken = jwtProvider.generateAccessToken(savedAccount.getUserId(), savedAccount.getRole());
        Token refreshToken = jwtProvider.generateRefreshToken(savedAccount.getUserId(), savedAccount.getRole());

        profileGrpcServiceClient.createProfile(savedAccount.getUserId(), request);

        SessionInformation sessionInformation = SessionInformation.builder()
                .deviceName(request.getDeviceName())
                .lastAccessed(Timestamp.from(Instant.now()))
                .build();
        redisService.saveRefreshToken(savedAccount.getUserId(), refreshToken.getTokenId(), sessionInformation);
        return AuthenticationResponse.builder()
                .userId(savedAccount.getUserId())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public AuthenticationResponse loginAccount(LoginRequest request) {
        try {
            Account account = accountRepository.findByEmailAndDeletedAtIsNull(request.getEmail())
                    .orElseThrow(() -> new MyMoneyException(USER_NOT_FOUND));

            boolean pwdMatches = passwordEncoder.matches(request.getPassword(), account.getPassword());
            if (!pwdMatches) {
                throw new MyMoneyException(INVALID_CREDENTIALS);
            }

            Token accessToken = jwtProvider.generateAccessToken(account.getUserId(), account.getRole());
            Token refreshToken = jwtProvider.generateRefreshToken(account.getUserId(), account.getRole());

            SessionInformation sessionInformation = SessionInformation.builder()
                    .deviceName(request.getDeviceName())
                    .lastAccessed(Timestamp.from(Instant.now()))
                    .build();
            redisService.saveRefreshToken(account.getUserId(), refreshToken.getTokenId(), sessionInformation);
            return AuthenticationResponse.builder()
                    .userId(account.getUserId())
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .build();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     *
     * @param request
     * @return
     */
    public boolean checkToken(TokenRequest request) {
        return jwtProvider.isValidToken(request.getToken());
    }

    public AuthenticationResponse refreshToken(TokenRequest request) {

        try {
            SignedJWT refreshToken = jwtProvider.verifyToken(request.getToken());

            // Get information from refreshToken
            JWTClaimsSet claimsSet = refreshToken.getJWTClaimsSet();
            String userId = claimsSet.getSubject();
            String refreshTokenId = claimsSet.getJWTID();
            String role = (String) claimsSet.getClaim("scope");

            // Check token is revoked
            SessionInformation sessionInformation = redisService.getRefreshTokenDetails(userId, refreshTokenId)
                    .orElseThrow(() -> new MyMoneyException(TOKEN_INVALID));

            // Generate new token
            Token accessToken = jwtProvider.generateAccessToken(userId, Role.fromValue(role));
            Token newRefreshToken = jwtProvider.generateRefreshToken(userId, Role.fromValue(role));

            // Remove old token
            redisService.removeRefreshToken(userId, refreshTokenId);

            // Save new token
            sessionInformation.setLastAccessed(Timestamp.from(Instant.now()));
            redisService.saveRefreshToken(userId, newRefreshToken.getTokenId(), sessionInformation);

            return AuthenticationResponse.builder()
                    .userId(userId)
                    .accessToken(accessToken)
                    .refreshToken(newRefreshToken)
                    .build();
        } catch (Exception e) {
            log.error("Error refreshing token: {0}", e);
            throw new MyMoneyException(TOKEN_INVALID);
        }
    }
}
