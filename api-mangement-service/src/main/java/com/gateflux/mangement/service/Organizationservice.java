package com.gateflux.mangement.service;

import com.gateflux.mangement.Repository.MangementUsersRepository;
import com.gateflux.mangement.Repository.OrganizationRepository;
import com.gateflux.mangement.Repository.RoleRepository;
import com.gateflux.mangement.dto.RequestDto.OrganizationRequest;
import com.gateflux.mangement.dto.RequestDto.OrganizationStatusRequest;
import com.gateflux.mangement.dto.RequestDto.TenantAdminRequest;
import com.gateflux.mangement.dto.ResponseDto.OrganizationResponse;
import com.gateflux.mangement.dto.ResponseDto.TenantAdminResponse;
import com.gateflux.mangement.entity.Mangement_users;
import com.gateflux.mangement.entity.Organization;
import com.gateflux.mangement.entity.OrganizationStatus;
import com.gateflux.mangement.entity.Role;
import com.gateflux.mangement.exception.ApiException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class Organizationservice {
    private MangementUsersRepository mangementUsersRepository;
    private RoleRepository roleRepository;
    private OrganizationRepository organizationRepository;
    private PasswordEncoder passwordEncoder;
    public Organizationservice(MangementUsersRepository mangementUsersRepository,RoleRepository roleRepository,OrganizationRepository organizationRepository,PasswordEncoder passwordEncoder) {
    this.mangementUsersRepository=mangementUsersRepository;
    this.roleRepository=roleRepository;
    this.organizationRepository=organizationRepository;
    this.passwordEncoder=passwordEncoder;
    }
    @Transactional
    public OrganizationResponse create(@Valid OrganizationRequest request) {
            long startedAt = System.nanoTime();
            checkUnique(request.getName(), request.getSlug(), null);

            Organization organization = new Organization();
            organization.setName(request.getName());
            organization.setSlug(request.getSlug());
            organization.setStatus(OrganizationStatus.PENDING);
            organization.setCreatedAt(LocalDateTime.now());
            organization.setUpdatedAt(LocalDateTime.now());

            organizationRepository.save(organization);

            return OrganizationResponse.from(organization);
        }

        @Transactional
        public List<OrganizationResponse> findAll() {
            List<OrganizationResponse> response = new ArrayList<OrganizationResponse>();

            for(Organization organization :
                    organizationRepository.findAllByStatusNot(OrganizationStatus.DELETED)) {
                response.add(OrganizationResponse.from(organization));
            }
            return response;
        }

        @Transactional
        public OrganizationResponse findById(Long id) {
            return OrganizationResponse.from(getOrganization(id));
        }

        @Transactional
        public OrganizationResponse update(Long id, OrganizationRequest request) {
            long startedAt = System.nanoTime();
            Organization organization = getOrganization(id);

            checkUnique(request.getName(), request.getSlug(), id);

            organization.setName(request.getName());
            organization.setSlug(request.getSlug());
            organization.setUpdatedAt(LocalDateTime.now());

            return OrganizationResponse.from(organization);
        }

        @Transactional
        public OrganizationResponse changeStatus(Long id, @Valid OrganizationStatusRequest request) {

            long startedAt = System.nanoTime();
            Organization organization = getOrganization(id);

            if(request.getStatus() == OrganizationStatus.DELETED) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Use DELETE to soft-delete an organization");
            }

            organization.setStatus(request.getStatus());
            organization.setUpdatedAt(LocalDateTime.now());

            return OrganizationResponse.from(organization);
        }

        @Transactional
        public void delete(Long id) {
            long startedAt = System.nanoTime();

            Organization organization = getOrganization(id);
            organization.setStatus(OrganizationStatus.DELETED);
            organization.setDeletedAt(LocalDateTime.now());
            organization.setUpdatedAt(LocalDateTime.now());
        }

    private Organization getOrganization(Long id) {
        return organizationRepository.findByIdAndStatusNot(id, OrganizationStatus.DELETED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Organization not found"));
    }
    private void checkUnique(String name, String slug, Long currentId) {
        if(organizationRepository.existsByNameIgnoreCase(name)) {
            Organization current = currentId == null ?
                    null : organizationRepository.findById(currentId).orElse(null);

            if(current == null || !current.getName().equalsIgnoreCase(name)) {
                throw new ApiException(HttpStatus.CONFLICT, "Organization name already exists");
            }
        }

        if(organizationRepository.existsBySlugIgnoreCase(slug)) {
            Organization current = currentId == null ?
                    null : organizationRepository.findById(currentId).orElse(null);

            if(current == null || !current.getSlug().equalsIgnoreCase(slug)) {
                throw new ApiException(HttpStatus.CONFLICT, "Organization slug already exists");
            }
        }
    }

    @Transactional
    public TenantAdminResponse createTenantAdmin(Long organizationId, TenantAdminRequest request) {
        long startedAt = System.nanoTime();
        Organization organization = getOrganization(organizationId);

        if(mangementUsersRepository.findByOrganizationId(organizationId).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This organization already has a tenant administrator");
        }

        if(mangementUsersRepository.existsByUsername(request.getUsername())) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already exists");
        }

        Role role = roleRepository.findByName("TENANT_ADMIN")
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "TENANT_ADMIN role is missing"));

        Mangement_users user = new Mangement_users();
        user.setOrganization(organization);
        user.setRoles(role);
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(request.isEnabled());
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        mangementUsersRepository.save(user);
        return TenantAdminResponse.from(user);
    }

    @Transactional
    public TenantAdminResponse getTenantAdmin(Long organizationId) {
        return TenantAdminResponse.from(getTenantAdminEntity(organizationId));
    }

    @Transactional
    public TenantAdminResponse updateTenantAdmin(Long organizationId, TenantAdminRequest request) {
        long startedAt = System.nanoTime();
        Mangement_users user = getTenantAdminEntity(organizationId);

        if(!user.getUsername().equals(request.getUsername())
                && mangementUsersRepository.existsByUsername(request.getUsername())) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already exists");
        }

        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(request.isEnabled());
        user.setUpdatedAt(LocalDateTime.now());

        return TenantAdminResponse.from(user);
    }

    @Transactional
    public void deleteTenantAdmin(Long organizationId) {
        long startedAt = System.nanoTime();

        Mangement_users user = getTenantAdminEntity(organizationId);

        mangementUsersRepository.delete(user);
    }

    private Mangement_users getTenantAdminEntity(Long organizationId) {
        getOrganization(organizationId);
        return mangementUsersRepository.findByOrganizationId(organizationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tenant administrator not found"));
    }
}
