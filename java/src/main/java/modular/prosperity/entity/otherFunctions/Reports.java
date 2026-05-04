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
@TableName("reports")
@ApiModel(value = "Reports对象", description = "")
public class Reports implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键，自增")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("帖子ID（可选）")
    @TableField("postId")
    private Long postId;

    @ApiModelProperty("任务ID（可选）")
    @TableField("taskId")
    private Long taskId;

    @ApiModelProperty("举报者ID")
    @TableField("userId")
    private Long userId;

    @ApiModelProperty("举报原因")
    @TableField("reason")
    private String reason;

    @ApiModelProperty("举报状态")
    @TableField("status")
    private String status;

    @ApiModelProperty("举报时间")
    @TableField("createdAt")
    private LocalDateTime createdAt;


}
