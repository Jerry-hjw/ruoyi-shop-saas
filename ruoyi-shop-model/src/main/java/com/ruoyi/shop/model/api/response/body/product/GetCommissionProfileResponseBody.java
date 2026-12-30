package com.ruoyi.shop.model.api.response.body.product;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class GetCommissionProfileResponseBody extends ResponseBody {

    private Long id;
    @ApiModelProperty(value = "推荐码")
    private String distributorCode;
    @ApiModelProperty(value = "可提现金额")
    private BigDecimal frozenBalance;
    @ApiModelProperty(value = "冻结金额")
    private BigDecimal availableBalance;
    @ApiModelProperty(value = "每月成交笔数")
    private Integer orderNum;
    @ApiModelProperty(value = "每月新用户数")
    private Integer memberMonthNum;
    @ApiModelProperty(value = "累积用户数")
    private Integer memberTotalNum;
    @ApiModelProperty(value = "用户id")
    private Long memberId;
    @ApiModelProperty(value = "加盟商id")
    private Long franchiseeId;
}
