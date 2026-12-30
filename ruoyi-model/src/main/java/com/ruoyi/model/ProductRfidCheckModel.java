package com.ruoyi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author haojun.wu
 */
@Data
public class ProductRfidCheckModel implements Serializable {

    @Excel(name = "货位号")
    private String itemNo;

    @Excel(name = "商品编号")
    private Long productId;

    @Excel(name = "商品名称", width = 80)
    private String productName;

    @Excel(name = "规格名称", width = 40)
    private String skuStockName;

    @Excel(name = "RFID编码", width = 40)
    private String rfid;

    @Excel(name = "商品编码")
    private String productCode;

    @Excel(name = "状态", readConverterExp = "-1=未入库,0=待销售,1=已冻结,2=待出货,3=已出货,4=已报损,5=已被组装")
    private Integer warehouseProductsStatus;

    @Excel(name = "盘点状态", readConverterExp = "0=未盘点,1=已盘点")
    private Integer checkStatus;

    @Excel(name = "创建时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @Excel(name = "更新时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

}
