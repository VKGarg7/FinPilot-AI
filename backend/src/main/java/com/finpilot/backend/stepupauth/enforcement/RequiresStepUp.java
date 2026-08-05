package com.finpilot.backend.stepupauth.enforcement;

import com.finpilot.backend.stepupauth.domain.SensitiveAction;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a controller method as one of the fixed sensitive actions (AUTH-013) that must
 * never execute without a valid, freshly verified step-up grant. Enforced by
 * {@link StepUpEnforcementAspect}, which runs before the method body — so a missing or
 * invalid grant aborts the request with no partial state change.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface RequiresStepUp {

    SensitiveAction value();
}
