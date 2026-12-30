package com.ruoyi.shop.model.api.response.body.address;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.shop.model.order.PlaceOrderModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel
public class GetReceiveAddressEditResponseBody extends ResponseBody {

    /** $column.columnComment */
    @ApiModelProperty(value = "唯一标识", required = true, example = "8")
    private Long id;

    /** $column.columnComment */
    @ApiModelProperty(value = "用户编号", required = true, example = "8")
    private Long memberId;

    /** 收货人名称 */
    @ApiModelProperty(value = "收货人名称", required = true, example = "__REDACTED_NAME__")
    private String name;

    /** $column.columnComment */
    @ApiModelProperty(value = "手机号", required = true, example = "__REDACTED_PHONE__")
    private String phoneNumber;

    /** 是否为默认 */
    @ApiModelProperty(value = "是否为默认", required = true, example = "0")
    private Integer defaultStatus;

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
}
