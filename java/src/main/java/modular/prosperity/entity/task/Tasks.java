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
@TableName("tasks")
@ApiModel(value = "Tasks对象", description = "")
public class Tasks implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键，自增")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("发布者ID")
    @TableField("userId")
    private Long userId;

    @ApiModelProperty("任务标题")
    @TableField("title")
    private String title;

    @ApiModelProperty("任务描述")
    @TableField("description")
    private String description;

    @ApiModelProperty("任务要求（如技能、时间）")
    @TableField("requirements")
    private String requirements;

    @ApiModelProperty("截止日期")
    @TableField("deadline")
    private LocalDateTime deadline;

    @ApiModelProperty("标签（如[\"学习\",\"工作\"]）")
    @TableField("tags")
    private String tags;

    @ApiModelProperty("奖励（现金/非现金，如“10元”）")
    @TableField("reward")
    private String reward;

    @ApiModelProperty("任务状态 0：开放，1：进行中，2：已完成，3：已取消")
    @TableField("status")
    private Integer status;

    @ApiModelProperty("任务位置（经纬度）")
    @TableField("location")
    private Integer location;

    @ApiModelProperty("创建时间")
    @TableField("createdAt")
    private LocalDateTime createdAt;

    @ApiModelProperty("更新时间")
    @TableField("updatedAt")
    private LocalDateTime updatedAt;


}
