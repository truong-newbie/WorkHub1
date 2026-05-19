package com.example.domain.entity;

import com.example.constant.CandidateLevel;
import com.example.constant.EmploymentType;
import com.example.constant.WorkMode;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "tbl_candidate_job_preferences",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_candidate_job_preference_candidate", columnNames = "candidate_id")
        }
)
public class CandidateJobPreference extends PanacheEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    public User candidate;

    @Column(nullable = false)
    public String desiredJobTitle;

    @Column(nullable = false)
    public String preferredLocation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public WorkMode workMode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public EmploymentType employmentType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public CandidateLevel candidateLevel;

    public Integer experienceYears;

    public BigDecimal expectedSalaryMin;

    public BigDecimal expectedSalaryMax;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "tbl_candidate_job_preference_skills",
            joinColumns = @JoinColumn(name = "preference_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    public Set<Skill> skills = new HashSet<>();

    @Column(nullable = false, updatable = false)
    public LocalDateTime createdAt;

    @Column(nullable = false)
    public LocalDateTime updatedAt;

    @Column
    public Long createdBy;

    @Column
    public Long updatedBy;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
