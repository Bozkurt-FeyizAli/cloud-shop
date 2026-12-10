package com.cloudshop.service;

import com.cloudshop.domain.AppUser;
import com.cloudshop.domain.AppUserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Objects;

/**
 * Maps the signed-in Entra user to a row in our users table (created on first use).
 *
 * On the first sign-in the SPA sends several requests at once (/api/me, /api/cart), and each
 * may try to insert the same user. The lookup/insert therefore runs in its own short
 * transaction; if another request inserted the row first (unique entra_oid), we read theirs.
 * Callers should call {@link #get()} before their own first query, so the row is visible
 * to their transaction (MySQL REPEATABLE READ snapshot).
 */
@Service
public class CurrentUser {
    private final AppUserRepository users;
    private final TransactionTemplate newTransaction;

    public CurrentUser(AppUserRepository users, PlatformTransactionManager txManager) {
        this.users = users;
        this.newTransaction = new TransactionTemplate(txManager);
        this.newTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public AppUser get() {
        Jwt jwt = jwt();
        String oid = jwt.getClaimAsString("oid") != null ? jwt.getClaimAsString("oid") : jwt.getSubject();
        String email = firstNonNull(jwt.getClaimAsString("preferred_username"), jwt.getClaimAsString("email"));
        String name = firstNonNull(jwt.getClaimAsString("name"), email);

        Long id;
        try {
            id = newTransaction.execute(tx -> findOrCreate(oid, email, name));
        } catch (DataIntegrityViolationException raced) {
            // a parallel request created the user a moment ago: use that row
            id = newTransaction.execute(tx -> users.findByEntraOid(oid).orElseThrow().getId());
        }
        return users.findById(Objects.requireNonNull(id)).orElseThrow();
    }

    public boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_Admin"));
    }

    private Long findOrCreate(String oid, String email, String name) {
        AppUser user = users.findByEntraOid(oid).orElse(null);
        if (user == null) {
            user = new AppUser();
            user.setEntraOid(oid);
            user.setEmail(email);
            user.setDisplayName(name);
            return users.saveAndFlush(user).getId();
        }
        // keep profile fields fresh, but only write when something changed
        if (!Objects.equals(user.getEmail(), email) || !Objects.equals(user.getDisplayName(), name)) {
            user.setEmail(email);
            user.setDisplayName(name);
        }
        return user.getId();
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
