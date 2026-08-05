package com.finpilot.backend.accountlinking.institution;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Static catalog of institutions known to the Account Aggregator network.
 * Replace with a live FIP directory lookup once the AA integration is built.
 */
@Component
public class InstitutionCatalog {

    private final Map<String, Institution> institutionsById;

    public InstitutionCatalog() {
        List<Institution> seed = List.of(
                new Institution("hdfc-bank", "HDFC Bank", "/logos/hdfc-bank.svg", true),
                new Institution("icici-bank", "ICICI Bank", "/logos/icici-bank.svg", true),
                new Institution("sbi", "State Bank of India", "/logos/sbi.svg", true),
                new Institution("axis-bank", "Axis Bank", "/logos/axis-bank.svg", true),
                new Institution("kotak-bank", "Kotak Mahindra Bank", "/logos/kotak-bank.svg", true),
                new Institution("idfc-first-bank", "IDFC FIRST Bank", "/logos/idfc-first-bank.svg", true),
                new Institution("yes-bank", "YES Bank", "/logos/yes-bank.svg", true),
                new Institution("regional-coop-bank", "Regional Co-operative Bank", null, false)
        );
        this.institutionsById = seed.stream()
                .collect(Collectors.toMap(Institution::id, i -> i));
    }

    public List<Institution> search(String query) {
        if (query == null || query.isBlank()) {
            return List.copyOf(institutionsById.values());
        }
        String normalized = query.trim().toLowerCase();
        return institutionsById.values().stream()
                .filter(i -> i.name().toLowerCase().contains(normalized))
                .toList();
    }

    public Optional<Institution> findById(String institutionId) {
        return Optional.ofNullable(institutionsById.get(institutionId));
    }

    public boolean isSupported(String institutionId) {
        return findById(institutionId).map(Institution::supported).orElse(false);
    }
}
