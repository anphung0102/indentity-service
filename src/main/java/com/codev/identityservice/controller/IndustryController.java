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
import org.springframework.web.bind.annotation.RestController;

import com.codev.identityservice.dto.request.ApiResponse;
import com.codev.identityservice.dto.request.IndustryCreationRequest;
import com.codev.identityservice.dto.request.IndustryUpdateRequest;
import com.codev.identityservice.dto.response.IndustryNodeResponse;
import com.codev.identityservice.dto.response.IndustryResponse;
import com.codev.identityservice.service.IndustryService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("/industries")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IndustryController {

    IndustryService industryService;

    @PostMapping
    ApiResponse<IndustryResponse> create(@RequestBody @Valid IndustryCreationRequest request) {
        return ApiResponse.<IndustryResponse>builder().result(industryService.create(request)).build();
    }

    @GetMapping
    ApiResponse<List<IndustryResponse>> getAll() {
        return ApiResponse.<List<IndustryResponse>>builder().result(industryService.getAll()).build();
    }

    @GetMapping("/tree")
    ApiResponse<List<IndustryNodeResponse>> getTree() {
        return ApiResponse.<List<IndustryNodeResponse>>builder().result(industryService.getTree()).build();
    }

    @PutMapping("/{industryId}")
    ApiResponse<IndustryResponse> update(@PathVariable String industryId,
            @RequestBody @Valid IndustryUpdateRequest request) {
        return ApiResponse.<IndustryResponse>builder().result(industryService.update(industryId, request)).build();
    }

    @DeleteMapping("/{industryId}")
    ApiResponse<String> delete(@PathVariable String industryId) {
        industryService.delete(industryId);
        return ApiResponse.<String>builder().result("Industry has been deleted").build();
    }
}
