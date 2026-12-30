package com.ruoyi.shop.model.api.response.body.order;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import lombok.Data;

import java.util.Map;

/**
 * AddCartItemResponseBody
 *
 * @author ruoyi
 */
@Data
public class GetPayTypeResponseBody extends ResponseBody {

    private Map<String,Object> payType;

    private Long time;

    private String outOrderId;


}
