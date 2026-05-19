package com.example.repository;

import com.example.constant.RecruiterRequestStatus;
import com.example.constant.RecruiterRequestType;
import com.example.domain.entity.RecruiterRequest;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Parameters;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class RecruiterRequestRepository implements PanacheRepository<RecruiterRequest> {

    public boolean existsPendingByCandidateId(Long candidateId) {
        return count("candidate.id = ?1 AND status = ?2", candidateId, RecruiterRequestStatus.PENDING) > 0;
    }

    public Optional<RecruiterRequest> findLatestByCandidateId(Long candidateId) {
        return find("candidate.id = ?1", Sort.by("createdDate", Sort.Direction.Descending), candidateId)
                .firstResultOptional();
    }

    public List<RecruiterRequest> findByCompanyId(Long companyId, int offset, int limit) {
        return find("targetCompany.id = ?1 AND type = ?2",
                Sort.by("createdDate", Sort.Direction.Descending), companyId, RecruiterRequestType.JOIN_COMPANY)
                .range(offset, offset + limit - 1)
                .list();
    }

    public long countByCompanyId(Long companyId) {
        return count("targetCompany.id = ?1 AND type = ?2", companyId, RecruiterRequestType.JOIN_COMPANY);
    }

    public List<RecruiterRequest> findWithFilter(RecruiterRequestStatus status, RecruiterRequestType type,
                                                 int offset, int limit) {
        Parameters params = new Parameters();
        String query = buildQuery(status, type, params);
        return find(query, Sort.by("createdDate", Sort.Direction.Descending), params)
                .range(offset, offset + limit - 1)
                .list();
    }

    public long countWithFilter(RecruiterRequestStatus status, RecruiterRequestType type) {
        Parameters params = new Parameters();
        String query = buildQuery(status, type, params);
        return count(query, params);
    }

    private String buildQuery(RecruiterRequestStatus status, RecruiterRequestType type, Parameters params) {
        StringBuilder query = new StringBuilder("1 = 1");
        if (status != null) {
            query.append(" AND status = :status");
            params.and("status", status);
        }
        if (type != null) {
            query.append(" AND type = :type");
            params.and("type", type);
        }
        return query.toString();
    }
}
