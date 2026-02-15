package org.challenge.policyservice.repository;

import org.challenge.policyservice.domain.PolicyEntity;
import org.challenge.policyservice.domain.PolicyStatus;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PolicyRepository extends ReactiveCrudRepository<PolicyEntity, Long> {
    Mono<PolicyEntity> findByPolicyNumber(String policyNumber);

    Flux<PolicyEntity> findByDocumentNumberAndStatus(String policyNumber, PolicyStatus status);

    Flux<PolicyEntity> findByDocumentNumber(String policyNumber);

}
