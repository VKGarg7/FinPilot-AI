package com.finpilot.backend.accountlinking.exception;

import com.finpilot.backend.common.exception.SimpleApiException;
import org.springframework.http.HttpStatus;

public class UnsupportedInstitutionException extends SimpleApiException {

    public UnsupportedInstitutionException(String institutionId) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "UNSUPPORTED_INSTITUTION",
                "Institution '" + institutionId + "' is not yet supported");
    }
}
