package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.shop.model.api.response.body.GetShopAdvertisementModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class GetCouponListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "优惠券列表")
    private List<GetCouponModel> getCouponModelList;

    @ApiModelProperty(value = "总数")
    private Long total;

}
