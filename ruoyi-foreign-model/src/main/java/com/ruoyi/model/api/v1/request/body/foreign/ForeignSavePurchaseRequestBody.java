package com.ruoyi.model.api.v1.request.body.foreign;


import com.ruoyi.common.annotation.Signature;
import com.ruoyi.model.ErpB2bPurchaseOrderDetailModel;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ForeignSavePurchaseRequestBody extends RequestBody {

    /**
     * 仓库类型
     */
    @Signature
    @ApiModelProperty(value = "仓库类型")
    private Integer warehouseType;

    /**
     * 内部销售采购单号
     */
    @Signature
    @ApiModelProperty(value = "内部销售采购单号")
    private String b2bPurchaseOrderSn;

    /**
     * 币种
     */
    @Signature
    @ApiModelProperty(value = "币种")
    private String currency;

    /**
     * 创建人
     */
    @Signature
    @ApiModelProperty(value = "创建人")
    private Long creator;

    /**
     * 来自平台id
     */
    @Signature
    @ApiModelProperty(value = "来自平台id")
    private Long formPlatformId;

    /**
     * 内部销售采购单详细List
     */
    @ApiModelProperty(value = "内部销售采购单详细List")
    private List<ErpB2bPurchaseOrderDetailModel> b2bPurchaseOrderDetailList;
}
