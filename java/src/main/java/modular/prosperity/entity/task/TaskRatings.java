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
@TableName("task_ratings")
@ApiModel(value = "TaskRatings对象", description = "")
public class TaskRatings implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键，自增")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("任务ID")
    @TableField("taskId")
    private Long taskId;

    @ApiModelProperty("评价者ID")
    @TableField("raterId")
    private Long raterId;

    @ApiModelProperty("被评价者ID")
    @TableField("rateeId")
    private Long rateeId;

    @ApiModelProperty("评分（1-5）")
    @TableField("score")
    private Integer score;

    @ApiModelProperty("评价内容")
    @TableField("comment")
    private String comment;

    @ApiModelProperty("评价时间")
    @TableField("createdAt")
    private LocalDateTime createdAt;


}
