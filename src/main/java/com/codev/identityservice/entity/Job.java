package com.codev.identityservice.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.EnumType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "JOBS")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(name = "TITLE", nullable = false, length = 255)
    String title;

    @Column(name = "DESCRIPTION", nullable = false, length = 4000)
    String description;

    @Column(name = "REGION", nullable = false, length = 255)
    String region;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "INDUSTRY_ID")
    Industry industry;

    @Column(name = "SALARY", nullable = false, precision = 19, scale = 2)
    BigDecimal salary;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 20)
    JobStatus status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "JOB_REQUIRED_SKILLS", joinColumns = @JoinColumn(name = "JOB_ID"))
    @Column(name = "SKILL", nullable = false, length = 255)
    Set<String> requiredSkills;

    @Column(name = "EXPIRY_DATE", nullable = false)
    LocalDate expiryDate;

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
}
