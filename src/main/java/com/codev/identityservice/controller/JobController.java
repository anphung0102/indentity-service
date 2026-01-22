package com.codev.identityservice.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.codev.identityservice.dto.request.ApiResponse;
import com.codev.identityservice.dto.request.JobCreationRequest;
import com.codev.identityservice.dto.request.JobUpdateRequest;
import com.codev.identityservice.dto.response.JobResponse;
import com.codev.identityservice.service.JobService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class JobController {

    JobService jobService;

    @PostMapping
    ApiResponse<JobResponse> create(@RequestBody @Valid JobCreationRequest request) {
        return ApiResponse.<JobResponse>builder().result(jobService.create(request)).build();
    }

    @GetMapping
    ApiResponse<List<JobResponse>> getAll() {
        return ApiResponse.<List<JobResponse>>builder().result(jobService.getAll()).build();
    }

    @GetMapping("/search")
    ApiResponse<List<JobResponse>> search(
            @RequestParam(name = "q", required = false) String keyword,
            @RequestParam(required = false) String industryId,
            @RequestParam(required = false) String region) {
        return ApiResponse.<List<JobResponse>>builder().result(jobService.search(keyword, industryId, region)).build();
    }

    @GetMapping("/{jobId}")
    ApiResponse<JobResponse> getById(@PathVariable String jobId) {
        return ApiResponse.<JobResponse>builder().result(jobService.getById(jobId)).build();
    }

    @PutMapping("/{jobId}")
    ApiResponse<JobResponse> update(@PathVariable String jobId, @RequestBody @Valid JobUpdateRequest request) {
        return ApiResponse.<JobResponse>builder().result(jobService.update(jobId, request)).build();
    }

    @DeleteMapping("/{jobId}")
    ApiResponse<String> delete(@PathVariable String jobId) {
        jobService.delete(jobId);
        return ApiResponse.<String>builder().result("Job has been deleted").build();
    }
}
