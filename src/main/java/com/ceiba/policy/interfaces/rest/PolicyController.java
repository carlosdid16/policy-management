package com.ceiba.policy.interfaces.rest;

import com.ceiba.policy.application.dto.CreateEndorsementRequest;
import com.ceiba.policy.application.dto.EmitPolicyRequest;
import com.ceiba.policy.application.dto.PolicyResponse;
import com.ceiba.policy.application.service.PolicyService;
import com.ceiba.policy.domain.model.PolicyState;
import com.ceiba.policy.infrastructure.persistence.entity.PolicyEntity;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    private final PolicyService policyService;
    private final PolicyMapper policyMapper;

    public PolicyController(PolicyService policyService, PolicyMapper policyMapper) {
        this.policyService = policyService;
        this.policyMapper = policyMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PolicyResponse emitPolicy(@Valid @RequestBody EmitPolicyRequest request) {
        return policyMapper.toResponse(policyService.emitPolicy(request));
    }

    @GetMapping("/{policyNumber}")
    public PolicyResponse getPolicy(@PathVariable String policyNumber) {
        return policyMapper.toResponse(policyService.findByPolicyNumber(policyNumber));
    }

    @PostMapping("/{policyNumber}/endorsements")
    public PolicyResponse createEndorsement(@PathVariable String policyNumber,
                                            @Valid @RequestBody CreateEndorsementRequest request) {
        return policyMapper.toResponse(policyService.createEndorsement(policyNumber, request));
    }

    @PostMapping("/{policyNumber}/renew")
    public PolicyResponse renew(@PathVariable String policyNumber) {
        return policyMapper.toResponse(policyService.renewPolicy(policyNumber));
    }

    @PatchMapping("/{policyNumber}/cancel")
    public PolicyResponse cancel(@PathVariable String policyNumber) {
        return policyMapper.toResponse(policyService.cancelPolicy(policyNumber));
    }

    @GetMapping
    public Page<PolicyResponse> listByState(@RequestParam PolicyState state,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PolicyEntity> results = policyService.listByState(state, pageable);
        return new PageImpl<>(
                policyMapper.toResponseList(results.getContent()),
                pageable,
                results.getTotalElements()
        );
    }
}
