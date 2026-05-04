package modular.prosperity.entity.task;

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
@TableName("task_applications")
@ApiModel(value = "TaskApplications对象", description = "")
public class TaskApplications implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键，自增")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("任务ID")
    @TableField("taskId")
    private Long taskId;

    @ApiModelProperty("申请者ID")
    @TableField("userId")
    private Long userId;

    @ApiModelProperty("申请说明")
    @TableField("description")
    private String description;

    @ApiModelProperty("申请状态0：待处理，1：已接受，2：已拒绝")
    @TableField("status")
    private Integer status;

    @ApiModelProperty("申请时间")
    @TableField("createdAt")
    private LocalDateTime createdAt;

    @ApiModelProperty("更新时间")
    @TableField("updatedAt")
    private LocalDateTime updatedAt;


}
