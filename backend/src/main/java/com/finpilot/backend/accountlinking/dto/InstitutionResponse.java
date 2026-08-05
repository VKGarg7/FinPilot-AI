package com.finpilot.backend.accountlinking.dto;

import com.finpilot.backend.accountlinking.institution.Institution;

public record InstitutionResponse(String id, String name, String logoUrl, boolean supported) {

    public static InstitutionResponse from(Institution institution) {
        return new InstitutionResponse(institution.id(), institution.name(), institution.logoUrl(),
                institution.supported());
    }
}
