package com.eightmall.common.security;

import com.eightmall.common.annotation.AppAuthRequired;
import com.eightmall.common.config.EightMallAuthProperties;
import com.eightmall.common.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
/**
 * 用户端鉴权拦截器。
 *
 * 只在标记了 @AppAuthRequired 的接口上校验 token，并把用户身份写入上下文。
 */
public class AppAuthInterceptor implements HandlerInterceptor {

    private final TokenService tokenService;
    private final EightMallAuthProperties authProperties;

    public AppAuthInterceptor(TokenService tokenService, EightMallAuthProperties authProperties) {
        this.tokenService = tokenService;
        this.authProperties = authProperties;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        if (!requireAuth(handlerMethod, AppAuthRequired.class)) {
            return true;
        }
        String token = AuthHelper.extractBearerToken(request);
        TokenPayload payload = tokenService.parseToken(token, authProperties.getAppSecret());
        if (payload.getRole() != AuthRole.APP_USER) {
            throw new UnauthorizedException("用户端 token 非法");
        }
        AuthContext.set(new AuthUser(payload.getUserId(), payload.getRole()));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthContext.clear();
    }

    private boolean requireAuth(HandlerMethod handlerMethod, Class<AppAuthRequired> annotationClass) {
        return AnnotationUtils.findAnnotation(handlerMethod.getMethod(), annotationClass) != null
                || AnnotationUtils.findAnnotation(handlerMethod.getBeanType(), annotationClass) != null;
    }
}
