package com.ruoyi.erp.form;

import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

@Data
@ToString
public class ErpStockTransferFrom implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer currentPage;

    private Integer pageSize;

    private Integer status;

    private Long transferId;

    private Boolean sortByApproveTime;

    private Boolean sortByTransferTime;

    private Long warehouseId;

    private Long warehouseSubId;
}
