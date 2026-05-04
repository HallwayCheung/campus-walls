package modular.prosperity.constant.config;

import modular.prosperity.constant.utils.PermissionInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private PermissionInterceptor permissionInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(permissionInterceptor)
                .addPathPatterns("/**") // 拦截所有请求路径
                // 排除不需要进行权限拦截的路径
                .excludePathPatterns(
                        "/users/register",
                        "/users/login",
                        "/users/loginWechat",// 放行 /users/ 开头的接口 (登录、注册，微信登录)
                        "/swagger-ui/**", // 如果你用了 Swagger
                        "/v3/api-docs/**" // 如果你用了 Swagger
                        // ... 其他需要放行的公共路径
                );
    }
}