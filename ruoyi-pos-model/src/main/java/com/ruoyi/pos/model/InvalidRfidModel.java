package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author haojun.wu
 */
@Data
public class InvalidRfidModel {

    @ApiModelProperty(value = "套装id")
    private Long id;

    @ApiModelProperty(value = "rfid")
    private String rfid;

    @ApiModelProperty(value = "productCode")
    private String productCode;

    /**
     * -100 商品价格为0，不可销售
     *  -99 RFID在数据库中找不到记录
     *  -98 要处理的单中，找不到此RFID记录
     *  -97 套装商品
     *  -96 出仓类型不匹配
     *  -95
     */
    @ApiModelProperty(value = "当前状态")
    private Integer status;

    @ApiModelProperty(value = "待销售商品剩余库存（在销售接口中使用）")
    private Long stock;

    public InvalidRfidModel() {

    }

    public InvalidRfidModel(String rfid, Integer status,String productCode) {
    	this.rfid = rfid;
    	this.status = status;
    	this.productCode = productCode;
    }

    public InvalidRfidModel(String rfid, Integer status, Long stock) {
        this.rfid = rfid;
        this.status = status;
        this.stock = stock;
    }

    public InvalidRfidModel(Long id, Long stock) {
        this.id = id;
        this.stock = stock;
    }

    public InvalidRfidModel(Long id, Integer status) {
        this.id = id;
        this.status = status;
    }

}
