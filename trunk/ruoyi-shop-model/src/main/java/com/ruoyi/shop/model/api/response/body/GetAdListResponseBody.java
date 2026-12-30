package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class GetAdListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "广告首页轮播图列表")
    private List<GetShopAdvertisementModel> adList;
}
