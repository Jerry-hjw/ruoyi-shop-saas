package com.ruoyi.model.api.v1.response.body.foreign;

import com.alibaba.fastjson.JSONArray;
import lombok.Data;

import java.util.List;

@Data
public class ForeignStockOutModel {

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

    private List<ForeignStockOutDetailModel> stockOutDetailList;

    private JSONArray files;

    /**
     * 内部销售单记录的从库仓库id
     */
    private Long slaveWarehouseId;
}
