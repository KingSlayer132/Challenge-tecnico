package org.challenge.userservice.service;

import org.apache.logging.log4j.util.Strings;
import org.challenge.userservice.domain.UserEntity;
import org.challenge.userservice.domain.UserStatus;
import org.challenge.userservice.dto.request.CreateUserRequest;
import org.challenge.userservice.dto.response.UserResponse;
import org.challenge.userservice.dto.response.UserStatusResponse;
import org.challenge.userservice.exception.BusinessException;
import org.challenge.userservice.exception.NotFoundException;
import org.challenge.userservice.mapper.UserMapper;
import org.challenge.userservice.repository.UserRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static org.challenge.userservice.utils.ConstantesValidaciones.*;

@Service
public class UserService {
    private final UserRepository repository;

    private final Supplier<Instant> instantNow = Instant::now;

    private final Predicate<String> validDni = dni ->
            dni != null
                    && dni.length() == 8
                    && dni.chars().allMatch(Character::isDigit);

    private final Predicate<String> validName = name ->
            name != null
                    && !name.trim().isBlank()
                    && name.chars().allMatch(c -> Character.isLetter(c) || Character.isSpaceChar(c));

    private final Consumer<UserEntity> userCreated = user ->
            System.out.println("Usuario creado: " + user.getFullName() + " con DNI: " + user.getDocumentNumber());


    public UserService(UserRepository userRepository) {
        this.repository = userRepository;
    }

    public Mono<UserResponse> create(CreateUserRequest request) {
        String dni = Optional.ofNullable(request.documentNumber())
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .orElseThrow(() -> new BusinessException(DNI_REQUIRED));

        String fullName = Optional.ofNullable(request.fullName())
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .orElseThrow(() -> new BusinessException(NAME_REQUIRED));

        if (!validDni.test(dni)) {
            return Mono.error(new BusinessException(DNI_INVALID));
        }

        if (!validName.test(fullName)) {
            return Mono.error(new BusinessException(NAME_INVALID));
        }

        return repository.findByDocumentNumber(dni)
                .flatMap(existing -> Mono.<UserResponse>error(new BusinessException(NAME_DUPLICATE + ": " + dni)))
                .switchIfEmpty(Mono.defer(() -> {
                    UserEntity entity = new UserEntity(
                            null,
                            dni,
                            fullName,
                            UserStatus.ACTIVE,
                            instantNow.get()
                    );
                    return repository.save(entity)
                            .doOnNext(userCreated)
                            .map(UserMapper::toResponse);
                }));


    }

    public Mono<UserResponse> getByDni(String dni) {
        String dniClean = Optional.ofNullable(dni).map(String::trim).orElse(Strings.EMPTY);
        if (!validDni.test(dniClean)) {
            return Mono.error(new BusinessException(DNI_INVALID));
        }
        return repository.findByDocumentNumber(dniClean)
                .switchIfEmpty(Mono.error(new NotFoundException(NAME_INVALID + ": " + dniClean))).map(UserMapper::toResponse);

    }

    public Mono<UserStatusResponse> getStatusByDni(String dni){
        String dniClean = Optional.ofNullable(dni).map(String::trim).orElse(Strings.EMPTY);
        if (!validDni.test(dniClean)) {
            return Mono.error(new BusinessException(DNI_INVALID));
        }

        return repository.findByDocumentNumber(dniClean).switchIfEmpty(Mono.error(new NotFoundException(NAME_INVALID + ": " + dniClean)))
                .map(user -> new UserStatusResponse(user.getDocumentNumber(), user.getStatus()));
    }
}