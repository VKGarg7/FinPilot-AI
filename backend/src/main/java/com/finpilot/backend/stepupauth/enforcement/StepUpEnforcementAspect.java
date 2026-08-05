package com.finpilot.backend.stepupauth.enforcement;

import com.finpilot.backend.common.security.CurrentUserProvider;
import com.finpilot.backend.stepupauth.domain.SensitiveAction;
import com.finpilot.backend.stepupauth.exception.StepUpRequiredException;
import com.finpilot.backend.stepupauth.service.StepUpAuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.UUID;

/**
 * Intercepts every {@link RequiresStepUp}-annotated controller method: redeems the
 * caller-supplied step-up token for that exact action before the method body runs, and
 * fires the post-action security notification only after it completes successfully.
 * If redemption fails, the method body never executes — satisfying the ticket's "no
 * partial state change on failure/cancellation" rule for free, since Spring never
 * invokes the handler.
 */
@Aspect
@Component
public class StepUpEnforcementAspect {

    static final String STEP_UP_TOKEN_HEADER = "X-Step-Up-Token";

    private final StepUpAuthService stepUpAuthService;
    private final CurrentUserProvider currentUserProvider;

    public StepUpEnforcementAspect(StepUpAuthService stepUpAuthService, CurrentUserProvider currentUserProvider) {
        this.stepUpAuthService = stepUpAuthService;
        this.currentUserProvider = currentUserProvider;
    }

    @Around("@annotation(com.finpilot.backend.stepupauth.enforcement.RequiresStepUp)")
    public Object enforce(ProceedingJoinPoint joinPoint) throws Throwable {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        SensitiveAction action = method.getAnnotation(RequiresStepUp.class).value();

        UUID userId = currentUserProvider.getCurrentUserId();
        UUID challengeId = extractStepUpToken(action);

        stepUpAuthService.redeem(userId, challengeId, action);

        Object result = joinPoint.proceed();

        stepUpAuthService.notifyActionCompleted(userId, action);
        return result;
    }

    private UUID extractStepUpToken(SensitiveAction action) {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new IllegalStateException("No active HTTP request");
        }
        HttpServletRequest request = attributes.getRequest();
        String header = request.getHeader(STEP_UP_TOKEN_HEADER);
        if (header == null || header.isBlank()) {
            throw new StepUpRequiredException(action);
        }
        try {
            return UUID.fromString(header);
        } catch (IllegalArgumentException ex) {
            throw new StepUpRequiredException(action);
        }
    }
}
