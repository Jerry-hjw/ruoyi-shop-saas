package com.ruoyi.erp.form;

import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author haojun.wu
 */
@Data
@ToString
public class ErpRfidForm implements Serializable {

    private Long checkId;

    /**
     * checkDetailId
     */
    private Long id;

    private String type;

    private Integer pageSize;

    private Integer currentPage;

    // QUERY~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    /**
     * rfid编码
     */
    private String rfid;

    /**
     * 商品编码
     */
    private String productCode;

    private Long stockInId;
    private Long productId;
    private Long skuStockId;

    private Date stockInBeginTime;
    private Date stockInEndTime;

    private Date createBeginTime;
    private Date createEndTime;

    private Date updateBeginTime;
    private Date updateEndTime;

    private Integer warehouseProductsStatus;

    /**
     * 盘点单专用：盘点状态
     */
    private Integer checkStatus;

    /**
     * 打印标签时间
     */
    private Date retypeTime;

    /**
     * 标签打印状态
     */
    private Integer printStatus;

    private Long constituteId;

    /**
     * 组装 WarehouseProducts 表ID
     */
    private Long constituteWarehouseProductsId;

    private Long warehouseId;

    private Long warehouseSubId;

    // 冻结替换使用 ******************************
    //需要替换的仓库商品id
    private Long oldWarehouseProductId;

    //用来替换的仓库商品id
    private Long replaceWarehouseProductId;

    private String itemNo;

    /**
     * 例如 出仓单明细的ID
     */
    private Long detailId;

}
