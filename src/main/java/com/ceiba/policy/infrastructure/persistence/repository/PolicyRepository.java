package com.ceiba.policy.infrastructure.persistence.repository;

import com.ceiba.policy.domain.model.PolicyState;
import com.ceiba.policy.infrastructure.persistence.entity.PolicyEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PolicyRepository extends JpaRepository<PolicyEntity, Long> {

    Optional<PolicyEntity> findByPolicyNumber(String policyNumber);

    long countByDocumentNumberAndState(String documentNumber, PolicyState state);

    long countByPolicyNumberStartingWith(String prefix);

    Page<PolicyEntity> findByState(PolicyState state, Pageable pageable);
}

