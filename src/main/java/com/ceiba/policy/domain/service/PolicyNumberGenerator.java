package com.ceiba.policy.domain.service;

import com.ceiba.policy.infrastructure.persistence.repository.PolicyRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class PolicyNumberGenerator {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.BASIC_ISO_DATE;

    private final PolicyRepository policyRepository;

    public PolicyNumberGenerator(PolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    public String generate(LocalDate emissionDate) {
        String prefix = "POL-" + emissionDate.format(FORMATTER) + "-";
        long countToday = policyRepository.countByPolicyNumberStartingWith(prefix);
        return prefix + String.format("%04d", countToday + 1);
    }
}

