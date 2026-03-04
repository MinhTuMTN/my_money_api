package com.mymoney.authentication.service;

import com.mymoney.authentication.dto.SessionInformation;
import lombok.AllArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;

@Service
@AllArgsConstructor
public class RedisService {

    private final RedisTemplate<String, Object> redisTemplate;

    public Set<Object> getRefreshTokens(String userId) {

        String key = getRefreshTokenKey(userId);
        return redisTemplate.opsForSet().members(key);
    }

    public Optional<SessionInformation> getRefreshTokenDetails(String userId, String refreshTokenId) {

        String key = getRefreshTokenDetails(userId);
        return Optional.ofNullable((SessionInformation) redisTemplate.opsForHash().get(key, refreshTokenId));
    }

    public void removeRefreshToken(String userId, String refreshTokenId) {

        String indexKey = getRefreshTokenKey(userId);
        redisTemplate.opsForSet().remove(indexKey, refreshTokenId);

        String detailsKey = getRefreshTokenDetails(userId);
        redisTemplate.opsForHash().delete(detailsKey, refreshTokenId);
    }

    public void saveRefreshToken(String userId, String refreshTokenId, SessionInformation details) {

        String indexKey = getRefreshTokenKey(userId);
        redisTemplate.opsForSet().add(indexKey, refreshTokenId);

        String detailsKey = getRefreshTokenDetails(userId);
        redisTemplate.opsForHash().put(detailsKey, refreshTokenId, details);
    }

    private String getRefreshTokenKey(String userId) {
        return "user:" + userId + ":token:";
    }

    private String getRefreshTokenDetails(String userId) {
        return  "user:"  + userId + ":token-detail";
    }
}
