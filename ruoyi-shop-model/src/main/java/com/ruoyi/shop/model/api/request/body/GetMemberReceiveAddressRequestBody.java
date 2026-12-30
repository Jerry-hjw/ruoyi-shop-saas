package com.ruoyi.shop.model.api.request.body;

import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class GetMemberReceiveAddressRequestBody extends RequestBody {

    @ApiModelProperty(value = "每页记录", required = true, example = "8")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页数", required = true, example = "1")
    private Integer currentPage;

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

}
