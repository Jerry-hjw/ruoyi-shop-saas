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
public class PlaceOrderByPosRequestBody extends RequestBody {

    @ApiModelProperty(value = "RFID编码列表")
    private String[] rfids;

    @ApiModelProperty(value = "支付方式",required = true)
    private Integer payType;

    @ApiModelProperty(value = "收据图片路径")
    private String picUrl;

    @ApiModelProperty(value = "实付金额",required = true)
    private BigDecimal payAmount;

    @ApiModelProperty(value = "区号", example = "86")
    private String areaCode;

    @ApiModelProperty(value = "手机号", example = "10086")
    private String phone;

    @ApiModelProperty(value = "订单备注", example = "10086")
    private String note;

    @ApiModelProperty(value = "mop支付金额", example = "100")
    private BigDecimal mopPrice;

    @ApiModelProperty(value = "hkd支付金额", example = "100")
    private BigDecimal hkdPrice;

    @ApiModelProperty(value = "客户姓名", example = "100")
    private String memberUsername;

//    @ApiModelProperty(value = "积分抵扣金额", example = "10")
//    private BigDecimal integrationPrice;
//
//    @ApiModelProperty(value = "抵扣积分", example = "100")
//    private Long integration;
//
//    @ApiModelProperty(value = "优惠券领取ID", required = true, example = "1")
//    private Long historyId;

}
