package org.challenge.userservice.controller;

import org.challenge.userservice.UserServiceApplication;
import org.challenge.userservice.domain.UserStatus;
import org.challenge.userservice.dto.response.UserResponse;
import org.challenge.userservice.dto.response.UserStatusResponse;
import org.challenge.userservice.exception.BusinessException;
import org.challenge.userservice.exception.NotFoundException;
import org.challenge.userservice.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import static org.challenge.userservice.utils.ConstantesValidaciones.NAME_INVALID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest(
        classes = UserServiceApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@AutoConfigureWebTestClient
public class UserControllerTest {

    @Autowired
    private WebTestClient webTestClient;
    @MockBean
    private UserService userService;


    @Test
    void post_users_returns_201_and_body() {
        when(userService.create(any()))
                .thenReturn(Mono.just(new UserResponse(
                        1L, "12345678", "Juan Chavez", UserStatus.ACTIVE
                )));

        webTestClient.post()
                .uri("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"documentNumber":"12345678","fullName":"Juan Chavez"}
                        """)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.documentNumber").isEqualTo("12345678")
                .jsonPath("$.fullName").isEqualTo("Juan Chavez")
                .jsonPath("$.status").isEqualTo("ACTIVE");
    }

    @Test
    void get_users_by_dni_returns_200_and_body() {
        when(userService.getByDni("12345678"))
                .thenReturn(Mono.just(new UserResponse(
                        1L, "12345678", "Juan Chavez", UserStatus.ACTIVE
                )));

        webTestClient.get()
                .uri("/users/{dni}", "12345678")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.documentNumber").isEqualTo("12345678")
                .jsonPath("$.status").isEqualTo("ACTIVE");
    }

    @Test
    void get_users_status_returns_200_and_body() {
        when(userService.getStatusByDni("12345678"))
                .thenReturn(Mono.just(new UserStatusResponse("12345678", UserStatus.ACTIVE)));

        webTestClient.get()
                .uri("/users/{dni}/status", "12345678")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.documentNumber").isEqualTo("12345678")
                .jsonPath("$.status").isEqualTo("ACTIVE");
    }

    @Test
    void post_users_when_business_exception_returns_422_with_error_body() {
        when(userService.create(any()))
                .thenReturn(Mono.error(new BusinessException(NAME_INVALID)));

        webTestClient.post()
                .uri("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"documentNumber":"12345678","fullName":"Juan 123"}
                        """)
                .exchange()
                .expectStatus().isEqualTo(422)
                .expectBody()
                .jsonPath("$.code").isEqualTo("BUSINESS_RULE")
                .jsonPath("$.message").exists()
                .jsonPath("$.path").isEqualTo("/users")
                .jsonPath("$.timestamp").exists();
    }

    @Test
    void get_users_by_dni_when_not_found_returns_404() {
        when(userService.getByDni("12345678"))
                .thenReturn(Mono.error(new NotFoundException(NAME_INVALID + ": 12345678")));

        webTestClient.get()
                .uri("/users/{dni}", "12345678")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.code").isEqualTo("NOT_FOUND")
                .jsonPath("$.path").isEqualTo("/users/12345678")
                .jsonPath("$.timestamp").exists();
    }
}


