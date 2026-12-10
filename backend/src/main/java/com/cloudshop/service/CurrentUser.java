package com.cloudshop.service;

import com.cloudshop.domain.AppUser;
import com.cloudshop.domain.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Maps the signed-in Entra user to a row in our users table (created on first use). */
@Service
@RequiredArgsConstructor
public class CurrentUser {
    private final AppUserRepository users;

    @Transactional
    public AppUser get() {
        Jwt jwt = jwt();
        String oid = jwt.getClaimAsString("oid");
        if (oid == null) {
            oid = jwt.getSubject();
        }
        String email = firstNonNull(jwt.getClaimAsString("preferred_username"), jwt.getClaimAsString("email"));
        String name = firstNonNull(jwt.getClaimAsString("name"), email);

        final String key = oid;
        AppUser user = users.findByEntraOid(key).orElseGet(() -> {
            AppUser u = new AppUser();
            u.setEntraOid(key);
            return u;
        });
        // keep profile fields fresh from the token
        user.setEmail(email);
        user.setDisplayName(name);
        return users.save(user);
    }

    public boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_Admin"));
    }

    private static Jwt jwt() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof Jwt jwt)) {
            throw new IllegalStateException("No Entra token in security context");
        }
        return jwt;
    }

    private static String firstNonNull(String a, String b) {
        return a != null ? a : b;
    }
}
