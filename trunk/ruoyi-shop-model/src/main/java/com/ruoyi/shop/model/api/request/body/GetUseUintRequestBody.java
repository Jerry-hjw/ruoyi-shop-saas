package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author ligenlin
 * @create 2022-06:17-16:54
 */
@Data
public class GetUseUintRequestBody extends RequestBody {
    @ApiModelProperty(value = "积分使用类型", example = "1")
    private Integer type;
}
