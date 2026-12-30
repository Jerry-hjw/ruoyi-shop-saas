package com.ruoyi.smc.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SmcNoticeListModel {

    @ApiModelProperty(value = "通知ID",example = "1")
    private Long noticeId;

    @ApiModelProperty(value = "标题",example = "1")
    private String title;

    @ApiModelProperty(value = "创建时间",example = "1")
    private String createDateTime;

}
