package modular.prosperity.controller.users.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 这个对象只包含可以被任何人看到的字段
 */

@Data
public class UserPublicVO {

    @ApiModelProperty("用户ID")
    private Long id;

    @ApiModelProperty("用户昵称")
    private String nickname;

    @ApiModelProperty("头像URL（腾讯云COS）")
    private String avatar;

    @ApiModelProperty("用户角色（-1封禁用户，0普通用户、1管理员、2超级管理员）")
    private Integer role;

    @ApiModelProperty("创建时间")
    private LocalDateTime createdAt;

    @ApiModelProperty("更新时间")
    private LocalDateTime updatedAt;
}
