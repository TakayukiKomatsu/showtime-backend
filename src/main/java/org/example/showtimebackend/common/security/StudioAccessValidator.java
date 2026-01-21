package org.example.showtimebackend.common.security;

import org.example.showtimebackend.auth.security.UserPrincipal;
import org.example.showtimebackend.common.exception.ForbiddenException;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class StudioAccessValidator {

    public void validateStudioAccess(UserPrincipal principal, UUID requestedStudioId) {
        if (principal == null) {
            throw new ForbiddenException("Authentication required");
        }
        if (!principal.getStudioId().equals(requestedStudioId)) {
            throw new ForbiddenException("Access denied: cross-studio access is not permitted");
        }
    }
}
