package com.gateflux.mangement.service;

import com.gateflux.mangement.dto.ResponseDto.HealthResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.query.JpqlQueryBuilder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HealthService {

    private final JdbcTemplate jdbcTemplate;
    public String  getHealth(){
        String dataBaseStatus = "down";
        try{
          Integer result =   jdbcTemplate.queryForObject("select 1" , Integer.class);
          if (Integer.valueOf(result).equals(1)){
              dataBaseStatus="UP";
          }
        } catch (Exception ex){
            System.out.println("database is down : " + ex.getMessage());
        }

        return dataBaseStatus;
    }
}
