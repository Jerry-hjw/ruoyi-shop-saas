package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosStockCheckModel;
import com.ruoyi.pos.model.PosStockCheckProductModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * GetStockCheckDetailResponseBody
 *
 * @author haojun.wu
 */
@Data
public class GetStockCheckDetailResponseBody extends ResponseBody {

    @ApiModelProperty(value = "盘点编号")
    private Long checkId;

    @ApiModelProperty(value = "盘点单状态")
    private Integer checkStatus;

    @ApiModelProperty(value = "盘点开始时间")
    private String checkBeginTime;

    @ApiModelProperty(value = "盘点结束时间")
    private String checkEndTime;

    @ApiModelProperty(value = "仓库名称")
    private String warehouseName;

    @ApiModelProperty(value = "子仓库名称")
    private String warehouseSubName;

    @ApiModelProperty(value = "终点编号")
    private String terminalNumber;

    @ApiModelProperty(value = "操作员")
    private String operator;

    @ApiModelProperty(value = "盘点单商品列表")
    private List<PosStockCheckProductModel> productModelList;

    @ApiModelProperty(value = "盘点单商品列表总数")
    private Long productModelListTotal;

    @ApiModelProperty(value = "已盘点数")
    private Integer hasCheckQuantity;

    @ApiModelProperty(value = "未盘点数")
    private Integer hasNotCheckQuantity;

    @ApiModelProperty(value = "盘点总数")
    private Integer checkTotalQuantity;

}
