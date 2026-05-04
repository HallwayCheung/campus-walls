package modular.prosperity.entity.users;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("users")
@ApiModel(value = "Users对象", description = "")
public class Users implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键，自增")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("登录账号")
    @TableField("userCode")
    private String userCode;

    @ApiModelProperty("账号邮箱，可用于登录")
    @TableField("email")
    private String email;

    @ApiModelProperty("账号手机号码，可用于登录")
    @TableField("phoneNumber")
    private String phoneNumber;

    @ApiModelProperty("微信openId，唯一")
    @TableField("openId")
    private String openId;

    @ApiModelProperty("用户昵称")
    @TableField("nickname")
    private String nickname;

    @ApiModelProperty("头像URL（腾讯云COS）")
    @TableField("avatar")
    private String avatar;

    @ApiModelProperty("是否匿名（默认false）")
    @TableField("isAnonymous")
    private Boolean isAnonymous;

    @ApiModelProperty("隐私设置（如隐藏openId）")
    @TableField("privacySettings")
    private String privacySettings;

    @ApiModelProperty("用户角色（-1封禁用户，0普通用户、1管理员、2超级管理员）")
    @TableField("role")
    private Integer role;

    @ApiModelProperty("创建时间")
    @TableField("createdAt")
    private LocalDateTime createdAt;

    @ApiModelProperty("更新时间")
    @TableField("updatedAt")
    private LocalDateTime updatedAt;

    @ApiModelProperty("密码")
    @TableField("password")
    private String password;
}
