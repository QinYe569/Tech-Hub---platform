package com.techshare.config;

import com.techshare.common.UserContext;
import com.techshare.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT 鉴权拦截器
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // OPTIONS 放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // 未携带 token，匿名访问
            return true;
        }

        String token = authHeader.substring(7);
        try {
            Claims claims = jwtUtil.parseToken(token);
            Long userId = claims.get("userId") != null ? Long.valueOf(claims.get("userId").toString()) : null;
            String username = claims.get("username") != null ? claims.get("username").toString() : null;
            Integer role = claims.get("role") != null ? Integer.valueOf(claims.get("role").toString()) : 0;

            UserContext.setUserId(userId);
            UserContext.setUsername(username);
            UserContext.setRole(role);
        } catch (Exception e) {
            // token 无效，仍放行（由业务接口判断是否需要登录）
            UserContext.clear();
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}
