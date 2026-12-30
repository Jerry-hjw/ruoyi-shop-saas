package com.ruoyi.erp.form;

import lombok.Data;

import java.io.Serializable;

/**
 * @author haojun.wu
 */
@Data
public class ErpStockCheckDetailRfidForm implements Serializable {

    private Long checkId;

    private Integer pageSize;

    private Integer currentPage;

    private Long productId;

    private Integer checkStatus;

    private Long skuStockId;

}
