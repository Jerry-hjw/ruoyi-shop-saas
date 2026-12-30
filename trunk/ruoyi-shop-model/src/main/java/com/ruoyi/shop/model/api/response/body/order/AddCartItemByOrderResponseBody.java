package com.ruoyi.shop.model.api.response.body.order;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * AddCartItemResponseBody
 *
 * @author ruoyi
 */
@Data
public class AddCartItemByOrderResponseBody extends ResponseBody {

    @ApiModelProperty(value = "购物车ID",example = "1")
    private List<Long> cartItemIds;

}
