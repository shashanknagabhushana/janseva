package com.janseva.web;

import com.janseva.exception.ForbiddenException;

import javax.servlet.http.HttpSession;

/**
 * Small helper for reading the authenticated identity from the HTTP session.
 * All controllers rely on the central AuthorizationInterceptor for role checks;
 * these helpers only extract the identifiers that were stored at login time.
 */
public final class SessionSupport {

    public static final String ROLE = "role";
    public static final String USER_ID = "userId";
    public static final String BENEFICIARY_ID = "beneficiaryId";
    public static final String USER_NAME = "userName";
    public static final String FULL_NAME = "fullName";
    public static final String ADMIN = "admin";
    public static final String ADMIN_NAME = "adminName";
    public static final String REGISTRATION_EMAIL = "registrationEmail";

    private SessionSupport() {
    }

    public static Integer userId(HttpSession session) {
        Object value = session == null ? null : session.getAttribute(USER_ID);
        if (!(value instanceof Integer)) {
            throw new ForbiddenException("Your session has expired. Please sign in again.");
        }
        return (Integer) value;
    }

    public static Integer beneficiaryId(HttpSession session) {
        Object value = session == null ? null : session.getAttribute(BENEFICIARY_ID);
        if (!(value instanceof Integer)) {
            throw new ForbiddenException("Beneficiary profile is not linked to this session.");
        }
        return (Integer) value;
    }

    public static String role(HttpSession session) {
        Object value = session == null ? null : session.getAttribute(ROLE);
        return value == null ? null : String.valueOf(value);
    }

    public static String displayName(HttpSession session) {
        Object value = session == null ? null : session.getAttribute(USER_NAME);
        return value == null ? "User" : String.valueOf(value);
    }

    public static boolean isAdmin(HttpSession session) {
        return session != null && session.getAttribute(ADMIN) != null;
    }
}
