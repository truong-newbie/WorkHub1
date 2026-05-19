package com.example.mapper;

import com.example.domain.dto.response.RecruiterRequestResponse;
import com.example.domain.entity.RecruiterRequest;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class RecruiterRequestMapper {

    public RecruiterRequestResponse toDto(RecruiterRequest request) {
        if (request == null) {
            return null;
        }

        RecruiterRequestResponse response = new RecruiterRequestResponse();
        response.id = request.id;
        response.candidateId = request.candidate != null ? request.candidate.id : null;
        response.candidateName = request.candidate != null ? request.candidate.username : null;
        response.candidateEmail = request.candidate != null ? request.candidate.email : null;
        response.companyId = request.targetCompany != null ? request.targetCompany.id : null;
        response.companyName = request.targetCompany != null ? request.targetCompany.name : null;
        response.type = request.type;
        response.status = request.status;
        response.reason = request.reason;
        response.adminNote = request.adminNote;
        response.reviewedById = request.reviewedBy != null ? request.reviewedBy.id : null;
        response.reviewedByName = request.reviewedBy != null ? request.reviewedBy.username : null;
        response.reviewedAt = request.reviewedAt;
        response.createdDate = request.createdDate;
        return response;
    }

    public List<RecruiterRequestResponse> toDtoList(List<RecruiterRequest> requests) {
        if (requests == null) {
            return null;
        }
        return requests.stream().map(this::toDto).collect(Collectors.toList());
    }
}
