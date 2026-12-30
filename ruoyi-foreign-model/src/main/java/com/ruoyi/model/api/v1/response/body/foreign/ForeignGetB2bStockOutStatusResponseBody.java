package com.ruoyi.model.api.v1.response.body.foreign;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ForeignGetB2bStockOutStatusResponseBody extends ResponseBody {


    @ApiModelProperty(value = "是否完成出仓 0--未完成 1-- 已完成")
    private Integer stockOutStatus;

}
