package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@ApiModel
@Data
public class CancelCollectionRequestBody extends RequestBody {

    @ApiModelProperty(value = "收藏ID数组")
    private Long[] collectionIdArray;

    @ApiModelProperty(value = "收藏ID")
    private Long id;

    @ApiModelProperty(value = "商品ID")
    private Long productId;

    @ApiModelProperty(value = "活动类型", example = "0普通、1精选、2限时")
    private Integer type;

    @ApiModelProperty(value = "仓库类型", example = "0保税仓、1国内仓、2海外仓")
    private Integer warehouseType;

    @ApiModelProperty(value = "活动ID")
    private Long activityProductId;

    @ApiModelProperty(value = "精选活动ID")
    private Long seckillProductId;

}
