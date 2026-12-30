package com.ruoyi.shop.model.seckill;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.sql.Time;

@Data
public class SeckillTimeModel {
    @ApiModelProperty(value = "秒杀活动时间列表ID", example = "26")
    private Long id;
    @ApiModelProperty(value = "秒杀活动开始时间")
    private Time beginTime;
    @ApiModelProperty(value = "秒杀活动结束时间")
    private Time endTime;
    @ApiModelProperty(value = "秒杀活动状态", example = "0")
    private Integer status;

}
