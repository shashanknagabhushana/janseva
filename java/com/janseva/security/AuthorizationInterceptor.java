package com.janseva.security;

import com.janseva.entity.Role;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;

@Component
public class AuthorizationInterceptor implements HandlerInterceptor {

    public static final String ADMIN_SESSION = "admin";
    public static final String ROLE_SESSION = "role";
    public static final String USER_ID_SESSION = "userId";
    public static final String BENEFICIARY_ID_SESSION = "beneficiaryId";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod method = (HandlerMethod) handler;
        RequireRole required = method.getMethodAnnotation(RequireRole.class);
        if (required == null) {
            required = method.getBeanType().getAnnotation(RequireRole.class);
        }
        if (required == null) {
            return true;
        }

        Role[] allowed = required.value();
        HttpSession session = request.getSession(false);

        if (contains(allowed, Role.ADMIN)) {
            boolean admin = session != null && session.getAttribute(ADMIN_SESSION) != null;
            if (admin) {
                return true;
            }
            if (allowed.length == 1) {
                redirectToLogin(request, response, Role.ADMIN);
                return false;
            }
        }

        if (session != null) {
            Object roleValue = session.getAttribute(ROLE_SESSION);
            if (roleValue != null) {
                String role = String.valueOf(roleValue);
                for (Role candidate : allowed) {
                    if (candidate != Role.ADMIN && candidate.name().equals(role)) {
                        if (candidate == Role.BENEFICIARY
                                && session.getAttribute(BENEFICIARY_ID_SESSION) == null) {
                            break;
                        }
                        return true;
                    }
                }
            }
        }

        if (session == null || session.getAttribute(ROLE_SESSION) == null) {
            Role target = allowed.length == 1 ? allowed[0] : Role.BENEFICIARY;
            redirectToLogin(request, response, target);
        } else {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "You are not authorised to access this page.");
        }
        return false;
    }

    private boolean contains(Role[] roles, Role role) {
        return Arrays.asList(roles).contains(role);
    }

    private void redirectToLogin(HttpServletRequest request, HttpServletResponse response, Role role)
            throws IOException {
        String target;
        switch (role) {
            case ADMIN:
                target = "/admin/login";
                break;
            case FPS:
                target = "/fps/login";
                break;
            case DELIVERY:
                target = "/delivery/login";
                break;
            default:
                target = "/login";
                break;
        }
        response.sendRedirect(request.getContextPath() + target + "?msg=Please+login+to+continue");
    }
}
