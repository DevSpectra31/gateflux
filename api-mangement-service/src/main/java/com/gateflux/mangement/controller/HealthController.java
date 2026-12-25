package com.gateflux.mangement.controller;

import com.gateflux.mangement.dto.ResponseDto.HealthResponse;
import com.gateflux.mangement.service.HealthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api-mangement")
public class HealthController {

  public HealthService healthService;

    public HealthController(HealthService healthService){
        this.healthService=healthService;
    }

    @GetMapping("/health")
    public ResponseEntity<HealthResponse> health(){
        HealthResponse healthResponse = new HealthResponse("UP", healthService.getHealth(), LocalDateTime.now());
        return ResponseEntity.ok(healthResponse);
    }
}
