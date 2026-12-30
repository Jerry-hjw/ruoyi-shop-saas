package com.ruoyi.model;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 调节单详情对象 erp_stock_adjust_detail
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@Data
public class ErpStockCheckDetailRfidModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long stockCheckDetailId;

    private String rfid;

    private Integer checkStatus;

    private Date stockInTime;

    private Integer checkedQuantity;

    private Long id;

    private Integer warehouseProductsStatus;

    private String productSn;

    private String itemNo;

}
