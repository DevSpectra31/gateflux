package com.gateflux.analytics.dto.ResponseDto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.apache.kafka.clients.admin.GroupListing;

@Setter
@Getter
@AllArgsConstructor
public class HealthResponse {

    private String serviceName;

    private String descriptionName;

    private String appStatus;


}
