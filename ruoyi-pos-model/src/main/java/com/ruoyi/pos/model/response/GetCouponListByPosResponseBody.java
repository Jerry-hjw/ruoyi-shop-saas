package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosCouponModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class GetCouponListByPosResponseBody extends ResponseBody {

    @ApiModelProperty(value = "可用优惠券列表")
    private List<PosCouponModel> couponList;

    @ApiModelProperty(value = "不可用优惠券列表")
    private List<PosCouponModel> invalidCouponList;

}
