package com.claimpilot_ai.repository;

import com.claimpilot_ai.entity.Claim;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimRepository extends JpaRepository<Claim, String> {
}