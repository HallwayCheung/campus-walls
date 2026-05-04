package modular.prosperity.constant.utils;

import modular.prosperity.constant.annotation.RequiresRole;
import modular.prosperity.entity.users.Users;
import modular.prosperity.mapper.users.UsersMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component // 将这个拦截器声明为 Spring 组件，以便自动注入
public class PermissionInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UsersMapper usersMapper;

    @Autowired
    private RedisUtils redisUtils;

    // 使用 ThreadLocal 来传递 userId，这是线程安全的，可以避免在 Controller 方法参数中到处传递 userId
    public static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 如果请求的不是一个 Controller 方法，直接放行 (例如静态资源)
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        // 1. 检查方法上是否有 @RequiresRole 注解
        RequiresRole requiresRole = handlerMethod.getMethodAnnotation(RequiresRole.class);

        // 2. 如果没有注解，说明是公共接口，直接放行
        if (requiresRole == null) {
            return true;
        }

        // 3. 有注解，需要校验权限
        String token = request.getHeader("Authorization");

        // 3.1 去掉 "Bearer " 前缀
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 4. 验证 Token
        if (token == null || !jwtUtils.validateToken(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401: 未授权
            return false;
        }

        // 4.1 检查 token 是否在黑名单中（已登出）
        if (redisUtils.hasKey("token:blacklist:" + token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401: token 已失效
            return false;
        }

        // 5. 解析 Token，获取 userId
        Long userId = jwtUtils.getUserIdFromToken(token);
        Users users = usersMapper.selectById(userId);
        if (users == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401: 用户不存在
            return false;
        }

        // 6. 核心权限判断
        if (users.getRole() >= requiresRole.value()) {
            // 权限满足，将 userId 存入 ThreadLocal，方便后续 Controller 使用
            USER_ID_HOLDER.set(userId);
            return true; // 放行
        } else {
            // 权限不足
            response.setStatus(HttpServletResponse.SC_FORBIDDEN); // 403: 禁止访问
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 请求处理完成后，务必清理 ThreadLocal，防止内存泄漏
        USER_ID_HOLDER.remove();
    }
}