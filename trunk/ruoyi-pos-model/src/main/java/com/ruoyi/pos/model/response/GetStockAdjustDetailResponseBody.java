package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosStockAdjustProductModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * GetStockAdjustDetailResponseBody
 *
 * @author haojun.wu
 */
@Data
public class GetStockAdjustDetailResponseBody extends ResponseBody {

    @ApiModelProperty(value = "调节单号")
    private Long adjustId;

    @ApiModelProperty(value = "商品列表")
    private List<PosStockAdjustProductModel> productModelList;

    @ApiModelProperty(value = "调节时间")
    private String adjustTime;

    @ApiModelProperty(value = "终端编号")
    private String terminalNumber;

    @ApiModelProperty(value = "操作员")
    private String operator;

    @ApiModelProperty(value = "是否由盘点单生成")
    private Boolean isCreateByCheck;

    @ApiModelProperty(value = "子仓库ID")
    private Long warehouseSubId;

    @ApiModelProperty(value = "子仓库")
    private String warehouseSubName;

}
