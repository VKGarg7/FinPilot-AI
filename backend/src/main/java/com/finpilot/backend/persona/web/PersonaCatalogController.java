package com.finpilot.backend.persona.web;

import com.finpilot.backend.persona.catalog.PersonaCatalog;
import com.finpilot.backend.persona.dto.PersonaOptionResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** The seven selectable personas shown as cards on the onboarding screen. */
@RestController
@RequestMapping("/api/personas")
public class PersonaCatalogController {

    private final PersonaCatalog personaCatalog;

    public PersonaCatalogController(PersonaCatalog personaCatalog) {
        this.personaCatalog = personaCatalog;
    }

    @GetMapping
    public List<PersonaOptionResponse> list() {
        return personaCatalog.selectablePersonas().stream()
                .map(PersonaOptionResponse::from)
                .toList();
    }
}
