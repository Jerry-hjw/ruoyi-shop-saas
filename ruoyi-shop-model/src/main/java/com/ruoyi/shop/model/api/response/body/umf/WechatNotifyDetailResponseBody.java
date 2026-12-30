package com.ruoyi.shop.model.api.response.body.umf;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.umf.api.payments.PayInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author ruoyi
 */

@Data
public class WechatNotifyDetailResponseBody extends ResponseBody {

    private PayInfo payInfo;

    private String signStr;

    private String umfSign;

    private Long orderId;
}
