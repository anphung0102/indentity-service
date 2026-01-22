package com.codev.identityservice.dto.request;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;

import com.codev.identityservice.validator.DobConstraint;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserUpdateRequest {
    String password;
    String firstName;
    String lastName;

    @DobConstraint(min = 18, message = "INVALID_DOB")
    LocalDate dob;

    @Email(message = "INVALID_EMAIL")
    String email;

    @Pattern(regexp = "^[0-9]{10,15}$", message = "INVALID_PHONE")
    String phone;

    @Pattern(regexp = "^(ACTIVE|INACTIVE|SUSPENDED)$", message = "INVALID_STATUS")
    String status;

    List<String> roles;
}
