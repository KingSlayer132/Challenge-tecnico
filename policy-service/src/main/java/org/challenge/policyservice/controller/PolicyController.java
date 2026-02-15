package org.challenge.policyservice.controller;

import jakarta.validation.Valid;
import org.challenge.policyservice.domain.PolicyStatus;
import org.challenge.policyservice.dto.request.CreatePolicyRequest;
import org.challenge.policyservice.dto.response.PolicyResponse;
import org.challenge.policyservice.service.PolicyService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/policies")
public class PolicyController {

    private final PolicyService service;

    public PolicyController(PolicyService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<PolicyResponse> create(@Valid @RequestBody CreatePolicyRequest request) {
        return service.createPolicy(request);
    }

    @GetMapping("/{dni}")
    public Flux<PolicyResponse> findByDni(@PathVariable String dni,
                                          @RequestParam(name = "status", required = false) PolicyStatus status) {
        return service.getPoliciesByDni(dni, status);
    }

    @GetMapping("number/{police_number}")
    public Mono<PolicyResponse> findByNumber(@PathVariable String police_number) {
        return service.getByPolicyNumber(police_number);
    }

}
