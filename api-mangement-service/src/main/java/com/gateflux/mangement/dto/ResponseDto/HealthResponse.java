package com.gateflux.mangement.dto.ResponseDto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class HealthResponse {

    private String serviceName;
    private String serviceDescritpion;
    private String appStatus;
}
