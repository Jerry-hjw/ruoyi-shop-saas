package com.ruoyi.shop.model.api.request.body.order;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import lombok.Data;

/**
 * GetContentRequestBody
 *
 * @author ruoyi
 */
@Data
public class PayOrderRequestBody extends RequestBody {

    private Long orderId;

    private Integer payType;

    private String openId;
}
