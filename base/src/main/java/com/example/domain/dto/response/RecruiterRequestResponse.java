package com.example.domain.dto.response;

import com.example.constant.RecruiterRequestStatus;
import com.example.constant.RecruiterRequestType;

import java.time.LocalDateTime;

public class RecruiterRequestResponse {
    public Long id;
    public Long candidateId;
    public String candidateName;
    public String candidateEmail;
    public Long companyId;
    public String companyName;
    public RecruiterRequestType type;
    public RecruiterRequestStatus status;
    public String reason;
    public String adminNote;
    public Long reviewedById;
    public String reviewedByName;
    public LocalDateTime reviewedAt;
    public LocalDateTime createdDate;
}
