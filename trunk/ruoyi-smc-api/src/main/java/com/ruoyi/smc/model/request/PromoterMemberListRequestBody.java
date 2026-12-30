package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PromoterMemberListRequestBody extends RequestBody {

    @ApiModelProperty(value = "销售员ID", required = true, example = "12312")
    private String promoterId;

    @ApiModelProperty(value = "每页记录条数", required = true, example = "8")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页数", required = true, example = "1")
    private Integer currentPage;

    @ApiModelProperty(value = "会员名称/手机号码", example = "0001")
    private String searchValue;

    @ApiModelProperty(value = "是否按订单金额降序(排序方式只能2选1，没有是不传)", example = "true")
    private Boolean isSortByPriceDesc;

    @ApiModelProperty(value = "是否按佣金降序(排序方式只能2选1，没有是不传)", example = "true")
    private Boolean isSortByCommissionDesc;

}
