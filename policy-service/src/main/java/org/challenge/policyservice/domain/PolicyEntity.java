package org.challenge.policyservice.domain;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("policies")
@Getter
@Setter
public class PolicyEntity {
    @Id
    private Long id;

    @Column("policy_number")
    private String policyNumber;

    @Column("document_number")
    private String documentNumber;

    @Column("policy_type")
    private PolicyType policyType;

    private PolicyStatus status;

    @Column("created_at")
    private Instant createdAt;

    public PolicyEntity() {}

    public PolicyEntity(Long id, String policyNumber, String documentNumber, PolicyStatus status, Instant createdAt) {
        this.id = id;
        this.policyNumber = policyNumber;
        this.documentNumber = documentNumber;
        this.status = status;
        this.createdAt = createdAt;
    }

    public PolicyEntity(Long id, String policyNumber, String documentNumber,PolicyType type, PolicyStatus status, Instant createdAt) {
        this.id = id;
        this.policyNumber = policyNumber;
        this.documentNumber = documentNumber;
        this.policyType = type;
        this.status = status;
        this.createdAt = createdAt;
    }

    public PolicyEntity(String dni, PolicyType policyType) {
    }
}
