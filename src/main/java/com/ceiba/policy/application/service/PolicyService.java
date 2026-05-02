package com.ceiba.policy.application.service;

import com.ceiba.policy.application.dto.CreateEndorsementRequest;
import com.ceiba.policy.application.dto.EmitPolicyRequest;
import com.ceiba.policy.domain.exception.BusinessException;
import com.ceiba.policy.domain.model.CurrencyType;
import com.ceiba.policy.domain.model.PolicyState;
import com.ceiba.policy.domain.service.PolicyNumberGenerator;
import com.ceiba.policy.domain.service.PremiumCalculator;
import com.ceiba.policy.infrastructure.persistence.entity.EndorsementEntity;
import com.ceiba.policy.infrastructure.persistence.entity.PolicyEntity;
import com.ceiba.policy.infrastructure.persistence.repository.EndorsementRepository;
import com.ceiba.policy.infrastructure.persistence.repository.PolicyRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;

@Service
public class PolicyService {

    private static final BigDecimal MIN_COP = BigDecimal.valueOf(10_000_000);
    private static final BigDecimal MIN_USD = BigDecimal.valueOf(2_500);
    private static final BigDecimal MAX_VIDA_BASICA_COP = BigDecimal.valueOf(500_000_000);

    private final PolicyRepository policyRepository;
    private final EndorsementRepository endorsementRepository;
    private final PolicyNumberGenerator policyNumberGenerator;
    private final PremiumCalculator premiumCalculator;

    public PolicyService(PolicyRepository policyRepository,
                         EndorsementRepository endorsementRepository,
                         PolicyNumberGenerator policyNumberGenerator,
                         PremiumCalculator premiumCalculator) {
        this.policyRepository = policyRepository;
        this.endorsementRepository = endorsementRepository;
        this.policyNumberGenerator = policyNumberGenerator;
        this.premiumCalculator = premiumCalculator;
    }

    @Transactional
    public PolicyEntity emitPolicy(EmitPolicyRequest request) {
        validateEmissionRules(request);

        PolicyEntity policy = new PolicyEntity();
        policy.setInsuredName(request.getInsuredName());
        policy.setBirthDate(request.getBirthDate());
        policy.setDocumentNumber(request.getDocumentNumber());
        policy.setBeneficiary(request.getBeneficiary());
        policy.setCoverageType(request.getCoverageType());
        policy.setStartDate(request.getStartDate());
        policy.setEndDate(request.getStartDate().plusYears(1));
        policy.setSumInsured(request.getSumInsured());
        policy.setCurrency(request.getCurrency());
        policy.setState(PolicyState.ACTIVA);
        policy.setPolicyNumber(policyNumberGenerator.generate(LocalDate.now()));

        int age = calculateAge(policy.getBirthDate(), policy.getStartDate());
        policy.setMonthlyPremium(premiumCalculator.calculate(policy.getSumInsured(), policy.getCoverageType(), age));

        return policyRepository.save(policy);
    }

    @Transactional
    public PolicyEntity findByPolicyNumber(String policyNumber) {
        PolicyEntity policy = getPolicyOrThrow(policyNumber);
        refreshStateIfExpired(policy, LocalDate.now());
        return policyRepository.save(policy);
    }

    @Transactional
    public PolicyEntity createEndorsement(String policyNumber, CreateEndorsementRequest request) {
        PolicyEntity policy = getPolicyOrThrow(policyNumber);
        refreshStateIfExpired(policy, LocalDate.now());

        if (policy.getState() != PolicyState.ACTIVA) {
            throw new BusinessException("Solo se permiten endosos sobre polizas ACTIVAS", HttpStatus.CONFLICT);
        }

        long sameTypeCount = endorsementRepository.countByPolicy_IdAndType(policy.getId(), request.getType());
        if (sameTypeCount >= 5) {
            throw new BusinessException("No se pueden registrar mas de 5 endosos del mismo tipo", HttpStatus.CONFLICT);
        }

        EndorsementEntity endorsement = new EndorsementEntity();
        endorsement.setPolicy(policy);
        endorsement.setApplicationDate(request.getApplicationDate() != null ? request.getApplicationDate() : LocalDate.now());
        endorsement.setType(request.getType());
        endorsement.setPerformedBy(request.getPerformedBy());

        switch (request.getType()) {
            case AUMENTO_SUMA -> applyIncreaseSum(policy, request, endorsement);
            case CAMBIO_BENEFICIARIO -> applyBeneficiaryChange(policy, request, endorsement);
            case EXCLUSION_COBERTURA -> applyCoverageExclusion(policy, request, endorsement);
        }

        policy.getEndorsements().add(endorsement);
        endorsementRepository.save(endorsement);
        return policyRepository.save(policy);
    }

    @Transactional
    public PolicyEntity renewPolicy(String policyNumber) {
        PolicyEntity policy = getPolicyOrThrow(policyNumber);
        LocalDate today = LocalDate.now();
        refreshStateIfExpired(policy, today);

        if (policy.getState() == PolicyState.CANCELADA) {
            throw new BusinessException("No se puede renovar una poliza CANCELADA", HttpStatus.CONFLICT);
        }

        if (policy.getState() == PolicyState.ACTIVA) {
            LocalDate renewalWindowStart = policy.getEndDate().minusDays(30);
            if (today.isBefore(renewalWindowStart) || today.isAfter(policy.getEndDate())) {
                throw new BusinessException("La poliza ACTIVA solo se puede renovar dentro de los 30 dias previos al vencimiento", HttpStatus.CONFLICT);
            }
        } else if (policy.getState() == PolicyState.VENCIDA) {
            if (today.isAfter(policy.getEndDate().plusDays(90))) {
                throw new BusinessException("La renovacion tardia excede el limite de 90 dias", HttpStatus.CONFLICT);
            }
        } else {
            throw new BusinessException("Estado de poliza no valido para renovacion", HttpStatus.CONFLICT);
        }

        policy.setState(PolicyState.EN_RENOVACION);
        LocalDate previousEnd = policy.getEndDate();
        policy.setStartDate(previousEnd.plusDays(1));
        policy.setEndDate(previousEnd.plusYears(1));

        int ageAtRenewal = calculateAge(policy.getBirthDate(), today);
        policy.setMonthlyPremium(premiumCalculator.calculate(policy.getSumInsured(), policy.getCoverageType(), ageAtRenewal));
        policy.setState(PolicyState.ACTIVA);

        return policyRepository.save(policy);
    }

    @Transactional
    public PolicyEntity cancelPolicy(String policyNumber) {
        PolicyEntity policy = getPolicyOrThrow(policyNumber);
        refreshStateIfExpired(policy, LocalDate.now());

        if (policy.getState() == PolicyState.CANCELADA) {
            throw new BusinessException("La poliza ya esta CANCELADA", HttpStatus.CONFLICT);
        }
        policy.setState(PolicyState.CANCELADA);
        return policyRepository.save(policy);
    }

    @Transactional(readOnly = true)
    public Page<PolicyEntity> listByState(PolicyState state, Pageable pageable) {
        return policyRepository.findByState(state, pageable);
    }

    private void applyIncreaseSum(PolicyEntity policy, CreateEndorsementRequest request, EndorsementEntity endorsement) {
        if (request.getNewSumInsured() == null) {
            throw new BusinessException("Debe enviar newSumInsured para AUMENTO_SUMA", HttpStatus.BAD_REQUEST);
        }
        if (request.getNewSumInsured().compareTo(policy.getSumInsured()) <= 0) {
            throw new BusinessException("AUMENTO_SUMA debe ser mayor al valor actual", HttpStatus.UNPROCESSABLE_ENTITY);
        }

        endorsement.setOldValue(policy.getSumInsured().toPlainString());
        endorsement.setNewValue(request.getNewSumInsured().toPlainString());
        policy.setSumInsured(request.getNewSumInsured());

        int age = calculateAge(policy.getBirthDate(), endorsement.getApplicationDate());
        policy.setMonthlyPremium(premiumCalculator.calculate(policy.getSumInsured(), policy.getCoverageType(), age));
    }

    private void applyBeneficiaryChange(PolicyEntity policy, CreateEndorsementRequest request, EndorsementEntity endorsement) {
        if (request.getBeneficiary() == null || request.getBeneficiary().isBlank()) {
            throw new BusinessException("Debe enviar beneficiary para CAMBIO_BENEFICIARIO", HttpStatus.BAD_REQUEST);
        }

        endorsement.setOldValue(policy.getBeneficiary());
        endorsement.setNewValue(request.getBeneficiary());
        policy.setBeneficiary(request.getBeneficiary());
    }

    private void applyCoverageExclusion(PolicyEntity policy, CreateEndorsementRequest request, EndorsementEntity endorsement) {
        if (request.getExclusionText() == null || request.getExclusionText().isBlank()) {
            throw new BusinessException("Debe enviar exclusionText para EXCLUSION_COBERTURA", HttpStatus.BAD_REQUEST);
        }
        if (request.getExclusionText().length() > 200) {
            throw new BusinessException("exclusionText no puede exceder 200 caracteres", HttpStatus.UNPROCESSABLE_ENTITY);
        }

        policy.getExclusions().add(request.getExclusionText());
        endorsement.setNotes(request.getExclusionText());
        endorsement.setNewValue(request.getExclusionText());
    }

    private void validateEmissionRules(EmitPolicyRequest request) {
        int age = calculateAge(request.getBirthDate(), request.getStartDate());
        if (age < 18) {
            throw new BusinessException("Edad minima para emision: 18", HttpStatus.UNPROCESSABLE_ENTITY);
        }
        if (age > 70) {
            throw new BusinessException("Edad maxima para emision: 70", HttpStatus.UNPROCESSABLE_ENTITY);
        }

        BigDecimal minimum = request.getCurrency() == CurrencyType.COP ? MIN_COP : MIN_USD;
        if (request.getSumInsured().compareTo(minimum) < 0) {
            throw new BusinessException("Suma asegurada por debajo del minimo para la moneda", HttpStatus.UNPROCESSABLE_ENTITY);
        }

        if (request.getCoverageType().name().equals("VIDA_BASICA") && request.getCurrency() == CurrencyType.COP
                && request.getSumInsured().compareTo(MAX_VIDA_BASICA_COP) > 0) {
            throw new BusinessException("VIDA_BASICA no permite suma COP mayor a 500000000", HttpStatus.UNPROCESSABLE_ENTITY);
        }

        long activeCount = policyRepository.countByDocumentNumberAndState(request.getDocumentNumber(), PolicyState.ACTIVA);
        if (activeCount >= 3) {
            throw new BusinessException("No se pueden emitir mas de 3 polizas ACTIVAS por documento", HttpStatus.CONFLICT);
        }
    }

    private int calculateAge(LocalDate birthDate, LocalDate referenceDate) {
        return Period.between(birthDate, referenceDate).getYears();
    }

    private PolicyEntity getPolicyOrThrow(String policyNumber) {
        return policyRepository.findByPolicyNumber(policyNumber)
                .orElseThrow(() -> new BusinessException("Poliza no encontrada: " + policyNumber, HttpStatus.NOT_FOUND));
    }

    private void refreshStateIfExpired(PolicyEntity policy, LocalDate today) {
        if (policy.getState() == PolicyState.ACTIVA && !today.isBefore(policy.getEndDate())) {
            policy.setState(PolicyState.VENCIDA);
        }
    }
}

