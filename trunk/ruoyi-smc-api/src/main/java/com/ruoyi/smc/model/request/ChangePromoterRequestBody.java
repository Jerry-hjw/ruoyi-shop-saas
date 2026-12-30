package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ChangePromoterRequestBody extends RequestBody {

    @ApiModelProperty(value = "销售员Id",example = "001", required = true)
    private String promoterId;

    @ApiModelProperty(value = "状态",example = "0-未验证 1-已验证 2-已禁用", required = true)
    private Integer status;

}
