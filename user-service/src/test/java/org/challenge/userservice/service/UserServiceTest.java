package org.challenge.userservice.service;

import org.challenge.userservice.domain.UserEntity;
import org.challenge.userservice.domain.UserStatus;
import org.challenge.userservice.dto.request.CreateUserRequest;
import org.challenge.userservice.exception.BusinessException;
import org.challenge.userservice.exception.NotFoundException;
import org.challenge.userservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    UserRepository repository;

    @InjectMocks
    UserService service;

    @Test
    void create_ok_when_not_exists() {
        var req = new CreateUserRequest("12345678", "Juan Chavez");

        when(repository.findByDocumentNumber("12345678")).thenReturn(Mono.empty());
        when(repository.save(any(UserEntity.class))).thenAnswer(
                inv -> {
                    UserEntity entity = inv.getArgument(0);
                    entity.setId(1L);
                    entity.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
                    return Mono.just(entity);

                }
        );
        StepVerifier.create(service.create(req))
                .assertNext(response -> {
                    assertThat(response.id()).isEqualTo(1L);
                    assertThat(response.documentNumber()).isEqualTo("12345678");
                    assertThat(response.fullName()).isEqualTo("Juan Chavez");
                    assertThat(response.status()).isEqualTo(UserStatus.ACTIVE);

                })
                .verifyComplete();
    }

    @Test
    void create_fails_when_duplicate() {
        var req = new CreateUserRequest("12345678", "Juan Chavez");
        when(repository.findByDocumentNumber("12345678"))
                .thenReturn(Mono.just(new UserEntity(99L, "12345678", "Otro", UserStatus.ACTIVE, Instant.now())));
        StepVerifier.create(service.create(req))
                .expectError(BusinessException.class)
                .verify();
    }

    @Test
    void getByDni_fails_when_not_found() {
        when(repository.findByDocumentNumber("12345678")).thenReturn(Mono.empty());
        StepVerifier.create(service.getByDni("12345678"))
                .expectError(NotFoundException.class)
                .verify();
    }

    @Test
    void getStatus_ok(){
        when(repository.findByDocumentNumber("12345678"))
                .thenReturn(Mono.just(new UserEntity(1L, "12345678", "Juan Chavez", UserStatus.ACTIVE, Instant.now())));

        StepVerifier.create(service.getStatusByDni("12345678"))
                .assertNext(resp -> {
                    assertThat(resp.documentNumber()).isEqualTo("12345678");
                    assertThat(resp.status()).isEqualTo(UserStatus.ACTIVE);
                })
                .verifyComplete();
    }
}
