package modular.prosperity.constant.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 自定义权限注解
 * 用于标记在 Controller 方法上，声明访问该方法所需的最低角色级别
 */
@Target(ElementType.METHOD) // 这个注解只能用在方法上
@Retention(RetentionPolicy.RUNTIME) // 这个注解在运行时保留，这样拦截器才能通过反射读取到它
public @interface RequiresRole {
    /**
     * 定义一个 int 类型的参数，用于接收所需的角色级别
     * 例如：@RequiresRole(0) 表示需要角色级别 >= 0
     */
    int value();
}