package com.mymoney.profile.grpc;

import com.mymoney.grpc.CreateProfileRequest;
import com.mymoney.grpc.CreateProfileResponse;
import com.mymoney.grpc.ProfileServieGrpc.ProfileServieImplBase;
import com.mymoney.profile.dto.ProfileDto;
import com.mymoney.profile.mapper.ProfileMapper;
import com.mymoney.profile.service.ProfileService;

import io.grpc.stub.StreamObserver;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

@Slf4j
@GrpcService
@AllArgsConstructor
public class ProfileGrpcService extends ProfileServieImplBase {

    private final ProfileService profileService;
    private final ProfileMapper profileMapper;

    @Override
    public void createProfile(CreateProfileRequest request, StreamObserver<CreateProfileResponse> responseObserver) {
        log.info("Received: " + request.toString());

        ProfileDto profileDto = profileMapper.toProfileDtoFromGrpc(request);
        profileService.createProfile(profileDto);
        CreateProfileResponse response = CreateProfileResponse.newBuilder()
                .setMessage("Create profile success")
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
