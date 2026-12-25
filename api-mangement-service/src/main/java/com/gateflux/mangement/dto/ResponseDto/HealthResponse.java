package com.gateflux.mangement.dto.ResponseDto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@AllArgsConstructor
public class HealthResponse {

    private String serverStatus;
    private String DatabaseStatus;
    private LocalDateTime dateTime;


}
