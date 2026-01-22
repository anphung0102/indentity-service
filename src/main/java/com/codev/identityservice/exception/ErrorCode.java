package com.codev.identityservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

import lombok.Getter;

@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999, "Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_KEY(1001, "Uncategorized error", HttpStatus.BAD_REQUEST),
    USER_EXISTED(1002, "User existed", HttpStatus.BAD_REQUEST),
    USERNAME_INVALID(1003, "Username must be at least {min} characters", HttpStatus.BAD_REQUEST),
    INVALID_PASSWORD(1004, "Password must be at least {min} characters", HttpStatus.BAD_REQUEST),
    USER_NOT_EXISTED(1005, "User not existed", HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(1006, "Unauthenticated", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(1007, "You do not have permission", HttpStatus.FORBIDDEN),
    INVALID_DOB(1008, "Your age must be at least {min}", HttpStatus.BAD_REQUEST),
    EMAIL_EXISTED(1009, "Email existed", HttpStatus.BAD_REQUEST),
    INVALID_PHONE(1010, "Phone number must be 10-15 digits", HttpStatus.BAD_REQUEST),

    JOB_NOT_EXISTED(1100, "Job not existed", HttpStatus.NOT_FOUND),
    JOB_TITLE_INVALID(1101, "Job title is required", HttpStatus.BAD_REQUEST),
    JOB_DESCRIPTION_INVALID(1102, "Job description is required", HttpStatus.BAD_REQUEST),
    JOB_REGION_INVALID(1103, "Job region is required", HttpStatus.BAD_REQUEST),
    JOB_EXPIRY_INVALID(1104, "Expiry date must be today or later", HttpStatus.BAD_REQUEST),
    JOB_SALARY_INVALID(1105, "Salary must be >= 0", HttpStatus.BAD_REQUEST),
    JOB_STATUS_INVALID(1106, "Job status is required", HttpStatus.BAD_REQUEST),
    JOB_SKILLS_INVALID(1107, "Required skills must not be empty", HttpStatus.BAD_REQUEST),
    JOB_INDUSTRY_INVALID(1108, "Industry id is invalid", HttpStatus.BAD_REQUEST),

    INDUSTRY_NOT_EXISTED(1200, "Industry not existed", HttpStatus.NOT_FOUND),
    INDUSTRY_NAME_INVALID(1201, "Industry name is required", HttpStatus.BAD_REQUEST),
    INDUSTRY_PARENT_NOT_EXISTED(1202, "Parent industry not existed", HttpStatus.BAD_REQUEST),
    INDUSTRY_HAS_CHILDREN(1203, "Industry has children", HttpStatus.BAD_REQUEST),
    INDUSTRY_IN_USE(1204, "Industry is in use by jobs", HttpStatus.BAD_REQUEST),

    ;

    ErrorCode(int code, String message, HttpStatusCode statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }

    private final int code;
    private final String message;
    private final HttpStatusCode statusCode;
}
