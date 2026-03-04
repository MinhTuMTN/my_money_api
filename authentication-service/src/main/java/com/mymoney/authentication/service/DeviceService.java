package com.mymoney.authentication.service;

import com.mymoney.authentication.dto.SessionInformation;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
@AllArgsConstructor
public class DeviceService {

    private final RedisService redisService;

    public Map<String, SessionInformation> getDevices(String userId) {

        Map<String, SessionInformation> devices = new HashMap<>();
        Set<Object> tokenIds = redisService.getRefreshTokens(userId);

        for (Object tokenId : tokenIds) {
            Optional<SessionInformation> sessionInformation = redisService.getRefreshTokenDetails(userId, (String) tokenId);

            if (sessionInformation.isEmpty()) {
                redisService.removeRefreshToken(userId, (String) tokenId);
                continue;
            }

            devices.put((String) tokenId, sessionInformation.get());
        }

        return devices;
    }

    public void revokeDevice(String userId, String refreshTokenId) {
        redisService.removeRefreshToken(userId, refreshTokenId);
    }
}
