package com.ruoyi.smc.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class GetCommissionResponseBody extends ResponseBody {

    @ApiModelProperty(value = "可用金额", example = "8848.00")
    private BigDecimal availableBalance;

    @ApiModelProperty(value = "冻结金额", example = "8848.00")
    private BigDecimal frozenBalance;

}
