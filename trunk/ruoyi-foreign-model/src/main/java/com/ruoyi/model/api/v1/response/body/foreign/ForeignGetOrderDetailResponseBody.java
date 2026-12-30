package com.ruoyi.model.api.v1.response.body.foreign;

import com.ruoyi.model.B2bOrderModel;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class ForeignGetOrderDetailResponseBody extends ResponseBody {

    @ApiModelProperty(value = "detail")
    private B2bOrderModel detail;
}
