package org.challenge.policyservice.controller;

import org.challenge.policyservice.dto.response.PolicyResponse;
import org.challenge.policyservice.exception.GlobalExceptionHandler;
import org.challenge.policyservice.service.PolicyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.challenge.policyservice.domain.PolicyStatus.ACTIVE;
import static org.challenge.policyservice.domain.PolicyType.FAMILY;
import static org.challenge.policyservice.domain.PolicyType.LIFE;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@WebFluxTest(controllers = PolicyController.class)
@Import(GlobalExceptionHandler.class)
public class PolicyControllerTest {
    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private PolicyService service;

    @Test
    void create_returns_201_and_body() {
        var response = new PolicyResponse(
                1L,
                "POL-12345678-ABCD1234",
                "12345678",
                LIFE,
                ACTIVE
        );

        when(service.createPolicy(any())).thenReturn(Mono.just(response));

        webTestClient.post()
                .uri("/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {
                          "documentNumber":"12345678",
                          "policyType":"LIFE"
                        }
                        """)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.policyNumber").isEqualTo("POL-12345678-ABCD1234")
                .jsonPath("$.documentNumber").isEqualTo("12345678")
                .jsonPath("$.policyType").isEqualTo("LIFE")
                .jsonPath("$.status").isEqualTo("ACTIVE");
    }

    @Test
    void findByDni_returns_list() {
        when(service.getPoliciesByDni(eq("12345678"), isNull()))
                .thenReturn(Flux.just(
                        new PolicyResponse(1L, "POL-12345678-AAAA1111", "12345678", LIFE, ACTIVE),
                        new PolicyResponse(2L, "POL-12345678-BBBB2222", "12345678", FAMILY, ACTIVE)
                ));
        webTestClient.get()
                .uri("/policies/12345678")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].policyNumber").isEqualTo("POL-12345678-AAAA1111")
                .jsonPath("$[1].policyType").isEqualTo("FAMILY");
    }

    @Test
    void findByNumber_returns_one() {
        when(service.getByPolicyNumber("POL-12345678-AAAA1111"))
                .thenReturn(Mono.just(
                        new PolicyResponse(1L, "POL-12345678-AAAA1111", "12345678", LIFE, ACTIVE)
                ));

        webTestClient.get()
                .uri("/policies/number/POL-12345678-AAAA1111")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.policyNumber").isEqualTo("POL-12345678-AAAA1111");
    }
}
