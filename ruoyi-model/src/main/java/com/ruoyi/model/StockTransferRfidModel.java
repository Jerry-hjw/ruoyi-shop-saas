package com.ruoyi.model;

import lombok.Data;

@Data
public class StockTransferRfidModel {
    private String rfid;

    private String entryTime;

    private String productSn;

    private String itemNo;
}
