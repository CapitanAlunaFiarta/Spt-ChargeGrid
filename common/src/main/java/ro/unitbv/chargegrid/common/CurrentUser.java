package ro.unitbv.chargegrid.common;

import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

/** Citește datele utilizatorului curent din tokenul JWT. */
public final class CurrentUser {
    private CurrentUser() {
    }

    public static long id(Jwt jwt) {
        return ((Number) jwt.getClaim("uid")).longValue();
    }

    public static boolean hasRole(Jwt jwt, String role) {
        List<String> roles = jwt.getClaimAsStringList("roles");
        return roles != null && roles.contains(role);
    }

    /** Operatorii și administratorii văd datele tuturor utilizatorilor. */
    public static boolean isStaff(Jwt jwt) {
        return hasRole(jwt, "ROLE_ADMIN") || hasRole(jwt, "ROLE_OPERATOR");
    }
}
