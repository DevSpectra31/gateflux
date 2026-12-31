package com.gateflux.mangement.service;

import com.gateflux.mangement.Repository.MangementUsersRepository;
import com.gateflux.mangement.dto.RequestDto.LoginRequest;
import com.gateflux.mangement.dto.ResponseDto.LoginResponse;
import com.gateflux.mangement.entity.Mangement_users;
import com.gateflux.mangement.entity.OrganizationStatus;
import com.gateflux.mangement.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthenicationService {

    private final MangementUsersRepository mangementUsersRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final long expiryinseconds;

    public AuthenicationService(
            MangementUsersRepository mangementUsersRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder,
            @Value("${security.jwt.expiryinseconds}") long expiryinseconds) {

        this.passwordEncoder = passwordEncoder;
        this.mangementUsersRepository = mangementUsersRepository;
        this.jwtEncoder = jwtEncoder;
        this.expiryinseconds = expiryinseconds;
    }

    @Transactional(readOnly = true)
    public LoginResponse loginResponse(LoginRequest loginRequest) {

        System.out.println("========== LOGIN STARTED ==========");

        // Step 1: Check incoming request
        System.out.println("[DEBUG] Login service reached");

        System.out.println("[DEBUG] Username: "
                + loginRequest.getUsername());

        // Step 2: Find user in database
        System.out.println("[DEBUG] Searching user in database...");

        Mangement_users user = (Mangement_users)
                mangementUsersRepository
                        .findByUsername(loginRequest.getUsername())
                        .orElseThrow(() -> {
                            System.out.println("[ERROR] User not found");
                            return invalidCredentials();
                        });

        System.out.println("[SUCCESS] User found in database");

        // Step 3: Check account status
        System.out.println("[DEBUG] Account enabled: "
                + user.isEnabled());

        if (!user.isEnabled()) {
            System.out.println("[ERROR] Account is disabled");
            throw invalidCredentials();
        }

        // Step 4: Verify password
        System.out.println("[DEBUG] Verifying password...");

        boolean passwordMatches = passwordEncoder.matches(
                loginRequest.getPassword(),
                user.getPasswordHash()
        );

        System.out.println("[DEBUG] Password matches: "
                + passwordMatches);

        if (!passwordMatches) {
            System.out.println("[ERROR] Password mismatch");
            throw invalidCredentials();
        }

        System.out.println("[SUCCESS] Password verified");

        // Step 5: Check organization status
        if (user.getOrganization() != null) {

            System.out.println("[DEBUG] Organization ID: "
                    + user.getOrganization().getId());

            System.out.println("[DEBUG] Organization status: "
                    + user.getOrganization().getStatus());

            if (user.getOrganization().getStatus()
                    != OrganizationStatus.ACTIVE) {

                System.out.println("[ERROR] Organization is inactive");

                throw new ApiException(
                        HttpStatus.FORBIDDEN,
                        "The application is not active"
                );
            }

        } else {
            System.out.println("[DEBUG] No organization assigned");
        }

        // Step 6: Extract user role
        Instant issuedAt = Instant.now();

        String role = user.getRoles().getName();

        Long organizationId = user.getOrganization() == null
                ? null
                : user.getOrganization().getId();

        System.out.println("[DEBUG] User role: " + role);
        System.out.println("[DEBUG] Organization ID: " + organizationId);

        // Step 7: Build JWT claims
        System.out.println("[DEBUG] Building JWT claims...");

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer("gatekeeper-api-management")
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plusSeconds(expiryinseconds))
                .subject(user.getUsername())
                .claim("role", role);

        if (organizationId != null) {
            claims.claim("organizationId", organizationId);
        }

        // Step 8: Generate JWT
        System.out.println("[DEBUG] Generating JWT token...");

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims.build())
        ).getTokenValue();

        System.out.println("[SUCCESS] JWT generated successfully");

        System.out.println("========== LOGIN SUCCESSFUL ==========");

        // Step 9: Return response
        return new LoginResponse(
                token,
                "Bearer",
                expiryinseconds,
                role,
                organizationId
        );
    }

    private ApiException invalidCredentials() {

        System.out.println("========== LOGIN FAILED ==========");

        return new ApiException(
                HttpStatus.UNAUTHORIZED,
                "Incorrect username or password"
        );
    }
}