package com.codev.identityservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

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
public class IndustryCreationRequest {

    @NotBlank(message = "INDUSTRY_NAME_INVALID")
    @Size(max = 255, message = "INDUSTRY_NAME_INVALID")
    String name;

    String parentId;
}
