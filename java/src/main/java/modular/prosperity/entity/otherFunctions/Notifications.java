package modular.prosperity.entity.otherFunctions;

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
@TableName("notifications")
@ApiModel(value = "Notifications对象", description = "")
public class Notifications implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键，自增")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("接收者ID")
    @TableField("userId")
    private Long userId;

    @ApiModelProperty("通知类型")
    @TableField("type")
    private String type;

    @ApiModelProperty("帖子ID（可选）")
    @TableField("postId")
    private Long postId;

    @ApiModelProperty("评论ID（可选）")
    @TableField("commentId")
    private Long commentId;

    @ApiModelProperty("任务ID（可选）")
    @TableField("taskId")
    private Long taskId;

    @ApiModelProperty("是否已读")
    @TableField("isRead")
    private Boolean isRead;

    @ApiModelProperty("创建时间")
    @TableField("createdAt")
    private LocalDateTime createdAt;


}
