package com.gateflux.mangement.controller;

import com.gateflux.mangement.dto.RequestDto.LoginRquest;
import com.gateflux.mangement.dto.ResponseDto.LoginResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/login")
public class AuthController {
    private Authenicationservice authenicationservice;
    public AuthController(AuthenicationService authenicationService){
        this.authenicationservice=authenicationService;

    }
    @PostMapping
    public ResponseEntity<LoginResponse> loginuser(@Valid @RequestBody LoginRquest loginRquest){


    }
}
