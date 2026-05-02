package com.ceiba.policy.interfaces.rest;

import com.ceiba.policy.application.dto.EndorsementResponse;
import com.ceiba.policy.application.dto.PolicyResponse;
import com.ceiba.policy.infrastructure.persistence.entity.EndorsementEntity;
import com.ceiba.policy.infrastructure.persistence.entity.PolicyEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PolicyMapper {

    public PolicyResponse toResponse(PolicyEntity policy) {
        PolicyResponse response = new PolicyResponse();
        response.setPolicyNumber(policy.getPolicyNumber());
        response.setInsuredName(policy.getInsuredName());
        response.setBirthDate(policy.getBirthDate());
        response.setDocumentNumber(policy.getDocumentNumber());
        response.setBeneficiary(policy.getBeneficiary());
        response.setCoverageType(policy.getCoverageType());
        response.setStartDate(policy.getStartDate());
        response.setEndDate(policy.getEndDate());
        response.setSumInsured(policy.getSumInsured());
        response.setCurrency(policy.getCurrency());
        response.setMonthlyPremium(policy.getMonthlyPremium());
        response.setState(policy.getState());
        response.setExclusions(policy.getExclusions());
        response.setEndorsements(policy.getEndorsements().stream().map(this::toEndorsementResponse).toList());
        return response;
    }

    public List<PolicyResponse> toResponseList(List<PolicyEntity> policies) {
        return policies.stream().map(this::toResponse).toList();
    }

    private EndorsementResponse toEndorsementResponse(EndorsementEntity endorsement) {
        EndorsementResponse response = new EndorsementResponse();
        response.setApplicationDate(endorsement.getApplicationDate());
        response.setType(endorsement.getType());
        response.setPerformedBy(endorsement.getPerformedBy());
        response.setOldValue(endorsement.getOldValue());
        response.setNewValue(endorsement.getNewValue());
        response.setNotes(endorsement.getNotes());
        return response;
    }
}

