package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class GetCouponCountResponseBody extends ResponseBody {

    @ApiModelProperty(value = "总数")
    private Integer total;

}
