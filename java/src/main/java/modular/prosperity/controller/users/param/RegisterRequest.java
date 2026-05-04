package modular.prosperity.controller.users.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data // Lombok 注解，自动生成 getter, setter, toString 等方法
public class RegisterRequest {
    @ApiModelProperty("用户名")
    private String username;

    @ApiModelProperty("密码")
    private String password;
}