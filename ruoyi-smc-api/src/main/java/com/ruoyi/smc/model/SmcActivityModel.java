package com.ruoyi.smc.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SmcActivityModel {

    @ApiModelProperty(value = "活动的ID", example = "1")
    private Long id;

    @ApiModelProperty(value = "活动logo", example = "/profile/2021/03/01/0c923663-818a-464d-8afd-b13ed138d061.jpg")
    private String logo;

    @ApiModelProperty(value = "活动大图", example = "/profile/2021/03/01/0c923663-818a-464d-8afd-b13ed138d061.jpg")
    private String bigPic;

    @ApiModelProperty(value = "活动标题", example = "0")
    private String title;

}
