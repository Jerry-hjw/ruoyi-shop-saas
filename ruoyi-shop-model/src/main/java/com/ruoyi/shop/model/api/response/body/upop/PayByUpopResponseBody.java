package com.ruoyi.shop.model.api.response.body.upop;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.shop.model.api.request.body.umf.KycModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author ruoyi
 */

@Data
public class PayByUpopResponseBody extends ResponseBody {

    @ApiModelProperty(value = "返回的渠道url")
    private String html;


}
