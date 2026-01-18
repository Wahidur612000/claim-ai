package com.claimpilot_ai.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String patientName;
    private String policyNumber;
    private Double amount;
    private String diagnosis;
    private Boolean documentsProvided;

    private String status;     // SUBMITTED, APPROVED, REJECTED, ESCALATED
    private String decisionReason;
    private Double confidenceScore;
}
