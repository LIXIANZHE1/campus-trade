package com.trade.campus.interceptor;

import com.trade.campus.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录拦截器 —— 每个请求到达 Controller 之前，先经过这里
 *
 * 流程：
 *   请求到达 → preHandle() → 通过（返回 true）→ Controller 处理
 *                          → 不通过（返回 false）→ 返回 401
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 商品详情 GET /api/product/{数字id} 是公开浏览接口（与 README 接口文档一致）。
        // 不能把它加入 WebConfig 的路径白名单（/api/product/* 会连带放行
        // /api/product/my、/api/product/{id}/off-shelf 等需登录接口），故在此精确放行。
        if ("GET".equalsIgnoreCase(request.getMethod())
                && request.getRequestURI() != null
                && request.getRequestURI().matches("/api/product/\\d+")) {
            return true;
        }

        // 1. 从请求头获取 Authorization
        String authHeader = request.getHeader("Authorization");

        // 2. 没有 token → 拦截
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录，请先登录\"}");
            return false;
        }

        // 3. 提取 token（去掉 "Bearer " 前缀）
        String token = authHeader.substring(7);

        // 4. 验证 token 是否有效
        if (!jwtUtil.validateToken(token)) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"登录已过期，请重新登录\"}");
            return false;
        }

        // 5. 从 token 中解析出用户 ID，存入 ThreadLocal
        Long userId = jwtUtil.getUserIdFromToken(token);
        UserContext.setCurrentUserId(userId);

        // 6. 放行
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        // 请求结束后清理 ThreadLocal，防止内存泄漏
        UserContext.clear();
    }
}
