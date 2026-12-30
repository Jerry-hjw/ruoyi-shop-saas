package com.ruoyi.erp.form;

import lombok.Data;

@Data
public class WarehouseProductAreaQueryForm {
    private Integer pageSize;

    private Integer currentPage;

    private Long warehouseId;

    private String updateTime;

    private Long subWarehouseId;

    private Integer offset;
}
