package com.codev.identityservice.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.codev.identityservice.dto.response.IndustryNodeResponse;
import com.codev.identityservice.dto.response.IndustryResponse;
import com.codev.identityservice.entity.Industry;

@Mapper(componentModel = "spring")
public interface IndustryMapper {

    @Mapping(target = "parentId", expression = "java(industry.getParent() != null ? industry.getParent().getId() : null)")
    IndustryResponse toIndustryResponse(Industry industry);

    @Mapping(target = "parentId", expression = "java(industry.getParent() != null ? industry.getParent().getId() : null)")
    @Mapping(target = "children", ignore = true)
    IndustryNodeResponse toIndustryNodeResponse(Industry industry);
}
