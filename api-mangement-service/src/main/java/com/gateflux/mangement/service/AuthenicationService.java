package com.gateflux.mangement.service;

import com.gateflux.mangement.Repository.MangementUsersRepository;
import com.gateflux.mangement.dto.RequestDto.LoginRquest;
import com.gateflux.mangement.dto.ResponseDto.LoginResponse;
import com.gateflux.mangement.entity.Mangement_users;
import com.gateflux.mangement.entity.OrganizationStatus;
import org.apache.kafka.common.errors.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthenicationService {

    private final MangementUsersRepository mangementUsersRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private long expiryinseconds;

    public AuthenicationService(MangementUsersRepository mangementUsersRepository, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder, @Value("${security.jwt.expiryinseconds}") long expiryinseconds) {
        this.passwordEncoder = passwordEncoder;
        this.mangementUsersRepository = mangementUsersRepository;
        this.jwtEncoder = jwtEncoder;
        this.expiryinseconds = expiryinseconds;
    }


    @Transactional(readOnly = true)
    public LoginResponse loginResponse(LoginRquest loginRquest) {

        Mangement_users user = (Mangement_users) mangementUsersRepository.findByUsername(loginRquest.getUsername())
                .orElseThrow(() -> invalidCredentials());

        if (!user.isEnabled() || !passwordEncoder.matches(loginRquest.getPassword(), user.getPasswordHash())) {
            throw invalidCredentials();
        }

        if (user.getOrganization() != null && user.getOrganization().getStatus() != OrganizationStatus.ACTIVE) {
            throw new ApiException();
        }

        Instant issuedAt = Instant.now();
        String role = String.valueOf(user.getRoles());
        Long organizationId = user.getOrganization() == null ? null : user.getOrganization().getId();

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer("gatekeeper-api-management")
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plusSeconds(expiryinseconds))
                .subject(user.getUsername())
                .claim("role", role);

        if (organizationId != null) {
            claims.claim("organizationId", organizationId);
        }

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims.build())).getTokenValue();

        return new LoginResponse(token, "Bearer", expiryinseconds, role, organizationId);
    }

    private RuntimeException invalidCredentials() {
        return new RuntimeException();
    }
}
