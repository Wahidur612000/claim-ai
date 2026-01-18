package com.claimpilot_ai.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClaimDecision {
    private String decision;
    private String reason;
    private Double confidenceScore;
}
