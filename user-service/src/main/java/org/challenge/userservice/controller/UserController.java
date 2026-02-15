package org.challenge.userservice.controller;

import jakarta.validation.Valid;
import org.challenge.userservice.dto.request.CreateUserRequest;
import org.challenge.userservice.dto.response.UserResponse;
import org.challenge.userservice.dto.response.UserStatusResponse;
import org.challenge.userservice.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService service;

    public UserController(UserService userService) {
        this.service = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<UserResponse> create(@Valid @RequestBody CreateUserRequest request){
        return service.create(request);
    }

    @GetMapping("/{dni}")
    public  Mono<UserResponse> getByDni(@PathVariable("dni") String dni){
        return service.getByDni(dni);
    }
    @GetMapping("/{dni}/status")
    public Mono<UserStatusResponse> getStatus(@PathVariable("dni") String dni) {
        return service.getStatusByDni(dni);
    }


}
