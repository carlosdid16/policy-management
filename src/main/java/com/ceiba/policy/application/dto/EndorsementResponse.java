package com.ceiba.policy.application.dto;

import com.ceiba.policy.domain.model.EndorsementType;

import java.time.LocalDate;

public class EndorsementResponse {

    private LocalDate applicationDate;
    private EndorsementType type;
    private String performedBy;
    private String oldValue;
    private String newValue;
    private String notes;

    public LocalDate getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(LocalDate applicationDate) {
        this.applicationDate = applicationDate;
    }

    public EndorsementType getType() {
        return type;
    }

    public void setType(EndorsementType type) {
        this.type = type;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
    }

    public String getOldValue() {
        return oldValue;
    }

    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}

