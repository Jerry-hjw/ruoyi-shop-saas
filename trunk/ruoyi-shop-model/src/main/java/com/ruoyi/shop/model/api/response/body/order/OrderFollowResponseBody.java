package com.ruoyi.shop.model.api.response.body.order;

import com.ruoyi.kuaidi100.model.KuaidiResponse;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import lombok.Data;

import java.util.List;

/**
 * AddCartItemResponseBody
 *
 * @author ruoyi
 */
@Data
public class OrderFollowResponseBody extends ResponseBody {

    List<KuaidiResponse> kuaidiResponseList;

}
