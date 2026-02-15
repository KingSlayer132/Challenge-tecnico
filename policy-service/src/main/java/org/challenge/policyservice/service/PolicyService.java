package org.challenge.policyservice.service;

import org.apache.logging.log4j.util.Strings;
import org.challenge.policyservice.domain.PolicyEntity;
import org.challenge.policyservice.domain.PolicyStatus;
import org.challenge.policyservice.domain.PolicyType;
import org.challenge.policyservice.domain.UserStatus;
import org.challenge.policyservice.dto.request.CreatePolicyRequest;
import org.challenge.policyservice.dto.response.PolicyResponse;
import org.challenge.policyservice.dto.response.UserStatusResponse;
import org.challenge.policyservice.exception.PolicyException;
import org.challenge.policyservice.mapper.PolicyMapper;
import org.challenge.policyservice.repository.PolicyRepository;
import org.challenge.policyservice.utils.ConstantesValidaciones;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static org.challenge.policyservice.utils.ConstantesValidaciones.*;

@Service
public class PolicyService {

    private final PolicyRepository repository;
    private final WebClient userWebClient;

    private final Supplier<Instant> now = Instant::now;


    private final Predicate<String> validDni = dni ->
            dni != null && dni.length() == 8 && dni.chars().allMatch(Character::isDigit);

    private final Predicate<PolicyType> validPolicyType = Objects::nonNull;

    private final Predicate<String> notBlank = s -> s != null && !s.trim().isBlank();

    private final Consumer<PolicyEntity> policyCreated = p ->
            System.out.println("Póliza creada: " + p.getPolicyNumber() + " para DNI: " + p.getDocumentNumber());


    public PolicyService(PolicyRepository repository, WebClient userWebClient) {
        this.repository = repository;
        this.userWebClient = userWebClient;
    }

    public Mono<PolicyResponse> createPolicy(CreatePolicyRequest request) {
        String dni = Optional.ofNullable(request.documentNumber())
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .orElseThrow(() -> new PolicyException(DNI_REQUIRED));

        if (!validDni.test(dni)) {
            return Mono.error(new IllegalArgumentException(DNI_INVALID));
        }

        PolicyType policyType = Optional.ofNullable(request.policyType())
                .map(String::trim)
                .filter(notBlank)
                .map(String::toUpperCase)
                .map(PolicyType::valueOf)
                .orElseThrow(() -> new PolicyException(ConstantesValidaciones.POLICY_REQUIRED));

        return fetchUserStatus(dni)
                .flatMap(userStatus -> {
                    if (userStatus.status() != UserStatus.ACTIVE) {
                        return Mono.error(new PolicyException(USER_INVALID));
                    }
                    PolicyEntity entity = new PolicyEntity();
                    entity.setDocumentNumber(dni);
                    entity.setPolicyType(policyType);
                    entity.setStatus(PolicyStatus.ACTIVE);
                    entity.setCreatedAt(now.get());
                    entity.setPolicyNumber(generatePolicyNumber(dni));

                    return repository.save(entity)
                            .doOnNext(policyCreated)
                            .map(PolicyMapper::toResponse);
                });

    }


    public Flux<PolicyResponse> getPoliciesByDni(String dni, PolicyStatus status) {
        String dniClean = Optional.ofNullable(dni).orElse(Strings.EMPTY);

        if (!validDni.test(dniClean)) {
            return Flux.error(new IllegalArgumentException(DNI_INVALID));
        }
        var source = Optional.ofNullable(status)
                .map(st -> repository.findByDocumentNumberAndStatus(dniClean, st))
                .orElseGet(() -> repository.findByDocumentNumber(dniClean));
        return source.map(PolicyMapper::toResponse);
    }

    public Mono<PolicyResponse> getByPolicyNumber(String policyNumber) {

        String clean = Optional.ofNullable(policyNumber).map(String::trim).orElse(Strings.EMPTY);

        if (clean.isBlank()) {
            return Mono.error(new PolicyException(POLICY_NUMBER_REQUIRED));
        }

        return repository.findByPolicyNumber(clean)
                .switchIfEmpty(Mono.error(new PolicyException(POLICY_NOT_FOUND + ": " + clean)))
                .map(PolicyMapper::toResponse);
    }


    private Mono<UserStatusResponse> fetchUserStatus(String dni) {

        return userWebClient.get()
                .uri("/users/{dni}/status", dni)
                .retrieve()
                .onStatus(
                        status -> status.value() == 404,
                        resp -> Mono.error(new PolicyException(USER_NOT_FOUND + ": " + dni))
                )
                .onStatus(
                        HttpStatusCode::isError,
                        resp -> Mono.error(new PolicyException(USER_SERVICE_ERROR))
                )
                .bodyToMono(UserStatusResponse.class);
    }

    private String generatePolicyNumber(String dni) {
        return "POL-" + dni + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

}
