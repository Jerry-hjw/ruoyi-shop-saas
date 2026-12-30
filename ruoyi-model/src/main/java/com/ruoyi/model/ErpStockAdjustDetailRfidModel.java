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
public class ErpStockAdjustDetailRfidModel implements Serializable {

    private Long stockAdjustDetailId;

    private String rfid;

    private String productSn;

    private Date stockInTime;

    private String remark;

    private String itemNo;

}
