package com.example.service;

import com.example.constant.CompanyStatus;
import com.example.constant.ErrorCode;
import com.example.constant.RecruiterRequestStatus;
import com.example.constant.RecruiterRequestType;
import com.example.constant.RoleConstant;
import com.example.domain.dto.request.RecruiterRequestCreateRequest;
import com.example.domain.dto.request.RecruiterRequestRejectRequest;
import com.example.domain.dto.response.RecruiterRequestResponse;
import com.example.domain.entity.Company;
import com.example.domain.entity.RecruiterRequest;
import com.example.domain.entity.Role;
import com.example.domain.entity.User;
import com.example.exception.AppException;
import com.example.exception.ForbiddenException;
import com.example.mapper.RecruiterRequestMapper;
import com.example.pagination.PageRequest;
import com.example.pagination.PageResponse;
import com.example.pagination.PagingMeta;
import com.example.repository.CompanyRepository;
import com.example.repository.RecruiterRequestRepository;
import com.example.repository.RoleRepository;
import com.example.repository.UserRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class RecruiterRequestService {

    @Inject
    RecruiterRequestRepository recruiterRequestRepository;

    @Inject
    UserRepository userRepository;

    @Inject
    CompanyRepository companyRepository;

    @Inject
    RoleRepository roleRepository;

    @Inject
    RecruiterRequestMapper recruiterRequestMapper;

    @Transactional
    public RecruiterRequestResponse create(RecruiterRequestCreateRequest request, Long currentUserId) {
        User candidate = getCurrentUser(currentUserId);
        requireCandidate(candidate);

        if (recruiterRequestRepository.existsPendingByCandidateId(candidate.id)) {
            throw new AppException(ErrorCode.RECRUITER_REQUEST_PENDING_EXISTS.code,
                    ErrorCode.RECRUITER_REQUEST_PENDING_EXISTS.message);
        }

        Company targetCompany = validateCreateRequest(request);

        RecruiterRequest recruiterRequest = new RecruiterRequest();
        recruiterRequest.candidate = candidate;
        recruiterRequest.targetCompany = targetCompany;
        recruiterRequest.type = request.type;
        recruiterRequest.status = RecruiterRequestStatus.PENDING;
        recruiterRequest.reason = request.reason;

        recruiterRequestRepository.persist(recruiterRequest);
        return recruiterRequestMapper.toDto(recruiterRequest);
    }

    public RecruiterRequestResponse getMyLatest(Long currentUserId) {
        User candidate = getCurrentUser(currentUserId);
        return recruiterRequestRepository.findLatestByCandidateId(candidate.id)
                .map(recruiterRequestMapper::toDto)
                .orElse(null);
    }

    public PageResponse<RecruiterRequestResponse> getAll(RecruiterRequestStatus status, RecruiterRequestType type,
                                                         PageRequest pageRequest) {
        List<RecruiterRequest> requests = recruiterRequestRepository.findWithFilter(
                status, type, pageRequest.getOffset(), pageRequest.getSize());
        long total = recruiterRequestRepository.countWithFilter(status, type);
        return toPageResponse(requests, total, pageRequest);
    }

    public RecruiterRequestResponse getById(Long id) {
        RecruiterRequest request = getRequest(id);
        return recruiterRequestMapper.toDto(request);
    }

    @Transactional
    public RecruiterRequestResponse approveAsAdmin(Long id, Long currentUserId) {
        User reviewer = getCurrentUser(currentUserId);
        requireAdmin(reviewer);
        RecruiterRequest request = getRequest(id);
        ensurePending(request);
        return approve(request, reviewer);
    }

    @Transactional
    public RecruiterRequestResponse rejectAsAdmin(Long id, RecruiterRequestRejectRequest rejectRequest,
                                                  Long currentUserId) {
        User reviewer = getCurrentUser(currentUserId);
        requireAdmin(reviewer);
        RecruiterRequest request = getRequest(id);
        ensurePending(request);
        return reject(request, rejectRequest, reviewer);
    }

    public PageResponse<RecruiterRequestResponse> getCompanyRequests(Long currentUserId, PageRequest pageRequest) {
        User owner = getCurrentUser(currentUserId);
        Company company = getOwnedCompany(owner);
        List<RecruiterRequest> requests = recruiterRequestRepository.findByCompanyId(
                company.id, pageRequest.getOffset(), pageRequest.getSize());
        long total = recruiterRequestRepository.countByCompanyId(company.id);
        return toPageResponse(requests, total, pageRequest);
    }

    @Transactional
    public RecruiterRequestResponse approveAsOwner(Long id, Long currentUserId) {
        User reviewer = getCurrentUser(currentUserId);
        RecruiterRequest request = getRequest(id);
        ensurePending(request);
        requireJoinCompanyOwner(request, reviewer);
        return approve(request, reviewer);
    }

    @Transactional
    public RecruiterRequestResponse rejectAsOwner(Long id, RecruiterRequestRejectRequest rejectRequest,
                                                  Long currentUserId) {
        User reviewer = getCurrentUser(currentUserId);
        RecruiterRequest request = getRequest(id);
        ensurePending(request);
        requireJoinCompanyOwner(request, reviewer);
        return reject(request, rejectRequest, reviewer);
    }

    private Company validateCreateRequest(RecruiterRequestCreateRequest request) {
        if (request.type == RecruiterRequestType.JOIN_COMPANY) {
            if (request.companyId == null) {
                throw new AppException(ErrorCode.RECRUITER_REQUEST_COMPANY_REQUIRED.code,
                        ErrorCode.RECRUITER_REQUEST_COMPANY_REQUIRED.message);
            }
            Company company = companyRepository.findActiveById(request.companyId)
                    .orElseThrow(() -> new AppException(ErrorCode.COMPANY_NOT_FOUND.code,
                            ErrorCode.COMPANY_NOT_FOUND.message));
            ensureCompanyCanAcceptRecruiters(company);
            return company;
        }

        if (request.type == RecruiterRequestType.INDEPENDENT_RECRUITER && request.companyId != null) {
            throw new AppException(ErrorCode.RECRUITER_REQUEST_COMPANY_NOT_ALLOWED.code,
                    ErrorCode.RECRUITER_REQUEST_COMPANY_NOT_ALLOWED.message);
        }

        return null;
    }

    private RecruiterRequestResponse approve(RecruiterRequest request, User reviewer) {
        User candidate = request.candidate;
        Role recruiterRole = roleRepository.findByName(RoleConstant.ROLE_RECRUITER.name())
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND.code, ErrorCode.ROLE_NOT_FOUND.message));

        candidate.role = recruiterRole;
        if (request.type == RecruiterRequestType.JOIN_COMPANY) {
            ensureCompanyCanAcceptRecruiters(request.targetCompany);
            candidate.company = request.targetCompany;
        }

        request.status = RecruiterRequestStatus.APPROVED;
        request.reviewedBy = reviewer;
        request.reviewedAt = LocalDateTime.now();
        recruiterRequestRepository.persist(request);
        userRepository.persist(candidate);
        return recruiterRequestMapper.toDto(request);
    }

    private RecruiterRequestResponse reject(RecruiterRequest request, RecruiterRequestRejectRequest rejectRequest,
                                            User reviewer) {
        request.status = RecruiterRequestStatus.REJECTED;
        request.adminNote = rejectRequest != null ? rejectRequest.adminNote : null;
        request.reviewedBy = reviewer;
        request.reviewedAt = LocalDateTime.now();
        recruiterRequestRepository.persist(request);
        return recruiterRequestMapper.toDto(request);
    }

    private User getCurrentUser(Long currentUserId) {
        if (currentUserId == null) {
            throw new AppException(ErrorCode.UNAUTHORIZED.code, ErrorCode.UNAUTHORIZED.message);
        }
        return userRepository.findActiveById(currentUserId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND.code, ErrorCode.USER_NOT_FOUND.message));
    }

    private RecruiterRequest getRequest(Long id) {
        RecruiterRequest request = recruiterRequestRepository.findById(id);
        if (request == null) {
            throw new AppException(ErrorCode.RECRUITER_REQUEST_NOT_FOUND.code,
                    ErrorCode.RECRUITER_REQUEST_NOT_FOUND.message);
        }
        return request;
    }

    private void requireCandidate(User user) {
        if (hasRole(user, RoleConstant.ROLE_RECRUITER.name())) {
            throw new AppException(ErrorCode.RECRUITER_REQUEST_ALREADY_RECRUITER.code,
                    ErrorCode.RECRUITER_REQUEST_ALREADY_RECRUITER.message);
        }
        if (!hasRole(user, RoleConstant.ROLE_CANDIDATE.name())) {
            throw new ForbiddenException(ErrorCode.FORBIDDEN.code, ErrorCode.FORBIDDEN.message);
        }
    }

    private void requireAdmin(User user) {
        if (!hasRole(user, RoleConstant.ROLE_ADMIN.name())) {
            throw new ForbiddenException(ErrorCode.FORBIDDEN.code, ErrorCode.FORBIDDEN.message);
        }
    }

    private void ensurePending(RecruiterRequest request) {
        if (request.status != RecruiterRequestStatus.PENDING) {
            throw new AppException(ErrorCode.RECRUITER_REQUEST_ALREADY_REVIEWED.code,
                    ErrorCode.RECRUITER_REQUEST_ALREADY_REVIEWED.message);
        }
    }

    private void requireJoinCompanyOwner(RecruiterRequest request, User reviewer) {
        if (request.type != RecruiterRequestType.JOIN_COMPANY) {
            throw new ForbiddenException(ErrorCode.FORBIDDEN.code, ErrorCode.FORBIDDEN.message);
        }
        if (request.targetCompany == null || request.targetCompany.owner == null
                || !request.targetCompany.owner.id.equals(reviewer.id)) {
            throw new ForbiddenException(ErrorCode.FORBIDDEN.code, ErrorCode.FORBIDDEN.message);
        }
    }

    private Company getOwnedCompany(User owner) {
        if (!hasRole(owner, RoleConstant.ROLE_RECRUITER.name())) {
            throw new ForbiddenException(ErrorCode.FORBIDDEN.code, ErrorCode.FORBIDDEN.message);
        }
        return companyRepository.find("owner.id = ?1 AND deleted = false", Sort.by("createdAt", Sort.Direction.Descending), owner.id)
                .firstResultOptional()
                .orElseThrow(() -> new AppException(ErrorCode.COMPANY_OWNER_COMPANY_NOT_FOUND.code,
                        ErrorCode.COMPANY_OWNER_COMPANY_NOT_FOUND.message));
    }

    private void ensureCompanyCanAcceptRecruiters(Company company) {
        if (company == null || company.deleted) {
            throw new AppException(ErrorCode.COMPANY_NOT_FOUND.code, ErrorCode.COMPANY_NOT_FOUND.message);
        }
        if (company.status != CompanyStatus.APPROVED || !Boolean.TRUE.equals(company.verified)
                || !Boolean.TRUE.equals(company.active)) {
            throw new AppException(ErrorCode.COMPANY_NOT_APPROVED.code, ErrorCode.COMPANY_NOT_APPROVED.message);
        }
    }

    private boolean hasRole(User user, String roleName) {
        return user != null && user.role != null && roleName.equals(user.role.name);
    }

    private PageResponse<RecruiterRequestResponse> toPageResponse(List<RecruiterRequest> requests, long total,
                                                                  PageRequest pageRequest) {
        PagingMeta meta = new PagingMeta(
                total,
                (int) Math.ceil((double) total / pageRequest.getSize()),
                pageRequest.getPage(),
                pageRequest.getSize(),
                pageRequest.getSortBy(),
                pageRequest.getDirection()
        );
        return PageResponse.of(meta, recruiterRequestMapper.toDtoList(requests));
    }
}
