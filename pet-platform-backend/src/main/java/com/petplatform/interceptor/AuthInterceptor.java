package com.petplatform.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petplatform.common.result.Result;
import com.petplatform.common.result.ResultCode;
import com.petplatform.security.JwtTokenProvider;
import com.petplatform.security.LoginUser;
import com.petplatform.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 认证拦截器 - 解析JWT Token并设置登录用户信息
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtTokenProvider jwtTokenProvider;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // OPTIONS 预检请求放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = getToken(request);
        if (token == null || !jwtTokenProvider.validateToken(token)) {
            writeError(response, ResultCode.UNAUTHORIZED);
            return false;
        }

        // 解析Token并设置登录用户
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(jwtTokenProvider.getUserId(token));
        loginUser.setUsername(jwtTokenProvider.getUsername(token));
        loginUser.setRole(jwtTokenProvider.getRole(token));
        SecurityUtils.setLoginUser(loginUser);

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        SecurityUtils.clear();
    }

    /** 从请求头获取Token */
    private String getToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    /** 写入错误响应 */
    private void writeError(HttpServletResponse response, ResultCode resultCode) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(200);
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(resultCode)));
    }
}
