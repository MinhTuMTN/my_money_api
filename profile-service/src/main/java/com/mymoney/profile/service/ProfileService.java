package com.mymoney.profile.service;

import java.io.IOException;
import java.util.Map;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import org.springframework.stereotype.Service;

import com.mymoney.common.constant.Currency;
import com.mymoney.common.exception.MyMoneyErrorCode;
import com.mymoney.common.exception.MyMoneyException;
import com.mymoney.profile.dto.ProfileDto;
import com.mymoney.profile.dto.UpdateProfileRequest;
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
    private final Cloudinary cloudinary;

    public ProfileDto getProfileByUserId(String userId) {
        return profileRepository.findByUserIdAndDeletedAtIsNull(userId)
                .map(profileMapper::toProfileDto)
                .orElseThrow(() -> new MyMoneyException(MyMoneyErrorCode.PROFILE_NOT_FOUND));
    }

    @Transactional(rollbackOn = Exception.class)
    public ProfileDto createProfile(ProfileDto profileDto) {
        Profile profile = profileMapper.toProfile(profileDto);
        profile.setCurrency(Currency.VND);

        // Save the profile entity
        Profile savedProfile = profileRepository.save(profile);

        // Convert back to DTO
        return profileMapper.toProfileDto(savedProfile);
    }

    public ProfileDto updateProfile(String userId, UpdateProfileRequest request) {
        Profile profile = profileRepository.findByUserIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new MyMoneyException(MyMoneyErrorCode.PROFILE_NOT_FOUND));

        // Update profile fields
        if (request.getFirstName() != null) {
            profile.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            profile.setLastName(request.getLastName());
        }
        if (request.getPhoneNumber() != null) {
            profile.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getAvatar() != null) {
            try {
                Map<?, ?> uploadResult = cloudinary.uploader().upload(request.getAvatar().getBytes(),
                        ObjectUtils.emptyMap());
                String avatarUrl = (String) uploadResult.get("secure_url");
                profile.setAvatarUrl(avatarUrl);
            } catch (Exception e) {
                throw new MyMoneyException(MyMoneyErrorCode.CLOUDINARY_ERROR);
            }
        }

        // Save the updated profile
        Profile updatedProfile = profileRepository.save(profile);

        // Convert back to DTO
        return profileMapper.toProfileDto(updatedProfile);
    }
}
