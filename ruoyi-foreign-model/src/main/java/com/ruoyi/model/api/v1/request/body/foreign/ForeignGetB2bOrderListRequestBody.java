package com.ruoyi.model.api.v1.request.body.foreign;


import com.ruoyi.common.annotation.Signature;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ForeignGetB2bOrderListRequestBody extends RequestBody {

    @Signature
    @ApiModelProperty(value = "b2bOrderId")
    private Long b2bOrderId;

    /** 区号 */
    @Signature
    @ApiModelProperty(value = "warehouseId")
    private Long warehouseId;

    @Signature
    @ApiModelProperty(value = "warehouseSubId")
    private Long warehouseSubId;

    @Signature
    @ApiModelProperty(value = "customerId")
    private Long customerId;

    @Signature
    @ApiModelProperty(value = "status")
    private Integer status;

    @Signature
    @ApiModelProperty(value = "statusList")
    private List<Integer> statusList;

    @Signature
    @ApiModelProperty(value = "isStockOut")
    private Integer isStockOut;

    @Signature
    @ApiModelProperty(value = "stockInStatus")
    private Integer stockInStatus;

    @Signature
    @ApiModelProperty(value = "toPlatformId")
    private Long toPlatformId;

    @Signature
    @ApiModelProperty(value = "createBeginTime")
    private Date createBeginTime;

    @Signature
    @ApiModelProperty(value = "stockInStatus")
    private Date createEndTime;

    @Signature
    @ApiModelProperty(value = "stockInStatus")
    private Date approveBeginTime;

    @Signature
    @ApiModelProperty(value = "stockInStatus")
    private Date approveEndTime;

    @Signature
    @ApiModelProperty(value = "paymentType")
    private Integer paymentType;
}
