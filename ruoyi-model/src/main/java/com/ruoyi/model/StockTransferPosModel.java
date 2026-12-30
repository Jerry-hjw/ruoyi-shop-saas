package com.ruoyi.model;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class StockTransferPosModel {
    private Long id;

    private String approveTime;

    private String transferTime;

    private String completeTime;

    private String fromWarehouse;

    private String toWarehouse;

    private Integer amount;

    private String operator;

    private String terminalNumber;

    private String fromWarehouseSub;

    private String toWarehouseSub;
}
