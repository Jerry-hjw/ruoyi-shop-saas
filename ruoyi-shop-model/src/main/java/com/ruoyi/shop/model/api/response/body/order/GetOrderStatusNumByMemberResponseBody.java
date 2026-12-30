package com.ruoyi.shop.model.api.response.body.order;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.shop.model.order.GetOrderStatusNumByMemberModel;
import lombok.Data;

import java.util.List;

/**
 * AddCartItemResponseBody
 *
 * @author ruoyi
 */
@Data
public class GetOrderStatusNumByMemberResponseBody extends ResponseBody {

    List<GetOrderStatusNumByMemberModel> getOrderStatusNumByMemberModelList;

}
