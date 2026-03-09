package com.mymoney.profile.dto;

import java.util.Date;

import com.mymoney.common.constant.Currency;
import com.mymoney.common.constant.Gender;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfileDto {

    private String userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private Gender gender;
    private Date dateOfBirth;
    private String avatarUrl;
    private Currency currency;
    private String createdAt;
}
