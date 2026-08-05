package com.finpilot.backend.household.repository;

import com.finpilot.backend.household.domain.Dependent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DependentRepository extends JpaRepository<Dependent, UUID> {

    List<Dependent> findByHouseholdId(UUID householdId);
}
