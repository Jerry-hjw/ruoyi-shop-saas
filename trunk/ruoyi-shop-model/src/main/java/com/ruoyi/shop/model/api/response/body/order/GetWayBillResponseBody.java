package com.ruoyi.shop.model.api.response.body.order;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class GetWayBillResponseBody extends ResponseBody {

    @ApiModelProperty(value = "运单信息")
    private List<String> WayBillInfo;

}
