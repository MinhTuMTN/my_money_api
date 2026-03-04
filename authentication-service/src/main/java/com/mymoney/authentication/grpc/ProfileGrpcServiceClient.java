package com.mymoney.authentication.grpc;

import org.springframework.stereotype.Service;

import com.mymoney.common.utils.DateUtils;
import com.mymoney.authentication.dto.SignupRequest;
import com.mymoney.grpc.CreateProfileRequest;
import com.mymoney.grpc.CreateProfileResponse;
import com.mymoney.grpc.ProfileServieGrpc.ProfileServieBlockingStub;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ProfileGrpcServiceClient {

    private final ProfileGrpcFactory profileGrpcFactory;

    public CreateProfileResponse createProfile(String userId, SignupRequest signupRequest) {
        try {
            CreateProfileRequest request = CreateProfileRequest.newBuilder()
                    .setEmail(signupRequest.getEmail())
                    .setFirstName(signupRequest.getFirstName())
                    .setLastName(signupRequest.getLastName())
                    .setGender(signupRequest.getGender().name())
                    .setUserId(userId)
                    .setDateOfBirth(DateUtils.convertToGoogleDate(signupRequest.getDateOfBirth()))
                    .build();
            ProfileServieBlockingStub blockingStub = profileGrpcFactory.getProfileServiceBlockingStub();
            return blockingStub.createProfile(request);
        } finally {
            profileGrpcFactory.shutdown();
        }
    }
}
