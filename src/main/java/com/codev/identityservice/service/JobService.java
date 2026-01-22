package com.codev.identityservice.service;

import java.util.List;

import jakarta.persistence.criteria.JoinType;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.data.jpa.domain.Specification;

import com.codev.identityservice.dto.request.JobCreationRequest;
import com.codev.identityservice.dto.request.JobUpdateRequest;
import com.codev.identityservice.dto.response.JobResponse;
import com.codev.identityservice.entity.Industry;
import com.codev.identityservice.entity.Job;
import com.codev.identityservice.exception.AppException;
import com.codev.identityservice.exception.ErrorCode;
import com.codev.identityservice.mapper.JobMapper;
import com.codev.identityservice.repository.IndustryRepository;
import com.codev.identityservice.repository.JobRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class JobService {

    JobRepository jobRepository;
    IndustryRepository industryRepository;
    JobMapper jobMapper;

    @PreAuthorize("hasRole('ADMIN')")
    public JobResponse create(JobCreationRequest request) {
        Job job = jobMapper.toJob(request);
        job.setIndustry(resolveIndustryOrNull(request.getIndustryId()));
        return jobMapper.toJobResponse(jobRepository.save(job));
    }

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public List<JobResponse> getAll() {
        return jobRepository.findAll().stream().map(jobMapper::toJobResponse).toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public List<JobResponse> search(String keyword, String industryId, String region) {
        Specification<Job> spec = Specification.where(null);

        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("title")), like),
                    cb.like(cb.lower(root.get("description")), like)));
        }

        if (region != null && !region.isBlank()) {
            String normalizedRegion = region.trim().toLowerCase();
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("region")), normalizedRegion));
        }

        if (industryId != null && !industryId.isBlank()) {
            String normalizedIndustryId = industryId.trim();
            spec = spec.and((root, query, cb) -> cb.equal(
                    root.join("industry", JoinType.LEFT).get("id"),
                    normalizedIndustryId));
        }

        return jobRepository.findAll(spec).stream().map(jobMapper::toJobResponse).toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public JobResponse getById(String jobId) {
        return jobMapper.toJobResponse(getJobOrThrow(jobId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public JobResponse update(String jobId, JobUpdateRequest request) {
        Job job = getJobOrThrow(jobId);
        jobMapper.updateJob(job, request);
        job.setIndustry(resolveIndustryOrNull(request.getIndustryId()));
        return jobMapper.toJobResponse(jobRepository.save(job));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void delete(String jobId) {
        if (!jobRepository.existsById(jobId)) {
            throw new AppException(ErrorCode.JOB_NOT_EXISTED);
        }
        jobRepository.deleteById(jobId);
    }

    private Job getJobOrThrow(String jobId) {
        return jobRepository.findById(jobId).orElseThrow(() -> new AppException(ErrorCode.JOB_NOT_EXISTED));
    }

    private Industry resolveIndustryOrNull(String industryId) {
        if (industryId == null || industryId.isBlank()) {
            return null;
        }
        return industryRepository.findById(industryId)
                .orElseThrow(() -> new AppException(ErrorCode.INDUSTRY_NOT_EXISTED));
    }
}
