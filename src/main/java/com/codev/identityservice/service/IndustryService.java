package com.codev.identityservice.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import com.codev.identityservice.dto.request.IndustryCreationRequest;
import com.codev.identityservice.dto.request.IndustryUpdateRequest;
import com.codev.identityservice.dto.response.IndustryNodeResponse;
import com.codev.identityservice.dto.response.IndustryResponse;
import com.codev.identityservice.entity.Industry;
import com.codev.identityservice.exception.AppException;
import com.codev.identityservice.exception.ErrorCode;
import com.codev.identityservice.mapper.IndustryMapper;
import com.codev.identityservice.repository.IndustryRepository;
import com.codev.identityservice.repository.JobRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IndustryService {

    IndustryRepository industryRepository;
    JobRepository jobRepository;
    IndustryMapper industryMapper;

    @PreAuthorize("hasRole('ADMIN')")
    public IndustryResponse create(IndustryCreationRequest request) {
        Industry industry = Industry.builder().name(request.getName()).build();
        industry.setParent(resolveParentOrNull(request.getParentId()));
        return industryMapper.toIndustryResponse(industryRepository.save(industry));
    }

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public List<IndustryResponse> getAll() {
        return industryRepository.findAll().stream().map(industryMapper::toIndustryResponse).toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public List<IndustryNodeResponse> getTree() {
        List<Industry> all = industryRepository.findAll();

        Map<String, IndustryNodeResponse> nodes = new HashMap<>();
        for (Industry industry : all) {
            IndustryNodeResponse node = IndustryNodeResponse.builder()
                    .id(industry.getId())
                    .name(industry.getName())
                    .parentId(industry.getParent() != null ? industry.getParent().getId() : null)
                    .children(new ArrayList<>())
                    .build();
            nodes.put(industry.getId(), node);
        }

        List<IndustryNodeResponse> roots = new ArrayList<>();
        for (Industry industry : all) {
            IndustryNodeResponse node = nodes.get(industry.getId());
            if (industry.getParent() == null) {
                roots.add(node);
            } else {
                IndustryNodeResponse parentNode = nodes.get(industry.getParent().getId());
                if (parentNode != null) {
                    parentNode.getChildren().add(node);
                } else {
                    roots.add(node);
                }
            }
        }

        return roots;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public IndustryResponse update(String industryId, IndustryUpdateRequest request) {
        Industry industry = getIndustryOrThrow(industryId);
        industry.setName(request.getName());
        industry.setParent(resolveParentOrNull(request.getParentId()));
        return industryMapper.toIndustryResponse(industryRepository.save(industry));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void delete(String industryId) {
        if (!industryRepository.existsById(industryId)) {
            throw new AppException(ErrorCode.INDUSTRY_NOT_EXISTED);
        }
        if (industryRepository.existsByParent_Id(industryId)) {
            throw new AppException(ErrorCode.INDUSTRY_HAS_CHILDREN);
        }
        if (jobRepository.existsByIndustry_Id(industryId)) {
            throw new AppException(ErrorCode.INDUSTRY_IN_USE);
        }
        industryRepository.deleteById(industryId);
    }

    private Industry getIndustryOrThrow(String industryId) {
        return industryRepository.findById(industryId)
                .orElseThrow(() -> new AppException(ErrorCode.INDUSTRY_NOT_EXISTED));
    }

    private Industry resolveParentOrNull(String parentId) {
        if (parentId == null || parentId.isBlank()) {
            return null;
        }
        return industryRepository.findById(parentId)
                .orElseThrow(() -> new AppException(ErrorCode.INDUSTRY_PARENT_NOT_EXISTED));
    }
}
