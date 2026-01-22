package com.codev.identityservice.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.codev.identityservice.IdentityServiceApplication;
import com.codev.identityservice.entity.Job;
import com.codev.identityservice.entity.JobStatus;
import com.codev.identityservice.repository.JobRepository;

@SpringBootTest(classes = IdentityServiceApplication.class)
@ActiveProfiles("test-oracle")
@EnabledIfSystemProperty(named = "runOracleIT", matches = "true")
class OracleJobRepositoryIT {

    @Autowired
    private JobRepository jobRepository;

    @Test
    void saveAndLoadJob_oracle_smoke() {
        Job job = Job.builder()
                .title("Java Developer")
                .description("Build APIs")
                .region("HCM")
                .salary(new BigDecimal("1000.00"))
                .status(JobStatus.OPEN)
                .requiredSkills(Set.of("Java", "Spring"))
                .expiryDate(LocalDate.now().plusDays(30))
                .build();

        Job saved = jobRepository.save(job);
        Job loaded = jobRepository.findById(saved.getId()).orElseThrow();

        assertThat(loaded.getTitle()).isEqualTo("Java Developer");
        assertThat(loaded.getStatus()).isEqualTo(JobStatus.OPEN);
        assertThat(loaded.getRequiredSkills()).contains("Java");
    }
}
