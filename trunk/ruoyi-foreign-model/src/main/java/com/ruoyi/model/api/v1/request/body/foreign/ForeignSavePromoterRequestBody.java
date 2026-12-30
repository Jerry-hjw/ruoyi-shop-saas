package com.ruoyi.model.api.v1.request.body.foreign;


import com.ruoyi.common.annotation.Signature;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ForeignSavePromoterRequestBody extends RequestBody {

    @Signature
    @ApiModelProperty(value = "分销商电话")
    private String distributorPhone;

    @Signature
    @ApiModelProperty(value = "分销商区号")
    private String distributorAreaCode;

    @Signature
    @ApiModelProperty(value = "促销员电话")
    private String promoterPhone;

    @Signature
    @ApiModelProperty(value = "促销员区号")
    private String promoterAreaCode;

    @Signature
    @ApiModelProperty(value = "促销员名称")
    private String name;

    @Signature
    @ApiModelProperty(value = "促销员ID")
    private String uuid;

    @Signature
    @ApiModelProperty(value = "促销员推荐码")
    private String promotionCode;

}
