package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.common.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel
public class IntegrationHistoryModel {

    @ApiModelProperty(value = "积分变更状态")
    private Integer changeType;

    @Excel(name = "积分变更数量")
    private Long changeCount;

    @Excel(name = "积分变更信息")
    private String message;

    @Excel(name = "积分变更时间")
    private String changeTime;

}