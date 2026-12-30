package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosTransferProductModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class GetTransferDetailResponseBody extends ResponseBody {
    @ApiModelProperty(value = "状态", example = "已完成")
    private String status;

    @ApiModelProperty(value = "调拨单号", example = "127")
    private Long id;

    @ApiModelProperty(value = "调拨时间", example = "2021-09-10 14:20:15")
    private String transferTime;

    @ApiModelProperty(value = "调出仓库", example = "海外仓")
    private String fromWarehouse;

    @ApiModelProperty(value = "调入仓库id", example = "65")
    private Long toWarehouseId;

    @ApiModelProperty(value = "调入仓库", example = "香港海外仓")
    private String toWarehouse;

    @ApiModelProperty(value = "调出子仓库id", example = "65")
    private Long fromSubWarehouseId;

    @ApiModelProperty(value = "调出子仓库", example = "默认子仓库")
    private String fromSubWarehouse;

    @ApiModelProperty(value = "调入子仓库id", example = "65")
    private Long toSubWarehouseId;

    @ApiModelProperty(value = "调入子仓库", example = "默认子仓库")
    private String toSubWarehouse;

    @ApiModelProperty(value = "商品数量", example = "10")
    private Integer amount;

    @ApiModelProperty(value = "商品列表")
    private List<PosTransferProductModel> transferProductList;

    @ApiModelProperty(value = "终端号", example = "A0001")
    private String terminalNumber;

    @ApiModelProperty(value = "操作员", example = "__REDACTED_NAME__")
    private String operator;
}
