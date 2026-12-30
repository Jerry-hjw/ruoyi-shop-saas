package com.ruoyi.model;

import lombok.Data;

@Data
public class PrintWarehouseRfidModel {
    private String printBatchNumber;

    private String rfidStr;

    private Integer printLabelType;
}
