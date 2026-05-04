package modular.prosperity.controller.otherFunctions.param;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import modular.prosperity.constant.responseparam.PageBaseSearchParam;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class EventsSearchParam extends PageBaseSearchParam {

    @ApiModelProperty("发布用户id")
    private Long userId;

    @ApiModelProperty("活动标题")
    private String title;

    @ApiModelProperty("活动描述")
    private String description;

    @ApiModelProperty("活动日期")
    private LocalDateTime date;

    @ApiModelProperty("活动地点")
    private String location;

    @ApiModelProperty("模糊搜索传入参数")
    private String searchParam;
}
