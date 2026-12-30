package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.shop.model.seckill.SeckillTimeModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel
@Data
public class GetSeckillTimeListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "精选活动商品列表")
    List<SeckillTimeModel> list;
}
