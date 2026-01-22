package com.codev.identityservice.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import com.codev.identityservice.entity.JobStatus;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class JobCreationRequest {

    @NotBlank(message = "JOB_TITLE_INVALID")
    @Size(max = 255, message = "JOB_TITLE_INVALID")
    String title;

    @NotBlank(message = "JOB_DESCRIPTION_INVALID")
    @Size(max = 4000, message = "JOB_DESCRIPTION_INVALID")
    String description;

    @NotBlank(message = "JOB_REGION_INVALID")
    @Size(max = 255, message = "JOB_REGION_INVALID")
    String region;

    @Size(max = 36, message = "JOB_INDUSTRY_INVALID")
    String industryId;

    @NotNull(message = "JOB_SALARY_INVALID")
    @PositiveOrZero(message = "JOB_SALARY_INVALID")
    BigDecimal salary;

    @NotNull(message = "JOB_STATUS_INVALID")
    JobStatus status;

    @NotEmpty(message = "JOB_SKILLS_INVALID")
    Set<@NotBlank(message = "JOB_SKILLS_INVALID") @Size(max = 255, message = "JOB_SKILLS_INVALID") String> requiredSkills;

    @NotNull(message = "JOB_EXPIRY_INVALID")
    @FutureOrPresent(message = "JOB_EXPIRY_INVALID")
    LocalDate expiryDate;
}
