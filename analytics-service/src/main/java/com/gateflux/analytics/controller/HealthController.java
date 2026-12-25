package com.gateflux.analytics.controller;

import com.gateflux.analytics.dto.ResponseDto.HealthResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/analytics-service")
public class HealthController {

    private String ServiceName;

    private String DescriptionName;

    public HealthController(@Value("${info.app.name}") String serviceName,@Value("${info.app.description}") String descriptionName){
        this.ServiceName=serviceName;
        this.DescriptionName=descriptionName;
    }

    @GetMapping("/health")
    public ResponseEntity<HealthResponse> health(){

        return ResponseEntity.ok(new HealthResponse(ServiceName,DescriptionName,"up"));
    }
}
