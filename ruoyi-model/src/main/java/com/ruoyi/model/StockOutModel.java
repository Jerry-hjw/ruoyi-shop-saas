package com.ruoyi.model;

import com.alibaba.fastjson.JSONArray;
import com.ruoyi.model.domain.ErpStockOut;
import lombok.Data;

import java.util.List;

/**
 * 出货单model
 */
@Data
public class StockOutModel extends ErpStockOut {

    private String createTimeBegin;
    private String createTimeEnd;

    private String approveTimeBegin;
    private String approveTimeEnd;

    private String outTimeBegin;
    private String outTimeEnd;

    private String expressCompanyName;
    private String warehouseName;
    private String warehouseSubName;
    private String creatorName;
    private String approverName;

    private String detailListJson;

    /**
     * 出仓单商品总数量
     */
    private Integer outQtySum;

    private List<StockOutDetailModel> stockOutDetailList;

    private JSONArray files;

    /**
     * 内部销售单记录的从库仓库id
     */
    private Long slaveWarehouseId;
}
