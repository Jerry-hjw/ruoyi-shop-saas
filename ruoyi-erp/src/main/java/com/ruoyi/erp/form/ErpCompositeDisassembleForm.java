package com.ruoyi.erp.form;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 复合商品拆装单FORM
 *
 * @author ruoyi
 * @date 2021-12-08
 */
@Data
public class ErpCompositeDisassembleForm implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long compositeProductId;

    private Long uintId;

    private Date createTime;

    private Long operatorId;

    /**
     * 审核状态：【-1】已取消；【0】待审核；【1】审核通过；【2】已拒绝；【3】已完成
     */
    private Integer status;

    private Long warehouseId;

    private Long warehouseSubId;

    private Long compositeWarehouseProductId;

    private String productName;

    private String rfid;

    private String productCode;

    // 是否是进仓查询标记， 1：是
    private Integer isStockIn;

    private Date beginTime;

    private Date endTime;

}
