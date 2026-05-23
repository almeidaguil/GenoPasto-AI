/*
 * Copyright (C) 2026 GenoPasto AI
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package br.com.genopastoai.backend.security;

import java.util.Optional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Optional<Long> getCurrentProdutorId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
            return Optional.ofNullable(principal.getProdutorId());
        }
        return Optional.empty();
    }

    public static Long getRequiredCurrentProdutorId() {
        if (!hasRole("ROLE_PRODUTOR")) {
            throw new AccessDeniedException("Acesso permitido apenas para produtores autenticados.");
        }
        return getCurrentProdutorId()
            .orElseThrow(() -> new AccessDeniedException("Token JWT sem produtor_id."));
    }

    public static boolean isCurrentUserProdutor() {
        return hasRole("ROLE_PRODUTOR");
    }

    public static boolean shouldApplyProdutorTenantFilter() {
        return hasRole("ROLE_PRODUTOR") && !hasRole("ROLE_ADMIN_MUNICIPIO");
    }

    private static boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream()
            .anyMatch(authority -> role.equals(authority.getAuthority()));
    }
}
