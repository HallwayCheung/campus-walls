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
@TableName("events")
@ApiModel(value = "Events对象", description = "")
public class Events implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键，自增")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("发布用户id")
    @TableField("userId")
    private Long userId;

    @ApiModelProperty("活动标题")
    @TableField("title")
    private String title;

    @ApiModelProperty("活动描述")
    @TableField("description")
    private String description;

    @ApiModelProperty("活动日期")
    @TableField("date")
    private LocalDateTime date;

    @ApiModelProperty("活动地点")
    @TableField("location")
    private String location;

    @ApiModelProperty("创建时间")
    @TableField("createdAt")
    private LocalDateTime createdAt;


}
