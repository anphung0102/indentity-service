package com.codev.identityservice.mapper;

import org.mapstruct.Mapper;

import com.codev.identityservice.dto.request.PermissionRequest;
import com.codev.identityservice.dto.response.PermissionResponse;
import com.codev.identityservice.entity.Permission;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    Permission toPermission(PermissionRequest request);

    PermissionResponse toPermissionResponse(Permission permission);
}
