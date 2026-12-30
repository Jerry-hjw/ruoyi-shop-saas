package com.ruoyi.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class StockAdjustModel {

    private Long adjustId;

    private Long checkId;

    private Long warehouseID;

    private String warehouseName;

    private Long warehouseSubId;

    private String warehouseSubName;

    private Long createOpt;

    private Long approveOpt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    private String remark;

    private String rejectReason;

    private String stockAdjust;

    private Integer productNumber;

    private Date adjustTime;

    private List<StockAdjustDetailModel> detailModelList;

    private Integer status;

    private Long operator;

    private Long terminalNumberId;

    @Override
    public String toString() {
        return "StockAdjustModel [adjustId=" + adjustId + ", warehouseID=" + warehouseID + ", warehouseName="
                + warehouseName + ", createOpt=" + createOpt + ", approveOpt=" + approveOpt + ", approveTime="
                + approveTime + ", remark=" + remark + ", rejectReason=" + rejectReason + ", stockAdjust=" + stockAdjust
                + ", getClass()=" + getClass() + ", toString()=" + super.toString() + "]";
    }
}
