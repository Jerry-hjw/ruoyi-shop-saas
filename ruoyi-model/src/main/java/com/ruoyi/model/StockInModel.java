package com.ruoyi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 进货单model
 */
@Data
@ToString
public class StockInModel {

    private Long stockInId;
    private Long warehouseID;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date inTime;
    private Long createOpt;

    private String title;

    private String warehouseName;
    private Integer type; //仓库类型

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;
    private Long approveOpt;
    private Integer status;
    private String rejectReason;
    private String remark;
    private String dnid;
    private Long innerPlatformId;
    private Integer inType;


    private Long creator;
    private String creatorName;

    //进货单详情josn字符串
    private String stockInDetails;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date completeTime;

    private List<String> rfidList;

    private List<StockInDetailModel> stockInDetailList;
    /**
     * POS机终端号
     */
    private String terminalNumber;
    /**
     * POS机操作员
     */
    private Long posOperator;
    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 从库出仓单id(内部销售记录)
     */
    private Long slaveStockOutId;

    /**
     * 客户订单号(采购单)
     */
    private String purchaseOrderSn;

    /**
     * 未打印数
     */
    private Integer printCount;

    /**
     * 子仓库id
     */
    private Long warehouseSubId;

    /**
     * 加盟商仓库Id
     */
    private String franchiseeWarehouseId;
}
