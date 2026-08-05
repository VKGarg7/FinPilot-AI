package com.finpilot.backend.accountlinking.dto;

import java.util.UUID;

public record ConsentInitiationResponse(UUID consentId, String authenticationRedirectUrl) {
}
