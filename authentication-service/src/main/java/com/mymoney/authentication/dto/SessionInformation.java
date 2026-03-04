package com.mymoney.authentication.dto;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.sql.Timestamp;

@Data
@Builder
public class SessionInformation implements Serializable {

    private String deviceName;

    private Timestamp lastAccessed;
}
