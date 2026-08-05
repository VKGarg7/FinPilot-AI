package com.finpilot.backend.household.repository;

import com.finpilot.backend.household.domain.Household;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface HouseholdRepository extends JpaRepository<Household, UUID> {
}
