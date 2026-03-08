package com.foodshare.interceptor;

import com.foodshare.common.BusinessException;
import com.foodshare.common.Constants;
import com.foodshare.common.ResultCode;
import com.foodshare.security.AdminRequired;
import com.foodshare.security.AuthContext;
import com.foodshare.security.AuthUser;
import com.foodshare.security.LoginRequired;
import com.foodshare.utils.JwtUtil;
import com.foodshare.utils.RedisUtil;
import com.foodshare.utils.TokenKeyUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.lang.annotation.Annotation;
import java.util.Date;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final RedisUtil redisUtil;

    public JwtInterceptor(JwtUtil jwtUtil, RedisUtil redisUtil) {
        this.jwtUtil = jwtUtil;
        this.redisUtil = redisUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        AuthContext.clear();
        if (shouldSkip(request, handler)) {
            return true;
        }
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        AccessRequirement requirement = resolveRequirement(handlerMethod);
        String token = resolveToken(request);
        if (token == null) {
            return handleMissingToken(requirement.loginRequired());
        }
        return authenticateToken(token, requirement.adminRequired(), requirement.loginRequired());
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthContext.clear();
    }

    private boolean shouldSkip(HttpServletRequest request, Object handler) {
        return "OPTIONS".equalsIgnoreCase(request.getMethod()) || !(handler instanceof HandlerMethod);
    }

    private AccessRequirement resolveRequirement(HandlerMethod method) {
        boolean adminRequired = hasAnnotation(method, AdminRequired.class);
        boolean loginRequired = adminRequired || hasAnnotation(method, LoginRequired.class);
        return new AccessRequirement(loginRequired, adminRequired);
    }

    private boolean handleMissingToken(boolean loginRequired) {
        if (loginRequired) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return true;
    }

    private boolean authenticateToken(String token, boolean adminRequired, boolean loginRequired) {
        try {
            Claims claims = jwtUtil.parseToken(token);
            Long userId = toLong(claims.get("userId"));
            Integer role = toInt(claims.get("role"));
            ensureTokenNotExpiredByPasswordReset(userId, claims.getIssuedAt());
            AuthContext.set(new AuthUser(userId, role));
        } catch (JwtException | IllegalArgumentException exception) {
            return handleMissingToken(loginRequired);
        }
        if (adminRequired && !AuthContext.isAdmin()) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        return true;
    }

    private void ensureTokenNotExpiredByPasswordReset(Long userId, Date issuedAt) {
        String invalidAfter = redisUtil.get(TokenKeyUtil.buildPasswordResetInvalidAfterKey(userId));
        if (invalidAfter == null || issuedAt == null) {
            return;
        }
        long issuedAtMillis = issuedAt.getTime();
        long invalidAfterMillis = Long.parseLong(invalidAfter);
        if (issuedAtMillis < invalidAfterMillis) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "登录状态已失效，请重新登录");
        }
    }

    private String resolveToken(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith(Constants.Security.BEARER_PREFIX)) {
            return null;
        }
        return authorization.substring(Constants.Security.BEARER_PREFIX_LENGTH);
    }

    private <A extends Annotation> boolean hasAnnotation(HandlerMethod method, Class<A> annotationClass) {
        return AnnotatedElementUtils.hasAnnotation(method.getMethod(), annotationClass)
            || AnnotatedElementUtils.hasAnnotation(method.getBeanType(), annotationClass);
    }

    private Long toLong(Object value) {
        return value instanceof Number number ? number.longValue() : Long.parseLong(String.valueOf(value));
    }

    private Integer toInt(Object value) {
        return value instanceof Number number ? number.intValue() : Integer.parseInt(String.valueOf(value));
    }

    private record AccessRequirement(boolean loginRequired, boolean adminRequired) {
    }
}