package com.example.prabhim.security;

import java.util.Optional;
import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.example.prabhim.entity.User;
import com.example.prabhim.repository.UserRepository;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

/**
 * Resolves the currently authenticated account (tenant) strictly from the validated
 * JWT SecurityContext so every database query and mutation is isolated per user account.
 */
@Component
public class TenantContext {

    private final UserRepository userRepository;

    public TenantContext(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<UUID> getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal() == null) {
            return Optional.empty();
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof UUID uuid) {
            return Optional.of(uuid);
        }
        if (principal instanceof String str && !str.equalsIgnoreCase("anonymousUser")) {
            try {
                return Optional.of(UUID.fromString(str.trim()));
            } catch (IllegalArgumentException ignored) {
                if (str.contains("@")) {
                    return userRepository.findByEmailIgnoreCase(str.trim()).map(User::getId);
                }
            }
        }
        return Optional.empty();
    }

    public Optional<User> getCurrentUser() {
        return getCurrentUserId().flatMap(userRepository::findById);
    }

    public User requireCurrentUser() {
        return getCurrentUser()
                .orElseThrow(() -> new AuthenticationCredentialsNotFoundException(
                        "Authentication required. Please log in with a valid Bearer token."));
    }

    public static String normalizeEmail(User user) {
        if (user == null || user.getEmail() == null) {
            return null;
        }
        String trimmed = user.getEmail().trim().toLowerCase();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /**
     * Checks whether an entity belongs to the given user account.
     * Supports legacy DietPlan/WorkoutRoutine rows that only stored tenantId/creatorEmail
     * (either normalized email or user UUID string from earlier builds) when user FK is null.
     */
    public boolean isOwnedBy(User owner, String tenantId, String creatorEmail, User currentUser) {
        if (currentUser == null || currentUser.getId() == null) {
            return false;
        }
        if (owner != null && owner.getId() != null) {
            return owner.getId().equals(currentUser.getId());
        }
        // Fallback ONLY for legacy rows where user FK was not populated yet
        String userEmail = normalizeEmail(currentUser);
        String userIdStr = currentUser.getId().toString().toLowerCase();
        if (tenantId != null && !tenantId.isBlank()) {
            String t = tenantId.trim().toLowerCase();
            if ((userEmail != null && t.equals(userEmail)) || t.equals(userIdStr)) {
                return true;
            }
        }
        if (creatorEmail != null && !creatorEmail.isBlank()) {
            String c = creatorEmail.trim().toLowerCase();
            if ((userEmail != null && c.equals(userEmail)) || c.equals(userIdStr)) {
                return true;
            }
        }
        return false;
    }

    public void verifyOwnership(User owner, String tenantId, String creatorEmail, User currentUser, String resourceName) {
        if (!isOwnedBy(owner, tenantId, creatorEmail, currentUser)) {
            throw new AccessDeniedException("Access denied: You do not have permission to access this " + resourceName + ".");
        }
    }

    /**
     * Builds a JPA Criteria Predicate that restricts results strictly to the authenticated user's account.
     * Matches entities with {@code user.id == currentUser.id}, plus legacy rows where {@code user IS NULL}
     * and {@code tenantId}/{@code creatorEmail} matches the current user's email or UUID.
     */
    public static Predicate tenantPredicate(CriteriaBuilder cb, Root<?> root, User currentUser) {
        Predicate byUserId = cb.equal(root.get("user").get("id"), currentUser.getId());
        String email = normalizeEmail(currentUser);
        String userIdStr = currentUser.getId().toString().toLowerCase();

        Predicate legacyMatch;
        if (email != null) {
            legacyMatch = cb.and(
                    cb.isNull(root.get("user")),
                    cb.or(
                            cb.equal(cb.lower(cb.coalesce(root.get("tenantId"), "")), email),
                            cb.equal(cb.lower(cb.coalesce(root.get("creatorEmail"), "")), email),
                            cb.equal(cb.lower(cb.coalesce(root.get("tenantId"), "")), userIdStr),
                            cb.equal(cb.lower(cb.coalesce(root.get("creatorEmail"), "")), userIdStr)
                    )
            );
        } else {
            legacyMatch = cb.and(
                    cb.isNull(root.get("user")),
                    cb.or(
                            cb.equal(cb.lower(cb.coalesce(root.get("tenantId"), "")), userIdStr),
                            cb.equal(cb.lower(cb.coalesce(root.get("creatorEmail"), "")), userIdStr)
                    )
            );
        }
        return cb.or(byUserId, legacyMatch);
    }
}
