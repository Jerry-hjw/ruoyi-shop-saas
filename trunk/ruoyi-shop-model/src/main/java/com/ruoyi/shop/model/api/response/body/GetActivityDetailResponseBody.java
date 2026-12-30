package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel
@Data
public class GetActivityDetailResponseBody extends ResponseBody {

    @ApiModelProperty(value = "精选活动ID", example = "7")
    private Long id;

    @ApiModelProperty(value = "精选活动名称", example = "精选活动")
    private String title;

    @ApiModelProperty(value = "精选活动logo", example = "/profile/2021/03/17/8babf11d-ef4c-407e-bd0c-b86b754017cc.jpg")
    private String logo;

    @ApiModelProperty(value = "精选活动大图", example = "/profile/2021/03/17/8babf11d-ef4c-407e-bd0c-b86b754017cc.jpg")
    private String bigPic;

    @ApiModelProperty(value = "PC精选活动大图", example = "/profile/2021/03/17/8babf11d-ef4c-407e-bd0c-b86b754017cc.jpg")
    private String pcBigPic;

}
