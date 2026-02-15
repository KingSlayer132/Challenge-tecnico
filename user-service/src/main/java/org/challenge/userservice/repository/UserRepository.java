package org.challenge.userservice.repository;

import org.challenge.userservice.domain.UserEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface UserRepository extends ReactiveCrudRepository<UserEntity, Long> {
    Mono<UserEntity> findByDocumentNumber(String documentNumber);
}
