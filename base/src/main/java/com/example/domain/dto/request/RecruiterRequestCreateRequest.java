package com.example.domain.dto.request;

import com.example.constant.RecruiterRequestType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class RecruiterRequestCreateRequest {

    @NotNull(message = "Recruiter request type is required")
    public RecruiterRequestType type;

    public Long companyId;

    @NotBlank(message = "Reason is required")
    public String reason;
}
