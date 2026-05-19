package com.example.repository;

import com.example.domain.entity.CandidateJobPreference;
import com.example.domain.entity.User;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

@ApplicationScoped
public class CandidateJobPreferenceRepository implements PanacheRepository<CandidateJobPreference> {

    public Optional<CandidateJobPreference> findByCandidateId(Long candidateId) {
        return find("candidate.id = ?1", candidateId).firstResultOptional();
    }

    public boolean existsByCandidateId(Long candidateId) {
        return count("candidate.id = ?1", candidateId) > 0;
    }

    public Optional<CandidateJobPreference> findByCandidate(User candidate) {
        return find("candidate = ?1", candidate).firstResultOptional();
    }
}
