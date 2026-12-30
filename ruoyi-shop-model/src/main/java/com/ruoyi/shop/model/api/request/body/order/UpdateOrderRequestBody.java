package com.ruoyi.shop.model.api.request.body.order;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateOrderRequestBody extends RequestBody {

    /** ID */
    @ApiModelProperty(value = "ID", required = true, example = "1")
    private Long id;

    /** 收货人名称 */
    @ApiModelProperty(value = "收货人名称", required = true, example = "__REDACTED_NAME__")
    private String name;

    /** $column.columnComment */
    @ApiModelProperty(value = "手机号", required = true, example = "__REDACTED_PHONE__")
    private String phoneNumber;

    /** 邮政编码 */
    @ApiModelProperty(value = "邮政编码", required = true, example = "524432")
    private String postCode;

    /** 省份/直辖市 */
    @ApiModelProperty(value = "省份/直辖市", required = true, example = "广东省")
    private String province;

    /** 城市 */
    @ApiModelProperty(value = "城市", required = true, example = "珠海市")
    private String city;

    /** 区 */
    @ApiModelProperty(value = "区", required = true, example = "香洲区")
    private String region;

    /** 详细地址(街道) */
    @ApiModelProperty(value = "详细地址(街道)", required = true, example = "跨境工业区XXX")
    private String detailAddress;

    /** 地区编码 */
    @ApiModelProperty(value = "地区编码", required = true, example = "000000")
    private String areaCode;

    /** 支付类型 */
    @ApiModelProperty(value = "支付类型", required = true, example = "1")
    private Integer payType;

    /** 手续费 */
    @ApiModelProperty(value = "手续费", required = true, example = "64.64")
    private BigDecimal chargeAmount;

}
