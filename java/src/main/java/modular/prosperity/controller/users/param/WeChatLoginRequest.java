package modular.prosperity.controller.users.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class WeChatLoginRequest {

    @ApiModelProperty("微信登录临时授权码")
    private String code;
}