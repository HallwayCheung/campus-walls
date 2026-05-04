package modular.prosperity.controller.task.param;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import modular.prosperity.constant.responseparam.PageBaseSearchParam;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class TasksSearchParam extends PageBaseSearchParam {

    @ApiModelProperty("发布者ID")
    private Long userId;

    @ApiModelProperty("任务标题")
    private String title;

    @ApiModelProperty("任务要求（如技能、时间）")
    private String requirements;

    @ApiModelProperty("标签（如[\"学习\",\"工作\"]）")
    private String tags;

    @ApiModelProperty("奖励（现金/非现金，如“10元”）")
    private String reward;

    @ApiModelProperty("截止日期")
    private LocalDateTime deadline;

    @ApiModelProperty("任务位置（经纬度）")
    private Integer location;

    @ApiModelProperty("任务状态")
    private String status;

    @ApiModelProperty("创建时间")
    private String createdAt;

    @ApiModelProperty("模糊搜索传入参数")
    private String searchParam;
}
