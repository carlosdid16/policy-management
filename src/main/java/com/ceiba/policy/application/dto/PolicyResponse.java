package com.ceiba.policy.application.dto;

import com.ceiba.policy.domain.model.CoverageType;
import com.ceiba.policy.domain.model.CurrencyType;
import com.ceiba.policy.domain.model.PolicyState;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PolicyResponse {

    private String policyNumber;
    private String insuredName;
    private LocalDate birthDate;
    private String documentNumber;
    private String beneficiary;
    private CoverageType coverageType;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal sumInsured;
    private CurrencyType currency;
    private BigDecimal monthlyPremium;
    private PolicyState state;
    private List<String> exclusions;
    private List<EndorsementResponse> endorsements;

    public String getPolicyNumber() {
        return policyNumber;
    }

    public void setPolicyNumber(String policyNumber) {
        this.policyNumber = policyNumber;
    }

    public String getInsuredName() {
        return insuredName;
    }

    public void setInsuredName(String insuredName) {
        this.insuredName = insuredName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getDocumentNumber() {
        return documentNumber;
    }

    public void setDocumentNumber(String documentNumber) {
        this.documentNumber = documentNumber;
    }

    public String getBeneficiary() {
        return beneficiary;
    }

    public void setBeneficiary(String beneficiary) {
        this.beneficiary = beneficiary;
    }

    public CoverageType getCoverageType() {
        return coverageType;
    }

    public void setCoverageType(CoverageType coverageType) {
        this.coverageType = coverageType;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public BigDecimal getSumInsured() {
        return sumInsured;
    }

    public void setSumInsured(BigDecimal sumInsured) {
        this.sumInsured = sumInsured;
    }

    public CurrencyType getCurrency() {
        return currency;
    }

    public void setCurrency(CurrencyType currency) {
        this.currency = currency;
    }

    public BigDecimal getMonthlyPremium() {
        return monthlyPremium;
    }

    public void setMonthlyPremium(BigDecimal monthlyPremium) {
        this.monthlyPremium = monthlyPremium;
    }

    public PolicyState getState() {
        return state;
    }

    public void setState(PolicyState state) {
        this.state = state;
    }

    public List<String> getExclusions() {
        return exclusions;
    }

    public void setExclusions(List<String> exclusions) {
        this.exclusions = exclusions;
    }

    public List<EndorsementResponse> getEndorsements() {
        return endorsements;
    }

    public void setEndorsements(List<EndorsementResponse> endorsements) {
        this.endorsements = endorsements;
    }
}

