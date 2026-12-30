package com.ruoyi.model;

import lombok.Data;

import java.util.List;

@Data
public class StockTransferProductModel {
    private Integer amount;

    private String logo;

    private Long productId;

    private String name;

    private Long specId;

    private String sku;

    private List<StockTransferRfidModel> transferRfidModelList;
}
