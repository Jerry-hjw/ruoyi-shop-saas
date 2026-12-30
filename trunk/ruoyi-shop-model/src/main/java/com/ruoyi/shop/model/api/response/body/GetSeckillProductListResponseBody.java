package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel
@Data
public class GetSeckillProductListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "精选活动商品列表")
    private List<SecKillProductModel> list;

    @ApiModelProperty(value = "倒计时数")
    private Long time;

    @ApiModelProperty(value = "默认时间ID")
    private Long currentTimeId;

    @ApiModelProperty(value = "当前时间状态")
    private Integer status;
}
