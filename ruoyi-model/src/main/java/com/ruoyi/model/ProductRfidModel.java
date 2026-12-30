package com.ruoyi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author haojun.wu
 */
@Data
public class ProductRfidModel implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * rfid编码
     */
    private String rfid;

    /**
     * 商品编码
     */
    private String productCode;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date stockInTime;

    private Long stockInId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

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

    /**
     * 商品名称
     */
    private String productName;

    private Long warehouseId;

    private Long warehouseSubId;


    private Long productId;

    /**
     * 规格名称
     */
    private String skuStockName;

    private Integer status;

    private Long id;

    private String adjustRemark;

    private String itemNo;

}
