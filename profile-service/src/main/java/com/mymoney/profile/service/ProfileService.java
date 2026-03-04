package com.mymoney.profile.service;

import org.springframework.stereotype.Service;

import com.mymoney.common.exception.MyMoneyErrorCode;
import com.mymoney.common.exception.MyMoneyException;
import com.mymoney.profile.dto.ProfileDto;
import com.mymoney.profile.entity.Profile;
import com.mymoney.profile.mapper.ProfileMapper;
import com.mymoney.profile.repository.ProfileRepository;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final ProfileMapper profileMapper;

    public ProfileDto getProfileByUserId(String userId) {
        return profileRepository.findByUserIdAndDeletedAtIsNull(userId)
                .map(profileMapper::toProfileDto)
                .orElseThrow(() -> new MyMoneyException(MyMoneyErrorCode.PROFILE_NOT_FOUND));
    }

    @Transactional(rollbackOn = Exception.class)
    public ProfileDto createProfile(ProfileDto profileDto) {
        Profile profile = profileMapper.toProfile(profileDto);
        
        // Save the profile entity
        Profile savedProfile = profileRepository.save(profile);
        
        // Convert back to DTO
        return profileMapper.toProfileDto(savedProfile);
    }
}
