package br.com.meuportalmei.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static UserPrincipal currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
            throw new IllegalStateException("Usuário não autenticado");
        }
        return principal;
    }

    public static UUID currentMeiId() {
        return currentUser().getMeiId();
    }

    public static UUID currentUserId() {
        return currentUser().getUserId();
    }
}
