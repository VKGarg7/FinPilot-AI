package com.finpilot.backend.accountlinking.web;

import com.finpilot.backend.accountlinking.dto.InstitutionResponse;
import com.finpilot.backend.accountlinking.institution.InstitutionCatalog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/institutions")
public class InstitutionController {

    private final InstitutionCatalog institutionCatalog;

    public InstitutionController(InstitutionCatalog institutionCatalog) {
        this.institutionCatalog = institutionCatalog;
    }

    @GetMapping
    public List<InstitutionResponse> search(@RequestParam(required = false) String query) {
        return institutionCatalog.search(query).stream()
                .map(InstitutionResponse::from)
                .toList();
    }
}
