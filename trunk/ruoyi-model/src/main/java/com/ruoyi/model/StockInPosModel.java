package com.ruoyi.model;

import lombok.Data;
import lombok.ToString;

/**
 * 进货单model
 */
@Data
@ToString
public class StockInPosModel {

    private Long stockInId;

    private String title;

    private String approveTime;

    private String deliveryInBillNumber;

    private Integer inType;

    private Integer productQty;
    /**
     * 进仓单完成时间 complete time
     */
    private String inTime;

    private String warehouseSubName;

    private String remark;
}
