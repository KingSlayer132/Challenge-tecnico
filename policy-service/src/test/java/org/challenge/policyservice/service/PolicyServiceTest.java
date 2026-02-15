package org.challenge.policyservice.service;

import org.challenge.policyservice.domain.*;
import org.challenge.policyservice.dto.request.CreatePolicyRequest;
import org.challenge.policyservice.exception.PolicyException;
import org.challenge.policyservice.repository.PolicyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.challenge.policyservice.utils.ConstantesValidaciones.*;

@ExtendWith(MockitoExtension.class)
class PolicyServiceTest {

    @Mock
    PolicyRepository repository;

    PolicyService service;

    @BeforeEach
    void setUp() {
        WebClient userWebClient = userWebClientReturning(HttpStatus.OK,
                """
                {"documentNumber":"12345678","status":"ACTIVE"}
                """
        );
        service = new PolicyService(repository, userWebClient);
    }

    @Test
    void createPolicy_ok_when_user_is_active() {
        var req = new CreatePolicyRequest("12345678", "LIFE");

        when(repository.save(any(PolicyEntity.class))).thenAnswer(inv -> {
            PolicyEntity e = inv.getArgument(0);
            e.setId(10L);
            if (e.getCreatedAt() == null) e.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
            if (e.getPolicyNumber() == null) {
                e.setPolicyNumber("POL-12345678-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            }
            return Mono.just(e);
        });

        StepVerifier.create(service.createPolicy(req))
                .assertNext(resp -> {
                    assertThat(resp.id()).isEqualTo(10L);
                    assertThat(resp.documentNumber()).isEqualTo("12345678");
                    assertThat(resp.policyType()).isEqualTo(PolicyType.LIFE);
                    assertThat(resp.status()).isEqualTo(PolicyStatus.ACTIVE);
                    assertThat(resp.policyNumber()).startsWith("POL-12345678-");
                })
                .verifyComplete();
    }

    @Test
    void createPolicy_fails_when_user_is_inactive() {
        WebClient inactiveUser = userWebClientReturning(HttpStatus.OK,
                """
                {"documentNumber":"12345678","status":"INACTIVE"}
                """
        );
        service = new PolicyService(repository, inactiveUser);

        var req = new CreatePolicyRequest("12345678", "FAMILY");

        StepVerifier.create(service.createPolicy(req))
                .expectErrorSatisfies(ex -> {
                    assertThat(ex).isInstanceOf(PolicyException.class);
                    assertThat(ex.getMessage()).isEqualTo(USER_INVALID);
                })
                .verify();
    }

    @Test
    void createPolicy_fails_when_user_not_found_404() {
        WebClient notFoundUser = userWebClientReturning(HttpStatus.NOT_FOUND, null);
        service = new PolicyService(repository, notFoundUser);

        var req = new CreatePolicyRequest("12345678", "HEALTH");

        StepVerifier.create(service.createPolicy(req))
                .expectErrorSatisfies(ex -> {
                    assertThat(ex).isInstanceOf(PolicyException.class);
                    assertThat(ex.getMessage()).contains(USER_NOT_FOUND);
                    assertThat(ex.getMessage()).contains("12345678");
                })
                .verify();
    }

    @Test
    void getPoliciesByDni_ok_without_status() {
        var e1 = new PolicyEntity(1L, "POL-12345678-AAAA1111", "12345678", PolicyType.LIFE, PolicyStatus.ACTIVE, Instant.now());
        var e2 = new PolicyEntity(2L, "POL-12345678-BBBB2222", "12345678", PolicyType.FAMILY, PolicyStatus.CANCELLED, Instant.now());

        when(repository.findByDocumentNumber("12345678")).thenReturn(Flux.just(e1, e2));

        StepVerifier.create(service.getPoliciesByDni("12345678", null))
                .assertNext(r -> assertThat(r.policyNumber()).isEqualTo("POL-12345678-AAAA1111"))
                .assertNext(r -> assertThat(r.policyNumber()).isEqualTo("POL-12345678-BBBB2222"))
                .verifyComplete();
    }

    @Test
    void getPoliciesByDni_ok_with_status_filter() {
        var e1 = new PolicyEntity(1L, "POL-12345678-CCCC3333", "12345678", PolicyType.HEALTH, PolicyStatus.ACTIVE, Instant.now());

        when(repository.findByDocumentNumberAndStatus("12345678", PolicyStatus.ACTIVE))
                .thenReturn(Flux.just(e1));

        StepVerifier.create(service.getPoliciesByDni("12345678", PolicyStatus.ACTIVE))
                .assertNext(r -> {
                    assertThat(r.status()).isEqualTo(PolicyStatus.ACTIVE);
                    assertThat(r.policyType()).isEqualTo(PolicyType.HEALTH);
                })
                .verifyComplete();
    }

    @Test
    void getPoliciesByDni_fails_when_invalid_dni() {
        StepVerifier.create(service.getPoliciesByDni("12", null))
                .expectErrorSatisfies(ex -> {
                    assertThat(ex).isInstanceOf(IllegalArgumentException.class);
                    assertThat(ex.getMessage()).isEqualTo(DNI_INVALID);
                })
                .verify();
    }

    @Test
    void getByPolicyNumber_ok() {
        var e = new PolicyEntity(9L, "POL-12345678-ZZZZ9999", "12345678", PolicyType.LIFE, PolicyStatus.ACTIVE, Instant.now());
        when(repository.findByPolicyNumber("POL-12345678-ZZZZ9999")).thenReturn(Mono.just(e));

        StepVerifier.create(service.getByPolicyNumber("POL-12345678-ZZZZ9999"))
                .assertNext(r -> {
                    assertThat(r.id()).isEqualTo(9L);
                    assertThat(r.policyNumber()).isEqualTo("POL-12345678-ZZZZ9999");
                })
                .verifyComplete();
    }

    @Test
    void getByPolicyNumber_fails_when_blank() {
        StepVerifier.create(service.getByPolicyNumber("   "))
                .expectErrorSatisfies(ex -> {
                    assertThat(ex).isInstanceOf(PolicyException.class);
                    assertThat(ex.getMessage()).isEqualTo(POLICY_NUMBER_REQUIRED);
                })
                .verify();
    }

    private WebClient userWebClientReturning(HttpStatus status, String jsonBodyOrNull) {
        ExchangeFunction fx = request -> {
            ClientResponse.Builder builder = ClientResponse.create(status);

            if (jsonBodyOrNull != null) {
                var bytes = jsonBodyOrNull.getBytes();
                var buffer = new DefaultDataBufferFactory().wrap(bytes);
                builder.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
                builder.body(Flux.just(buffer));
            }

            return Mono.just(builder.build());
        };

        return WebClient.builder()
                .baseUrl("http://test-user-service")
                .exchangeFunction(fx)
                .build();
    }
}
