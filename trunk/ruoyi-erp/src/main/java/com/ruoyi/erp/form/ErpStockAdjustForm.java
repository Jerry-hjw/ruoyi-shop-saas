package com.ruoyi.erp.form;

import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * 调节单对象 erp_stock_adjust
 *
 * @author ruoyi
 * @date 2021-04-14
 */
@Data
@ToString
public class ErpStockAdjustForm implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer pageSize;

    private Integer currentPage;

    private Long id;

    private Date approveTime;

    private Date transferTime;

    private Integer status;

    private Boolean isSortByApproveTimeDesc;

    private Boolean isSortByTransferTimeDesc;

    private Date approveBeginTime;
    private Date approveEndTime;

    private Date adjustBeginTime;
    private Date adjustEndTime;

    private Long warehouseId;

    private Long warehouseSubId;

}
