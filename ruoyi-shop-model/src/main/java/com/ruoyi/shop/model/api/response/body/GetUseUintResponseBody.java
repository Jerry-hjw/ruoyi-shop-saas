package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author ligenlin
 * @create 2022-06:17-16:34
 */
@Data
public class GetUseUintResponseBody extends ResponseBody  {

    @ApiModelProperty(value = "最少使用积分", example = "500")
    private String useUnit;
}
