package com.ruoyi.model;

import lombok.Data;

import java.util.Date;


/**
 * ErpCheckDetailModel
 *
 * @author haojun.wu
 */
@Data
public class ErpCheckDetailModel {

    private Long checkId;
    private Integer checkStatus;

    private Long warehouseId;
    private String warehouseName;

    private Long warehouseSubId;
    private String warehouseSubName;

    private Date checkBeginTime;
    private Date checkCompletedTime;

    private Long productId;
    private String productName;
    private String productPic;

    private Long skuStockId;
    private String skuStockName;
    private String spData;
    private String skuStockPic;

    private Integer theoryQuantity;
    private Integer actualQuantity;
    private Integer differentQuantity;

    private Integer theoryLockQuantity;
    private Integer actualLockQuantity;
    private Integer differentLockQuantity;

    private Integer theoryConstituteQuantity;
    private Integer actualConstituteQuantity;
    private Integer differentConstituteQuantity;

    private Long operator;
    private Long terminalNumberId;

}
