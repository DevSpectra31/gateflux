package com.gateflux.mangement.controller;

import com.gateflux.mangement.dto.ResponseDto.HealthResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api-mangement")
public class HealthController {

    private String serviceName;
    private String descriptionName;

    public HealthController(@Value("${info.app.name}") String serviceName,@Value("${info.app.description}") String descriptionName){
        this.serviceName=serviceName;
        this.descriptionName=descriptionName;
    }

    @GetMapping("/health")
    public ResponseEntity<HealthResponse> health(){

        return ResponseEntity.ok(new HealthResponse(serviceName,descriptionName,"UP"));
    }
}
