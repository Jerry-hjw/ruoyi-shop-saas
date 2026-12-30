package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * GetWarehouseRequestBody
 *
 * @author ruoyi
 */
@Data
public class PayByPosRequestBody extends RequestBody {

    @ApiModelProperty(value = "订单编号", example = "2021-09-14")
    private String orderSn;

    @ApiModelProperty(value = "收据图片路径")
    private String picUrl;

    @ApiModelProperty(value = "实付金额",required = true)
    private BigDecimal payAmount;

    @ApiModelProperty(value = "支付类型",required = true)
    private Integer payType;

    @ApiModelProperty(value = "mop支付金额", example = "100")
    private BigDecimal mopPrice;

    @ApiModelProperty(value = "hkd支付金额", example = "100")
    private BigDecimal hkdPrice;

    @ApiModelProperty(value = "订单备注", example = "10086")
    private String note;

}
