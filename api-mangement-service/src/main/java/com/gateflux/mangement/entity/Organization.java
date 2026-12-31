package com.gateflux.mangement.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table(name = "organizations")
public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String slug;
    @Enumerated(EnumType.STRING)
    private OrganizationStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime deletedAt;

    public Organization(String name, String slug, OrganizationStatus status, LocalDateTime createdAt, LocalDateTime updatedAt,LocalDateTime deletedAt) {
        this.name=name;
        this.slug=slug;
        this.status=status;
        this.createdAt=createdAt;
        this.updatedAt=updatedAt;
        this.deletedAt=deletedAt;
    }
}
