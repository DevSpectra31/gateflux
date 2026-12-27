package com.gateflux.mangement.dto.RequestDto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRquest{

    @NotBlank
    private String username;

    @NotBlank
    private String password;
}