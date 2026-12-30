package com.ruoyi.shop.model.api.request.body.order;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * PlaceOrderBuyNowRequestBody
 *
 * @author ruoyi
 */
@Data
public class PlaceOrderBuyNowRequestBody extends RequestBody {

    @ApiModelProperty(value = "商品ID",example = "1")
    private Long productId;

    @ApiModelProperty(value = "仓库类型",example = "1")
    private Integer warehouseType;

    @ApiModelProperty(value = "skuID",example = "1")
    private Long skuId;

    @ApiModelProperty(value = "数量",example = "1")
    private Long quantity;

    @ApiModelProperty(value = "活动类型",example = "0")
    private Integer activityType;

    @ApiModelProperty(value = "活动商品ID",example = "0")
    private Long activityId;

}
