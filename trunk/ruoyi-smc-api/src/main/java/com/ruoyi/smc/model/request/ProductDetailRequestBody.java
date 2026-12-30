package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ProductDetailRequestBody extends RequestBody {
    @ApiModelProperty(value = "商品id/活动商品记录id", required = true, example = "8")
    private Long id;

    @ApiModelProperty(value = "详情类型", required = true, example = "0->普通商品；1->精选活动商品； 2->秒杀活动商品")
    private Integer detailType;

    @ApiModelProperty(value = "商品对应的仓库类型", required = true, example = "0->保税仓；1->国内仓； 2->海外仓")
    private Integer warehouseType;

}
