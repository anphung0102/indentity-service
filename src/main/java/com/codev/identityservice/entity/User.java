package com.codev.identityservice.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import jakarta.persistence.*;

import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "APP_USERS")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(name = "USERNAME", unique = true, length = 255)
    String username;

    @Column(name = "PASSWORD", length = 255)
    String password;

    @Column(name = "FIRST_NAME", length = 255)
    String firstName;

    @Column(name = "LAST_NAME", length = 255)
    String lastName;

    LocalDate dob;

    @Column(name = "EMAIL", unique = true, length = 255)
    String email;

    @Column(name = "PHONE", length = 20)
    String phone;

    @Column(name = "STATUS", length = 50)
    String status;

    @CreatedDate
    @Column(name = "CREATED_AT", updatable = false)
    LocalDateTime createdAt;

    @CreatedBy
    @Column(name = "CREATED_BY", updatable = false, length = 255)
    String createdBy;

    @LastModifiedDate
    @Column(name = "UPDATED_AT")
    LocalDateTime updatedAt;

    @LastModifiedBy
    @Column(name = "UPDATED_BY", length = 255)
    String updatedBy;

    @ManyToMany
    Set<Role> roles;
}