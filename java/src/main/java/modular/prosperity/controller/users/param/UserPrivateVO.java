package modular.prosperity.controller.users.param;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;


/**
 * 这个对象包含可以被自己看到的字段
 */
@Data
@EqualsAndHashCode(callSuper = true) // 确保继承的字段也能被 equals 和 hashCode 包含
public class UserPrivateVO extends UserPublicVO {

    @ApiModelProperty("登录账号")
    private String userCode;

    @ApiModelProperty("账号邮箱，可用于登录")
    private String email;

    @ApiModelProperty("账号手机号码，可用于登录")
    private String phoneNumber;

    @ApiModelProperty("是否匿名（默认false）")
    private Boolean isAnonymous;

    @ApiModelProperty("隐私设置（如隐藏openId）")
    private String privacySettings;

    @ApiModelProperty("密码")
    private String password;

    @ApiModelProperty("创建时间")
    private LocalDateTime createdAt;
}