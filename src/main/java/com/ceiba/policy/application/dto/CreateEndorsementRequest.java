package com.ceiba.policy.application.dto;

import com.ceiba.policy.domain.model.EndorsementType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateEndorsementRequest {

    @NotNull
    private EndorsementType type;

    private LocalDate applicationDate;

    @NotBlank
    private String performedBy;

    private BigDecimal newSumInsured;

    private String beneficiary;

    @Size(max = 200)
    private String exclusionText;

    public EndorsementType getType() {
        return type;
    }

    public void setType(EndorsementType type) {
        this.type = type;
    }

    public LocalDate getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(LocalDate applicationDate) {
        this.applicationDate = applicationDate;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
    }

    public BigDecimal getNewSumInsured() {
        return newSumInsured;
    }

    public void setNewSumInsured(BigDecimal newSumInsured) {
        this.newSumInsured = newSumInsured;
    }

    public String getBeneficiary() {
        return beneficiary;
    }

    public void setBeneficiary(String beneficiary) {
        this.beneficiary = beneficiary;
    }

    public String getExclusionText() {
        return exclusionText;
    }

    public void setExclusionText(String exclusionText) {
        this.exclusionText = exclusionText;
    }
}

