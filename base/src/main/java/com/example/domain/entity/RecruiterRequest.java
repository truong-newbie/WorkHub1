package com.example.domain.entity;

import com.example.constant.RecruiterRequestStatus;
import com.example.constant.RecruiterRequestType;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "tbl_recruiter_requests")
public class RecruiterRequest extends PanacheEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    public User candidate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_company_id")
    public Company targetCompany;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public RecruiterRequestType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public RecruiterRequestStatus status;

    @Column(columnDefinition = "TEXT", nullable = false)
    public String reason;

    @Column(columnDefinition = "TEXT")
    public String adminNote;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_id")
    public User reviewedBy;

    @Column
    public LocalDateTime reviewedAt;

    @Column(nullable = false, updatable = false)
    public LocalDateTime createdDate;

    @Column(nullable = false)
    public LocalDateTime lastModifiedDate;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdDate = now;
        this.lastModifiedDate = now;
        if (status == null) {
            status = RecruiterRequestStatus.PENDING;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.lastModifiedDate = LocalDateTime.now();
    }
}
