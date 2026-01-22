package com.codev.identityservice.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.codev.identityservice.dto.request.JobCreationRequest;
import com.codev.identityservice.dto.request.JobUpdateRequest;
import com.codev.identityservice.dto.response.JobResponse;
import com.codev.identityservice.entity.Job;

@Mapper(componentModel = "spring")
public interface JobMapper {
    @Mapping(target = "industry", ignore = true)
    Job toJob(JobCreationRequest request);

    @Mapping(target = "industryId", source = "industry.id")
    @Mapping(target = "industryName", source = "industry.name")
    JobResponse toJobResponse(Job job);

    @Mapping(target = "industry", ignore = true)
    void updateJob(@MappingTarget Job job, JobUpdateRequest request);
}
