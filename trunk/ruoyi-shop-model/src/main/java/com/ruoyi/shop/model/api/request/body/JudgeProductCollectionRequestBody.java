package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@ApiModel
@Data
public class JudgeProductCollectionRequestBody extends RequestBody {

    @ApiModelProperty(value = "商品ID", example = "1")
    private Long productId;

    @ApiModelProperty(value = "仓库类型", example = "1")
    private Integer warehouseType;

    @ApiModelProperty(value = "收藏类型", example = "1")
    private Integer type;

    @ApiModelProperty(value = "活动ID")
    private Long activityProductId;

    @ApiModelProperty(value = "精选活动ID")
    private Long seckillProductId;

}
