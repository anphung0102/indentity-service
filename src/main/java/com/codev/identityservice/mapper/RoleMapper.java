package com.codev.identityservice.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.codev.identityservice.dto.request.RoleRequest;
import com.codev.identityservice.dto.response.RoleResponse;
import com.codev.identityservice.entity.Role;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    @Mapping(target = "permissions", ignore = true)
    Role toRole(RoleRequest request);

    RoleResponse toRoleResponse(Role role);
}
