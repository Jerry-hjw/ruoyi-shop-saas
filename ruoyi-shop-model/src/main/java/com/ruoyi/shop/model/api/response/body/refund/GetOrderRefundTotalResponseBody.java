package com.ruoyi.shop.model.api.response.body.refund;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

public class GetOrderRefundTotalResponseBody extends ResponseBody {

    @ApiModelProperty(value = "退款单总数")
    private Integer total;

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

}
