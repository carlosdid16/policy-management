package com.ceiba.policy.infrastructure.persistence.repository;

import com.ceiba.policy.domain.model.EndorsementType;
import com.ceiba.policy.infrastructure.persistence.entity.EndorsementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EndorsementRepository extends JpaRepository<EndorsementEntity, Long> {

    long countByPolicy_IdAndType(Long policyId, EndorsementType type);
}
