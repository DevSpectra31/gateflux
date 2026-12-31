package com.gateflux.mangement.controller;

import com.gateflux.mangement.dto.RequestDto.LoginRequest;
import com.gateflux.mangement.dto.ResponseDto.LoginResponse;
import com.gateflux.mangement.service.AuthenicationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api-mangement/api/auth/login")
public class AuthController {
    private final AuthenicationService authenicationService;
    public AuthController(AuthenicationService authenicationService){
        this.authenicationService=authenicationService;

    }
    @PostMapping
    public ResponseEntity<LoginResponse> loginuser(@Valid @RequestBody LoginRequest loginRequest){
        System.out.println("controller called");
        return ResponseEntity.ok(authenicationService.loginResponse(loginRequest));
    }
}
