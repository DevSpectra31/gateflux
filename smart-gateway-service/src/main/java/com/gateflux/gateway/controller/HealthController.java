package com.gateflux.gateway.controller;

import com.gateflux.gateway.dto.responsedto.HealthResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/smart-gateway")
public class HealthController {
    private String  ServiceName;
    private String ServiceDescription ;
    public HealthController(@Value("${info.app.name}") String serviceName , @Value("${info.app.description}") String ServiceDescription){
        this.ServiceName=serviceName;
        this.ServiceDescription=ServiceDescription;
    }
    @GetMapping("/health")
    public ResponseEntity<HealthResponse> Health(){

        return ResponseEntity.ok(new HealthResponse(ServiceName,ServiceDescription,"UP"));

    }
}
