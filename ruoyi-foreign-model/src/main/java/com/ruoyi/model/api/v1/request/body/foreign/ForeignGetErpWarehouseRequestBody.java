package com.ruoyi.model.api.v1.request.body.foreign;

import com.ruoyi.common.annotation.Signature;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:
 * @author: genlin.Li
 * @create: 2023-04-27 17:36
 **/
@Data
public class ForeignGetErpWarehouseRequestBody extends RequestBody {


    @Signature
    @ApiModelProperty(value = "code")
    private String code;
}
