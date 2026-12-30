package com.ruoyi.model;

import lombok.Data;

import java.util.Date;


/**
 * ErpCheckDetailModel
 *
 * @author haojun.wu
 */
@Data
public class ErpCheckRfidModel {

    private String rfid;

    private String productCode;

    private Long productId;

    private Long specId;

    private Date stockInTime;

    private Date updateTime;

}
